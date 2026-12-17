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
package instances.TimedHunting.MafiaSecretHideout;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDamageReceived;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.huntingzones.ExMatchingInZoneTeamBattlePvPveItemInfo;

/**
 * Manages custom loot and drop mechanics for the {@code MafiaSecretHideout} instance.<br>
 * It coordinates mob drop rates, tracks boss damage statistics, and handles death reward distributions.<br>
 * This class ensures that player variables and HUD elements remain synchronized during the event.
 * @author Galagard
 */
public class MafiaSecretLootManager
{
	// NPCs
	private static final int LUCIANO_ID = 19497;
	
	// Items
	private static final int BLOODSTAINED_COIN_ID = 104139;
	private static final int LUCIANOS_MYSTERIOUS_BOX_ID = 104966;
	private static final int DOLL_SUMMON_COUPON_ID = 104938;
	
	// Drop & exchange settings
	private static final int BLOODSTAINED_DROP_MIN = 1;
	private static final int BLOODSTAINED_DROP_MAX = 7;
	private static final int BLOODSTAINED_DROP_PERCENTAGE = 75;
	
	/**
	 * Handles logic when a creature receives damage.<br>
	 * This method tracks unique attackers for the boss.<br>
	 * It also broadcasts a special message if a player lands a critical hit on Luciano.
	 * @param event The {@code OnCreatureDamageReceived} event containing attacker and target details.
	 */
	public static void onBossDamage(OnCreatureDamageReceived event)
	{
		final Creature attacker = event.getAttacker();
		if (attacker == null)
		{
			return;
		}
		
		final Player player = attacker.isPlayer() ? attacker.asPlayer() : (attacker.isSummon() ? attacker.asSummon().getOwner() : null);
		if (player == null)
		{
			return;
		}
		
		final Npc boss = event.getTarget().asNpc();
		
		// Initialize the set of unique attackers (thread-safe ConcurrentHashMap-backed set).
		@SuppressWarnings("unchecked")
		Set<Integer> attackers = boss.getVariables().getObject("ATTACKERS_SET", Set.class);
		if (attackers == null)
		{
			attackers = ConcurrentHashMap.newKeySet();
			boss.getVariables().set("ATTACKERS_SET", attackers);
		}
		attackers.add(player.getObjectId());
		
		// If the boss is Luciano, critical hit broadcasts the bottom-right screen message.
		if (event.isCritical() && (boss.getId() == LUCIANO_ID))
		{
			final Instance instance = boss.getInstanceWorld();
			if (instance != null)
			{
				instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.S1_GETS_A_REWARD_FOR_STRIKING_LUCIANO, ExShowScreenMessage.BOTTOM_RIGHT, 5000, player.getName()));
			}
		}
	}
	
	/**
	 * Handles the logic triggered when an {@code Npc} named Lorenci dies.<br>
	 * It sends a broadcast message to other players in the same instance.<br>
	 * The message notifies everyone that the {@code Player} who killed it received a reward.
	 * @param npc The {@code Npc} entity that was defeated.
	 * @param killer The {@code Player} who dealt the final blow.
	 */
	public static void onLorenciDeath(Npc npc, Player killer)
	{
		if (killer != null)
		{
			final Instance instance = npc.getInstanceWorld();
			if (instance != null)
			{
				instance.broadcastPacket(new ExShowScreenMessage(killer.getName() + ", gets a reward for defeating Lorenci", ExShowScreenMessage.BOTTOM_RIGHT, 5000));
			}
		}
	}
	
	/**
	 * Handles the rewards distributed when the boss Luciano is defeated.<br>
	 * It grants a special box to the final killer and coupons to all participants.<br>
	 * This method also broadcasts a success message to the instance.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the final blow.
	 */
	public static void onLucianoDeath(Npc npc, Player killer)
	{
		@SuppressWarnings("unchecked")
		final Set<Integer> attackers = npc.getVariables().getObject("ATTACKERS_SET", Set.class);
		final Instance instance = npc.getInstanceWorld();
		
		// 1. Give Last Blow Reward to the killer.
		if (killer != null)
		{
			killer.addItem(ItemProcessType.REWARD, LUCIANOS_MYSTERIOUS_BOX_ID, 1, killer, true); // Luciano's Mysterious Box
			killer.sendMessage("You dealt the last hit to Mafia Leader Luciano and earned Luciano's Mysterious Box!");
			
			if (instance != null)
			{
				instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.S1_GETS_A_REWARD_FOR_DEFEATING_LUCIANO, ExShowScreenMessage.BOTTOM_RIGHT, 5000, killer.getName()));
			}
		}
		
		// 2. Give Doll Summon Coupon to all attackers.
		if ((attackers != null) && (instance != null))
		{
			for (Player instancePlayer : instance.getPlayers())
			{
				if ((instancePlayer != null) && instancePlayer.isOnline() && attackers.contains(instancePlayer.getObjectId()))
				{
					instancePlayer.addItem(ItemProcessType.REWARD, DOLL_SUMMON_COUPON_ID, 1, instancePlayer, true); // Doll Summon Coupon - Mafia Leader Luciano
					instancePlayer.sendMessage("You earned a Doll Summon Coupon - Mafia Leader Luciano (Common - Enhanced) for attacking Luciano!");
				}
			}
		}
	}
	
	/**
	 * Handles the rewards given when a player kills a normal mob.<br>
	 * It checks if the {@code killer} is {@code null}.<br>
	 * If successful, it may grant {@code BLOODSTAINED_COIN_ID} to the {@code killer}.<br>
	 * This method also updates the player's coin count.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 */
	public static void onNormalMobKill(Npc npc, Player killer)
	{
		if (killer == null)
		{
			return;
		}
		
		if (Rnd.get(100) < BLOODSTAINED_DROP_PERCENTAGE)
		{
			// Draws a configurable number of coins between the minimum and maximum values in config.xml.
			final long count = Rnd.get(BLOODSTAINED_DROP_MIN, BLOODSTAINED_DROP_MAX);
			
			killer.addItem(ItemProcessType.REWARD, BLOODSTAINED_COIN_ID, count, killer, true);
			updatePlayerCoins(killer);
		}
	}
	
	/**
	 * Updates the coin count for a specific player.<br>
	 * This method syncs the {@code BLOODSTAINED_COUNT} variable with the inventory.<br>
	 * It also sends a packet to update the player's HUD display.
	 * @param player The {@code Player} object to update.
	 */
	public static void updatePlayerCoins(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		final long count = player.getInventory().getInventoryItemCount(BLOODSTAINED_COIN_ID, -1);
		player.getVariables().set("BLOODSTAINED_COUNT", count);
		if (count > 0)
		{
			player.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(player, BLOODSTAINED_COIN_ID, count), true);
		}
		else
		{
			player.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(player, -1, -1), true);
		}
	}
}
