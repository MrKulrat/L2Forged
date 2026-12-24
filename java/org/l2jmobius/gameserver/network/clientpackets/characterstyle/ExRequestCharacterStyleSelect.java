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

import org.l2jmobius.gameserver.data.enums.CharacterStyleCategoryType;
import org.l2jmobius.gameserver.data.holders.CharacterStyleDataHolder;
import org.l2jmobius.gameserver.data.xml.CharacterStylesData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.CharacterStyles;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.ExUserInfoEquipSlot;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.network.serverpackets.characterstyle.ExCharacterStyleSelect;

/**
 * Handles a request from the client to select a specific character style.<br>
 * This packet allows players to choose and apply styles from the available categories.
 * @author Brado
 */
public class ExRequestCharacterStyleSelect extends ClientPacket
{
	private int _styleType;
	private int _styleId;
	
	@Override
	protected void readImpl()
	{
		_styleType = readInt();
		_styleId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final CharacterStyleCategoryType category = CharacterStyleCategoryType.getByClientId(_styleType);
		if (category == null)
		{
			player.sendPacket(ExCharacterStyleSelect.STATIC_PACKET_FAIL);
			return;
		}
		
		final CharacterStyles characterStyles = player.getCharacterStyles();
		if (_styleId != 0)
		{
			final CharacterStyleDataHolder style = CharacterStylesData.getInstance().getSpecificStyleByCategoryAndId(category, _styleId);
			if ((style == null) || !characterStyles.getAvailable(category).contains(_styleId))
			{
				player.sendPacket(ExCharacterStyleSelect.STATIC_PACKET_FAIL);
				return;
			}
			
			if (!style.canUse(player))
			{
				player.sendPacket(new SystemMessage(SystemMessageId.YOU_DO_NOT_MEET_THE_REQUIRED_CONDITION_TO_EQUIP_THAT_ITEM));
				player.sendPacket(ExCharacterStyleSelect.STATIC_PACKET_FAIL);
				return;
			}
			
			final ItemHolder applyCostHolder = CharacterStylesData.getInstance().getSwapCostItemByCategory(category);
			if (applyCostHolder != null)
			{
				final long costCount = applyCostHolder.getCount();
				final int applyCostHolderId = applyCostHolder.getId();
				if ((player.getInventory().getInventoryItemCount(applyCostHolderId, -1) < costCount) || (player.getInventory().destroyItemByItemId(ItemProcessType.DESTROY, applyCostHolderId, costCount, player, null) == null))
				{
					player.sendPacket(new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_REQUIRED_ITEMS));
					player.sendPacket(ExCharacterStyleSelect.STATIC_PACKET_FAIL);
					return;
				}
			}
		}
		
		characterStyles.setActive(category, _styleId);
		player.sendPacket(ExCharacterStyleSelect.STATIC_PACKET);
		
		refreshVisuals(player, category);
	}
	
	/**
	 * Updates equipped item slots and broadcasts visual appearance changes for the given style category.
	 * @param player The affected player.
	 * @param category The modified style category.
	 */
	public static void refreshVisuals(Player player, CharacterStyleCategoryType category)
	{
		if (category == CharacterStyleCategoryType.APPEARANCE_ARMOR)
		{
			final Item chestItem = player.getInventory().getPaperdollItem(Inventory.PAPERDOLL_CHEST);
			if (chestItem != null)
			{
				chestItem.setLastChange(Item.MODIFIED);
			}
			player.getInventory().reloadEquippedItems();
			player.sendPacket(new ExUserInfoEquipSlot(player));
			player.broadcastUserInfo();
		}
		else if (category == CharacterStyleCategoryType.APPEARANCE_HAIR)
		{
			for (int slot : new int[]
			{
				Inventory.PAPERDOLL_HAIR,
				Inventory.PAPERDOLL_HAIR2
			})
			{
				final Item hairItem = player.getInventory().getPaperdollItem(slot);
				if (hairItem != null)
				{
					hairItem.setLastChange(Item.MODIFIED);
				}
			}
			player.getInventory().reloadEquippedItems();
			player.sendPacket(new ExUserInfoEquipSlot(player));
			player.broadcastUserInfo();
		}
		else if (category == CharacterStyleCategoryType.APPEARANCE_WEAPON)
		{
			player.sendPacket(new ExUserInfoEquipSlot(player));
			player.broadcastUserInfo();
		}
	}
}
