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

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Call Skill PvP/PvE effect implementation.
 * Allows triggering different skills depending on whether the target is a player/summon (PvP) or monster (PvE).
 * @author Mobius
 */
public class CallSkillPvP extends AbstractEffect
{
	private final SkillHolder _pvpSkill;
	private final SkillHolder _pveSkill;

	public CallSkillPvP(StatSet params)
	{
		final int pvpSkillId = params.getInt("pvpSkillId", 0);
		final int pvpSkillLevel = params.getInt("pvpSkillLevel", 1);
		_pvpSkill = pvpSkillId > 0 ? new SkillHolder(pvpSkillId, pvpSkillLevel) : null;

		final int pveSkillId = params.getInt("pveSkillId", 0);
		final int pveSkillLevel = params.getInt("pveSkillLevel", 1);
		_pveSkill = pveSkillId > 0 ? new SkillHolder(pveSkillId, pveSkillLevel) : null;
	}

	@Override
	public boolean isInstant()
	{
		return true;
	}

	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (effected == null)
		{
			return;
		}

		final Skill triggerSkill;
		if (effected.isPlayable())
		{
			triggerSkill = _pvpSkill != null ? _pvpSkill.getSkill() : null;
		}
		else
		{
			triggerSkill = _pveSkill != null ? _pveSkill.getSkill() : null;
		}

		if (triggerSkill != null)
		{
			SkillCaster.triggerCast(effector, effected, triggerSkill);
		}
	}
}
