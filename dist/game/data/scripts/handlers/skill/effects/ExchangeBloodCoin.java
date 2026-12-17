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
package handlers.skill.effects;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.serverpackets.huntingzones.ExMatchingInZoneTeamBattlePvPveItemInfo;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the custom effect for exchanging {@code Bloodstained Coins} (ID {@code 104139}) into {@code Mysterious Golden Coins} (ID {@code 104140}).<br>
 * The exchange logic is determined by the targeted Dice.
 * @author Galagard
 */
public class ExchangeBloodCoin extends AbstractEffect
{
	private static final int BLOODSTAINED_COIN_ID = 104139;
	private static final int MYSTERIOUS_GOLDEN_COIN_ID = 104140;
	
	/**
	 * Creates a new instance of {@code ExchangeBloodCoin}.<br>
	 * This constructor initializes the effect using the provided statistics.
	 * @param params The {@code StatSet} containing the necessary parameters for the exchange.
	 */
	public ExchangeBloodCoin(StatSet params)
	{
	}
	
	/**
	 * Retrieves the type of effect associated with this action.<br>
	 * This method returns a constant value from the {@code EffectType} enum.
	 * @return The {@code EffectType} for this specific effect.
	 */
	@Override
	public EffectType getEffectType()
	{
		return EffectType.EXTRACT_ITEM;
	}
	
	/**
	 * Checks if the effect happens immediately.<br>
	 * This method returns {@code true} for this specific effect.
	 * @return {@code true} if the effect is instant, otherwise {@code false}.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * Executes the instant exchange of coins between a player and an NPC dice.<br>
	 * This method validates the requirements and updates the player's inventory.
	 * @param effector The {@code Creature} performing the action, must be a {@code Player}.
	 * @param effected The {@code Creature} being targeted, must be an {@code Npc} dice.
	 * @param skill The {@code Skill} used to trigger this effect.
	 * @param item The {@code Item} associated with the interaction.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effector == null) || !effector.isPlayer() || (effected == null) || !effected.isNpc())
		{
			return;
		}
		
		final Player player = effector.asPlayer();
		final Npc dice = effected.asNpc();
		
		int cost = 0;
		switch (dice.getId())
		{
			case 34604: // Novice's Dice
			{
				cost = 1;
				break;
			}
			case 34605: // Adept's Dice
			{
				cost = 10;
				break;
			}
			case 34625: // Expert's Dice
			{
				cost = 25;
				break;
			}
			default:
			{
				player.sendMessage("This skill can only be used on event Dices.");
				return;
			}
		}
		
		final Item bloodCoins = player.getInventory().getItemByItemId(BLOODSTAINED_COIN_ID);
		if ((bloodCoins == null) || (bloodCoins.getCount() < cost))
		{
			player.sendMessage("You do not have enough Bloodstained Coins to launder here. Required: " + cost);
			return;
		}
		
		// Destroy Bloodstained Coins.
		if (player.destroyItemByItemId(ItemProcessType.FEE, BLOODSTAINED_COIN_ID, cost, player, true))
		{
			// Give Mysterious Golden Coins.
			player.addItem(ItemProcessType.REWARD, MYSTERIOUS_GOLDEN_COIN_ID, cost, player, true);
			
			// Broadcast updated HUD display showing remaining Bloodstained Coins.
			final long remaining = player.getInventory().getInventoryItemCount(BLOODSTAINED_COIN_ID, -1);
			player.getVariables().set("BLOODSTAINED_COUNT", remaining);
			player.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(player, BLOODSTAINED_COIN_ID, remaining), true);
			
			player.sendMessage("Successfully laundered " + cost + " Bloodstained Coins into Mysterious Golden Coins.");
		}
	}
}
