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
package ai.areas.Hellbound;

import java.util.Calendar;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Manages the teleportation zones specifically for the {@code IvoryTower} area.<br>
 * This class handles the logic for moving players between designated points within this zone.
 * @author Mobius
 */
public class IvoryTowerTeleportZones extends Script
{
	private static final int HOURS_24 = 86400000;
	
	private static final ZoneType[] ZONES =
	{
		ZoneManager.getInstance().getZoneByName("hellbound_tp_1"),
		ZoneManager.getInstance().getZoneByName("hellbound_tp_2"),
		ZoneManager.getInstance().getZoneByName("hellbound_tp_3"),
		ZoneManager.getInstance().getZoneByName("hellbound_tp_4")
	};
	
	/**
	 * Initializes the teleport zones for the Ivory Tower.<br>
	 * This constructor sets up a recurring task to check the time and day.<br>
	 * It ensures that specific zones are enabled only on Saturdays between 10:00 and 22:00.
	 */
	private IvoryTowerTeleportZones()
	{
		final Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		
		// Current day check.
		if ((calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) && (calendar.get(Calendar.HOUR_OF_DAY) >= 10))
		{
			enableZones();
			calendar.add(Calendar.DAY_OF_WEEK, 7);
			calendar.set(Calendar.HOUR, 10);
			closeZones();
		}
		else
		{
			disableZones();
			calendar.add(Calendar.DAY_OF_WEEK, Calendar.SATURDAY - calendar.get(Calendar.DAY_OF_WEEK));
			calendar.set(Calendar.HOUR, 10);
		}
		
		// Schedule task to check if it is Saturday.
		ThreadPool.scheduleAtFixedRate(this::checkCondition, calendar.getTimeInMillis() - System.currentTimeMillis(), HOURS_24 * 7); // Check every week.
	}
	
	/**
	 * Checks if the current time is within the allowed window.<br>
	 * This method verifies if today is {@code Saturday}.<br>
	 * It also checks if the hour is between {@code 10} and {@code 22}.<br>
	 * If both conditions are met, it calls {@code enableZones} and {@code closeZones}.
	 */
	private void checkCondition()
	{
		final Calendar calendar = Calendar.getInstance();
		if ((calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) && (calendar.get(Calendar.HOUR_OF_DAY) >= 10))
		{
			enableZones();
			closeZones();
		}
	}
	
	/**
	 * Schedules the closure of specific zones.<br>
	 * This method sets a timer to call {@code disableZones}.<br>
	 * The task is scheduled for 22:00:00 based on the current system time.
	 */
	private void closeZones()
	{
		final Calendar calendar = Calendar.getInstance();
		calendar.add(Calendar.DAY_OF_WEEK, 1);
		calendar.set(Calendar.HOUR, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		ThreadPool.schedule(this::disableZones, calendar.getTimeInMillis() - System.currentTimeMillis());
	}
	
	/**
	 * Activates the teleport zones defined in {@code ZONES}.<br>
	 * It iterates through each name and sets its state to {@code true} via {@code ZoneManager}.
	 */
	private void enableZones()
	{
		for (ZoneType zone : ZONES)
		{
			if (zone != null)
			{
				zone.setEnabled(true);
			}
		}
	}
	
	/**
	 * Disables all teleport zones defined in the {@code ZONES} array.<br>
	 * It iterates through each name and sets its {@code ZoneType} status to {@code false}.<br>
	 * This method ensures that specific areas are no longer active.
	 */
	private void disableZones()
	{
		for (ZoneType zone : ZONES)
		{
			if (zone != null)
			{
				zone.setEnabled(false);
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code IvoryTowerTeleportZones} class.<br>
	 * It initializes a new instance of the script to start the zone logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new IvoryTowerTeleportZones();
	}
}
