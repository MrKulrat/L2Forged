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
package org.l2jmobius.gameserver.entity.actor.instance;

import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;

/**
 * Represents the Dwarf village master NPC.<br>
 * This class handles specific behaviors and data for this unique dwarf character.
 */
public class VillageMasterDwarf extends VillageMaster
{
	/**
	 * Creates a new instance of {@code VillageMasterDwarf}.<br>
	 * This constructor initializes the dwarf village master using a provided template.
	 * @param template The {@code NpcTemplate} used to define the dwarf's properties.
	 */
	public VillageMasterDwarf(NpcTemplate template)
	{
		super(template);
	}
	
	/**
	 * Checks if the player's class belongs to the Dwarf race.<br>
	 * This is used to verify eligibility for interacting with this NPC.
	 * @param pClass the {@code PlayerClass} of the player
	 * @return {@code true} if the player is a Dwarf, {@code false} otherwise
	 */
	@Override
	protected boolean checkVillageMasterRace(PlayerClass pClass)
	{
		if (pClass == null)
		{
			return false;
		}
		
		return pClass.getRace() == Race.DWARF;
	}
}
