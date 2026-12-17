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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.henna.Henna;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and management of {@code Henna} data from XML files.<br>
 * It maps specific attributes to {@link Henna} objects for use in the game server.
 * @author Zoey76, Mobius
 */
public class HennaData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(HennaData.class.getName());
	
	private final Map<Integer, Henna> _hennaDyeIdList = new HashMap<>();
	private final Map<Integer, Henna> _hennaItemIdList = new HashMap<>();
	
	/**
	 * Initializes a new instance of the {@code HennaData} class.<br>
	 * This constructor automatically calls the {@code load()} method to populate data.
	 */
	protected HennaData()
	{
		load();
	}
	
	/**
	 * Loads the henna data from the XML file.<br>
	 * This method clears the existing list and parses the new data.<br>
	 * It logs the total number of items loaded to the console.
	 */
	@Override
	public void load()
	{
		_hennaItemIdList.clear();
		_hennaDyeIdList.clear();
		parseDatapackFile("data/stats/hennaList.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _hennaDyeIdList.size() + " henna data.");
	}
	
	/**
	 * Parses the provided {@code Document} to load henna data.<br>
	 * This method iterates through all nodes in the XML file.<br>
	 * It identifies and processes every {@code henna} entry found within a {@code list}.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} source of the XML data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equals(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("henna".equals(d.getNodeName()))
					{
						parseHenna(d);
					}
				}
			}
		}
	}
	
	/**
	 * Parses a {@code Node} to create and store a new {@code Henna} object.<br>
	 * This method extracts attributes for stats, wear costs, and skills from the XML structure.<br>
	 * The resulting {@code Henna} is added to the internal list using its unique ID.
	 * @param d The {@code Node} representing the henna data in the XML document.
	 */
	private void parseHenna(Node d)
	{
		final StatSet set = new StatSet();
		final List<Integer> wearClassIds = new ArrayList<>();
		final List<Skill> skills = new ArrayList<>();
		NamedNodeMap attrs = d.getAttributes();
		Node attr;
		int attrsLen = attrs.getLength();
		for (int i = 0; i < attrsLen; i++)
		{
			attr = attrs.item(i);
			set.set(attr.getNodeName(), attr.getNodeValue());
		}
		
		for (Node c = d.getFirstChild(); c != null; c = c.getNextSibling())
		{
			final String name = c.getNodeName();
			attrs = c.getAttributes();
			switch (name)
			{
				case "stats":
				{
					attrsLen = attrs.getLength();
					for (int i = 0; i < attrsLen; i++)
					{
						attr = attrs.item(i);
						set.set(attr.getNodeName(), attr.getNodeValue());
					}
					break;
				}
				case "wear":
				{
					attr = attrs.getNamedItem("count");
					set.set("wear_count", attr.getNodeValue());
					attr = attrs.getNamedItem("fee");
					set.set("wear_fee", attr.getNodeValue());
					
					attr = attrs.getNamedItem("l2coinfee");
					if (attr != null)
					{
						set.set("l2coin_fee", attr.getNodeValue());
					}
					
					break;
				}
				case "cancel":
				{
					attr = attrs.getNamedItem("count");
					set.set("cancel_count", attr.getNodeValue());
					attr = attrs.getNamedItem("fee");
					set.set("cancel_fee", attr.getNodeValue());
					
					attr = attrs.getNamedItem("l2coinfee_cancel");
					if (attr != null)
					{
						set.set("cancel_l2coin_fee", attr.getNodeValue());
					}
					
					break;
				}
				case "duration":
				{
					attr = attrs.getNamedItem("time"); // in minutes
					set.set("duration", attr.getNodeValue());
					break;
				}
				case "skill":
				{
					skills.add(SkillData.getInstance().getSkill(parseInteger(attrs, "id"), parseInteger(attrs, "level")));
					break;
				}
				case "classId":
				{
					for (String s : c.getTextContent().split(","))
					{
						wearClassIds.add(Integer.parseInt(s));
					}
					break;
				}
			}
		}
		
		final Henna henna = new Henna(set);
		henna.setSkills(skills);
		henna.setWearClassIds(wearClassIds);
		_hennaDyeIdList.put(henna.getDyeId(), henna);
		_hennaItemIdList.put(henna.getDyeItemId(), henna);
	}
	
	/**
	 * Retrieves a {@code Henna} object based on its unique identifier.<br>
	 * This method looks up the data in the internal list.
	 * @param id The unique integer ID of the henna to retrieve.
	 * @return The {@code Henna} object associated with the given ID, or {@code null} if not found.
	 */
	public Henna getHenna(int id)
	{
		return _hennaDyeIdList.get(id);
	}
	
	/**
	 * Retrieves a {@code Henna} object based on its dye ID.<br>
	 * This method looks up the data in the internal map.
	 * @param id The unique dye identifier to search for.
	 * @return The corresponding {@code Henna} object or {@code null} if not found.
	 */
	public Henna getHennaByDyeId(int id)
	{
		return _hennaDyeIdList.get(id);
	}
	
	/**
	 * Retrieves a {@code Henna} object based on its unique item ID.<br>
	 * This method looks up the data in the internal item list map.
	 * @param id The unique identifier for the henna item.
	 * @return The {@code Henna} object associated with the provided {@code id}, or {@code null} if not found.
	 */
	public Henna getHennaByItemId(int id)
	{
		return _hennaItemIdList.get(id);
	}
	
	/**
	 * Retrieves a list of all hennas available for a specific player.<br>
	 * This method filters the data based on the player's class.
	 * @param player The {@code Player} object to check for henna eligibility.
	 * @return A {@code List} of {@code Henna} objects that the player is allowed to wear.
	 */
	public List<Henna> getHennaList(Player player)
	{
		final List<Henna> list = new ArrayList<>();
		for (Henna henna : _hennaDyeIdList.values())
		{
			if (henna.isAllowedClass(player))
			{
				list.add(henna);
			}
		}
		
		return list;
	}
	
	/**
	 * Provides access to the singleton instance of {@code HennaData}.<br>
	 * Use this method to get the global data handler for henna items.
	 * @return The single instance of {@code HennaData}.
	 */
	public static HennaData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final HennaData INSTANCE = new HennaData();
	}
}
