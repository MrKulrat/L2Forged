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
package org.l2jmobius.gameserver.network.clientpackets.characterstyle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.data.enums.CharacterStyleCategoryType;
import org.l2jmobius.gameserver.data.xml.CharacterStylesData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.CharacterStyles;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.characterstyle.ExCharacterStyleList;

/**
 * This packet is sent by the client to request a list of available character styles.<br>
 * It allows the game client to retrieve style data for display in the user interface.
 * @author Brado
 */
public class ExRequestCharacterStyleList extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		sendAllCategories(player);
	}
	
	/**
	 * Sends the current style list for every category to the player.
	 * @param player The target player.
	 */
	public static void sendAllCategories(Player player)
	{
		for (CharacterStyleCategoryType type : CharacterStyleCategoryType.values())
		{
			sendCategory(player, type);
		}
	}
	
	/**
	 * Sends the current style list for a single category to the player.
	 * @param player The target player.
	 * @param type The style category to send.
	 */
	public static void sendCategory(Player player, CharacterStyleCategoryType type)
	{
		final CharacterStyles characterStyles = player.getCharacterStyles();
		final Map<Integer, Integer> activeMap = new HashMap<>();
		if (type == CharacterStyleCategoryType.APPEARANCE_WEAPON)
		{
			activeMap.put(0, characterStyles.getActiveId(type, 0));
			activeMap.put(1, characterStyles.getActiveId(type, 1));
		}
		else
		{
			activeMap.put(0, characterStyles.getActiveId(type));
		}
		
		final List<Integer> available = characterStyles.getAvailable(type);
		final Map<Integer, Integer> enchantLevels = new HashMap<>();
		for (int styleId : available)
		{
			final int enchant = characterStyles.getEnchantLevel(type, styleId);
			if (enchant > 0)
			{
				enchantLevels.put(styleId, enchant);
			}
		}
		
		final ItemHolder swapCosts = CharacterStylesData.getInstance().getSwapCostItemByCategory(type);
		player.sendPacket(new ExCharacterStyleList(type, swapCosts, available, characterStyles.getFavorites(type), activeMap, enchantLevels));
	}
}