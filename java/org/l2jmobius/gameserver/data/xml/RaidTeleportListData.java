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
import java.util.Map;
import java.util.logging.Logger;

import org.w3c.dom.Document;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.holders.TeleportListHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and parsing of raid teleport data from XML files.<br>
 * It maps configuration data into {@code TeleportListHolder} objects for use by the game server.
 * @author Norvox
 */
public class RaidTeleportListData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(RaidTeleportListData.class.getName());
	
	private final Map<Integer, TeleportListHolder> _teleports = new HashMap<>();
	
	/**
	 * Initializes a new instance of the {@code RaidTeleportListData} class.<br>
	 * This constructor automatically calls the {@code load()} method to populate data.
	 */
	protected RaidTeleportListData()
	{
		load();
	}
	
	/**
	 * Loads the raid teleport data from the XML file.<br>
	 * This method clears existing data before parsing the new values.<br>
	 * It logs the total number of teleports loaded to the console.
	 */
	@Override
	public void load()
	{
		_teleports.clear();
		parseDatapackFile("data/RaidTeleportListData.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _teleports.size() + " teleports.");
	}
	
	/**
	 * Parses the XML content from a {@code Document} and saves it to the internal map.<br>
	 * This method reads teleport data from the provided file structure.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} associated with the parsed data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode -> forEach(listNode, "teleport", teleportNode ->
		{
			final StatSet set = new StatSet(parseAttributes(teleportNode));
			final int tpId = set.getInt("id");
			final int x = set.getInt("x");
			final int y = set.getInt("y");
			final int z = set.getInt("z");
			final int tpPrice = set.getInt("price");
			_teleports.put(tpId, new TeleportListHolder(tpId, x, y, z, tpPrice, false));
		}));
	}
	
	/**
	 * Retrieves a specific teleport based on its unique ID.<br>
	 * This method looks up the data in the internal map.
	 * @param teleportId The unique identifier for the teleport to find.
	 * @return The {@code TeleportListHolder} associated with the ID, or {@code null} if not found.
	 */
	public TeleportListHolder getTeleport(int teleportId)
	{
		return _teleports.get(teleportId);
	}
	
	/**
	 * Retrieves the singleton instance of {@code RaidTeleportListData}.<br>
	 * This method provides a global access point to the teleport data.
	 * @return The single instance of {@code RaidTeleportListData}.
	 */
	public static RaidTeleportListData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final RaidTeleportListData INSTANCE = new RaidTeleportListData();
	}
}
