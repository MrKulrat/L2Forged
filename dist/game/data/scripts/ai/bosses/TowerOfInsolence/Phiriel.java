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
package ai.bosses.TowerOfInsolence;

import org.l2jmobius.commons.time.SchedulingPattern;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence behavior for the boss {@code Phiriel}.<br>
 * It handles the specific combat logic and actions for this encounter in the Tower of Insolence.
 * @author gugaf
 */
public class Phiriel extends Script
{
	// NPC
	private static final int PHIRIEL = 29210;
	
	// Location
	private static final Location PHIRIEL_LOC = new Location(115213, 16623, 10080);
	
	// Misc
	private static final String PHIRIEL_RESPAWN_PATTERN = "30 22 * * 4";
	private SchedulingPattern _respawnPattern = null;
	
	/**
	 * Initializes the {@code Phiriel} script.<br>
	 * This constructor sets up the NPC ID and respawn patterns.<br>
	 * It also schedules the initial spawn or quest timer.
	 */
	public Phiriel()
	{
		addKillId(PHIRIEL);
		
		_respawnPattern = new SchedulingPattern(PHIRIEL_RESPAWN_PATTERN);
		
		final long nextRespawnTime = getNextRespawnTime();
		if (nextRespawnTime > 0)
		{
			startQuestTimer("respawn_phiriel", nextRespawnTime, null, null);
		}
		else
		{
			addSpawn(PHIRIEL, PHIRIEL_LOC, false, getDespawnTime());
		}
	}
	
	/**
	 * Handles specific events for the {@code Phiriel} boss.<br>
	 * It checks if the {@code event} matches a respawn command.<br>
	 * If matched, it triggers the spawn logic.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("respawn_phiriel"))
		{
			addSpawn(PHIRIEL, PHIRIEL_LOC, false, getDespawnTime());
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for respawning the boss after death.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill occurred during a summon event.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final long nextRespawnTime = getNextRespawnTime();
		if (nextRespawnTime > 0)
		{
			startQuestTimer("respawn_phiriel", nextRespawnTime, null, null);
		}
		else
		{
			addSpawn(PHIRIEL, PHIRIEL_LOC, false, getDespawnTime());
		}
	}
	
	/**
	 * Calculates the time remaining until this entity despawns.<br>
	 * It uses the {@code _respawnPattern} to determine the next available slot.<br>
	 * The result is adjusted to be one minute shorter than the actual respawn time.
	 * @return the number of milliseconds until the entity should despawn.
	 */
	private long getDespawnTime()
	{
		final long currentTime = System.currentTimeMillis();
		return _respawnPattern.next(currentTime) - currentTime - 60000 /* 1 minute less */;
	}
	
	/**
	 * Calculates the time remaining until the next respawn.<br>
	 * It uses the {@code _respawnPattern} to determine the delay.<br>
	 * The result is based on the current system time.
	 * @return The number of milliseconds until the next respawn occurs.
	 */
	private long getNextRespawnTime()
	{
		final long currentTime = System.currentTimeMillis();
		return _respawnPattern.next(currentTime) - currentTime;
	}
	
	/**
	 * This is the main entry point for the {@code Phiriel} class.<br>
	 * It initializes a new instance of {@code Phiriel}.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Phiriel();
	}
}
