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

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.enums.CharacterStyleCategoryType;
import org.l2jmobius.gameserver.data.holders.CharacterStyleDataHolder;
import org.l2jmobius.gameserver.data.holders.CharacterStyleDataHolder.EnchantStage;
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
import org.l2jmobius.gameserver.network.serverpackets.characterstyle.ExCharacterStyleEnchant;

/**
 * Handles client request to enchant a registered ornament / character style.
 */
public class ExRequestCharacterStyleEnchant extends ClientPacket
{
	private int _styleType;
	private int _styleId;
	private int _costItemSId;
	
	@Override
	protected void readImpl()
	{
		_styleType = readInt();
		_styleId = readInt();
		_costItemSId = readInt();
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
			player.sendPacket(new ExCharacterStyleEnchant(false, 0));
			return;
		}
		
		final CharacterStyles characterStyles = player.getCharacterStyles();
		if (!characterStyles.getAvailable(category).contains(_styleId))
		{
			player.sendPacket(new ExCharacterStyleEnchant(false, 0));
			return;
		}
		
		final int currentEnchant = characterStyles.getEnchantLevel(category, _styleId);
		final EnchantStage nextStage = style.getEnchantStage(currentEnchant + 1);
		if (nextStage == null)
		{
			player.sendPacket(new ExCharacterStyleEnchant(false, currentEnchant));
			return;
		}
		
		// Find the sacrifice ornament item by server object ID and ensure it matches an accepted cost item.
		final Item materialItem = player.getInventory().getItemByObjectId(_costItemSId);
		ItemHolder matchedMaterial = null;
		if (materialItem != null)
		{
			for (ItemHolder cost : nextStage.costItems())
			{
				if ((cost.getId() == materialItem.getId()) && (materialItem.getCount() >= cost.getCount()))
				{
					matchedMaterial = cost;
					break;
				}
			}
		}
		
		if ((materialItem == null) || (matchedMaterial == null))
		{
			player.sendPacket(new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_REQUIRED_ITEMS));
			player.sendPacket(new ExCharacterStyleEnchant(false, currentEnchant));
			return;
		}
		
		// Verify fee item balance before consuming anything.
		final int feeItemId = nextStage.feeItemId();
		final long feeCount = nextStage.feeItemCount();
		if ((feeItemId > 0) && (feeCount > 0) && (player.getInventory().getInventoryItemCount(feeItemId, -1) < feeCount))
		{
			player.sendPacket(new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_REQUIRED_ITEMS));
			player.sendPacket(new ExCharacterStyleEnchant(false, currentEnchant));
			return;
		}
		
		// Consume fee first, then material item.
		final InventoryUpdate iu = new InventoryUpdate();
		if ((feeItemId > 0) && (feeCount > 0))
		{
			final Item consumedFee = player.getInventory().destroyItemByItemId(ItemProcessType.FEE, feeItemId, feeCount, player, null);
			if (consumedFee == null)
			{
				player.sendPacket(new SystemMessage(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_REQUIRED_ITEMS));
				player.sendPacket(new ExCharacterStyleEnchant(false, currentEnchant));
				return;
			}
			if (consumedFee.getCount() > 0)
			{
				iu.addModifiedItem(consumedFee);
			}
			else
			{
				iu.addRemovedItem(consumedFee);
			}
		}
		
		final Item consumedMaterial = player.getInventory().destroyItem(ItemProcessType.DESTROY, materialItem, matchedMaterial.getCount(), player, null);
		if (consumedMaterial == null)
		{
			player.sendInventoryUpdate(iu);
			player.sendPacket(new ExCharacterStyleEnchant(false, currentEnchant));
			return;
		}
		if (consumedMaterial.getCount() > 0)
		{
			iu.addModifiedItem(consumedMaterial);
		}
		else
		{
			iu.addRemovedItem(consumedMaterial);
		}
		player.sendInventoryUpdate(iu);
		
		if (Rnd.get(100.0) < nextStage.successRate())
		{
			final int newLevel = currentEnchant + 1;
			characterStyles.setEnchantLevel(category, _styleId, newLevel);
			characterStyles.applyPassiveEffects();
			player.sendPacket(new ExCharacterStyleEnchant(true, newLevel));
		}
		else
		{
			player.sendPacket(new ExCharacterStyleEnchant(false, currentEnchant));
		}
	}
}
