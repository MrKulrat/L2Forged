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
package ai.bosses.Ferion;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.time.SchedulingPattern;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.entity.World;

/**
 * Manages the weekly Friday 22:00 Celestial Emperor Ferion encounter in Celestial Tower.
 * @author L2jMobius
 */
public class Ferion extends Script
{
	private static final int FERION = 29240;
	private static final int PRAETORIAN_MELEE = 29241;
	private static final int PRAETORIAN_ARCHER = 29242;
	
	private static final Location BOSS_SPAWN_LOC = new Location(147660, 46703, -14173, 16384);
	private static final Location[] PRAETORIAN_LOCS =
	{
		new Location(147440, 46520, -14173, 16384),
		new Location(147880, 46520, -14173, 16384),
		new Location(147440, 46880, -14173, 16384),
		new Location(147880, 46880, -14173, 16384),
	};
	
	private static final SchedulingPattern FRIDAY_2200 = new SchedulingPattern("0 22 * * 5");
	private static final long ACTIVE_DURATION_MS = 7200000L; // 2 hours.
	
	private final List<Npc> _spawnedNpcs = new CopyOnWriteArrayList<>();
	private ScheduledFuture<?> _despawnTask;
	
	private Ferion()
	{
		addKillId(FERION);
		scheduleNextSpawn();
	}
	
	private void scheduleNextSpawn()
	{
		ThreadPool.schedule(this::spawnBoss, FRIDAY_2200.nextFromNow());
	}
	
	private synchronized void spawnBoss()
	{
		cleanupSpawns();
		
		final Npc boss = addSpawn(FERION, BOSS_SPAWN_LOC, false, 0);
		if (boss != null)
		{
			_spawnedNpcs.add(boss);
		}
		
		for (int i = 0; i < PRAETORIAN_LOCS.length; i++)
		{
			final int guardId = ((i % 2) == 0) ? PRAETORIAN_MELEE : PRAETORIAN_ARCHER;
			final Npc guard = addSpawn(guardId, PRAETORIAN_LOCS[i], false, 0);
			if (guard != null)
			{
				_spawnedNpcs.add(guard);
			}
		}
		
		World.broadcastToAllOnlinePlayers("Ferion and his Praetorians have appeared in the Celestial Tower!", false);
		_despawnTask = ThreadPool.schedule(this::despawnBoss, ACTIVE_DURATION_MS);
		scheduleNextSpawn();
	}
	
	private synchronized void despawnBoss()
	{
		cleanupSpawns();
	}
	
	private void cleanupSpawns()
	{
		if (_despawnTask != null)
		{
			_despawnTask.cancel(false);
			_despawnTask = null;
		}
		for (Npc npc : _spawnedNpcs)
		{
			if ((npc != null) && !npc.isDead())
			{
				npc.deleteMe();
			}
		}
		_spawnedNpcs.clear();
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.getId() == FERION)
		{
			World.broadcastToAllOnlinePlayers("Celestial Emperor Ferion has been defeated!", false);
		}
	}
	
	public static void main(String[] args)
	{
		new Ferion();
	}
}
