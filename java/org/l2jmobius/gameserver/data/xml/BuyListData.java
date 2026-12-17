/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.data.xml;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.mechanics.buylist.Product;
import org.l2jmobius.gameserver.mechanics.buylist.ProductList;

/**
 * This class handles the loading and parsing of buy list data from XML files.<br>
 * It populates {@code ProductList} objects used by the game server's buying mechanics.
 * @author NosBit
 */
public class BuyListData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(BuyListData.class.getName());
	
	private static final Pattern XML_FILE_PATTERN = Pattern.compile("\\d+\\.xml");
	
	private final Map<Integer, ProductList> _buyLists = new ConcurrentHashMap<>();
	
	/**
	 * Initializes a new instance of the {@code BuyListData} class.<br>
	 * This constructor calls the {@code load()} method to populate data.
	 */
	protected BuyListData()
	{
		load();
	}
	
	/**
	 * Loads all buy list data into memory.<br>
	 * This method clears existing lists and reads them from XML files.<br>
	 * It also updates product counts and restock times from the database.
	 */
	@Override
	public synchronized void load()
	{
		// Clear existing buy lists and load from XML.
		_buyLists.clear();
		parseDatapackDirectory("data/buylists", false);
		
		if (GeneralConfig.CUSTOM_BUYLIST_LOAD)
		{
			parseDatapackDirectory("data/buylists/custom", false);
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _buyLists.size() + " buyLists.");
		
		// Load additional buy list data from the database.
		try (Connection con = DatabaseFactory.getConnection();
			Statement statement = con.createStatement();
			ResultSet rs = statement.executeQuery("SELECT * FROM `buylists`"))
		{
			while (rs.next())
			{
				final int buyListId = rs.getInt("buylist_id");
				final ProductList buyList = getBuyList(buyListId);
				if (buyList == null)
				{
					LOGGER.warning("BuyList found in database but not loaded from xml! BuyListId: " + buyListId);
					continue;
				}
				
				final int itemId = rs.getInt("item_id");
				final Product product = buyList.getProductByItemId(itemId);
				if (product == null)
				{
					LOGGER.warning("ItemId found in database but not loaded from xml! BuyListId: " + buyListId + " ItemId: " + itemId);
					continue;
				}
				
				final long count = rs.getLong("count");
				final long nextRestockTime = rs.getLong("next_restock_time");
				
				// Update product count and restock time if below maximum.
				if (count < product.getMaxCount())
				{
					product.setCount(count);
					product.restartRestockTask(nextRestockTime);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Failed to load buyList data from database.", e);
		}
	}
	
	/**
	 * Parses the XML content of a specific buy list file.<br>
	 * This method extracts items and allowed NPCs into a {@code ProductList}.<br>
	 * It identifies the list ID based on the filename.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} object representing the source XML file.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		try
		{
			final int buyListId = Integer.parseInt(file.getName().replace(".xml", ""));
			forEach(document, "list", list ->
			{
				final int defaultBaseTax = parseInteger(list.getAttributes(), "baseTax", 0);
				final ProductList buyList = new ProductList(buyListId);
				forEach(list, node ->
				{
					switch (node.getNodeName())
					{
						case "item":
						{
							final NamedNodeMap attrs = node.getAttributes();
							final int itemId = parseInteger(attrs, "id");
							final ItemTemplate item = ItemData.getInstance().getTemplate(itemId);
							if (item != null)
							{
								final long price = parseLong(attrs, "price", -1L);
								final long restockDelay = parseLong(attrs, "restock_delay", -1L);
								final long count = parseLong(attrs, "count", -1L);
								final int baseTax = parseInteger(attrs, "baseTax", defaultBaseTax);
								final int sellPrice = item.getReferencePrice() / 2;
								if (GeneralConfig.CORRECT_PRICES && (price > -1) && (sellPrice > price) && (buyList.getNpcsAllowed() != null))
								{
									LOGGER.warning("Buy price " + price + " is less than sell price " + sellPrice + " for ItemID:" + itemId + " of buylist " + buyList.getListId() + ".");
									buyList.addProduct(new Product(buyListId, item, sellPrice, restockDelay, count, baseTax));
								}
								else
								{
									buyList.addProduct(new Product(buyListId, item, price, restockDelay, count, baseTax));
								}
							}
							else
							{
								LOGGER.warning("Item not found. BuyList:" + buyListId + " ItemID:" + itemId + " File:" + file);
							}
							break;
						}
						case "npcs":
						{
							forEach(node, "npc", npcNode -> buyList.addAllowedNpc(Integer.parseInt(npcNode.getTextContent())));
							break;
						}
					}
				});
				_buyLists.put(buyListId, buyList);
			});
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Failed to load buyList data from xml File:" + file.getName(), e);
		}
	}
	
	/**
	 * Checks if the provided {@code File} is a valid XML data file.<br>
	 * It verifies that the file exists and matches the required naming pattern.
	 * @param file The {@code File} object to validate.
	 * @return {@code true} if the file is valid, otherwise {@code false}.
	 */
	@Override
	public boolean isValidXmlFile(File file)
	{
		return (file != null) && file.isFile() && XML_FILE_PATTERN.matcher(file.getName().toLowerCase()).matches();
	}
	
	/**
	 * Retrieves a specific {@code ProductList} based on its unique ID.<br>
	 * This method looks up the list in the internal cache.
	 * @param listId The unique identifier for the product list to retrieve.
	 * @return The {@code ProductList} associated with the given {@code listId}, or {@code null} if it does not exist.
	 */
	public ProductList getBuyList(int listId)
	{
		return _buyLists.get(listId);
	}
	
	/**
	 * Retrieves the singleton instance of {@code BuyListData}.<br>
	 * This method provides a global access point to the data manager.
	 * @return The single instance of {@code BuyListData}.
	 */
	public static BuyListData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final BuyListData INSTANCE = new BuyListData();
	}
}
