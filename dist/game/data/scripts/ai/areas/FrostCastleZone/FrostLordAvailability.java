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
package ai.areas.FrostCastleZone;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.custom.InstanceSchedulesConfig;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;

/**
 * Manages the availability of the Frost Lord boss within the {@code FrostCastleZone}.<br>
 * It handles the logic for spawning and resetting the boss based on specific time intervals.
 * @author Serenitty
 */
public class FrostLordAvailability
{
	private static final Logger LOGGER = Logger.getLogger(FrostLordAvailability.class.getName());
	
	private static final int[] DAYS_OF_WEEK =
	{
		Calendar.TUESDAY,
		Calendar.THURSDAY
	};
	private static final int[] ACTIVATION_TIME =
	{
		18,
		0
	};
	private static final int[] DEACTIVATION_TIME =
	{
		11,
		59
	};
	
	/**
	 * Initializes the {@code FrostLordAvailability} class.<br>
	 * This constructor sets up the activation and deactivation schedules.<br>
	 * It configures when the Frost Lord event is active.
	 */
	public FrostLordAvailability()
	{
		syncAvailability(true);
		ThreadPool.scheduleAtFixedRate(() -> syncAvailability(false), TimeUnit.MINUTES.toMillis(1), TimeUnit.MINUTES.toMillis(1));
	}
	
	private void syncAvailability(boolean forceLog)
	{
		final boolean shouldBeOpen = InstanceSchedulesConfig.isTimedZoneOpenNow(18, isOfficialOpenNow());
		final boolean currentlyOpen = GlobalVariablesManager.getInstance().getBoolean("AvailableFrostLord", false);
		if (forceLog || (shouldBeOpen != currentlyOpen))
		{
			GlobalVariablesManager.getInstance().set("AvailableFrostLord", shouldBeOpen);
			LOGGER.info("Frost Lord " + (shouldBeOpen ? "enabled." : "disabled."));
		}
	}
	
	private boolean isOfficialOpenNow()
	{
		final java.util.Calendar now = java.util.Calendar.getInstance();
		final int day = now.get(java.util.Calendar.DAY_OF_WEEK);
		final int hour = now.get(java.util.Calendar.HOUR_OF_DAY);
		final int min = now.get(java.util.Calendar.MINUTE);
		final int curMin = (hour * 60) + min;
		final int startMin = (ACTIVATION_TIME[0] * 60) + ACTIVATION_TIME[1];
		final int endMin = (DEACTIVATION_TIME[0] * 60) + DEACTIVATION_TIME[1];
		for (int d : DAYS_OF_WEEK)
		{
			if ((d == day) && ((curMin >= startMin) || (curMin <= endMin)))
			{
				return true;
			}
		}
		return false;
	}
	
	/**
	 * This is the entry point for the {@code FrostLordAvailability} application.<br>
	 * It initializes and starts the availability logic.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new FrostLordAvailability();
	}
}
