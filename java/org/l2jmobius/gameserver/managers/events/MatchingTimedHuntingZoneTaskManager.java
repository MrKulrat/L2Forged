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
package org.l2jmobius.gameserver.managers.events;

import java.time.Duration;
import java.time.LocalTime;
import java.util.logging.Logger;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.custom.InstanceSchedulesConfig;
import org.l2jmobius.gameserver.data.holders.TimedHuntingZoneHolder;
import org.l2jmobius.gameserver.data.xml.TimedHuntingZoneData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.serverpackets.huntingzones.ExMatchingInZoneNotifyHudInfo;

/**
 * This task manager handles the broadcasting of global notifications for matching {@code TimedHuntingZone} instances.<br>
 * It ensures that players are notified when specific zones, such as Mafia's Secret Hideout, become active.
 * @author Galagard
 */
public class MatchingTimedHuntingZoneTaskManager
{
	private static final Logger LOGGER = Logger.getLogger(MatchingTimedHuntingZoneTaskManager.class.getName());
	
	/**
	 * Initializes the task manager for matching Timed Hunting Zones.<br>
	 * This constructor calls the {@code init()} method to set up internal components.
	 */
	protected MatchingTimedHuntingZoneTaskManager()
	{
		init();
	}
	
	/**
	 * Initializes the hunting zone tasks.<br>
	 * This method iterates through all zones provided by {@code TimedHuntingZoneData}.<br>
	 * It schedules events for every zone where {@code isMatchingZone()} returns {@code true}.
	 */
	private void init()
	{
		for (TimedHuntingZoneHolder zone : TimedHuntingZoneData.getInstance().getAllHuntingZones())
		{
			if (zone.isMatchingZone())
			{
				scheduleNextEvent(zone);
			}
		}
	}
	
	/**
	 * Schedules the next state change for a specific hunting zone.<br>
	 * It calculates the time until the next event and uses {@code ThreadPool} to trigger it.<br>
	 * This method calls itself recursively to keep the cycle running.
	 * @param zone The {@code TimedHuntingZoneHolder} object representing the zone to schedule.
	 */
	private void scheduleNextEvent(TimedHuntingZoneHolder zone)
	{
		if (InstanceSchedulesConfig.isMatchingZoneContinuousOpen(zone.getZoneId()))
		{
			ThreadPool.schedule(() -> scheduleNextEvent(zone), 60_000);
			return;
		}
		
		final LocalTime now = LocalTime.now();
		final LocalTime start = zone.getStartTime();
		final LocalTime end = start.plusMinutes(5); // 5 minutes registration window.
		
		final boolean isOpen = zone.isMatchingZoneOpen();
		long delayToNextState;
		
		if (isOpen)
		{
			// It is currently open, schedule for when the 5 minute registration ends.
			delayToNextState = calculateDelay(now, end);
		}
		else
		{
			// It is currently closed, schedule for when it starts.
			delayToNextState = calculateDelay(now, start);
		}
		
		ThreadPool.schedule(() ->
		{
			broadcastState(zone, !isOpen); // Toggle state.
			scheduleNextEvent(zone); // Recursively schedule next.
		}, Math.max(delayToNextState, 1000L));
	}
	
	/**
	 * Calculates the time difference between two {@code LocalTime} objects.<br>
	 * It returns the duration in milliseconds.<br>
	 * If the target time has already passed, it adds one day to the result.
	 * @param now The current time.
	 * @param target The desired target time.
	 * @return The delay in milliseconds as a {@code long}.
	 */
	private long calculateDelay(LocalTime now, LocalTime target)
	{
		long delay = Duration.between(now, target).toMillis();
		if (delay <= 0)
		{
			delay += Duration.ofDays(1).toMillis(); // Next day if target is already passed.
		}
		return delay;
	}
	
	/**
	 * Sends a notification packet to all players regarding the status of a hunting zone.<br>
	 * This method updates the HUD information based on whether the zone is active or inactive.
	 * @param zone The {@code TimedHuntingZoneHolder} object containing the zone details.
	 * @param state A boolean indicating if the zone is currently open ({@code true}) or closed ({@code false}).
	 */
	private void broadcastState(TimedHuntingZoneHolder zone, boolean state)
	{
		final ExMatchingInZoneNotifyHudInfo packet = state ? buildHudInfoPacket(zone, state) : new ExMatchingInZoneNotifyHudInfo(zone.getZoneId(), 0, 0, 1);
		
		// Broadcast globally to all players.
		World.getPlayers().forEach(p -> p.sendPacket(packet));
		
		LOGGER.info("MatchingTimedHuntingZoneTaskManager: Zone " + zone.getZoneName() + " (" + zone.getZoneId() + ") HUD is now " + (state ? "OPEN" : "CLOSED") + ".");
	}
	
	/**
	 * Sends HUD information to a specific player.<br>
	 * This method checks all hunting zones for active matching status.<br>
	 * If a zone is open and matching, it sends the corresponding packet.
	 * @param player The {@code Player} who will receive the HUD info.
	 */
	public void sendHudInfo(Player player)
	{
		for (TimedHuntingZoneHolder zone : TimedHuntingZoneData.getInstance().getAllHuntingZones())
		{
			if (zone.isMatchingZone() && zone.isMatchingZoneOpen())
			{
				player.sendPacket(buildHudInfoPacket(zone, true));
			}
		}
	}
	
	/**
	 * Creates a HUD information packet for a specific hunting zone.<br>
	 * This method calculates the remaining time and current state.
	 * @param zone The {@code TimedHuntingZoneHolder} containing zone data.
	 * @param state A boolean indicating if the zone is currently open.
	 * @return An {@code ExMatchingInZoneNotifyHudInfo} packet object.
	 */
	private ExMatchingInZoneNotifyHudInfo buildHudInfoPacket(TimedHuntingZoneHolder zone, boolean state)
	{
		final int nState = state ? 1 : 2; // 1 = OPEN, 2 = CLOSED (Hide HUD)
		final int nowTime = (int) (System.currentTimeMillis() / 1000);
		
		// Time left is the diff between now and the end of the registration or end of day.
		final long timeLeftMillis;
		if (InstanceSchedulesConfig.isMatchingZoneContinuousOpen(zone.getZoneId()))
		{
			timeLeftMillis = Math.max(1000L, InstanceSchedulesConfig.getNextDailyResetMillis() - System.currentTimeMillis());
		}
		else
		{
			final LocalTime end = zone.getStartTime().plusMinutes(5);
			timeLeftMillis = calculateDelay(LocalTime.now(), end);
		}
		
		// If it's closing (state == false), time left is 0.
		final int timeLeft = state ? (int) (timeLeftMillis / 1000) : 0;
		
		return new ExMatchingInZoneNotifyHudInfo(zone.getZoneId(), nState, nowTime, timeLeft);
	}
	
	/**
	 * Retrieves the singleton instance of the {@code MatchingTimedHuntingZoneTaskManager}.<br>
	 * Use this method to access the manager that handles global notifications for timed hunting zones.
	 * @return The single instance of {@code MatchingTimedHuntingZoneTaskManager}.
	 */
	public static MatchingTimedHuntingZoneTaskManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final MatchingTimedHuntingZoneTaskManager INSTANCE = new MatchingTimedHuntingZoneTaskManager();
	}
}
