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
 * This class defines the artificial intelligence behavior for the boss {@code Juriel}.<br>
 * It handles the specific combat logic and patterns used by this NPC in the Tower of Insolence.
 * @author gugaf
 */
public class Juriel extends Script
{
	// NPC
	private static final int JURIEL = 29209;
	
	// Location
	private static final Location JURIEL_LOC = new Location(115213, 16623, 10080);
	
	// Misc
	private static final String JURIEL_RESPAWN_PATTERN = "30 22 * * 3";
	private SchedulingPattern _respawnPattern = null;
	
	/**
	 * Initializes the {@code Juriel} script.<br>
	 * This constructor sets up the kill ID and respawn pattern.<br>
	 * It also schedules the initial spawn or quest timer.
	 */
	public Juriel()
	{
		addKillId(JURIEL);
		
		_respawnPattern = new SchedulingPattern(JURIEL_RESPAWN_PATTERN);
		
		final long nextRespawnTime = getNextRespawnTime();
		if (nextRespawnTime > 0)
		{
			startQuestTimer("respawn_juriel", nextRespawnTime, null, null);
		}
		else
		{
			addSpawn(JURIEL, JURIEL_LOC, false, getDespawnTime());
		}
	}
	
	/**
	 * Handles specific events for the {@code Juriel} boss.<br>
	 * This method checks if the {@code event} is a respawn trigger.<br>
	 * It calls the parent {@code onEvent} method to finish processing.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return The result of the parent {@code onEvent} method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("respawn_juriel"))
		{
			addSpawn(JURIEL, JURIEL_LOC, false, getDespawnTime());
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for respawning the boss.<br>
	 * It checks if a quest timer should start or if a new spawn should be added.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final long nextRespawnTime = getNextRespawnTime();
		if (nextRespawnTime > 0)
		{
			startQuestTimer("respawn_juriel", nextRespawnTime, null, null);
		}
		else
		{
			addSpawn(JURIEL, JURIEL_LOC, false, getDespawnTime());
		}
	}
	
	/**
	 * Calculates the time remaining until the next despawn event.<br>
	 * It subtracts {@code 60000} milliseconds from the scheduled respawn time.
	 * @return The number of milliseconds until the entity despawns.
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
	 * This is the entry point for the {@code Juriel} class.<br>
	 * It initializes a new instance of the {@code Juriel} object.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Juriel();
	}
}
