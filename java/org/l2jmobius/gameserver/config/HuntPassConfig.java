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
package org.l2jmobius.gameserver.config;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Logger;

import org.l2jmobius.commons.util.ConfigReader;

/**
 * This class handles the loading of all hunt pass related configurations.<br>
 * It provides access to settings used by the {@code HuntPass} system.
 * @author Mobius
 */
public class HuntPassConfig
{
	private static final Logger LOGGER = Logger.getLogger(HuntPassConfig.class.getName());
	private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	
	// File
	private static final String HUNT_PASS_CONFIG_FILE = "./config/HuntPass.ini";
	
	// Constants
	public static boolean ENABLE_HUNT_PASS;
	public static int HUNT_PASS_SEASON_ID;
	public static int HUNT_PASS_PREMIUM_ITEM_ID;
	public static int HUNT_PASS_PLUS_ITEM_COUNT;
	public static int HUNT_PASS_PREMIUM_ITEM_COUNT;
	public static int HUNT_PASS_POINTS_FOR_STEP;
	public static int HUNT_PASS_WEEKLY_POINT_MAX;
	public static int HUNT_PASS_PERIOD;
	
	// Burning Event
	public static boolean HUNT_PASS_BURNING_ENABLE;
	public static int HUNT_PASS_BURNING_BEGIN;
	public static int HUNT_PASS_BURNING_END;
	public static final Set<DayOfWeek> HUNT_PASS_BURNING_DAYS = EnumSet.noneOf(DayOfWeek.class);
	
	// Loop Reward
	public static int HUNT_PASS_LOOP_REWARD_ITEM_ID;
	public static long HUNT_PASS_LOOP_REWARD_ITEM_COUNT;
	public static int HUNT_PASS_LOOP_REWARD_POINTS;
	
	// Mission Points
	public static int HUNT_PASS_POINTS_PER_KILL;
	public static int HUNT_PASS_POINTS_PER_TIMED_ZONE_KILL;
	public static int HUNT_PASS_POINTS_TRANSCENDENT_INSTANCE;
	public static int HUNT_PASS_POINTS_TRAINING_ZONE;
	public static int HUNT_PASS_POINTS_DAILY_MISSION;
	public static final Set<Integer> HUNT_PASS_TRANSCENDENT_INSTANCE_IDS = new HashSet<>();
	public static int HUNT_PASS_TRAINING_ZONE_INSTANCE_ID;
	
	/**
	 * Loads the hunt pass configuration from the file.<br>
	 * This method populates all static fields in {@code HuntPassConfig}.<br>
	 * It uses default values if specific keys are missing.
	 */
	public static void load()
	{
		final ConfigReader config = new ConfigReader(HUNT_PASS_CONFIG_FILE);
		ENABLE_HUNT_PASS = config.getBoolean("EnabledHuntPass", true);
		HUNT_PASS_SEASON_ID = config.getInt("SeasonId", 1);
		HUNT_PASS_PREMIUM_ITEM_ID = config.getInt("PremiumItemId", 60309);
		HUNT_PASS_PREMIUM_ITEM_COUNT = config.getInt("PremiumItemCount", 1);
		HUNT_PASS_PLUS_ITEM_COUNT = config.getInt("PlusItemCount", HUNT_PASS_PREMIUM_ITEM_COUNT);
		HUNT_PASS_POINTS_FOR_STEP = Math.max(1, config.getInt("PointsForStep", 300000));
		HUNT_PASS_WEEKLY_POINT_MAX = Math.max(1, config.getInt("WeeklyPointMax", 10000));
		HUNT_PASS_PERIOD = Math.max(1, config.getInt("DayOfMonth", 1));
		
		HUNT_PASS_BURNING_ENABLE = config.getBoolean("BurningEnable", false);
		HUNT_PASS_BURNING_BEGIN = parseTimestampSeconds(config.getString("BurningBegin", ""));
		HUNT_PASS_BURNING_END = parseTimestampSeconds(config.getString("BurningEnd", ""));
		HUNT_PASS_BURNING_DAYS.clear();
		final String daysRaw = config.getString("BurningDaysOfWeek", "");
		if (!daysRaw.isBlank())
		{
			for (String token : daysRaw.split(","))
			{
				final String trimmed = token.trim().toUpperCase(Locale.ENGLISH);
				if (!trimmed.isEmpty())
				{
					try
					{
						HUNT_PASS_BURNING_DAYS.add(DayOfWeek.valueOf(trimmed));
					}
					catch (IllegalArgumentException e)
					{
						LOGGER.warning("HuntPassConfig: Invalid BurningDaysOfWeek value '" + token + "'.");
					}
				}
			}
		}
		
		HUNT_PASS_LOOP_REWARD_ITEM_ID = config.getInt("LoopRewardItemId", 60378);
		HUNT_PASS_LOOP_REWARD_ITEM_COUNT = Math.max(1L, config.getLong("LoopRewardItemCount", 1L));
		HUNT_PASS_LOOP_REWARD_POINTS = Math.max(1, config.getInt("LoopRewardPoints", HUNT_PASS_POINTS_FOR_STEP));
		
		HUNT_PASS_POINTS_PER_KILL = Math.max(0, config.getInt("PointsPerKill", 1));
		HUNT_PASS_POINTS_PER_TIMED_ZONE_KILL = Math.max(0, config.getInt("PointsPerTimedZoneKill", 2));
		HUNT_PASS_POINTS_TRANSCENDENT_INSTANCE = Math.max(0, config.getInt("PointsTranscendentInstance", 100));
		HUNT_PASS_POINTS_TRAINING_ZONE = Math.max(0, config.getInt("PointsTrainingZone", 100));
		HUNT_PASS_POINTS_DAILY_MISSION = Math.max(0, config.getInt("PointsDailyMission", 70));
		
		HUNT_PASS_TRANSCENDENT_INSTANCE_IDS.clear();
		final String instanceIdsRaw = config.getString("TranscendentInstanceIds", "293,298,299,300,305,306,317,327,356,357,358,359");
		if (!instanceIdsRaw.isBlank())
		{
			for (String token : instanceIdsRaw.split(","))
			{
				final String trimmed = token.trim();
				if (!trimmed.isEmpty())
				{
					try
					{
						HUNT_PASS_TRANSCENDENT_INSTANCE_IDS.add(Integer.parseInt(trimmed));
					}
					catch (NumberFormatException e)
					{
						LOGGER.warning("HuntPassConfig: Invalid TranscendentInstanceIds value '" + token + "'.");
					}
				}
			}
		}
		
		HUNT_PASS_TRAINING_ZONE_INSTANCE_ID = config.getInt("TrainingZoneInstanceId", 228);
	}
	
	/**
	 * Resolves the active or upcoming Burning period window {@code [beginEpochSec, endEpochSec]}.
	 * @return A two-element array {@code {beginSec, endSec}}, or {@code {0, 0}} when disabled.
	 */
	public static int[] getBurningWindowSeconds()
	{
		if (!HUNT_PASS_BURNING_ENABLE)
		{
			return new int[]
			{
				0,
				0
			};
		}
		
		if ((HUNT_PASS_BURNING_BEGIN > 0) && (HUNT_PASS_BURNING_END > HUNT_PASS_BURNING_BEGIN))
		{
			return new int[]
			{
				HUNT_PASS_BURNING_BEGIN,
				HUNT_PASS_BURNING_END
			};
		}
		
		if (HUNT_PASS_BURNING_DAYS.isEmpty())
		{
			return new int[]
			{
				0,
				0
			};
		}
		
		final ZoneId zone = ZoneId.systemDefault();
		final LocalDate today = LocalDate.now(zone);
		LocalDate startDate = null;
		LocalDate endDate = null;
		
		if (HUNT_PASS_BURNING_DAYS.contains(today.getDayOfWeek()))
		{
			startDate = today;
			for (int i = 0; i < 6; i++)
			{
				final LocalDate prev = startDate.minusDays(1);
				if (!HUNT_PASS_BURNING_DAYS.contains(prev.getDayOfWeek()))
				{
					break;
				}
				startDate = prev;
			}
			endDate = today;
			for (int i = 0; i < 6; i++)
			{
				final LocalDate next = endDate.plusDays(1);
				if (!HUNT_PASS_BURNING_DAYS.contains(next.getDayOfWeek()))
				{
					break;
				}
				endDate = next;
			}
		}
		else
		{
			for (int offset = 1; offset <= 7; offset++)
			{
				final LocalDate candidate = today.plusDays(offset);
				if (HUNT_PASS_BURNING_DAYS.contains(candidate.getDayOfWeek()))
				{
					startDate = candidate;
					endDate = candidate;
					for (int j = 0; j < 6; j++)
					{
						final LocalDate next = endDate.plusDays(1);
						if (!HUNT_PASS_BURNING_DAYS.contains(next.getDayOfWeek()))
						{
							break;
						}
						endDate = next;
					}
					break;
				}
			}
		}
		
		if ((startDate == null) || (endDate == null))
		{
			return new int[]
			{
				0,
				0
			};
		}
		
		final int beginSec = (int) startDate.atStartOfDay(zone).toEpochSecond();
		final int endSec = (int) endDate.plusDays(1).atStartOfDay(zone).toEpochSecond() - 1;
		return new int[]
		{
			beginSec,
			endSec
		};
	}
	
	/**
	 * Checks whether the Burning bonus (2x points & boosted weekly cap) is currently active.
	 * @return {@code true} if Burning is enabled and current server time falls within the Burning window.
	 */
	public static boolean isBurningActive()
	{
		if (!HUNT_PASS_BURNING_ENABLE)
		{
			return false;
		}
		
		final int[] window = getBurningWindowSeconds();
		if ((window[0] <= 0) || (window[1] <= window[0]))
		{
			return false;
		}
		
		final long nowSec = System.currentTimeMillis() / 1000L;
		return (nowSec >= window[0]) && (nowSec <= window[1]);
	}
	
	private static int parseTimestampSeconds(String value)
	{
		if ((value == null) || value.isBlank())
		{
			return 0;
		}
		
		final String trimmed = value.trim();
		try
		{
			return (int) Long.parseLong(trimmed);
		}
		catch (NumberFormatException ignored)
		{
			try
			{
				final LocalDateTime ldt = LocalDateTime.parse(trimmed, DATE_TIME_FORMATTER);
				return (int) ldt.atZone(ZoneId.systemDefault()).toEpochSecond();
			}
			catch (DateTimeParseException e)
			{
				LOGGER.warning("HuntPassConfig: Invalid date/timestamp '" + value + "'. Expected epoch seconds or yyyy-MM-dd HH:mm.");
				return 0;
			}
		}
	}
}
