/*
 * Copyright (c) 2013 MOBIUS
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

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Trigger Enchant Skill effect implementation. Inherits the subLevel (enchant) from the parent skill.
 * @author BAN-JDEV & Antigravity, Mobius
 */
public class TriggerEnchantSkill extends AbstractEffect
{
	private final Stat _stat;
	private final int _skillId;
	private final int _min;
	private final int _max;
	
	public TriggerEnchantSkill(StatSet params)
	{
		_stat = params.getEnum("stat", Stat.class);
		_skillId = params.getInt("skillId", 0);
		_min = params.getInt("min", 1);
		_max = params.getInt("max", 9999999);
		
		if (_min < 0)
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " minimum should be a positive number.");
		}
	}
	
	@Override
	public boolean delayPump()
	{
		return true;
	}
	
	@Override
	public void pump(Creature effected, Skill skill)
	{
		if (effected == null)
		{
			return;
		}
		
		final int currentValue = (int) effected.getStat().getValue(_stat);
		if ((currentValue < _min) || (currentValue > _max))
		{
			// If we are out of range, stop the effect if it was active
			if (effected.getAffectedSkillLevel(_skillId) > 0)
			{
				effected.getEffectList().stopSkillEffects(SkillFinishType.SILENT, _skillId);
			}
			return;
		}
		
		// Get current skill level and sub-level from the parent skill
		final int parentLevel = skill.getLevel();
		final int parentSubLevel = skill.getSubLevel();
		
		// Check if the triggered skill is already active with the same levels
		final BuffInfo activeBuff = effected.getEffectList().getBuffInfoBySkillId(_skillId);
		if (activeBuff != null)
		{
			final Skill activeSkill = activeBuff.getSkill();
			if ((activeSkill.getLevel() == parentLevel) && (activeSkill.getSubLevel() == parentSubLevel))
			{
				return;
			}
		}
		
		// Trigger the skill with inherited levels
		ThreadPool.execute(() -> SkillCaster.triggerCast(effected, effected, SkillData.getInstance().getSkill(_skillId, parentLevel, parentSubLevel)));
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		effected.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, _skillId);
	}
}
