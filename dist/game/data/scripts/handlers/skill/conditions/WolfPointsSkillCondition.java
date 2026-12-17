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
 * Checks if the player has enough {@code WolfPoints} to use a specific skill.<br>
 * This condition ensures that the required point threshold is met before executing the {@code Skill}.
 * @author Mobius
 */
public class WolfPointsSkillCondition implements ISkillCondition
{
	private final int _amount;
	private final boolean _less;
	
	/**
	 * Creates a new {@code WolfPointsSkillCondition} using the provided statistics.<br>
	 * This constructor extracts the required amount and comparison type from the parameters.
	 * @param params The {@code StatSet} containing the "amount" and "less" values.
	 */
	public WolfPointsSkillCondition(StatSet params)
	{
		_amount = params.getInt("amount");
		_less = params.getBoolean("less", false);
	}
	
	/**
	 * Checks if the caster meets the required wolf points to use a skill.<br>
	 * This method validates the player's current wolf points against a specific amount.
	 * @param caster The {@code Creature} attempting to use the skill.
	 * @param skill The {@code Skill} being cast.
	 * @param target The {@code WorldObject} targeted by the skill.
	 * @return {@code true} if the condition is met, otherwise {@code false}.
	 */
	@Override
	public boolean canUse(Creature caster, Skill skill, WorldObject target)
	{
		if (_less)
		{
			return caster.asPlayer().getWolfPoints() <= _amount;
		}
		
		return caster.asPlayer().getWolfPoints() >= _amount;
	}
}
