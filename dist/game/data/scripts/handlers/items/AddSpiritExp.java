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
package handlers.items;

import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.ElementalSpiritType;
import org.l2jmobius.gameserver.entity.actor.holders.player.ElementalSpirit;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.handler.IItemHandler;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * Handles the logic for adding experience to an {@code ElementalSpirit}.<br>
 * This class is triggered when a player uses an item that grants spirit experience.
 * @author Mobius
 */
public class AddSpiritExp implements IItemHandler
{
	/**
	 * Handles the logic for using an item to provide experience to a spirit.<br>
	 * This method checks if the user is a {@code Player}.<br>
	 * It identifies the correct spirit based on the {@code Item} ID and applies experience.
	 * @param playable The entity attempting to use the item.
	 * @param item The specific {@code Item} instance being used.
	 * @param forceUse A boolean indicating if the action should be forced.
	 * @return {@code true} if the item was successfully used and experience was added, otherwise {@code false}.
	 */
	@Override
	public boolean onItemUse(Playable playable, Item item, boolean forceUse)
	{
		if (!playable.isPlayer())
		{
			playable.sendPacket(SystemMessageId.THIS_ITEM_CANNOT_BE_TRANSFERRED_TO_A_GUARDIAN);
			return false;
		}
		
		final Player player = playable.asPlayer();
		
		ElementalSpirit spirit = null;
		switch (item.getId())
		{
			case 91999:
			case 91035:
			{
				spirit = player.getElementalSpirit(ElementalSpiritType.WATER);
				break;
			}
			case 92000:
			case 91036:
			{
				spirit = player.getElementalSpirit(ElementalSpiritType.FIRE);
				break;
			}
			case 92001:
			case 91037:
			{
				spirit = player.getElementalSpirit(ElementalSpiritType.WIND);
				break;
			}
			case 92002:
			case 91038:
			{
				spirit = player.getElementalSpirit(ElementalSpiritType.EARTH);
				break;
			}
		}
		
		if ((spirit != null) && checkConditions(player, spirit))
		{
			player.destroyItem(ItemProcessType.DESTROY, item, 1, player, true);
			spirit.addExperience(9300);
			return true;
		}
		
		return false;
	}
	
	/**
	 * Verifies if the player can interact with the spirit.<br>
	 * Checks if the player is currently in combat.<br>
	 * Checks if the spirit has reached its maximum level and experience.
	 * @param player The {@code Player} attempting the action.
	 * @param spirit The {@code ElementalSpirit} being interacted with.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	private boolean checkConditions(Player player, ElementalSpirit spirit)
	{
		if (player.isInBattle())
		{
			player.sendPacket(SystemMessageId.UNABLE_TO_ABSORB_DURING_BATTLE);
			return false;
		}
		
		if ((spirit.getLevel() == spirit.getMaxLevel()) && (spirit.getExperience() == spirit.getExperienceToNextLevel()))
		{
			player.sendPacket(SystemMessageId.YOU_HAVE_REACHED_THE_MAXIMUM_LEVEL_AND_CANNOT_ABSORB_ANY_FURTHER);
			return false;
		}
		
		return true;
	}
}
