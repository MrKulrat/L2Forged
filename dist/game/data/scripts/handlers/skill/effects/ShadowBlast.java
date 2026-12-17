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

import java.util.Collection;
import java.util.List;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Shadow;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the visual and mechanical effects for the {@code ShadowBlast} skill.<br>
 * This class manages how the effect interacts with {@code Creature} entities in the game world.
 * @author Liamxroy
 */
public class ShadowBlast extends AbstractEffect
{
	private final SkillHolder _triggerSkill;
	
	/**
	 * Creates a new {@code ShadowBlast} effect.<br>
	 * This constructor initializes the skill to be triggered.
	 * @param params The {@code StatSet} containing the required skill data.
	 */
	public ShadowBlast(StatSet params)
	{
		_triggerSkill = new SkillHolder(params.getInt("skillId", 0), params.getInt("skillLevel", 0));
	}
	
	/**
	 * Checks if the effect occurs instantly.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the effect is instant.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * Triggers an instant effect for a specific skill.<br>
	 * This method checks if the {@code effector} has any active {@code Shadow} summons.<br>
	 * If a valid summon is found, it triggers the skill and removes the summon.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the effect.
	 * @param skill The {@code Skill} to be triggered.
	 * @param item The {@code Item} associated with the effect.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		final Player player = effector.asPlayer();
		if (player == null)
		{
			return;
		}
		
		final Collection<Npc> summons = player.getSummonedNpcs();
		if (summons.isEmpty())
		{
			return;
		}
		
		for (Npc summon : summons)
		{
			if (summon instanceof Shadow)
			{
				final List<WorldObject> targets = _triggerSkill.getSkill().getTargetsAffected(summon, summon);
				if (!targets.isEmpty())
				{
					summon.abortAllSkillCasters();
					SkillCaster.triggerCast(summon, summon, _triggerSkill.getSkill());
					summon.deleteMe();
					break;
				}
			}
		}
	}
}
