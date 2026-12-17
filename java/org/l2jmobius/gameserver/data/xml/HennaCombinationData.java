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

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.item.combination.CombinationItemType;
import org.l2jmobius.gameserver.entity.item.henna.CombinationHenna;
import org.l2jmobius.gameserver.entity.item.henna.CombinationHennaReward;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and storage of henna combination data from XML files.<br>
 * It defines how different items combine to produce specific {@code CombinationHenna} rewards.
 * @author Index
 */
public class HennaCombinationData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(HennaCombinationData.class.getName());
	
	private final List<CombinationHenna> _henna = new ArrayList<>();
	
	/**
	 * This is the default constructor for {@code HennaCombinationData}.<br>
	 * It initializes the data by calling the {@code load()} method.
	 */
	protected HennaCombinationData()
	{
		load();
	}
	
	/**
	 * Loads the henna combination data from the XML file.<br>
	 * This method clears existing data before parsing the new values.<br>
	 * It logs the total number of loaded items to the console.
	 */
	@Override
	public synchronized void load()
	{
		_henna.clear();
		parseDatapackFile("data/stats/hennaCombinations.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _henna.size() + " henna combinations.");
	}
	
	/**
	 * Parses the XML content from a file into {@code CombinationHenna} objects.<br>
	 * This method populates the internal list of henna data.
	 * @param document The {@code Document} object containing the parsed XML structure.
	 * @param file The {@code File} source used for identifying the data being loaded.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode ->
		{
			forEach(listNode, "henna", hennaNode ->
			{
				final CombinationHenna henna = new CombinationHenna(new StatSet(parseAttributes(hennaNode)));
				forEach(hennaNode, "reward", rewardNode ->
				{
					final NamedNodeMap rewardAttrs = rewardNode.getAttributes();
					final int hennaId = parseInteger(rewardAttrs, "dyeId");
					final int id = parseInteger(rewardAttrs, "id", -1);
					final int count = parseInteger(rewardAttrs, "count", 0);
					final CombinationItemType type = parseEnum(rewardAttrs, CombinationItemType.class, "type");
					henna.addReward(new CombinationHennaReward(hennaId, id, count, type));
					if ((id != -1) && (ItemData.getInstance().getTemplate(id) == null))
					{
						LOGGER.info(getClass().getSimpleName() + ": Could not find item with id " + id);
					}
					
					if ((hennaId != 0) && (HennaData.getInstance().getHenna(hennaId) == null))
					{
						LOGGER.info(getClass().getSimpleName() + ": Could not find henna with id " + hennaId);
					}
				});
				_henna.add(henna);
			});
		});
	}
	
	/**
	 * Retrieves the list of all loaded hennas.<br>
	 * This method returns the internal collection of {@code CombinationHenna} objects.
	 * @return a {@code List} containing all {@code CombinationHenna} data.
	 */
	public List<CombinationHenna> getHenna()
	{
		return _henna;
	}
	
	/**
	 * Retrieves a {@code CombinationHenna} object based on its unique ID.<br>
	 * This method searches through the loaded list of hennas.<br>
	 * It returns the first matching henna found in the data.
	 * @param hennaId The unique identifier for the henna to find.
	 * @return The {@code CombinationHenna} object, or {@code null} if no match exists.
	 */
	public CombinationHenna getByHenna(int hennaId)
	{
		for (CombinationHenna henna : _henna)
		{
			if (henna.getHenna() == hennaId)
			{
				return henna;
			}
		}
		
		return null;
	}
	
	/**
	 * Provides the global instance of {@code HennaCombinationData}.<br>
	 * This method follows the singleton pattern.<br>
	 * Use this to access the loaded henna combination data.
	 * @return The single instance of {@code HennaCombinationData}.
	 */
	public static HennaCombinationData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final HennaCombinationData INSTANCE = new HennaCombinationData();
	}
}
