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

import java.util.List;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This effect triggers a specific skill based on the race of an enemy.<br>
 * It allows for dynamic skill execution tailored to different creature types.
 */
public class CallSkillByEnemyRace extends AbstractEffect
{
	private final int humanSkillId;
	private final int elfSkillId;
	private final int dElfSkillId;
	private final int orcSkillId;
	private final int dwarfSkillId;
	private final int kamaelSkillId;
	private final int sylphSkillId;
	private final int hElfSkillId;
	private final int skillLevel;
	
	/**
	 * This constructor initializes the effect using values from a {@code StatSet}.<br>
	 * It sets the skill IDs for various enemy races and the base skill level.
	 * @param params The {@code StatSet} containing all required configuration values.
	 */
	public CallSkillByEnemyRace(StatSet params)
	{
		humanSkillId = params.getInt("humanSkillId", 0);
		elfSkillId = params.getInt("elfSkillId", 0);
		dElfSkillId = params.getInt("dElfSkillId", 0);
		orcSkillId = params.getInt("orcSkillId", 0);
		dwarfSkillId = params.getInt("dwarfSkillId", 0);
		kamaelSkillId = params.getInt("kamaelSkillId", 0);
		sylphSkillId = params.getInt("sylphSkillId", 0);
		hElfSkillId = params.getInt("hElfSkillId", 0);
		skillLevel = params.getInt("skillLevel", 1);
	}
	
	/**
	 * Checks if the effect is triggered instantly.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the effect is instant.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * Executes a specific skill based on the race of the target creature.<br>
	 * This method identifies the correct skill and triggers it immediately.
	 * @param effector The {@code Creature} performing the action.
	 * @param effected The {@code Creature} receiving the effect.
	 * @param skill The {@code Skill} being used as a reference.
	 * @param item The {@code Item} associated with the skill execution.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effector == null) || (effected == null))
		{
			return;
		}
		
		final int skillIdByRace = getSkillIdByRace(effected);
		if (skillIdByRace > 0)
		{
			final Skill skillByRace = SkillData.getInstance().getSkill(skillIdByRace, skillLevel);
			if (skillByRace != null)
			{
				final List<WorldObject> targetsAffected = skillByRace.getTargetsAffected(effector, effected);
				SkillCaster.callSkill(effector, effected, targetsAffected, skillByRace, item);
			}
		}
	}
	
	/**
	 * Determines the correct skill ID based on the race of a creature.<br>
	 * It checks the {@code Creature} type and returns the corresponding pre-defined ID.<br>
	 * If the {@code effected} parameter is {@code null}, it returns 0.
	 * @param effected The {@code Creature} whose race will be checked.
	 * @return The integer skill ID associated with the creature's race, or 0 if no match is found.
	 */
	private int getSkillIdByRace(Creature effected)
	{
		if (effected == null)
		{
			return 0;
		}
		
		int skillId = 0;
		
		switch (effected.getRace())
		{
			case HUMAN:
			{
				skillId = humanSkillId;
				break;
			}
			case ELF:
			{
				skillId = elfSkillId;
				break;
			}
			case DARK_ELF:
			{
				skillId = dElfSkillId;
				break;
			}
			case DWARF:
			{
				skillId = dwarfSkillId;
				break;
			}
			case ORC:
			{
				skillId = orcSkillId;
				break;
			}
			case KAMAEL:
			{
				skillId = kamaelSkillId;
				break;
			}
			case SYLPH:
			{
				skillId = sylphSkillId;
				break;
			}
			case HIGH_ELF:
			{
				skillId = hElfSkillId;
				break;
			}
		}
		
		return skillId;
	}
}
