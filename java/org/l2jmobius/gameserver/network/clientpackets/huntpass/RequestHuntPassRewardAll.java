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

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.custom.OfflinePlayConfig;
import org.l2jmobius.gameserver.config.custom.OfflineTradeConfig;
import org.l2jmobius.gameserver.data.xml.HuntPassData;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HuntPass;
import org.l2jmobius.gameserver.entity.actor.request.RewardRequest;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.HuntPassInfo;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.HuntPassSayhasSupportInfo;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.HuntPassSimpleInfo;

/**
 * Handles the client request to claim all available rewards from a {@code HuntPass}.<br>
 * This packet triggers the distribution of items and updates the player's pass status.
 * @author Serenitty, Mobius, Fakee
 */
public class RequestHuntPassRewardAll extends ClientPacket
{
	private int _huntPassType;
	
	@Override
	protected void readImpl()
	{
		_huntPassType = readByte();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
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
		
		int rewardIndex;
		int premiumRewardIndex;
		boolean inventoryLimitReached = false;
		final HuntPass huntPass = player.getHuntPass();
		REWARD_LOOP: while (true)
		{
			rewardIndex = huntPass.getRewardStep();
			premiumRewardIndex = huntPass.getPremiumRewardStep();
			if ((rewardIndex >= HuntPassData.getInstance().getRewardsCount()) && (premiumRewardIndex >= HuntPassData.getInstance().getPremiumRewardsCount()))
			{
				break REWARD_LOOP;
			}
			
			ItemHolder reward = null;
			if (!huntPass.isPremium())
			{
				if (rewardIndex >= huntPass.getCurrentStep())
				{
					break REWARD_LOOP;
				}
				
				reward = HuntPassData.getInstance().getRewards().get(rewardIndex);
			}
			else
			{
				if (premiumRewardIndex >= huntPass.getCurrentStep())
				{
					break REWARD_LOOP;
				}
				
				if (rewardIndex < HuntPassData.getInstance().getRewardsCount())
				{
					reward = HuntPassData.getInstance().getRewards().get(rewardIndex);
				}
				else if (premiumRewardIndex < HuntPassData.getInstance().getPremiumRewardsCount())
				{
					reward = HuntPassData.getInstance().getPremiumRewards().get(premiumRewardIndex);
				}
			}
			
			if (reward == null)
			{
				break REWARD_LOOP;
			}
			
			final ItemTemplate itemTemplate = ItemData.getInstance().getTemplate(reward.getId());
			final long weight = itemTemplate.getWeight() * reward.getCount();
			final long slots = itemTemplate.isStackable() ? 1 : reward.getCount();
			if (!player.getInventory().validateWeight(weight) || !player.getInventory().validateCapacity(slots))
			{
				player.sendPacket(SystemMessageId.YOUR_INVENTORY_S_WEIGHT_SLOT_LIMIT_HAS_BEEN_EXCEEDED_SO_YOU_CANNOT_RECEIVE_THE_REWARD_PLEASE_FREE_UP_SOME_SPACE_AND_TRY_AGAIN);
				inventoryLimitReached = true;
				break REWARD_LOOP;
			}
			
			normalReward(player);
			premiumReward(player);
			huntPass.setRewardStep(rewardIndex + 1);
		}
		
		if (!inventoryLimitReached)
		{
			huntPass.setRewardAlert(false);
		}
		
		huntPass.store();
		
		player.sendPacket(new HuntPassInfo(player, _huntPassType));
		player.sendPacket(new HuntPassSayhasSupportInfo(player));
		player.sendPacket(new HuntPassSimpleInfo(player));
		
		ThreadPool.schedule(() -> player.removeRequest(RewardRequest.class), 300);
	}
	
	/**
	 * Gives a specific reward to the {@code Player}.<br>
	 * If the item is a Vitality Sustention Point, it adds time to the hunt pass.<br>
	 * Otherwise, it adds the item to the player inventory.
	 * @param player The {@code Player} receiving the reward.
	 * @param reward The {@code ItemHolder} containing the reward data.
	 */
	private void rewardItem(Player player, ItemHolder reward)
	{
		if (reward.getId() == 72286) // Sayha's Grace Sustention Points
		{
			final int count = (int) reward.getCount();
			player.getHuntPass().addSayhaTime(count);
			
			final SystemMessage msg = new SystemMessage(SystemMessageId.YOU_VE_GOT_S1_SAYHA_S_GRACE_SUSTENTION_POINT_S);
			msg.addInt(count);
			player.sendPacket(msg);
		}
		else
		{
			player.addItem(ItemProcessType.REWARD, reward, player, true);
		}
	}
	
	/**
	 * Grants a premium reward to the player.<br>
	 * This method checks if the {@code Player} has an active premium hunt pass.<br>
	 * It gives the next available item from the premium rewards list.<br>
	 * The reward step is incremented after a successful grant.
	 * @param player The {@code Player} receiving the reward.
	 */
	private void premiumReward(Player player)
	{
		final HuntPass huntPass = player.getHuntPass();
		final int premiumRewardIndex = huntPass.getPremiumRewardStep();
		if (premiumRewardIndex >= HuntPassData.getInstance().getPremiumRewardsCount())
		{
			return;
		}
		
		if (!huntPass.isPremium())
		{
			return;
		}
		
		rewardItem(player, HuntPassData.getInstance().getPremiumRewards().get(premiumRewardIndex));
		huntPass.setPremiumRewardStep(premiumRewardIndex + 1);
	}
	
	/**
	 * Grants a standard reward to the player based on their current hunt pass progress.<br>
	 * This method checks if the player is eligible for the next reward step.<br>
	 * It verifies that the reward index is within the valid range.<br>
	 * It also ensures premium players receive their specific rewards correctly.
	 * @param player The {@code Player} who will receive the reward.
	 */
	private void normalReward(Player player)
	{
		final HuntPass huntPass = player.getHuntPass();
		final int rewardIndex = huntPass.getRewardStep();
		if (rewardIndex >= HuntPassData.getInstance().getRewardsCount())
		{
			return;
		}
		
		if (huntPass.isPremium() && ((huntPass.getPremiumRewardStep() < rewardIndex) || (huntPass.getPremiumRewardStep() >= HuntPassData.getInstance().getPremiumRewardsCount())))
		{
			return;
		}
		
		rewardItem(player, HuntPassData.getInstance().getRewards().get(rewardIndex));
	}
}
