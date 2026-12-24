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

import java.util.List;

import org.l2jmobius.gameserver.data.enums.CharacterStyleCategoryType;
import org.l2jmobius.gameserver.data.holders.CharacterStyleDataHolder;
import org.l2jmobius.gameserver.data.xml.CharacterStylesData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.CharacterStyles;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.InventoryUpdate;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.network.serverpackets.characterstyle.ExCharacterStyleUnregister;

/**
 * Handles a request from the client to unregister a specific character style.<br>
 * This packet charges the extraction commission, returns the unsealed ornament item with preserved enchant level, and updates passive effects.
 * @author Brado, Galagard
 */
public class ExRequestCharacterStyleUnregister extends ClientPacket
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
		final CharacterStyleDataHolder style = CharacterStylesData.getInstance().getSpecificStyleByCategoryAndId(category, _styleId);
		if ((category == null) || (style == null))
		{
			player.sendPacket(ExCharacterStyleUnregister.STATIC_PACKET_FAIL);
			return;
		}
		
		// 1. Verify ownership and extractability (deactivateCost holds the returned ornament item).
		final CharacterStyles characterStyles = player.getCharacterStyles();
		final List<Integer> availableStyles = characterStyles.getAvailable(category);
		final List<ItemHolder> returnedItems = style.getDeactivateCosts();
		if (!availableStyles.contains(_styleId) || returnedItems.isEmpty())
		{
			player.sendPacket(ExCharacterStyleUnregister.STATIC_PACKET_FAIL);
			return;
		}
		
		// 2. Validate and charge extraction commission fee.
		final ItemHolder commission = style.getCommission();
		if ((commission != null) && (commission.getId() > 0) && (commission.getCount() > 0))
		{
			if ((player.getInventory().getInventoryItemCount(commission.getId(), -1) < commission.getCount()) || (player.getInventory().destroyItemByItemId(ItemProcessType.FEE, commission.getId(), commission.getCount(), player, null) == null))
			{
				player.sendPacket(new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_REQUIRED_ITEMS));
				player.sendPacket(ExCharacterStyleUnregister.STATIC_PACKET_FAIL);
				return;
			}
		}
		
		// 3. Preserve enchant level before clearing style variables.
		final int enchantLevel = characterStyles.getEnchantLevel(category, _styleId);
		
		// 4. Return the unsealed ornament item(s) to the player, preserving enchant level for non-stackable ornaments.
		final InventoryUpdate iu = new InventoryUpdate();
		for (ItemHolder reward : returnedItems)
		{
			final Item returned = player.getInventory().addItem(ItemProcessType.REWARD, reward.getId(), reward.getCount(), player, null);
			if (returned != null)
			{
				if ((enchantLevel > 0) && !returned.isStackable())
				{
					returned.setEnchantLevel(enchantLevel);
					returned.updateDatabase();
				}
				iu.addItem(returned);
			}
		}
		player.sendInventoryUpdate(iu);
		
		// 5. Unequip active visual if this style was active in any slot.
		boolean visualCleared = false;
		if (category == CharacterStyleCategoryType.APPEARANCE_WEAPON)
		{
			for (int slot = 0; slot <= 1; slot++)
			{
				if (characterStyles.getActiveId(category, slot) == _styleId)
				{
					player.getVariables().set(PlayerVariables.ACTIVE_CHARACTER_STYLE + category + "_" + slot, 0);
					if (slot == player.getDualInventorySlotPresetId())
					{
						visualCleared = true;
					}
				}
			}
		}
		else if (characterStyles.getActiveId(category) == _styleId)
		{
			characterStyles.setActive(category, 0);
			visualCleared = true;
		}
		
		// 6. Remove style and enchant level, then update passive skills ("Effect on receipt").
		characterStyles.clearEnchantLevel(category, _styleId);
		characterStyles.modify(category, _styleId, false, false);
		characterStyles.applyPassiveEffects();
		
		player.sendPacket(ExCharacterStyleUnregister.STATIC_PACKET_SUCCESS);
		
		// 7. Send updated category list with cleared active style.
		ExRequestCharacterStyleList.sendCategory(player, category);
		
		// 8. Refresh character visuals if the extracted style was currently equipped.
		if (visualCleared)
		{
			ExRequestCharacterStyleSelect.refreshVisuals(player, category);
		}
	}
}
