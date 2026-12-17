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
package org.l2jmobius.gameserver.network.clientpackets.stats;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerInventory;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;

/**
 * Handles the client packet for resetting status bonuses.<br>
 * This packet informs the client to update the player's active status effects.
 * @author Mobius
 */
public class ExResetStatusBonus extends ClientPacket
{
	@Override
	protected void readImpl()
	{
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final PlayerVariables vars = player.getVariables();
		int points = vars.getInt(PlayerVariables.STAT_STR.toString(), 0) + vars.getInt(PlayerVariables.STAT_DEX.toString(), 0) + vars.getInt(PlayerVariables.STAT_CON.toString(), 0) + vars.getInt(PlayerVariables.STAT_INT.toString(), 0) + vars.getInt(PlayerVariables.STAT_WIT.toString(), 0) + vars.getInt(PlayerVariables.STAT_MEN.toString(), 0);
		int adenaCost;
		int lcoinCost;
		
		if (points < 6)
		{
			lcoinCost = 200;
			adenaCost = 200_000;
		}
		else if (points < 11)
		{
			lcoinCost = 300;
			adenaCost = 500_000;
		}
		else if (points < 16)
		{
			lcoinCost = 400;
			adenaCost = 1_000_000;
		}
		else if (points < 21)
		{
			lcoinCost = 500;
			adenaCost = 2_000_000;
		}
		else if (points < 26)
		{
			lcoinCost = 600;
			adenaCost = 5_000_000;
		}
		else
		{
			lcoinCost = 700;
			adenaCost = 10_000_000;
		}
		
		long adena = player.getAdena();
		final PlayerInventory inventory = player.getInventory();
		long lcoin = inventory.getItemByItemId(Inventory.LCOIN_ID) == null ? 0 : inventory.getItemByItemId(Inventory.LCOIN_ID).getCount();
		
		if ((adena < adenaCost) || (lcoin < lcoinCost))
		{
			player.sendPacket(SystemMessageId.NOT_ENOUGH_MONEY_TO_USE_THE_FUNCTION);
			return;
		}
		
		if (player.reduceAdena(ItemProcessType.FEE, adenaCost, player, true) && player.destroyItemByItemId(ItemProcessType.FEE, Inventory.LCOIN_ID, lcoinCost, player, true))
		{
			vars.remove(PlayerVariables.STAT_POINTS);
			vars.remove(PlayerVariables.STAT_STR);
			vars.remove(PlayerVariables.STAT_DEX);
			vars.remove(PlayerVariables.STAT_CON);
			vars.remove(PlayerVariables.STAT_INT);
			vars.remove(PlayerVariables.STAT_WIT);
			vars.remove(PlayerVariables.STAT_MEN);
			vars.set(PlayerVariables.ELIXIRS_AVAILABLE, vars.getInt(PlayerVariables.ELIXIRS_AVAILABLE, 0));
			
			player.getStat().recalculateStats(true);
			
			// Calculate stat increase skills.
			player.calculateStatIncreaseSkills();
			player.updateUserInfo();
		}
	}
}
