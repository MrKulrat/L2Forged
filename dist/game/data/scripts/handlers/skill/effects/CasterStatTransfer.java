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
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Adds a percentage of the skill caster's {@code stat} value as a flat bonus to the target's {@code addStat}.
 * @author Gabriel
 */
public class CasterStatTransfer extends AbstractEffect
{
	private final Stat _stat;
	private final Stat _addStat;
	private final double _amount;
	
	/**
	 * Creates a new {@code CasterStatTransfer} effect.
	 * @param params The {@code StatSet} containing {@code stat}, {@code addStat}, and {@code amount} (percent).
	 */
	public CasterStatTransfer(StatSet params)
	{
		_stat = params.getEnum("stat", Stat.class);
		_addStat = params.getEnum("addStat", Stat.class);
		_amount = params.getDouble("amount", 100);
	}
	
	@Override
	public boolean delayPump()
	{
		return true;
	}
	
	@Override
	public void pump(Creature effected, Skill skill)
	{
		final BuffInfo info = effected.getEffectList().getBuffInfoBySkillId(skill.getId());
		final Creature effector = info != null ? info.getEffector() : null;
		if (effector == null)
		{
			return;
		}
		
		final double sourceValue = effector.getStat().getValue(_stat);
		if (sourceValue > 0)
		{
			effected.getStat().mergeAdd(_addStat, (sourceValue * _amount) / 100.0);
		}
	}
}
