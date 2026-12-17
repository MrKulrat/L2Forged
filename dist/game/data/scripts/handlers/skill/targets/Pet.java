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
package handlers.skill.targets;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.handler.ITargetTypeHandler;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.targets.TargetType;

/**
 * Handles skill targets specifically for {@code Pet} entities.<br>
 * This class ensures that skills targeting pets are processed correctly by the game engine.
 * @author Mobius
 */
public class Pet implements ITargetTypeHandler
{
	/**
	 * Retrieves the specific {@code TargetType} for this handler.<br>
	 * This method identifies that the target is a pet.
	 * @return The {@code TargetType} enum value representing pets.
	 */
	@Override
	public Enum<TargetType> getTargetType()
	{
		return TargetType.PET;
	}
	
	/**
	 * Determines the correct {@code WorldObject} target for a pet-related skill.<br>
	 * It checks if the {@code creature} is a pet or has an active pet.<br>
	 * If no pet is found, it returns {@code null}.
	 * @param creature The {@code Creature} performing the action.
	 * @param selectedTarget The {@code WorldObject} currently selected by the user.
	 * @param skill The {@code Skill} being executed.
	 * @param forceUse Whether to force the use of the skill.
	 * @param dontMove Whether to prevent movement during the action.
	 * @param sendMessage Whether to send a message to the player.
	 * @return The pet as a {@code WorldObject}, or {@code null} if no pet exists.
	 */
	@Override
	public WorldObject getTarget(Creature creature, WorldObject selectedTarget, Skill skill, boolean forceUse, boolean dontMove, boolean sendMessage)
	{
		if (creature.isPet())
		{
			return creature;
		}
		
		if (creature.hasPet())
		{
			return creature.getPet();
		}
		
		return null;
	}
}
