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
import org.w3c.dom.NodeList;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.holders.MagicLampDataHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of {@code MagicLampData} from XML files.<br>
 * It populates a {@code MagicLampDataHolder} with configuration values defined in the data files.
 * @author Serenitty
 */
public class MagicLampData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(MagicLampData.class.getName());
	private static final List<MagicLampDataHolder> LAMPS = new ArrayList<>();
	
	/**
	 * This is the default constructor for {@code MagicLampData}.<br>
	 * It initializes the data by calling the {@code load()} method.
	 */
	protected MagicLampData()
	{
		load();
	}
	
	/**
	 * Loads the magic lamp data from the configuration files.<br>
	 * This method clears existing lists and parses the {@code data/MagicLampData.xml} file.<br>
	 * It logs the total number of lamps loaded to the server console.
	 */
	@Override
	public void load()
	{
		LAMPS.clear();
		parseDatapackFile("data/MagicLampData.xml");
		LOGGER.info("MagicLampData: Loaded " + LAMPS.size() + " magic lamps exp types.");
	}
	
	/**
	 * Parses the XML content from a file to populate lamp data.<br>
	 * It reads nodes from the {@code Document} and adds them to internal lists.
	 * @param document The {@code Document} object containing the parsed XML structure.
	 * @param file The {@code File} source used for the parsing operation.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		final NodeList list = document.getFirstChild().getChildNodes();
		for (int i = 0; i < list.getLength(); i++)
		{
			final Node n = list.item(i);
			if ("levelRange".equalsIgnoreCase(n.getNodeName()))
			{
				final NamedNodeMap nAttrs = n.getAttributes();
				final int minLevel = parseInteger(nAttrs, "fromLevel");
				final int maxLevel = parseInteger(nAttrs, "toLevel");
				final NodeList lamps = n.getChildNodes();
				for (int j = 0; j < lamps.getLength(); j++)
				{
					final Node d = lamps.item(j);
					if ("lamp".equalsIgnoreCase(d.getNodeName()))
					{
						final NamedNodeMap attrs = d.getAttributes();
						final StatSet set = new StatSet();
						set.set("type", parseString(attrs, "type"));
						set.set("exp", parseInteger(attrs, "exp"));
						set.set("sp", parseInteger(attrs, "sp"));
						set.set("chance", parseInteger(attrs, "chance"));
						set.set("minLevel", minLevel);
						set.set("maxLevel", maxLevel);
						LAMPS.add(new MagicLampDataHolder(set));
					}
				}
			}
		}
	}
	
	/**
	 * Retrieves the list of all magic lamps.<br>
	 * This method returns the internal collection of {@code MagicLampDataHolder} objects.
	 * @return a {@code List} containing all loaded {@code MagicLampDataHolder} instances.
	 */
	public List<MagicLampDataHolder> getLamps()
	{
		return LAMPS;
	}
	
	/**
	 * Retrieves the global instance of {@code MagicLampData}.<br>
	 * This method follows the singleton pattern.<br>
	 * Use this to access shared lamp data throughout the server.
	 * @return The single instance of {@code MagicLampData}.
	 */
	public static MagicLampData getInstance()
	{
		return Singleton.INSTANCE;
	}
	
	private static class Singleton
	{
		protected static final MagicLampData INSTANCE = new MagicLampData();
	}
}
