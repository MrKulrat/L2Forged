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
package ai.areas.DragonValley;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Collection;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.SpawnData;
import org.l2jmobius.gameserver.entity.spawns.SpawnTemplate;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles the spawning of monsters in {@code DragonValley} specifically for Saturday events.<br>
 * This script manages the timing and logic for these periodic spawns.
 */
public class DragonValleySaturdaySpawn extends Script
{
	private boolean _isScheduling = false;
	
	/**
	 * This is the private constructor for {@code DragonValleySaturdaySpawn}.<br>
	 * It initializes the script and starts the spawn scheduling process.<br>
	 * The method calls {@code scheduleDragonValleySpawns()} to begin execution.
	 */
	private DragonValleySaturdaySpawn()
	{
		scheduleDragonValleySpawns();
	}
	
	/**
	 * Updates the dragon spawns in Dragon Valley.<br>
	 * This method clears existing dragons and sets new ones based on the provided flag.
	 * @param spawnDragons Set to {@code true} to spawn Antharas, or {@code false} to spawn non-Antharas dragons.
	 */
	private void changeDragonValleySpawns(boolean spawnDragons)
	{
		final Collection<SpawnTemplate> spawns = SpawnData.getInstance().getSpawns();
		spawns.stream().filter(spawnTemplate -> (spawnTemplate.getName() != null) && spawnTemplate.getName().equals("Dragon Valley No Antharas")).forEach(spawnTemplate -> spawnTemplate.getGroups().forEach(holder -> holder.despawnAll()));
		spawns.stream().filter(spawnTemplate -> (spawnTemplate.getName() != null) && spawnTemplate.getName().equals("Dragon Valley Antharas")).forEach(spawnTemplate -> spawnTemplate.getGroups().forEach(holder -> holder.despawnAll()));
		if (spawnDragons)
		{
			spawns.stream().filter(spawnTemplate -> (spawnTemplate.getName() != null) && spawnTemplate.getName().equals("Dragon Valley Antharas")).forEach(spawnTemplate -> spawnTemplate.getGroups().forEach(holder -> holder.spawnAll()));
		}
		else
		{
			spawns.stream().filter(spawnTemplate -> (spawnTemplate.getName() != null) && spawnTemplate.getName().equals("Dragon Valley No Antharas")).forEach(spawnTemplate -> spawnTemplate.getGroups().forEach(holder -> holder.spawnAll()));
		}
	}
	
	/**
	 * This method manages the timing for dragon spawns in Dragon Valley.<br>
	 * It checks if today is Saturday to determine when to activate the spawns.<br>
	 * It uses {@code ThreadPool} to schedule a recurring task for the next cycle.
	 */
	private void scheduleDragonValleySpawns()
	{
		if (_isScheduling)
		{
			return;
		}
		
		_isScheduling = true;
		
		final long currentMillis = System.currentTimeMillis();
		final Calendar saturday = Calendar.getInstance();
		saturday.set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY);
		saturday.set(Calendar.HOUR_OF_DAY, 0);
		saturday.set(Calendar.MINUTE, 0);
		saturday.set(Calendar.SECOND, 0);
		saturday.set(Calendar.MILLISECOND, 0);
		
		final Calendar today = Calendar.getInstance();
		final long saturdayMillis = saturday.getTimeInMillis();
		if ((saturdayMillis <= System.currentTimeMillis()) && (today.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY)) // Is Saturday (and not Sunday).
		{
			changeDragonValleySpawns(true);
			
			final LocalDateTime start = LocalDateTime.now();
			final LocalDateTime end = start.plusDays(1).truncatedTo(ChronoUnit.DAYS);
			final long millis = Duration.between(start, end).toMillis() + 10000; // Sunday +10 sec to make sure it does not happen at 23:59 saturday.
			ThreadPool.schedule(() ->
			{
				scheduleDragonValleySpawns();
				_isScheduling = false;
			}, millis);
		}
		else // Not saturday.
		{
			changeDragonValleySpawns(false);
			ThreadPool.schedule(() ->
			{
				scheduleDragonValleySpawns();
				_isScheduling = false;
			}, Math.max(0, (saturdayMillis - currentMillis) + 10000)); // Time remaining till saturday (10s delay just in case?).
		}
	}
	
	/**
	 * This is the entry point for the {@code DragonValleySaturdaySpawn} class.<br>
	 * It initializes a new instance of the script to start the spawning process.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new DragonValleySaturdaySpawn();
	}
}
