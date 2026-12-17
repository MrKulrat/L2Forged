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

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the logic for triggering a skill based on a creature's combat power.<br>
 * It checks if the {@code Creature} meets specific requirements to execute the effect.
 * @author Mobius
 */
public class TriggerSkillByCombatPower extends AbstractEffect
{
	private final int _skillId;
	private final int _skillLevel;
	private final int _skillSubLevel;
	private final int _min;
	private final int _max;
	
	/**
	 * Initializes the effect using values from a {@code StatSet}.<br>
	 * It sets the skill ID, levels, and combat power range.<br>
	 * The {@code min} value must be a positive number.
	 * @param params The {@code StatSet} containing all required configuration values.
	 */
	public TriggerSkillByCombatPower(StatSet params)
	{
		_skillId = params.getInt("skillId", 0);
		_skillLevel = params.getInt("skillLevel", 1);
		_skillSubLevel = params.getInt("skillSubLevel", 0);
		_min = params.getInt("min", 1);
		_max = params.getInt("max", 9999999);
		
		if (_min < 1)
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " minimum should be a positive number.");
		}
	}
	
	/**
	 * Checks if the pump action should be delayed.<br>
	 * This method currently always returns {@code true}.
	 * @return {@code true} to indicate that the delay is active.
	 */
	@Override
	public boolean delayPump()
	{
		return true;
	}
	
	/**
	 * This method triggers a specific skill on a target creature.<br>
	 * It checks if the target is a {@code Player}.<br>
	 * It verifies if the player's combat power falls within the required range.<br>
	 * It ensures the player has not already reached the target skill level.
	 * @param effected The {@code Creature} that will receive the effect.
	 * @param skill The {@code Skill} to be triggered.
	 */
	@Override
	public void pump(Creature effected, Skill skill)
	{
		if (effected == null)
		{
			return;
		}
		
		if (!effected.isPlayer())
		{
			return;
		}
		
		final Player player = effected.asPlayer();
		final int currentValue = player.getCombatPower().getTotalCombatPower();
		if ((currentValue < _min) || (currentValue > _max))
		{
			return;
		}
		
		final int level = effected.getAffectedSkillLevel(_skillId);
		if (level == _skillLevel)
		{
			return;
		}
		
		// if (level > 0)
		// {
		// effected.getEffectList().stopSkillEffects(SkillFinishType.SILENT, _skillId);
		// }
		
		ThreadPool.execute(() -> SkillCaster.triggerCast(effected, effected, SkillData.getInstance().getSkill(_skillId, _skillLevel, _skillSubLevel)));
	}
	
	/**
	 * This method is called when the effect ends.<br>
	 * It removes a specific skill effect from the {@code effected} creature.
	 * @param effector The creature that triggered the effect.
	 * @param effected The creature that was affected by the skill.
	 * @param skill The skill being processed.
	 */
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		effected.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, _skillId);
	}
}
