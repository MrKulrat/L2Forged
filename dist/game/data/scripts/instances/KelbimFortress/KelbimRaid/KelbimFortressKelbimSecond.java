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

import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.events.holders.instance.OnInstanceStatusChange;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.StatSet;

import instances.KelbimFortress.KelbimFortressManager;

/**
 * This class handles the logic for the second phase of the {@code KelbimFortress} raid.<br>
 * It manages specific NPC behaviors and events triggered during this stage of the instance.
 * @author Index
 */
public class KelbimFortressKelbimSecond extends Script
{
	private static final int KELBIM_NPC_ID = 29205;
	private static final SkillHolder FATAL_STRIKE = new SkillHolder(48669, 1);
	private static final SkillHolder FROST_STORM = new SkillHolder(48672, 1);
	private static final SkillHolder REFLECTION_ARMOR = new SkillHolder(48673, 1);
	
	/**
	 * Initializes the script for the second Kelbim boss.<br>
	 * Registers necessary event listeners for NPC actions and instance status changes.
	 */
	public KelbimFortressKelbimSecond()
	{
		setInstanceStatusChangeId(this::onInstanceStatusChange, KelbimFortressManager.INSTANCE_TEMPLATE_ID);
		addAttackId(KELBIM_NPC_ID);
		addKillId(KELBIM_NPC_ID);
		addSpellFinishedId(KELBIM_NPC_ID);
	}
	
	/**
	 * Handles logic when the status of an instance changes.<br>
	 * This method manages spawning and despawning NPC groups based on the current world status.<br>
	 * It checks if the {@code world} is {@code null} before proceeding.
	 * @param event The {@code OnInstanceStatusChange} event containing the world information.
	 */
	public void onInstanceStatusChange(OnInstanceStatusChange event)
	{
		final Instance world = event.getWorld();
		if (world == null)
		{
			return;
		}
		
		switch (world.getStatus())
		{
			case KelbimFortressManager.NORMAL:
			case KelbimFortressManager.CLOSED:
			case KelbimFortressManager.KELBIM_DEAD:
			case KelbimFortressManager.KELBIM_FIRST:
			{
				KelbimFortressManager.deSpawnNpcGroup(world, "KELBIM_02");
				for (int index = 1; index <= 7; index++)
				{
					KelbimFortressManager.deSpawnNpcGroup(world, "KELBIM_02_GUARD_0" + index);
				}
				break;
			}
			case KelbimFortressManager.KELBIM_SECOND:
			{
				// TODO: Film?
				KelbimFortressManager.spawnNpcGroup(world, "KELBIM_02", false, true); // addSpawn(KELBIM_NPC_ID, KELBIM_SPAWN_LOCATION, false, 0, false, world.getId());
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked.<br>
	 * This method checks if the attack occurs within a specific instance.<br>
	 * It schedules a recurring task to update the NPC behavior if required.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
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
		else if (!world.getParameters().contains(KelbimFortressManager.TASK_KELBIM_CHECK_STATUS))
		{
			world.getParameters().set(KelbimFortressManager.TASK_KELBIM_CHECK_STATUS, ThreadPool.scheduleAtFixedRate(() -> thinkAction(world, npc), 2_000, 2_000));
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} finishes casting a {@code Skill} on a {@code Player}.<br>
	 * This method checks if the action occurs within the correct instance.<br>
	 * It starts a periodic task to execute {@code thinkAction} for the {@code Npc}.
	 * @param npc The {@code Npc} that finished casting the spell.
	 * @param player The {@code Player} who was targeted by the spell.
	 * @param skill The {@code Skill} that was just completed.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		final Instance world = (player == null) || (npc == null) ? null : player.getInstanceWorld();
		if ((npc == null) || (world == null) || (world.getTemplateId() != KelbimFortressManager.INSTANCE_TEMPLATE_ID))
		{
			return;
		}
		
		if (!world.getParameters().contains(KelbimFortressManager.TASK_KELBIM_CHECK_STATUS))
		{
			world.getParameters().set(KelbimFortressManager.TASK_KELBIM_CHECK_STATUS, ThreadPool.scheduleAtFixedRate(() -> thinkAction(world, npc), 2_000, 2_000));
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It updates the instance status to dead if the kill happens in the correct world.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance world = (killer == null) || (npc == null) ? null : killer.getInstanceWorld();
		if ((npc == null) || (world == null) || (world.getTemplateId() != KelbimFortressManager.INSTANCE_TEMPLATE_ID))
		{
			return;
		}
		
		world.setStatus(KelbimFortressManager.KELBIM_DEAD);
	}
	
	/**
	 * Handles the logic when an {@code Npc} despawns.<br>
	 * This method cancels and removes the status check task if it exists in the world.<br>
	 * It ensures the action only occurs within the correct instance template.
	 * @param npc The {@code Npc} that has despawned.
	 */
	@Override
	public void onNpcDespawn(Npc npc)
	{
		super.onNpcDespawn(npc);
		
		final Instance world = (npc == null) ? null : npc.getInstanceWorld();
		if ((world == null) || (world.getTemplateId() != KelbimFortressManager.INSTANCE_TEMPLATE_ID))
		{
			return;
		}
		
		final StatSet params = world.getParameters();
		if (params.contains(KelbimFortressManager.TASK_KELBIM_CHECK_STATUS))
		{
			final ScheduledFuture<?> task = params.getObject(KelbimFortressManager.TASK_KELBIM_CHECK_STATUS, ScheduledFuture.class, null);
			if (task != null)
			{
				task.cancel(true);
			}
			
			params.remove(KelbimFortressManager.TASK_KELBIM_CHECK_STATUS);
		}
	}
	
	/**
	 * Determines and executes the next action for a specific {@code Npc}.<br>
	 * It checks if the {@code Npc} can perform actions and then triggers various skills.<br>
	 * The logic includes casting {@code REFLECTION_ARMOR}, {@code FATAL_STRIKE}, or {@code FROST_STORM} based on random chances.
	 * @param world The {@code Instance} where the action takes place.
	 * @param npc The {@code Npc} that will perform the action.
	 */
	public static void thinkAction(Instance world, Npc npc)
	{
		checkAndAddGuard(world, npc);
		if (!npc.isCastingNow() && !npc.isMovementDisabled())
		{
			final int reflectionArmorSkillId = REFLECTION_ARMOR.getSkillId();
			if (npc.getEffectList().getBuffInfoBySkillId(reflectionArmorSkillId) == null)
			{
				SkillCaster.triggerCast(npc, npc, SkillData.getInstance().getSkill(reflectionArmorSkillId, REFLECTION_ARMOR.getSkillLevel()));
			}
			else if (Rnd.get(100_000) < 75_000)
			{
				npc.doCast(SkillData.getInstance().getSkill(FATAL_STRIKE.getSkillId(), FATAL_STRIKE.getSkillLevel()));
			}
			else if (Rnd.get(100_000) < 25_000)
			{
				npc.doCast(SkillData.getInstance().getSkill(FROST_STORM.getSkillId(), FROST_STORM.getSkillLevel()));
			}
		}
	}
	
	/**
	 * Checks the health of an {@code Npc} to determine if a guard group should be spawned.<br>
	 * It compares the current HP percentage against a threshold based on the current guard status.<br>
	 * If the health is low enough, it increments the guard status and spawns new guards.
	 * @param world The {@code Instance} where the action occurs.
	 * @param npc The {@code Npc} being checked for its health status.
	 */
	private static void checkAndAddGuard(Instance world, Npc npc)
	{
		final int hpPercent = npc.getCurrentHpPercent();
		final int guardStatus = world.getParameters().getInt(KelbimFortressManager.VARIABLE_KELBIM_GUARD_STATUS, 0);
		if (((guardStatus == 0) && (hpPercent < 95.0)) || ((guardStatus == 1) && (hpPercent < 90.0)) || ((guardStatus == 2) && (hpPercent < 85.0)) || ((guardStatus == 3) && (hpPercent < 80.0)) || ((guardStatus == 4) && (hpPercent < 75.0)) || ((guardStatus == 5) && (hpPercent < 70.0)) || ((guardStatus == 6) && (hpPercent < 65.0)) || ((guardStatus == 7) && (hpPercent < 60.0)) || ((guardStatus == 8) && (hpPercent < 55.0)) || ((guardStatus == 9) && (hpPercent < 50.0)))
		{
			world.getParameters().increaseInt(KelbimFortressManager.VARIABLE_KELBIM_GUARD_STATUS, 0, 1);
			KelbimFortressManager.spawnNpcGroup(world, "KELBIM_01_GUARD_0" + Rnd.get(1, KelbimFortressKelbimGuards.GUARD_IDS.length), true, true);
		}
	}
	
	/**
	 * This is the entry point for the {@code KelbimFortressKelbimSecond} script.<br>
	 * It initializes a new instance of the class to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new KelbimFortressKelbimSecond();
	}
}
