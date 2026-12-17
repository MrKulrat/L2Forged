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
package ai.bosses.Kuka;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.time.SchedulingPattern;
import org.l2jmobius.gameserver.data.SpawnTable;
import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.npc.RaidBossStatus;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.entity.zone.type.NoRestartZone;
import org.l2jmobius.gameserver.managers.DatabaseSpawnManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * This class defines the artificial intelligence behavior for the {@code Kuka} boss.<br>
 * It handles specific combat logic, skills, and interactions for this unique NPC.
 * @author Symb1OS
 */
public class Kuka extends Script
{
	// NPCs
	private static final int KHAMIN = 34173;
	private static final int JISRA = 25925;
	private static final int KUKA = 25926;
	
	// Item
	private static final int PROOF_OF_COURAGE = 48185;
	
	// Locations
	private static final Location KUKA_LOC = new Location(-58974, 135294, -2392);
	private static final Location JISRA_LOC = new Location(-60496, 137347, -2392);
	private static final Location TELEPORT_START_LOC = new Location(-57406, 136429, -2396);
	private static final Location TELEPORT_OUT_LOC = new Location(-48363, 140230, -2947);
	
	// Zone
	private static final NoRestartZone ZONE = ZoneManager.getInstance().getZoneByName("kuka_no_restart", NoRestartZone.class);
	
	// Misc
	private static final String ENTER_ZONE_PATTERN = "30-50 */2 * * *";
	private static final String KUKA_RESPAWN_PATTERN = "50 */2 * * *";
	private static final String KUKA_DESPAWN_PATTERN = "0 */1 * * *";
	private static final String JISRA_DESPAWN_PATTERN = "30 */1 * * *";
	private final SchedulingPattern _enterZonePattern;
	private final SchedulingPattern _respawnKukaPattern;
	private final SchedulingPattern _despawnKukaPattern;
	private final SchedulingPattern _despawnJisraPattern;
	
	/**
	 * Initializes the {@code Kuka} script.<br>
	 * Sets up event IDs and scheduling patterns.<br>
	 * Starts background threads for spawning and despawning NPCs.
	 */
	private Kuka()
	{
		addFirstTalkId(KHAMIN);
		addEnterZoneId(ZONE.getId());
		
		// addAttackId(JISRA);
		addKillId(KUKA, JISRA);
		
		_enterZonePattern = new SchedulingPattern(ENTER_ZONE_PATTERN);
		_respawnKukaPattern = new SchedulingPattern(KUKA_RESPAWN_PATTERN);
		_despawnKukaPattern = new SchedulingPattern(KUKA_DESPAWN_PATTERN);
		_despawnJisraPattern = new SchedulingPattern(JISRA_DESPAWN_PATTERN);
		
		ThreadPool.scheduleAtFixedRate(() -> onSpawn(KUKA, KUKA_LOC, _respawnKukaPattern), _respawnKukaPattern.getDelayToNextFromNow(), 1000 * 60 * 60 * 2);
		ThreadPool.scheduleAtFixedRate(() -> onDespawn(KUKA), _despawnKukaPattern.getDelayToNextFromNow(), 1000 * 60 * 60 * 2);
		ThreadPool.scheduleAtFixedRate(() -> onDespawn(JISRA), _despawnJisraPattern.getDelayToNextFromNow(), 1000 * 60 * 60 * 2);
	}
	
	/**
	 * Handles specific events triggered by the {@code Kuka} script.<br>
	 * It checks for a teleport request and moves the player if allowed.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return A string representing the result or a message ID, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ("teleport".equals(event))
		{
			if (canMoveToZone(player))
			{
				player.teleToLocation(TELEPORT_START_LOC);
				return null;
			}
			
			return "34173-2.html";
		}
		
		return event;
	}
	
	// Overrides the attack method for an NPC when hit by a player.
	// {
	// // TODO: Jisra casting self buff.
	// return super.onAttack(npc, attacker, damage, isSummon);
	// }
	
	/**
	 * Handles the logic that occurs when an {@code Npc} is killed.<br>
	 * This method triggers specific rewards or events based on which NPC died.<br>
	 * It handles special interactions for both Kuka and Jisra NPCs.
	 * @param npc The {@code Npc} instance that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates whether the kill occurred via a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getTemplate().getId();
		if (npcId == KUKA)
		{
			npc.broadcastPacket(new ExShowScreenMessage(NpcStringId.S1_ONLY_YOU_CAN_CHALLENGE_JISRA, 2, 5000, true, killer.getName()));
			killer.getEffectList().add(new BuffInfo(npc, killer, SkillData.getInstance().getSkill(PROOF_OF_COURAGE, 1), false, null, null));
			
			for (Creature creature : ZONE.getCharactersInside())
			{
				if (creature.isPlayer() && !creature.getEffectList().isAffectedBySkill(PROOF_OF_COURAGE))
				{
					creature.teleToLocation(TELEPORT_OUT_LOC);
				}
			}
			
			final Npc jisra = onSpawn(JISRA, JISRA_LOC, null);
			addAttackPlayerDesire(jisra, killer);
		}
		else if (npcId == JISRA)
		{
			final Npc jisra = DatabaseSpawnManager.getInstance().getNpc(JISRA);
			DatabaseSpawnManager.getInstance().deleteSpawn(jisra.getSpawn(), true);
			jisra.deleteMe();
		}
	}
	
	/**
	 * Handles logic when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * This method checks if a player is allowed to enter the zone.<br>
	 * If they are not permitted, they are teleported out and receive a message.
	 * @param creature The {@code Creature} entering the zone.
	 * @param zone The type of the {@code ZoneType} being entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer() && !canMoveToZone((Player) creature))
		{
			creature.teleToLocation(TELEPORT_OUT_LOC);
			creature.sendMessage("Nobody can go through the secret pathway now.");
		}
	}
	
	/**
	 * Handles the logic when a boss despawns.<br>
	 * This method removes all active monsters associated with the given {@code bossId}.<br>
	 * It deletes the spawn data from the database and removes the NPCs from the world.
	 * @param bossId The unique identifier of the boss to despawn.
	 */
	private void onDespawn(int bossId)
	{
		for (Spawn spawn : SpawnTable.getInstance().getSpawns(bossId))
		{
			for (Npc monster : spawn.getSpawnedNpcs())
			{
				if (!monster.isDead())
				{
					DatabaseSpawnManager.getInstance().deleteSpawn(spawn, true);
					monster.deleteMe();
				}
			}
		}
	}
	
	/**
	 * Handles the creation of a new {@code Npc} instance.<br>
	 * It retrieves the template using the provided ID and registers it in the database.
	 * @param id The unique identifier for the {@code NpcTemplate}.
	 * @param location The world coordinates where the NPC will appear.
	 * @param respawnPattern The pattern used to determine when the NPC should reappear.
	 * @return The newly created {@code Npc} object, or {@code null} if the spawn failed.
	 */
	private Npc onSpawn(int id, Location location, SchedulingPattern respawnPattern)
	{
		final NpcTemplate template = NpcData.getInstance().getTemplate(id);
		try
		{
			if (template != null)
			{
				final Spawn spawn = new Spawn(template);
				spawn.setXYZ(location);
				spawn.setRespawnPattern(respawnPattern);
				return DatabaseSpawnManager.getInstance().addNewSpawn(spawn, false);
			}
		}
		catch (Exception e)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Caused an exception " + e.getMessage());
		}
		
		return null;
	}
	
	/**
	 * Checks if the NPC is currently active.<br>
	 * It returns {@code true} if the status is {@code ALIVE} or {@code COMBAT}.<br>
	 * Otherwise, it returns {@code false}.
	 * @param npc The unique identifier of the NPC to check.
	 * @return {@code true} if the NPC is alive or in combat, {@code false} otherwise.
	 */
	private boolean isAlive(int npc)
	{
		final RaidBossStatus status = DatabaseSpawnManager.getInstance().getStatus(npc);
		return (status == RaidBossStatus.ALIVE) || (status == RaidBossStatus.COMBAT);
	}
	
	/**
	 * Checks if the {@code Player} is allowed to enter a specific zone.<br>
	 * This logic considers the current time, boss status, and active buffs.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if the movement is permitted, {@code false} otherwise.
	 */
	private boolean canMoveToZone(Player player)
	{
		return _enterZonePattern.match(System.currentTimeMillis()) || isAlive(KUKA) || player.getEffectList().isAffectedBySkill(PROOF_OF_COURAGE);
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method determines which HTML file to display based on the NPC's ID.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the path to the HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the main entry point for the {@code Kuka} class.<br>
	 * It initializes a new instance of the {@code Kuka} script.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Kuka();
	}
}
