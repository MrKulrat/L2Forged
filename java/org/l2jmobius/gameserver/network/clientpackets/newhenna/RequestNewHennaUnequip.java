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
package org.l2jmobius.gameserver.network.clientpackets.newhenna;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HennaList;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.henna.Henna;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.UserInfo;
import org.l2jmobius.gameserver.network.serverpackets.newhenna.NewHennaUnequip;

/**
 * Handles the client request to unequip a {@code Henna} item.<br>
 * This packet triggers the removal of the specific henna from the player's equipment.
 * @author Index, Serenitty
 */
public class RequestNewHennaUnequip extends ClientPacket
{
	private int _slotId;
	private int _itemId;
	
	@Override
	protected void readImpl()
	{
		_slotId = readByte();
		_itemId = readInt(); // CostItemId
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (!getClient().getFloodProtectors().canPerformTransaction())
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			player.sendPacket(new NewHennaUnequip(_slotId, 0));
			return;
		}
		
		final HennaList hennas = player.getHennaList();
		if (_slotId > hennas.getPotenList().length)
		{
			return;
		}
		
		final Henna henna = hennas.get(_slotId);
		if (henna == null)
		{
			PacketLogger.warning(getClass().getSimpleName() + ": " + player + " requested Henna Draw remove without any henna.");
			player.sendPacket(ActionFailed.STATIC_PACKET);
			player.sendPacket(new NewHennaUnequip(_slotId, 0));
			return;
		}
		
		int feeType = 0;
		
		if (_itemId == Inventory.ADENA_ID)
		{
			feeType = henna.getCancelFee();
		}
		else if (_itemId == Inventory.LCOIN_ID)
		{
			feeType = henna.getCancelL2CoinFee();
		}
		
		if (player.destroyItemByItemId(ItemProcessType.FEE, _itemId, feeType, player, false))
		{
			hennas.remove(_slotId);
			player.getStat().recalculateStats(true);
			player.sendPacket(new NewHennaUnequip(_slotId, 1));
			player.sendPacket(new UserInfo(player));
		}
		else
		{
			if (_itemId == Inventory.ADENA_ID)
			{
				player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_ADENA_TO_REGISTER_THE_ITEM);
			}
			else if (_itemId == Inventory.LCOIN_ID)
			{
				player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_L2_COINS_ADD_MORE_L2_COINS_AND_TRY_AGAIN);
			}
			
			player.sendPacket(ActionFailed.STATIC_PACKET);
			player.sendPacket(new NewHennaUnequip(_slotId, 0));
		}
	}
}
