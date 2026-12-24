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
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.InventoryUpdate;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.network.serverpackets.characterstyle.ExCharacterStyleRegister;

/**
 * Handles the client request to register a new character style.<br>
 * This packet processes the registration of styles and updates the player's inventory accordingly.
 * @author Brado, Galagard
 */
public class ExRequestCharacterStyleRegister extends ClientPacket
{
	private int _styleType;
	private int _styleId;
	private int _costItemId;
	private int _costItemSId;
	
	@Override
	protected void readImpl()
	{
		_styleType = readInt();
		_styleId = readInt();
		_costItemId = readInt();
		_costItemSId = (remaining() >= 4) ? readInt() : 0; // 591 - nCostItemSID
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
			player.sendPacket(ExCharacterStyleRegister.STATIC_PACKET_FAIL);
			return;
		}
		
		final CharacterStyles characterStyles = player.getCharacterStyles();
		if (characterStyles.getAvailable(category).contains(_styleId))
		{
			player.sendPacket(ExCharacterStyleRegister.STATIC_PACKET_FAIL);
			return;
		}
		
		// 1. Requirement check.
		if (((category == CharacterStyleCategoryType.APPEARANCE_ARMOR) || (category == CharacterStyleCategoryType.APPEARANCE_HAIR)) && !style.canUse(player))
		{
			player.sendPacket(new SystemMessage(SystemMessageId.YOU_DO_NOT_MEET_THE_REQUIRED_CONDITION_TO_EQUIP_THAT_ITEM));
			player.sendPacket(ExCharacterStyleRegister.STATIC_PACKET_FAIL);
			return;
		}
		
		// 2. Resolve cost item (client CustomizingWndBase sends nCostItemClassID=0 and nCostItemSID=objectId; legacy UI sends nCostItemClassID only).
		Item costItem = (_costItemSId > 0) ? player.getInventory().getItemByObjectId(_costItemSId) : null;
		final int costItemId = (_costItemId > 0) ? _costItemId : ((costItem != null) ? costItem.getId() : 0);
		if (costItemId <= 0)
		{
			player.sendPacket(new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_REQUIRED_ITEMS));
			player.sendPacket(ExCharacterStyleRegister.STATIC_PACKET_FAIL);
			return;
		}
		
		ItemHolder selectedCost = null;
		for (ItemHolder price : style.getActivateCosts())
		{
			if (price.getId() == costItemId)
			{
				selectedCost = price;
				break;
			}
		}
		
		// 3. Locate item instance and verify sufficient balance.
		if (selectedCost == null)
		{
			player.sendPacket(new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_REQUIRED_ITEMS));
			player.sendPacket(ExCharacterStyleRegister.STATIC_PACKET_FAIL);
			return;
		}
		
		if ((costItem != null) && (costItem.getId() != costItemId))
		{
			costItem = null;
		}
		if (costItem == null)
		{
			costItem = player.getInventory().getItemByItemId(costItemId);
		}
		
		if ((costItem == null) || (player.getInventory().getInventoryItemCount(costItemId, -1) < selectedCost.getCount()))
		{
			player.sendPacket(new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_REQUIRED_ITEMS));
			player.sendPacket(ExCharacterStyleRegister.STATIC_PACKET_FAIL);
			return;
		}
		
		final int carriedEnchant = Math.min(costItem.getEnchantLevel(), style.getMaxEnchantLevel());
		
		// 4. Consume items.
		final Item consumed = costItem.isStackable()
			? player.getInventory().destroyItemByItemId(ItemProcessType.DESTROY, costItemId, selectedCost.getCount(), player, null)
			: player.getInventory().destroyItem(ItemProcessType.DESTROY, costItem, selectedCost.getCount(), player, null);
		if (consumed == null)
		{
			player.sendPacket(ExCharacterStyleRegister.STATIC_PACKET_FAIL);
			return;
		}
		
		// 5. Update Inventory.
		final InventoryUpdate iu = new InventoryUpdate();
		if (consumed.getCount() > 0)
		{
			iu.addModifiedItem(consumed);
		}
		else
		{
			iu.addRemovedItem(consumed);
		}
		player.sendInventoryUpdate(iu);
		
		// 6. Unlock style, carry over enchant level, and apply passive effects on receipt.
		characterStyles.modify(category, _styleId, false, true);
		if (carriedEnchant > 0)
		{
			characterStyles.setEnchantLevel(category, _styleId, carriedEnchant);
		}
		characterStyles.applyPassiveEffects();
		
		// 7. Send success confirmation and updated style list.
		final ItemHolder commission = style.getCommission();
		final int commissionId = (commission != null) ? commission.getId() : 0;
		final long commissionAmount = (commission != null) ? commission.getCount() : 0L;
		player.sendPacket(ExCharacterStyleRegister.success(_styleId, commissionId, commissionAmount, carriedEnchant));
		ExRequestCharacterStyleList.sendCategory(player, category);
	}
}
