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
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.CubicList;
import org.l2jmobius.gameserver.entity.cubic.Cubic;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.serverpackets.ExUserInfoCubic;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the removal of a {@code Cubic} entity from the game world.<br>
 * This effect is triggered when a summonable object is unsummoned or destroyed.
 */
public class UnsummonCubic extends AbstractEffect
{
	private final int _cubicId;
	
	/**
	 * Creates a new {@code UnsummonCubic} effect.<br>
	 * This constructor initializes the cubic identifier from the provided parameters.
	 * @param params The {@code StatSet} containing the required configuration data.
	 */
	public UnsummonCubic(StatSet params)
	{
		_cubicId = params.getInt("cubicId", -1);
	}
	
	/**
	 * Checks if the effect occurs immediately.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the effect is instant.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * Executes the instant effect of a skill.<br>
	 * This method handles the deactivation of specific {@code Cubic} objects.<br>
	 * It updates the player's status and broadcasts changes to other players.
	 * @param effector The {@code Creature} who performs the action.
	 * @param effected The {@code Creature} who is affected by the action.
	 * @param skill The {@code Skill} being used.
	 * @param item The {@code Item} involved in the action.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		final Player player = effector.asPlayer();
		if (player == null)
		{
			return;
		}
		
		final CubicList cubicList = player.getCubicList();
		if (_cubicId < 0)
		{
			for (Cubic cubic : cubicList.getCubics().values())
			{
				cubic.deactivate();
			}
			
			player.sendPacket(new ExUserInfoCubic(player));
			player.broadcastCharInfo();
		}
		else
		{
			final Cubic cubic = cubicList.getById(_cubicId);
			if (cubic != null)
			{
				cubic.deactivate();
				player.sendPacket(new ExUserInfoCubic(player));
				player.broadcastCharInfo();
			}
		}
	}
}
