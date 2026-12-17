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
package handlers.skill.conditions;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.mechanics.skill.ISkillCondition;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Checks if a creature has reached the required number of death points.<br>
 * This condition is used to validate skill requirements based on accumulated deaths.
 * @author Mobius
 */
public class DeathPointsSkillCondition implements ISkillCondition
{
	private final int _amount;
	private final boolean _less;
	
	/**
	 * Creates a new {@code DeathPointsSkillCondition} using the provided stats.<br>
	 * This constructor extracts the required amount from the {@code StatSet}.
	 * @param params The {@code StatSet} containing the skill configuration.
	 */
	public DeathPointsSkillCondition(StatSet params)
	{
		_amount = params.getInt("amount");
		_less = params.getBoolean("less", false);
	}
	
	/**
	 * Checks if the {@code caster} has enough death points to use the {@code skill}.<br>
	 * The check compares the player's current death points against a required amount.
	 * @param caster The {@code Creature} attempting to cast the skill.
	 * @param skill The {@code Skill} being used.
	 * @param target The {@code WorldObject} targeted by the skill.
	 * @return {@code true} if the requirements are met, otherwise {@code false}.
	 */
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if (_less)
		{
			return caster.asPlayer().getDeathPoints() <= _amount;
		}
		
		return caster.asPlayer().getDeathPoints() >= _amount;
	}
}
