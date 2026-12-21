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

import java.util.List;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.HuntPassConfig;
import org.l2jmobius.gameserver.config.custom.OfflinePlayConfig;
import org.l2jmobius.gameserver.config.custom.OfflineTradeConfig;
import org.l2jmobius.gameserver.data.xml.HuntPassData;
import org.l2jmobius.gameserver.data.xml.HuntPassData.HuntPassRewardEntry;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HuntPass;
import org.l2jmobius.gameserver.entity.actor.request.RewardRequest;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.ExL2PassInfoInit;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.ExL2PassInfoMain;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.ExL2PassReceiveReward;

/**
 * Protocol 591 L2Pass reward claim request (`C_EX_L2PASS_RECEIVE_REWARD`, 0xD0:0x2F2).
 * @author Mobius
 */
public class RequestExL2PassReceiveReward extends ClientPacket
{
	private static final int VITALITY_SUSTENTION_POINTS_ITEM_ID = 60306;
	
	private boolean _requestAll;
	private int _requestLevelIndex;
	
	@Override
	protected void readImpl()
	{
		_requestAll = readByte() != 0;
		_requestLevelIndex = readInt();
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
		
		if (!OfflineTradeConfig.OFFLINE_DISCONNECT_SAME_ACCOUNT || !OfflinePlayConfig.OFFLINE_PLAY_DISCONNECT_SAME_ACCOUNT)
		{
			int sameAccountPlayers = 0;
			for (Player worldPlayer : World.getPlayers())
			{
				if (worldPlayer.getAccountName().equals(player.getAccountName()))
				{
					sameAccountPlayers++;
				}
			}
			
			if (sameAccountPlayers > 1)
			{
				player.sendMessage("Hunting rewards are shared across the account and cannot be received if more than one character is online simultaneously.");
				return;
			}
		}
		
		if (player.hasRequest(RewardRequest.class))
		{
			return;
		}
		
		player.addRequest(new RewardRequest(player));
		try
		{
			final HuntPass huntPass = player.getHuntPass();
			final List<HuntPassRewardEntry> steps = HuntPassData.getInstance().getPassSteps();
			final int stepCount = Math.min(steps.size(), 30);
			final int maxIndex = Math.min(huntPass.getCurrentStep(), stepCount);
			boolean claimedAny = false;
			
			if (_requestAll)
			{
				for (int i = 0; i < maxIndex; i++)
				{
					final HuntPassRewardEntry entry = steps.get(i);
					if (huntPass.isRewardClaimed(i) || !huntPass.canClaimPassType(entry.getPassType()))
					{
						continue;
					}
					
					if (!tryGrantReward(player, huntPass, i, entry))
					{
						break;
					}
					claimedAny = true;
				}
				
				while (huntPass.canClaimLoopReward() && tryGrantLoopReward(player, huntPass))
				{
					claimedAny = true;
				}
			}
			else if (_requestLevelIndex == stepCount)
			{
				if (huntPass.canClaimLoopReward())
				{
					claimedAny = tryGrantLoopReward(player, huntPass);
				}
			}
			else if ((_requestLevelIndex >= 0) && (_requestLevelIndex < maxIndex))
			{
				final HuntPassRewardEntry entry = steps.get(_requestLevelIndex);
				if (!huntPass.isRewardClaimed(_requestLevelIndex) && huntPass.canClaimPassType(entry.getPassType()))
				{
					claimedAny = tryGrantReward(player, huntPass, _requestLevelIndex, entry);
				}
			}
			
			if (claimedAny)
			{
				huntPass.updateRewardAlert();
				huntPass.store();
			}
			
			player.sendPacket(new ExL2PassReceiveReward(claimedAny, huntPass.getRewardStatusMask()));
			player.sendPacket(new ExL2PassInfoMain(player));
			player.sendPacket(new ExL2PassInfoInit(player));
		}
		finally
		{
			ThreadPool.schedule(() -> player.removeRequest(RewardRequest.class), 300);
		}
	}
	
	private boolean tryGrantLoopReward(Player player, HuntPass huntPass)
	{
		final int itemId = HuntPassConfig.HUNT_PASS_LOOP_REWARD_ITEM_ID;
		final long count = HuntPassConfig.HUNT_PASS_LOOP_REWARD_ITEM_COUNT;
		if (!grantItemReward(player, huntPass, itemId, count))
		{
			return false;
		}
		huntPass.consumeLoopReward();
		return true;
	}
	
	private boolean tryGrantReward(Player player, HuntPass huntPass, int index, HuntPassRewardEntry reward)
	{
		if (!grantItemReward(player, huntPass, reward.getId(), reward.getCount()))
		{
			return false;
		}
		huntPass.markRewardClaimed(index);
		return true;
	}
	
	private boolean grantItemReward(Player player, HuntPass huntPass, int itemId, long count)
	{
		if (itemId == VITALITY_SUSTENTION_POINTS_ITEM_ID)
		{
			final int points = (int) count;
			huntPass.addSayhaTime(points);
			final SystemMessage msg = new SystemMessage(SystemMessageId.YOU_VE_GOT_S1_SAYHA_S_GRACE_SUSTENTION_POINT_S);
			msg.addInt(points);
			player.sendPacket(msg);
			return true;
		}
		
		final ItemTemplate itemTemplate = ItemData.getInstance().getTemplate(itemId);
		if (itemTemplate == null)
		{
			return false;
		}
		
		final long weight = itemTemplate.getWeight() * count;
		final long slots = itemTemplate.isStackable() ? 1 : count;
		if (!player.getInventory().validateWeight(weight) || !player.getInventory().validateCapacity(slots))
		{
			player.sendPacket(SystemMessageId.YOUR_INVENTORY_S_WEIGHT_SLOT_LIMIT_HAS_BEEN_EXCEEDED_SO_YOU_CANNOT_RECEIVE_THE_REWARD_PLEASE_FREE_UP_SOME_SPACE_AND_TRY_AGAIN);
			return false;
		}
		
		player.addItem(ItemProcessType.REWARD, itemId, count, player, true);
		return true;
	}
}
