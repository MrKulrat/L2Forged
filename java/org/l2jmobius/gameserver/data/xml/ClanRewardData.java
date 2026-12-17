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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.clan.ClanRewardBonus;
import org.l2jmobius.gameserver.entity.clan.enums.ClanRewardType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the loading and management of clan reward data from XML files.<br>
 * It maps specific {@code ClanRewardType} entries to their corresponding bonuses, items, or skills.
 * @author UnAfraid
 */
public class ClanRewardData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(ClanRewardData.class.getName());
	private final Map<ClanRewardType, List<ClanRewardBonus>> _clanRewards = new ConcurrentHashMap<>();
	
	/**
	 * Initializes a new instance of {@code ClanRewardData}.<br>
	 * This constructor automatically calls the {@code load()} method.<br>
	 * It prepares the data for use by the game server.
	 */
	protected ClanRewardData()
	{
		load();
	}
	
	/**
	 * Loads the clan reward data from the configuration file.<br>
	 * This method reads {@code config/ClanReward.xml}.<br>
	 * It logs the number of rewards loaded for each {@code ClanRewardType}.
	 */
	@Override
	public void load()
	{
		parseDatapackFile("config/ClanReward.xml");
		for (ClanRewardType type : ClanRewardType.values())
		{
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + (_clanRewards.containsKey(type) ? _clanRewards.get(type).size() : 0) + " rewards for " + type.toString().replace('_', ' ').toLowerCase() + ".");
		}
	}
	
	/**
	 * Parses the XML content from a {@code Document} into internal data structures.<br>
	 * This method iterates through the root nodes of the provided file.<br>
	 * It identifies specific tags like "membersOnline" and "huntingBonus".
	 * @param document The {@code Document} object containing the parsed XML tree.
	 * @param file The {@code File} source used to identify the data being loaded.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document.getFirstChild(), IXmlReader::isNode, listNode ->
		{
			switch (listNode.getNodeName())
			{
				case "membersOnline":
				{
					parseMembersOnline(listNode);
					break;
				}
				case "huntingBonus":
				{
					parseHuntingBonus(listNode);
					break;
				}
			}
		});
	}
	
	/**
	 * Parses the online members reward data from an XML node.<br>
	 * It extracts requirements like size and level for the {@code ClanRewardType.MEMBERS_ONLINE} type.<br>
	 * It also identifies specific skills associated with this bonus.
	 * @param node The {@code Node} containing the member rewards information.
	 */
	private void parseMembersOnline(Node node)
	{
		forEach(node, IXmlReader::isNode, memberNode ->
		{
			if ("players".equalsIgnoreCase(memberNode.getNodeName()))
			{
				final NamedNodeMap attrs = memberNode.getAttributes();
				final int requiredAmount = parseInteger(attrs, "size");
				final int level = parseInteger(attrs, "level");
				final ClanRewardBonus bonus = new ClanRewardBonus(ClanRewardType.MEMBERS_ONLINE, level, requiredAmount);
				forEach(memberNode, IXmlReader::isNode, skillNode ->
				{
					if ("skill".equalsIgnoreCase(skillNode.getNodeName()))
					{
						final NamedNodeMap skillAttr = skillNode.getAttributes();
						final int skillId = parseInteger(skillAttr, "id");
						final int skillLevel = parseInteger(skillAttr, "level");
						bonus.setSkillReward(new SkillHolder(skillId, skillLevel));
					}
				});
				_clanRewards.computeIfAbsent(bonus.getType(), _ -> new ArrayList<>()).add(bonus);
			}
		});
	}
	
	/**
	 * Parses the hunting bonus data from an XML node.<br>
	 * It extracts required points, levels, and associated items.<br>
	 * The resulting {@code ClanRewardBonus} is added to the rewards map.
	 * @param node The {@code Node} containing the hunting bonus configuration.
	 */
	private void parseHuntingBonus(Node node)
	{
		forEach(node, IXmlReader::isNode, memberNode ->
		{
			if ("hunting".equalsIgnoreCase(memberNode.getNodeName()))
			{
				final NamedNodeMap attrs = memberNode.getAttributes();
				final int requiredAmount = parseInteger(attrs, "points");
				final int level = parseInteger(attrs, "level");
				final ClanRewardBonus bonus = new ClanRewardBonus(ClanRewardType.HUNTING_MONSTERS, level, requiredAmount);
				forEach(memberNode, IXmlReader::isNode, skillNode ->
				{
					if ("skill".equalsIgnoreCase(skillNode.getNodeName()))
					{
						final NamedNodeMap skillAttr = skillNode.getAttributes();
						final int skillId = parseInteger(skillAttr, "id");
						final int skillLevel = parseInteger(skillAttr, "level");
						bonus.setSkillReward(new SkillHolder(skillId, skillLevel));
					}
				});
				_clanRewards.computeIfAbsent(bonus.getType(), _ -> new ArrayList<>()).add(bonus);
			}
		});
	}
	
	/**
	 * Retrieves the list of bonuses for a specific clan reward type.<br>
	 * This method looks up the rewards based on the provided {@code ClanRewardType}.<br>
	 * It returns an empty list if no rewards are found.
	 * @param type The {@code ClanRewardType} to look up.
	 * @return A {@code List} of {@code ClanRewardBonus} objects associated with the type.
	 */
	public List<ClanRewardBonus> getClanRewardBonuses(ClanRewardType type)
	{
		return _clanRewards.get(type);
	}
	
	/**
	 * Finds the reward with the highest level for a specific type.<br>
	 * It searches through all available bonuses of the given {@code ClanRewardType}.<br>
	 * If no rewards are found, it returns {@code null}.
	 * @param type The category of clan reward to search for.
	 * @return The {@code ClanRewardBonus} with the highest level value.
	 */
	public ClanRewardBonus getHighestReward(ClanRewardType type)
	{
		ClanRewardBonus selectedBonus = null;
		for (ClanRewardBonus currentBonus : _clanRewards.get(type))
		{
			if ((selectedBonus == null) || (selectedBonus.getLevel() < currentBonus.getLevel()))
			{
				selectedBonus = currentBonus;
			}
		}
		
		return selectedBonus;
	}
	
	/**
	 * Retrieves all reward bonuses for every clan type.<br>
	 * This method returns the values stored in the internal map.
	 * @return a {@code Collection} of {@code List<ClanRewardBonus>} objects.
	 */
	public Collection<List<ClanRewardBonus>> getClanRewardBonuses()
	{
		return _clanRewards.values();
	}
	
	/**
	 * Retrieves the global instance of {@code ClanRewardData}.<br>
	 * This method ensures that only one instance of the data is used throughout the application.<br>
	 * Use this to access clan reward information from anywhere in the code.
	 * @return The singleton instance of {@code ClanRewardData}.
	 */
	public static ClanRewardData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final ClanRewardData INSTANCE = new ClanRewardData();
	}
}
