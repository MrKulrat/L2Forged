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
package org.l2jmobius.gameserver.network.clientpackets.huntpass;

import java.util.Calendar;

import org.l2jmobius.gameserver.config.HuntPassConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HuntPass;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.ExL2PassBuyPass;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.ExL2PassInfoInit;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.ExL2PassInfoMain;

/**
 * Protocol 591 L2Pass purchase request (`C_EX_L2PASS_BUY_PASS`, 0xD0:0x2F1).
 * @author Mobius
 */
public class RequestExL2PassBuyPass extends ClientPacket
{
	private boolean _buyPassPlus;
	private boolean _buyPassPremium;
	
	@Override
	protected void readImpl()
	{
		_buyPassPlus = readByte() != 0;
		_buyPassPremium = readByte() != 0;
	}
	
	@Override
	protected void runImpl()
	{
		if (!HuntPassConfig.ENABLE_HUNT_PASS)
		{
			return;
		}
		
		final Player player = getPlayer();
		if ((player == null) || (player.getHuntPass() == null))
		{
			return;
		}
		
		final HuntPass huntPass = player.getHuntPass();
		final Calendar calendar = Calendar.getInstance();
		if ((calendar.get(Calendar.DAY_OF_MONTH) == HuntPassConfig.HUNT_PASS_PERIOD) && (calendar.get(Calendar.HOUR_OF_DAY) == 6) && (calendar.get(Calendar.MINUTE) < 30))
		{
			player.sendPacket(SystemMessageId.CURRENTLY_UNAVAILABLE_FOR_PURCHASE_YOU_CAN_BUY_THE_SEASON_PASS_ADDITIONAL_REWARDS_ONLY_UNTIL_6_30_A_M_OF_THE_SEASON_S_LAST_DAY);
			player.sendPacket(new ExL2PassBuyPass(false, huntPass.isPlus(), huntPass.isPremium()));
			return;
		}
		
		final boolean needPlus = _buyPassPlus && !huntPass.isPlus();
		final boolean needPremium = _buyPassPremium && !huntPass.isPremium();
		if (!needPlus && !needPremium)
		{
			player.sendPacket(new ExL2PassBuyPass(false, huntPass.isPlus(), huntPass.isPremium()));
			return;
		}
		
		final long totalCost = (needPlus ? HuntPassConfig.HUNT_PASS_PLUS_ITEM_COUNT : 0L) + (needPremium ? HuntPassConfig.HUNT_PASS_PREMIUM_ITEM_COUNT : 0L);
		if ((totalCost > 0) && !player.destroyItemByItemId(ItemProcessType.FEE, HuntPassConfig.HUNT_PASS_PREMIUM_ITEM_ID, totalCost, player, true))
		{
			player.sendPacket(SystemMessageId.NOT_ENOUGH_MONEY_TO_USE_THE_FUNCTION);
			player.sendPacket(new ExL2PassBuyPass(false, huntPass.isPlus(), huntPass.isPremium()));
			return;
		}
		
		if (needPlus)
		{
			huntPass.setPlus(true);
		}
		if (needPremium)
		{
			huntPass.setPremium(true);
		}
		huntPass.updateRewardAlert();
		huntPass.store();
		
		player.sendPacket(new ExL2PassBuyPass(true, huntPass.isPlus(), huntPass.isPremium()));
		player.sendPacket(new ExL2PassInfoMain(player));
		player.sendPacket(new ExL2PassInfoInit(player));
	}
}
