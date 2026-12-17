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
package ai.bosses.Orfen;

import java.util.Collection;

import org.l2jmobius.gameserver.config.GrandBossConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.GrandBoss;
import org.l2jmobius.gameserver.managers.GrandBossManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the AI logic for the {@code Orfen} grand boss.<br>
 * It manages spawn cycles, minion behavior, and teleport mechanics based on health thresholds.
 * @author Emperorc, Mobius
 */
public class Orfen extends Script
{
	private static final Location SPAWN_LOCATION = new Location(64418, 29467, -3792);
	
	private static final NpcStringId[] ORFEN_MESSAGES =
	{
		NpcStringId.S1_STOP_KIDDING_YOURSELF_ABOUT_YOUR_OWN_POWERLESSNESS,
		NpcStringId.S1_YOU_WILL_LEARN_WHAT_THE_TRUE_FEAR_IS,
		NpcStringId.YOU_RE_REALLY_STUPID_TO_HAVE_CHALLENGED_ME_GET_READY_S1,
		NpcStringId.S1_DO_YOU_THINK_THAT_S_GOING_TO_WORK
	};
	
	private static final int ORFEN = 29014;
	
	private static final byte ALIVE = 0;
	private static final byte DEAD = 1;
	
	private static final SkillHolder PARALYSIS = new SkillHolder(4063, 1);
	
	/**
	 * Private constructor for the {@code Orfen} class.<br>
	 * Initializes boss IDs and faction relations.<br>
	 * Sets up the initial spawn state based on current status.<br>
	 * Handles immediate respawn or timer initialization.
	 */
	private Orfen()
	{
		addSkillSeeId(ORFEN);
		addAttackId(ORFEN);
		addKillId(ORFEN);
		
		final StatSet info = GrandBossManager.getInstance().getStatSet(ORFEN);
		final int status = GrandBossManager.getInstance().getStatus(ORFEN);
		if (status == DEAD)
		{
			// Load the unlock date and time for Orfen from DB.
			final long temp = info.getLong("respawn_time") - System.currentTimeMillis();
			
			// If Orfen is locked until a certain time, mark it so and start the unlock timer.
			// The unlock time has not yet expired.
			if (temp > 0)
			{
				startQuestTimer("orfen_unlock", temp, null, null);
			}
			else
			{
				// The time has already expired while the server was offline. Immediately spawn Orfen.
				final GrandBoss orfen = (GrandBoss) addSpawn(ORFEN, SPAWN_LOCATION, false, 0);
				GrandBossManager.getInstance().setStatus(ORFEN, ALIVE);
				spawnBoss(orfen);
				cancelQuestTimer("DISTANCE_CHECK", orfen, null);
				startQuestTimer("DISTANCE_CHECK", 5000, orfen, null, true);
			}
		}
		else
		{
			final int loc_x = info.getInt("loc_x");
			final int loc_y = info.getInt("loc_y");
			final int loc_z = info.getInt("loc_z");
			final int heading = info.getInt("heading");
			final double hp = info.getDouble("currentHP");
			final double mp = info.getDouble("currentMP");
			final GrandBoss orfen = (GrandBoss) addSpawn(ORFEN, loc_x, loc_y, loc_z, heading, false, 0);
			orfen.setCurrentHpMp(hp, mp);
			spawnBoss(orfen);
			cancelQuestTimer("DISTANCE_CHECK", orfen, null);
			startQuestTimer("DISTANCE_CHECK", 5000, orfen, null, true);
		}
	}
	
	/**
	 * Spawns the boss into the game world.<br>
	 * Registers the {@code GrandBoss} with the manager and plays a sound.<br>
	 * This method also spawns four minions around the boss location.<br>
	 * It starts timers to monitor both the boss and minion positions.
	 * @param npc The {@code GrandBoss} instance to spawn.
	 */
	public void spawnBoss(GrandBoss npc)
	{
		GrandBossManager.getInstance().addBoss(npc);
		npc.broadcastPacket(new PlaySound(1, "BS01_A", 1, npc.getObjectId(), npc.getX(), npc.getY(), npc.getZ()));
	}
	
	/**
	 * Handles specific logic for various boss events.<br>
	 * This method processes actions like spawning the boss, checking positions, and managing minions.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return The result of the super class {@code onEvent} method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "orfen_unlock":
			{
				final GrandBoss orfen = (GrandBoss) addSpawn(ORFEN, SPAWN_LOCATION, false, 0);
				GrandBossManager.getInstance().setStatus(ORFEN, ALIVE);
				spawnBoss(orfen);
				cancelQuestTimer("DISTANCE_CHECK", orfen, null);
				startQuestTimer("DISTANCE_CHECK", 5000, orfen, null, true);
				break;
			}
			case "DISTANCE_CHECK":
			{
				if ((npc == null) || npc.isDead())
				{
					cancelQuestTimers("DISTANCE_CHECK");
				}
				else if (npc.calculateDistance2D(npc.getSpawn()) > 10000)
				{
					npc.asAttackable().clearAggroList();
					npc.getAI().setIntentionMoveTo(SPAWN_LOCATION);
				}
				break;
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles the reaction of the NPC when it sees a specific skill being cast.<br>
	 * This method checks if the caster is within range and triggers a teleport or attack response.
	 * @param npc The {@code Npc} that reacts to the skill.
	 * @param caster The {@code Player} who performed the skill action.
	 * @param skill The {@code Skill} object being used by the player.
	 * @param targets A {@code Collection} of {@code WorldObject} entities targeted by the skill.
	 * @param isSummon A boolean indicating if the skill was cast by a summon.
	 */
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, Collection<WorldObject> targets, boolean isSummon)
	{
		final Creature originalCaster = isSummon ? caster.getServitors().values().stream().findFirst().orElse(caster.getPet()) : caster;
		if ((skill.getEffectPoint() > 0) && (getRandom(5) == 0) && npc.isInsideRadius2D(originalCaster, 1000))
		{
			npc.broadcastSay(ChatType.NPC_GENERAL, ORFEN_MESSAGES[getRandom(4)], caster.getName());
			originalCaster.teleToLocation(npc.getLocation());
			npc.setTarget(originalCaster);
			npc.doCast(PARALYSIS.getSkill());
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * It checks health thresholds to trigger teleportation or healing skills.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt in the attack.
	 * @param isSummon Whether the attack was performed by a summoned unit.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if (npc.isInsideRadius2D(attacker, 1000) && !npc.isInsideRadius2D(attacker, 300) && (getRandom(10) == 0))
		{
			npc.broadcastSay(ChatType.NPC_GENERAL, ORFEN_MESSAGES[getRandom(3)], attacker.getName());
			attacker.teleToLocation(npc.getLocation());
			npc.setTarget(attacker);
			npc.doCast(PARALYSIS.getSkill());
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is killed.<br>
	 * This method updates the boss status and schedules the next respawn time.<br>
	 * It also manages quest timers and minion spawning states.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		npc.broadcastPacket(new PlaySound(1, "BS02_D", 1, npc.getObjectId(), npc.getX(), npc.getY(), npc.getZ()));
		GrandBossManager.getInstance().setStatus(ORFEN, DEAD);
		
		final long baseIntervalMillis = GrandBossConfig.ORFEN_SPAWN_INTERVAL * 3600000;
		final long randomRangeMillis = GrandBossConfig.ORFEN_SPAWN_RANDOM * 3600000;
		final long respawnTime = baseIntervalMillis + getRandom(-randomRangeMillis, randomRangeMillis);
		startQuestTimer("orfen_unlock", respawnTime, null, null);
		
		// Also save the respawn time so that the info is maintained past reboots.
		final StatSet info = GrandBossManager.getInstance().getStatSet(ORFEN);
		info.set("respawn_time", System.currentTimeMillis() + respawnTime);
		GrandBossManager.getInstance().setStatSet(ORFEN, info);
		
		// Stop distance check task.
		cancelQuestTimers("DISTANCE_CHECK");
	}
	
	/**
	 * This method serves as the entry point for the {@code Orfen} class.<br>
	 * It initializes a new instance of the {@code Orfen} handler.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Orfen();
	}
}
