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
 * This class defines the artificial intelligence behavior for the boss {@code Galaxia}.<br>
 * It handles the specific combat logic and patterns used within the Tower of Insolence.<br>
 * It extends the base {@code Script} class to manage NPC actions.
 * @author gugaf
 */
public class Galaxia extends Script
{
	// NPC
	private static final int GALAXIA = 29208;
	
	// Location
	private static final Location GALAXIA_LOC = new Location(115213, 16623, 10080);
	
	// Misc
	private static final String GALAXIA_RESPAWN_PATTERN = "30 22 * * 2";
	private SchedulingPattern _respawnPattern = null;
	
	/**
	 * Initializes the {@code Galaxia} script.<br>
	 * This constructor registers the kill ID and sets up the respawn pattern.<br>
	 * It also determines whether to start a quest timer or add a new spawn.
	 */
	public Galaxia()
	{
		addKillId(GALAXIA);
		
		_respawnPattern = new SchedulingPattern(GALAXIA_RESPAWN_PATTERN);
		
		final long nextRespawnTime = getNextRespawnTime();
		if (nextRespawnTime > 0)
		{
			startQuestTimer("respawn_galaxia", nextRespawnTime, null, null);
		}
		else
		{
			addSpawn(GALAXIA, GALAXIA_LOC, false, getDespawnTime());
		}
	}
	
	/**
	 * Handles specific events for the {@code Galaxia} boss.<br>
	 * It checks if the {@code event} matches a respawn command.<br>
	 * If matched, it triggers the spawn logic.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("respawn_galaxia"))
		{
			addSpawn(GALAXIA, GALAXIA_LOC, false, getDespawnTime());
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the respawn logic for the boss.<br>
	 * It checks if a quest timer should start or if a new spawn should be added.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates whether the kill was caused by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final long nextRespawnTime = getNextRespawnTime();
		if (nextRespawnTime > 0)
		{
			startQuestTimer("respawn_galaxia", nextRespawnTime, null, null);
		}
		else
		{
			addSpawn(GALAXIA, GALAXIA_LOC, false, getDespawnTime());
		}
	}
	
	/**
	 * Calculates the time remaining until the next despawn event.<br>
	 * It subtracts {@code 60000} milliseconds from the scheduled respawn time.
	 * @return The number of milliseconds until the entity should despawn.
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
	 * This is the entry point for the {@code Galaxia} class.<br>
	 * It initializes a new instance of the {@code Galaxia} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Galaxia();
	}
}
