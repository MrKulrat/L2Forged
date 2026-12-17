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
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.events.holders.instance.OnInstanceStatusChange;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.util.StatSet;

import instances.KelbimFortress.KelbimFortressManager;

/**
 * Handles the initial logic for the first encounter in the {@code KelbimFortress} raid.<br>
 * This script manages specific NPC behaviors and events during this phase of the instance.
 * @author Index
 */
public class KelbimFortressKelbimFirst extends Script
{
	private static final int KELBIM_NPC_ID = 29206;
	private static final SkillHolder CLOUD_OF_DARK = new SkillHolder(48670, 1);
	private static final SkillHolder DANCING_BLADE = new SkillHolder(48671, 1);
	private static final SkillHolder REFLECTION_ARMOR = new SkillHolder(48673, 1);
	
	/**
	 * Initializes the script for the first Kelbim encounter.<br>
	 * Registers necessary event listeners for NPC actions and status changes.
	 */
	public KelbimFortressKelbimFirst()
	{
		setInstanceStatusChangeId(this::onInstanceStatusChange, KelbimFortressManager.INSTANCE_TEMPLATE_ID);
		addAttackId(KELBIM_NPC_ID);
		addKillId(KELBIM_NPC_ID);
		addSpellFinishedId(KELBIM_NPC_ID);
	}
	
	/**
	 * Handles changes to the instance status.<br>
	 * This method manages spawning and despawning NPCs based on the current world state.<br>
	 * It checks the {@code KelbimFortressManager} statuses to update the environment.
	 * @param event The {@code OnInstanceStatusChange} event containing the world data.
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
			case KelbimFortressManager.KELBIM_SECOND:
			case KelbimFortressManager.KELBIM_DEAD:
			{
				KelbimFortressManager.deSpawnNpcGroup(world, "KELBIM_01");
				for (int index = 1; index <= 7; index++)
				{
					KelbimFortressManager.deSpawnNpcGroup(world, "KELBIM_01_GUARD_0" + index);
				}
				break;
			}
			case KelbimFortressManager.KELBIM_FIRST:
			{
				world.broadcastPacket(new ExShowScreenMessage(NpcStringId.CASTLE_MASTER_KELBIM_HAS_APPEARED, ExShowScreenMessage.TOP_CENTER, 10_000, true));
				Npc kelbim = KelbimFortressManager.spawnNpcGroup(world, "KELBIM_01", false, true); // addSpawn(KELBIM_NPC_ID, KELBIM_SPAWN_LOCATION, false, 0, false, world.getId());
				if (kelbim != null)
				{
					kelbim.setUndying(true);
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked.<br>
	 * It checks if the attack occurs within a specific instance world.<br>
	 * If valid, it schedules a periodic task to update the NPC behavior.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack was performed by a summon.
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
	 * Handles logic when a spell cast by an {@code Npc} on a {@code Player} is completed.<br>
	 * This method checks if the current instance matches the required template ID.<br>
	 * It starts a scheduled task to execute {@code thinkAction} every 2 seconds if it is not already running.
	 * @param npc The {@code Npc} that cast the spell.
	 * @param player The {@code Player} who was targeted by the spell.
	 * @param skill The {@code Skill} that was just finished.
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
	 * Handles the logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method checks if the kill triggers a transition to the next phase.<br>
	 * It may also broadcast a message and update the instance status.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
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
		
		if (!npc.getVariables().getBoolean("PHASE_CHECK", false) && getRandomBoolean())
		{
			npc.deleteMe();
			world.broadcastPacket(new ExShowScreenMessage(NpcStringId.FOLLOW_ME_TO_THE_ROOF_AND_I_LL_SHOW_YOU_MY_TRUE_POWER, ExShowScreenMessage.TOP_CENTER, 7000, true));
			world.setStatus(KelbimFortressManager.KELBIM_SECOND);
		}
		else
		{
			world.setStatus(KelbimFortressManager.KELBIM_DEAD);
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} despawns.<br>
	 * This method cancels the status check task if it exists in the current instance.<br>
	 * It ensures the cleanup only happens within the correct fortress instance.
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
	 * Determines the next action for a specific {@code Npc}.<br>
	 * It handles skill casting logic and phase transitions based on health.
	 * @param world The current {@code Instance} where the action occurs.
	 * @param npc The {@code Npc} performing the action.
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
			else if (getRandom(100000) < 75000)
			{
				npc.doCast(SkillData.getInstance().getSkill(DANCING_BLADE.getSkillId(), DANCING_BLADE.getSkillLevel()));
			}
			else if (getRandom(100000) < 25000)
			{
				npc.doCast(SkillData.getInstance().getSkill(CLOUD_OF_DARK.getSkillId(), CLOUD_OF_DARK.getSkillLevel()));
			}
		}
		
		if ((npc.getCurrentHpPercent() < 40) && !npc.getVariables().getBoolean("PHASE_CHECK", false))
		{
			npc.getVariables().getBoolean("PHASE_CHECK", true);
			if (getRandomBoolean())
			{
				npc.deleteMe();
				world.broadcastPacket(new ExShowScreenMessage(NpcStringId.FOLLOW_ME_TO_THE_ROOF_AND_I_LL_SHOW_YOU_MY_TRUE_POWER, ExShowScreenMessage.TOP_CENTER, 7000, false));
				world.setStatus(KelbimFortressManager.KELBIM_SECOND);
			}
			
			npc.setUndying(false);
		}
	}
	
	/**
	 * Checks if the {@code Npc} health is low enough to spawn a new guard.<br>
	 * It updates the guard status in the {@code Instance} parameters.<br>
	 * If conditions are met, it spawns a group of guards to attack the current target.
	 * @param world The {@code Instance} where the action occurs.
	 * @param npc The {@code Npc} being checked for health and status.
	 */
	private static void checkAndAddGuard(Instance world, Npc npc)
	{
		final int hpPercent = npc.getCurrentHpPercent();
		final int guardStatus = world.getParameters().getInt(KelbimFortressManager.VARIABLE_KELBIM_GUARD_STATUS, 0);
		if (((guardStatus == 0) && (hpPercent < 95.0)) || ((guardStatus == 1) && (hpPercent < 90.0)) || ((guardStatus == 2) && (hpPercent < 85.0)) || ((guardStatus == 3) && (hpPercent < 80.0)) || ((guardStatus == 4) && (hpPercent < 75.0)) || ((guardStatus == 5) && (hpPercent < 70.0)) || ((guardStatus == 6) && (hpPercent < 65.0)) || ((guardStatus == 7) && (hpPercent < 60.0)) || ((guardStatus == 8) && (hpPercent < 55.0)) || ((guardStatus == 9) && (hpPercent < 50.0)))
		{
			world.getParameters().increaseInt(KelbimFortressManager.VARIABLE_KELBIM_GUARD_STATUS, 0, 1);
			
			final Npc guard = KelbimFortressManager.spawnNpcGroup(world, "KELBIM_01_GUARD_0" + getRandom(1, KelbimFortressKelbimGuards.GUARD_IDS.length), true, true);
			if (guard != null)
			{
				final WorldObject npcTarget = npc.getTarget();
				guard.setTarget(npcTarget);
				guard.doAutoAttack(npcTarget.asCreature());
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code KelbimFortressKelbimFirst} script.<br>
	 * It initializes a new instance of the class to start the logic.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new KelbimFortressKelbimFirst();
	}
}
