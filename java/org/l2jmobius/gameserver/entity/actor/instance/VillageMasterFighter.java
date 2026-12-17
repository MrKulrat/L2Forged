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

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.xml.CategoryData;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;

/**
 * Represents a specialized version of the {@code VillageMaster} that functions as a fighter.<br>
 * This class handles specific behaviors and attributes for this unique NPC type.
 */
public class VillageMasterFighter extends VillageMaster
{
	/**
	 * Creates a new instance of {@code VillageMasterFighter}.<br>
	 * This constructor initializes the fighter using a provided template.
	 * @param template The {@code NpcTemplate} used to define the village master.
	 */
	public VillageMasterFighter(NpcTemplate template)
	{
		super(template);
	}
	
	/**
	 * Checks if a player's class belongs to an allowed race.<br>
	 * This method verifies if the {@code PlayerClass} is either {@code HUMAN} or {@code ELF}.<br>
	 * It returns {@code false} if the provided class is {@code null}.
	 * @param pClass The {@code PlayerClass} to check.
	 * @return {@code true} if the race is allowed, {@code false} otherwise.
	 */
	@Override
	protected boolean checkVillageMasterRace(PlayerClass pClass)
	{
		if (pClass == null)
		{
			return false;
		}
		
		return (pClass.getRace() == Race.HUMAN) || (pClass.getRace() == Race.ELF);
	}
	
	/**
	 * Checks if a player class belongs to the fighter group.<br>
	 * This is used to determine if the village master can teach this class.
	 * @param pClass The {@code PlayerClass} to check.
	 * @return {@code true} if the class is in the fighter category, {@code false} otherwise.
	 */
	@Override
	protected boolean checkVillageMasterTeachType(PlayerClass pClass)
	{
		if (pClass == null)
		{
			return false;
		}
		
		return CategoryData.getInstance().isInCategory(CategoryType.FIGHTER_GROUP, pClass.getId());
	}
}
