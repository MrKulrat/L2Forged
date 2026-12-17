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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

import org.w3c.dom.Document;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of data for the Subjugation Gacha system from XML files.<br>
 * It provides the necessary configuration to manage gacha rewards and probabilities.
 * @author Berezkin Nikolay
 */
public class SubjugationGacha implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(SubjugationGacha.class.getName());
	
	private static final Map<Integer, Map<Integer, Double>> _subjugations = new HashMap<>();
	
	/**
	 * Initializes a new instance of the {@code SubjugationGacha} class.<br>
	 * This constructor automatically calls the {@code load()} method to prepare data.
	 */
	public SubjugationGacha()
	{
		load();
	}
	
	/**
	 * Loads the subjugation gacha data from the XML file.<br>
	 * This method clears existing data before parsing the new values.<br>
	 * It logs the total number of items loaded to the console.
	 */
	@Override
	public void load()
	{
		_subjugations.clear();
		parseDatapackFile("data/SubjugationGacha.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _subjugations.size() + " data.");
	}
	
	/**
	 * Parses the provided {@code Document} to load subjugation data.<br>
	 * This method reads the XML structure from a {@code File}.<br>
	 * It populates the internal map with categories and item rates.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} source of the XML data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode -> forEach(listNode, "purge", purgeNode ->
		{
			final StatSet set = new StatSet(parseAttributes(purgeNode));
			final int category = set.getInt("category");
			final Map<Integer, Double> items = new LinkedHashMap<>();
			forEach(purgeNode, "item", npcNode ->
			{
				final StatSet stats = new StatSet(parseAttributes(npcNode));
				final int itemId = stats.getInt("id");
				final double rate = stats.getDouble("rate");
				items.put(itemId, rate);
			});
			_subjugations.put(category, items);
		}));
	}
	
	/**
	 * Retrieves the subjugation data for a specific category.<br>
	 * This method looks up the values based on the provided ID.
	 * @param category The unique identifier for the category to retrieve.
	 * @return A {@code Map<Integer, Double>} containing the subjugation data or {@code null} if not found.
	 */
	public Map<Integer, Double> getSubjugation(int category)
	{
		return _subjugations.get(category);
	}
	
	/**
	 * Provides access to the singleton instance of {@code SubjugationGacha}.<br>
	 * Use this method to get the global manager for subjugation data.
	 * @return The single instance of {@code SubjugationGacha}.
	 */
	public static SubjugationGacha getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final SubjugationGacha INSTANCE = new SubjugationGacha();
	}
}
