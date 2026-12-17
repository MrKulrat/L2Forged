/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package org.l2jmobius.gameserver.data.xml;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.holders.LimitShopProductHolder;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of clan-specific data for the {@code LimitShop}.<br>
 * It reads configuration from XML files to define available products and their properties.
 * @author Mobius
 */
public class LimitShopClanData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(LimitShopClanData.class.getName());
	
	private final List<LimitShopProductHolder> _products = new ArrayList<>();
	
	/**
	 * Constructs a new instance of {@code LimitShopClanData}.<br>
	 * This constructor automatically calls the {@code load()} method.<br>
	 * It initializes the data required for the limit shop.
	 */
	protected LimitShopClanData()
	{
		load();
	}
	
	/**
	 * Loads the clan limit shop data from the XML file.<br>
	 * This method clears existing products and parses the default datapack.<br>
	 * It logs a message indicating how many items were loaded or if the system is disabled.
	 */
	@Override
	public void load()
	{
		_products.clear();
		parseDatapackFile("data/LimitShopClan.xml");
		
		if (!_products.isEmpty())
		{
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + _products.size() + " items.");
		}
		else
		{
			LOGGER.info(getClass().getSimpleName() + ": System is disabled.");
		}
	}
	
	/**
	 * This method parses the XML content from a {@code Document} to populate the product list.<br>
	 * It reads enabled products and their associated ingredients, production IDs, and limits.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} object representing the source of the XML data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				final NamedNodeMap at = n.getAttributes();
				final Node attribute = at.getNamedItem("enabled");
				if ((attribute != null) && Boolean.parseBoolean(attribute.getNodeValue()))
				{
					for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
					{
						if ("product".equalsIgnoreCase(d.getNodeName()))
						{
							NamedNodeMap attrs = d.getAttributes();
							Node att;
							final StatSet set = new StatSet();
							for (int i = 0; i < attrs.getLength(); i++)
							{
								att = attrs.item(i);
								set.set(att.getNodeName(), att.getNodeValue());
							}
							
							final int id = parseInteger(attrs, "id");
							final int category = parseInteger(attrs, "category");
							final int minLevel = parseInteger(attrs, "minLevel", 1);
							final int maxLevel = parseInteger(attrs, "maxLevel", 999);
							final int[] ingredientIds = new int[5];
							ingredientIds[0] = 0;
							ingredientIds[1] = 0;
							ingredientIds[2] = 0;
							ingredientIds[3] = 0;
							ingredientIds[4] = 0;
							final long[] ingredientQuantities = new long[5];
							ingredientQuantities[0] = 0;
							ingredientQuantities[1] = 0;
							ingredientQuantities[2] = 0;
							ingredientQuantities[3] = 0;
							ingredientQuantities[4] = 0;
							final int[] ingredientEnchants = new int[5];
							ingredientEnchants[0] = 0;
							ingredientEnchants[1] = 0;
							ingredientEnchants[2] = 0;
							ingredientEnchants[3] = 0;
							ingredientEnchants[4] = 0;
							int productionId = 0;
							int accountDailyLimit = 0;
							int accountWeeklyLimit = 0;
							int accountMonthlyLimit = 0;
							int accountBuyLimit = 0;
							int ingredientIndex = 0;
							for (Node b = d.getFirstChild(); b != null; b = b.getNextSibling())
							{
								attrs = b.getAttributes();
								
								if ("ingredient".equalsIgnoreCase(b.getNodeName()))
								{
									final int ingredientId = parseInteger(attrs, "id");
									final long ingredientQuantity = parseLong(attrs, "count", 1L);
									final int ingredientEnchant = parseInteger(attrs, "enchant", 0);
									
									if (ingredientId > 0)
									{
										final ItemTemplate template = ItemData.getInstance().getTemplate(ingredientId);
										if (template == null)
										{
											LOGGER.severe(getClass().getSimpleName() + ": Item template null for itemId: " + ingredientId + " productId: " + id);
											continue;
										}
										
										if ((ingredientQuantity > 1) && !template.isStackable() && !template.isEquipable())
										{
											LOGGER.warning(getClass().getSimpleName() + ": Item template for itemId: " + ingredientId + " should be stackable!");
										}
									}
									
									if (ingredientIndex < 5)
									{
										ingredientIds[ingredientIndex] = ingredientId;
										ingredientQuantities[ingredientIndex] = ingredientQuantity;
										ingredientEnchants[ingredientIndex] = ingredientEnchant;
										ingredientIndex++;
									}
								}
								else if ("production".equalsIgnoreCase(b.getNodeName()))
								{
									productionId = parseInteger(attrs, "id");
									accountDailyLimit = parseInteger(attrs, "accountDailyLimit", 0);
									accountWeeklyLimit = parseInteger(attrs, "accountWeeklyLimit", 0);
									accountMonthlyLimit = parseInteger(attrs, "accountMonthlyLimit", 0);
									accountBuyLimit = parseInteger(attrs, "accountBuyLimit", 0);
								}
							}
							
							// LimitShopClan does not use keepOption or multiChoice.
							_products.add(new LimitShopProductHolder(id, category, minLevel, maxLevel, ingredientIds, ingredientQuantities, ingredientEnchants, productionId, 1, 100, false, 0, 0, 0, 0, 0, false, 0, 0, 0, 0, false, 0, 0, 0, 0, false, 0, 0, 0, 0f, false, accountDailyLimit, accountWeeklyLimit, accountMonthlyLimit, accountBuyLimit, false, 0L, null, null));
						}
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves a specific product from the shop based on its unique identifier.<br>
	 * This method searches through the internal list of products.
	 * @param id The unique identification number of the product to find.
	 * @return The {@code LimitShopProductHolder} matching the ID, or {@code null} if no match is found.
	 */
	public LimitShopProductHolder getProduct(int id)
	{
		for (LimitShopProductHolder product : _products)
		{
			if (product.getId() == id)
			{
				return product;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the list of all products from the limit shop.<br>
	 * This method returns the internal collection of {@code LimitShopProductHolder} objects.
	 * @return a {@code List} containing all {@code LimitShopProductHolder} items.
	 */
	public List<LimitShopProductHolder> getProducts()
	{
		return _products;
	}
	
	/**
	 * Retrieves the singleton instance of {@code LimitShopClanData}.<br>
	 * This method provides a global access point to the loaded clan shop data.
	 * @return The single instance of {@code LimitShopClanData}.
	 */
	public static LimitShopClanData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final LimitShopClanData INSTANCE = new LimitShopClanData();
	}
}