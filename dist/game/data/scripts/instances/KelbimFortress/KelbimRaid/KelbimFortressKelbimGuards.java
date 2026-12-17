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
package instances.KelbimFortress.KelbimRaid;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

import instances.KelbimFortress.KelbimFortressManager;

/**
 * This class handles the behavior of guards within the {@code KelbimRaid} instance.<br>
 * It manages how these NPCs interact with players and other entities during the raid.
 * @author Index
 */
public class KelbimFortressKelbimGuards extends Script
{
	private static final SkillHolder[] SKILL_LIST = new SkillHolder[]
	{
		new SkillHolder(48664, 1), // 0
		new SkillHolder(48665, 1), // 1
		new SkillHolder(48666, 1), // 2
		new SkillHolder(48667, 1), // 3
		new SkillHolder(48668, 1), // 4
		new SkillHolder(48665, 1), // 5
		new SkillHolder(48666, 1), // 6
		new SkillHolder(48667, 1), // 7
		new SkillHolder(48668, 1), // 8
	};
	
	public static final int[] GUARD_IDS =
	{
		18853,
		18854,
		18855,
		18856,
		18857,
		18858,
		18859
	};
	
	/**
	 * Initializes the guard behaviors for the Kelbim Fortress.<br>
	 * This constructor registers the specific {@code GUARD_IDS} to the script.
	 */
	public KelbimFortressKelbimGuards()
	{
		addAttackId(GUARD_IDS);
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks if the attack occurs within the correct instance world.<br>
	 * It triggers specific actions for the guards during combat.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the target.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final Instance world = (attacker == null) || (npc == null) ? null : attacker.getInstanceWorld();
		if ((npc == null) || (world == null) || (world.getTemplateId() != KelbimFortressManager.INSTANCE_TEMPLATE_ID))
		{
			super.onAttack(npc, attacker, damage, isSummon, skill);
		}
		
		thinkAction(world, npc);
	}
	
	/**
	 * Determines and executes the next action for a guard NPC.<br>
	 * It checks if the {@code Npc} is able to perform an action.<br>
	 * The method selects a skill based on the current world status.<br>
	 * If a valid skill is found, the {@code Npc} will cast it.
	 * @param world The {@code Instance} where the action occurs.
	 * @param npc The {@code Npc} performing the action.
	 */
	public void thinkAction(Instance world, Npc npc)
	{
		if (!npc.isCastingNow() && !npc.isMovementDisabled())
		{
			final int status = world.getParameters().getInt(KelbimFortressManager.VARIABLE_KELBIM_GUARD_STATUS, 0);
			final SkillHolder attackSkill = SKILL_LIST.length <= status ? SKILL_LIST[0] : SKILL_LIST[status];
			final Skill skill = SkillData.getInstance().getSkill(attackSkill.getSkillId(), attackSkill.getSkillLevel());
			if (skill != null)
			{
				npc.doCast(skill);
			}
		}
	}
	
	/**
	 * This is the entry point for the application.<br>
	 * It initializes a new instance of {@code KelbimFortressKelbimGuards}.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new KelbimFortressKelbimGuards();
	}
}
