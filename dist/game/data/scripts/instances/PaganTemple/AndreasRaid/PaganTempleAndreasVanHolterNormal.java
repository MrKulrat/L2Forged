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
package instances.PaganTemple.AndreasRaid;

import java.util.List;
import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.events.holders.instance.OnInstanceStatusChange;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.StatSet;

import instances.PaganTemple.PaganTempleManager;

/**
 * This class handles the logic for the normal difficulty raid of Andreas Van Holter in the Pagan Temple.<br>
 * It manages the behavior and mechanics specific to this instance encounter.
 * @author Index
 */
public class PaganTempleAndreasVanHolterNormal extends Script
{
	private static final int ANDREAS_NPC_ID = 29211;
	private static final SkillHolder TEMPLE_THORNS = new SkillHolder(48698, 1);
	private static final SkillHolder TIROL_ENSLAVE = new SkillHolder(48699, 1);
	private static final SkillHolder FORCE_SIT = new SkillHolder(48701, 1);
	private static final SkillHolder TRIOL_HOLD = new SkillHolder(48703, 1);
	
	/**
	 * Initializes the script for the normal Andreas Van Holter instance.<br>
	 * Registers necessary event listeners and NPC IDs.
	 */
	public PaganTempleAndreasVanHolterNormal()
	{
		setInstanceStatusChangeId(this::onInstanceStatusChange, PaganTempleManager.INSTANCE_TEMPLATE_ID);
		addAttackId(ANDREAS_NPC_ID);
		addKillId(ANDREAS_NPC_ID);
		addSpellFinishedId(ANDREAS_NPC_ID);
	}
	
	/**
	 * Handles changes to the instance status.<br>
	 * This method checks if the world is in a specific state.<br>
	 * It despawns certain NPC groups based on those states.
	 * @param event The {@code OnInstanceStatusChange} event containing the current world data.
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
			case PaganTempleManager.NORMAL:
			case PaganTempleManager.CLOSED:
			case PaganTempleManager.ANDREAS_DEAD:
			{
				PaganTempleManager.deSpawnNpcGroup(world, "NORMAL_ADREAS");
				PaganTempleManager.deSpawnNpcGroup(world, "AKOLYTH_GUARD_01");
				PaganTempleManager.deSpawnNpcGroup(world, "AKOLYTH_GUARD_CENTER_LEFT");
				PaganTempleManager.deSpawnNpcGroup(world, "AKOLYTH_GUARD_CENTER_RIGHT");
				PaganTempleManager.deSpawnNpcGroup(world, "AKOLYTH_GUARD_FAR_LEFT");
				PaganTempleManager.deSpawnNpcGroup(world, "AKOLYTH_GUARD_FAR_RIGHT");
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks if the attack occurs within the correct instance.<br>
	 * If valid, it starts a periodic task to manage the boss behavior.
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
		if ((npc == null) || (world == null) || (world.getTemplateId() != PaganTempleManager.INSTANCE_TEMPLATE_ID))
		{
			super.onAttack(npc, attacker, damage, isSummon, skill);
		}
		else if (!world.getParameters().contains(PaganTempleManager.VARIABLE_ANDREAS_BOSS_THINK_TASK))
		{
			world.getParameters().set(PaganTempleManager.VARIABLE_ANDREAS_BOSS_THINK_TASK, ThreadPool.scheduleAtFixedRate(() -> thinkAction(world, npc), 2_000, 2_000));
		}
	}
	
	/**
	 * This method is called when a spell finishes.<br>
	 * It checks if the action occurs within the correct instance.<br>
	 * If valid, it starts a periodic task for the {@code Npc}.
	 * @param npc The {@code Npc} that performed the action.
	 * @param player The {@code Player} who cast the spell.
	 * @param skill The {@code Skill} that was just completed.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		final Instance world = (player == null) || (npc == null) ? null : player.getInstanceWorld();
		if ((npc == null) || (world == null) || (world.getTemplateId() != PaganTempleManager.INSTANCE_TEMPLATE_ID))
		{
			return;
		}
		
		final StatSet parameters = world.getParameters();
		if (!parameters.contains(PaganTempleManager.VARIABLE_ANDREAS_BOSS_THINK_TASK))
		{
			parameters.set(PaganTempleManager.VARIABLE_ANDREAS_BOSS_THINK_TASK, ThreadPool.scheduleAtFixedRate(() -> thinkAction(world, npc), 2_000, 2_000));
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It updates the instance status to dead if the kill happens in the correct zone.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance world = (killer == null) || (npc == null) ? null : killer.getInstanceWorld();
		if ((npc == null) || (world == null) || (world.getTemplateId() != PaganTempleManager.INSTANCE_TEMPLATE_ID))
		{
			return;
		}
		
		world.setStatus(PaganTempleManager.ANDREAS_DEAD);
	}
	
	/**
	 * Handles the logic when an {@code Npc} despawns.<br>
	 * This method cancels and removes the boss think task if it exists in the current instance.
	 * @param npc The {@code Npc} that has despawned.
	 */
	@Override
	public void onNpcDespawn(Npc npc)
	{
		super.onNpcDespawn(npc);
		final Instance world = (npc == null) ? null : npc.getInstanceWorld();
		if ((world == null) || (world.getTemplateId() != PaganTempleManager.INSTANCE_TEMPLATE_ID))
		{
			return;
		}
		
		if (world.getParameters().contains(PaganTempleManager.VARIABLE_ANDREAS_BOSS_THINK_TASK))
		{
			final ScheduledFuture<?> task = world.getParameters().getObject(PaganTempleManager.VARIABLE_ANDREAS_BOSS_THINK_TASK, ScheduledFuture.class, null);
			if (task != null)
			{
				task.cancel(true);
			}
			
			world.getParameters().remove(PaganTempleManager.VARIABLE_ANDREAS_BOSS_THINK_TASK);
		}
	}
	
	/**
	 * Determines and executes the next action for a specific {@code Npc}.<br>
	 * It checks if guards need to be added.<br>
	 * The NPC will randomly cast one of its available skills based on defined probabilities.
	 * @param world The current {@code Instance} where the action occurs.
	 * @param npc The {@code Npc} entity performing the action.
	 */
	public static void thinkAction(Instance world, Npc npc)
	{
		checkAndAddGuard(world, npc);
		if (!npc.isCastingNow() && !npc.isMovementDisabled())
		{
			if (Rnd.get(100_000) < 95_000)
			{
				npc.doCast(SkillData.getInstance().getSkill(TEMPLE_THORNS.getSkillId(), TEMPLE_THORNS.getSkillLevel()));
			}
			else if (Rnd.get(100_000) < 35_000)
			{
				npc.doCast(SkillData.getInstance().getSkill(TIROL_ENSLAVE.getSkillId(), TIROL_ENSLAVE.getSkillLevel()));
			}
			else if (Rnd.get(100_000) < 15_000)
			{
				npc.doCast(SkillData.getInstance().getSkill(TRIOL_HOLD.getSkillId(), TRIOL_HOLD.getSkillLevel()));
			}
			else if (Rnd.get(100_000) < 2_500)
			{
				npc.doCast(SkillData.getInstance().getSkill(FORCE_SIT.getSkillId(), FORCE_SIT.getSkillLevel()));
			}
		}
	}
	
	/**
	 * Checks the health of an {@code Npc} to determine if guards should be spawned.<br>
	 * It compares current health percentages against configured thresholds in the world parameters.<br>
	 * If a threshold is met, it spawns several groups of guards and targets nearby players.
	 * @param world The {@code Instance} where the action occurs.
	 * @param npc The boss {@code Npc} being checked for health status.
	 */
	private static void checkAndAddGuard(Instance world, Npc npc)
	{
		final int hpPercent = npc.getCurrentHpPercent();
		int percentValue;
		if (((hpPercent < 20) && (world.getParameters().getInt(PaganTempleManager.VARIABLE_ANDREAS_BOSS_GUARD_SPAWN_PERCENT, 0) > 20) && ((percentValue = 20) == 20)) || ((hpPercent < 40) && (world.getParameters().getInt(PaganTempleManager.VARIABLE_ANDREAS_BOSS_GUARD_SPAWN_PERCENT, 0) > 40) && ((percentValue = 40) == 40)) || ((hpPercent < 60) && (world.getParameters().getInt(PaganTempleManager.VARIABLE_ANDREAS_BOSS_GUARD_SPAWN_PERCENT, 0) > 60) && ((percentValue = 60) == 60)) || ((hpPercent < 80) && (world.getParameters().getInt(PaganTempleManager.VARIABLE_ANDREAS_BOSS_GUARD_SPAWN_PERCENT, 81) > 80) && ((percentValue = 80) == 80)))
		{
			world.getParameters().set(PaganTempleManager.VARIABLE_ANDREAS_BOSS_GUARD_SPAWN_PERCENT, percentValue);
			final List<Player> players = World.getVisibleObjectsInRange(npc, Player.class, 600);
			final int playerSize = players.size();
			final List<Npc> guardList01 = PaganTempleManager.spawnNpcsGroup(world, "AKOLYTH_GUARD_01", false, true);
			final List<Npc> guardList02 = PaganTempleManager.spawnNpcsGroup(world, "AKOLYTH_GUARD_CENTER_LEFT", false, true);
			final List<Npc> guardList03 = PaganTempleManager.spawnNpcsGroup(world, "AKOLYTH_GUARD_CENTER_RIGHT", false, true);
			final List<Npc> guardList04 = PaganTempleManager.spawnNpcsGroup(world, "AKOLYTH_GUARD_FAR_LEFT", false, true);
			final List<Npc> guardList05 = PaganTempleManager.spawnNpcsGroup(world, "AKOLYTH_GUARD_FAR_RIGHT", false, true);
			if ((guardList01 != null) && !players.isEmpty())
			{
				for (Npc guard : guardList01)
				{
					guard.setRunning();
					final Player player = players.get(Rnd.get(playerSize));
					guard.setTarget(player);
					guard.doAutoAttack(player);
				}
			}
			
			if ((guardList02 != null) && !players.isEmpty())
			{
				for (Npc guard : guardList02)
				{
					guard.setRunning();
					final Player player = players.get(Rnd.get(playerSize));
					guard.setTarget(player);
					guard.doAutoAttack(player);
				}
			}
			
			if ((guardList03 != null) && !players.isEmpty())
			{
				for (Npc guard : guardList03)
				{
					guard.setRunning();
					final Player player = players.get(Rnd.get(playerSize));
					guard.setTarget(player);
					guard.doAutoAttack(player);
				}
			}
			
			if ((guardList04 != null) && !players.isEmpty())
			{
				for (Npc guard : guardList04)
				{
					guard.setRunning();
					final Player player = players.get(Rnd.get(playerSize));
					guard.setTarget(player);
					guard.doAutoAttack(player);
				}
			}
			
			if ((guardList05 != null) && !players.isEmpty())
			{
				for (Npc guard : guardList05)
				{
					guard.setRunning();
					final Player player = players.get(Rnd.get(playerSize));
					guard.setTarget(player);
					guard.doAutoAttack(player);
				}
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code PaganTempleAndreasVanHolterNormal} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new PaganTempleAndreasVanHolterNormal();
	}
}
