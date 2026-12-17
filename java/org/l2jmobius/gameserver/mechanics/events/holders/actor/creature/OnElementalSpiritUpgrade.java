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
package org.l2jmobius.gameserver.mechanics.events.holders.actor.creature;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.ElementalSpirit;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.IBaseEvent;

/**
 * Handles the logic triggered when an {@code ElementalSpirit} is upgraded.<br>
 * This event manages the transition and updates for the spirit entity.
 * @author JoeAlisson
 */
public class OnElementalSpiritUpgrade implements IBaseEvent
{
	private final ElementalSpirit _spirit;
	private final Player _player;
	
	/**
	 * Creates a new {@code OnElementalSpiritUpgrade} event.<br>
	 * This method initializes the event with a specific player and their elemental spirit.
	 * @param player The {@code Player} who owns the spirit.
	 * @param spirit The {@code ElementalSpirit} that was upgraded.
	 */
	public OnElementalSpiritUpgrade(Player player, ElementalSpirit spirit)
	{
		_player = player;
		_spirit = spirit;
	}
	
	/**
	 * Retrieves the {@code ElementalSpirit} associated with this event.<br>
	 * This method returns the spirit object stored in the internal field.
	 * @return the {@code ElementalSpirit} instance.
	 */
	public ElementalSpirit getSpirit()
	{
		return _spirit;
	}
	
	/**
	 * Retrieves the {@code Player} associated with this event.<br>
	 * This method returns the player who triggered the upgrade.
	 * @return the {@code Player} object.
	 */
	public Player getPlayer()
	{
		return _player;
	}
	
	/**
	 * Retrieves the type of this event.<br>
	 * This method returns a constant from {@code EventType}.
	 * @return the {@code EventType} associated with this upgrade.
	 */
	@Override
	public EventType getType()
	{
		return EventType.ON_ELEMENTAL_SPIRIT_UPGRADE;
	}
}
