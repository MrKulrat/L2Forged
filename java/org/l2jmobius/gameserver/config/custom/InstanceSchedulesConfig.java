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
package org.l2jmobius.gameserver.config.custom;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import org.l2jmobius.commons.util.ConfigReader;

/**
 * Configuration loader and schedule evaluator for custom instance and timed hunting zone availability.
 * @author L2jMobius
 */
public class InstanceSchedulesConfig
{
	private static final Logger LOGGER = Logger.getLogger(InstanceSchedulesConfig.class.getName());
	private static final String CONFIG_FILE = "./config/Custom/InstanceSchedules.ini";
	
	public enum ResetMode
	{
		TEMPLATE,
		DAILY,
		WEEKLY,
		NONE
	}
	
	public static class ScheduleRule
	{
		private final Set<DayOfWeek> _days;
		private final int _startMinute;
		private final int _endMinute;
		private final int _minutes;
		private final ResetMode _resetMode;
		
		public ScheduleRule(Set<DayOfWeek> days, int startMinute, int endMinute, int minutes, ResetMode resetMode)
		{
			_days = days;
			_startMinute = startMinute;
			_endMinute = endMinute;
			_minutes = minutes;
			_resetMode = resetMode;
		}
		
		public boolean isOpenNow()
		{
			return isTimeOpen(_days, _startMinute, _endMinute);
		}
		
		public int getMinutes()
		{
			return _minutes;
		}
		
		public ResetMode getResetMode()
		{
			return _resetMode;
		}
		
		public int getStartMinute()
		{
			return _startMinute;
		}
		
		public int getEndMinute()
		{
			return _endMinute;
		}
		
		public boolean isFullDayWindow()
		{
			return (_days.size() == 7) && (_startMinute == 0) && (_endMinute >= 1439);
		}
	}
	
	public static boolean INSTANCES_ALWAYS_AVAILABLE = true;
	public static Set<DayOfWeek> DEFAULT_ALLOWED_DAYS = EnumSet.allOf(DayOfWeek.class);
	public static int DEFAULT_WINDOW_START_MIN = 0;
	public static int DEFAULT_WINDOW_END_MIN = 1439;
	public static boolean FORCE_DAILY_ONE_HOUR_LIMIT = true;
	public static int DEFAULT_DAILY_MINUTES = 60;
	public static int DAILY_RESET_HOUR = 6;
	public static int DAILY_RESET_MINUTE = 30;
	
	public static final Map<Integer, ScheduleRule> INSTANCE_RULES = new HashMap<>();
	public static final Map<Integer, ScheduleRule> TIMED_ZONE_RULES = new HashMap<>();
	
	public static void load()
	{
		final ConfigReader config = new ConfigReader(CONFIG_FILE);
		INSTANCES_ALWAYS_AVAILABLE = config.getBoolean("InstancesAlwaysAvailable", true);
		DEFAULT_ALLOWED_DAYS = parseDays(config.getString("DefaultAllowedDays", "ALL"));
		
		final int[] defaultWindow = parseWindow(config.getString("DefaultActiveWindow", "00:00-23:59"));
		DEFAULT_WINDOW_START_MIN = defaultWindow[0];
		DEFAULT_WINDOW_END_MIN = defaultWindow[1];
		
		FORCE_DAILY_ONE_HOUR_LIMIT = config.getBoolean("ForceDailyOneHourLimit", true);
		DEFAULT_DAILY_MINUTES = Math.max(1, config.getInt("DefaultDailyMinutes", 60));
		DAILY_RESET_HOUR = Math.max(0, Math.min(23, config.getInt("DailyResetHour", 6)));
		DAILY_RESET_MINUTE = Math.max(0, Math.min(59, config.getInt("DailyResetMinute", 30)));
		
		INSTANCE_RULES.clear();
		parseRules(config.getString("InstanceSchedules", ""), INSTANCE_RULES, "InstanceSchedules");
		
		TIMED_ZONE_RULES.clear();
		parseRules(config.getString("TimedZoneSchedules", ""), TIMED_ZONE_RULES, "TimedZoneSchedules");
	}
	
	private static void parseRules(String raw, Map<Integer, ScheduleRule> target, String label)
	{
		if ((raw == null) || raw.isBlank())
		{
			return;
		}
		
		for (String entry : raw.split(";"))
		{
			final String trimmed = entry.trim();
			if (trimmed.isEmpty())
			{
				continue;
			}
			
			final String[] parts = trimmed.split("\\|");
			if (parts.length < 4)
			{
				LOGGER.warning("InstanceSchedulesConfig: Invalid entry in " + label + ": " + trimmed);
				continue;
			}
			
			try
			{
				final int id = Integer.parseInt(parts[0].trim());
				final Set<DayOfWeek> days = parseDays(parts[1].trim());
				final int[] window = parseWindow(parts[2].trim());
				final int minutes = Integer.parseInt(parts[3].trim());
				final ResetMode resetMode = (parts.length >= 5) ? ResetMode.valueOf(parts[4].trim().toUpperCase()) : ResetMode.DAILY;
				target.put(id, new ScheduleRule(days, window[0], window[1], minutes, resetMode));
			}
			catch (Exception e)
			{
				LOGGER.warning("InstanceSchedulesConfig: Failed parsing " + label + " entry (" + trimmed + "): " + e.getMessage());
			}
		}
	}
	
	private static Set<DayOfWeek> parseDays(String raw)
	{
		if ((raw == null) || raw.isBlank() || raw.trim().equalsIgnoreCase("ALL"))
		{
			return Collections.unmodifiableSet(EnumSet.allOf(DayOfWeek.class));
		}
		
		final EnumSet<DayOfWeek> result = EnumSet.noneOf(DayOfWeek.class);
		for (String token : raw.split(","))
		{
			final String t = token.trim().toUpperCase();
			if (t.isEmpty())
			{
				continue;
			}
			switch (t)
			{
				case "MON":
				case "MONDAY":
					result.add(DayOfWeek.MONDAY);
					break;
				case "TUE":
				case "TUESDAY":
					result.add(DayOfWeek.TUESDAY);
					break;
				case "WED":
				case "WEDNESDAY":
					result.add(DayOfWeek.WEDNESDAY);
					break;
				case "THU":
				case "THURSDAY":
					result.add(DayOfWeek.THURSDAY);
					break;
				case "FRI":
				case "FRIDAY":
					result.add(DayOfWeek.FRIDAY);
					break;
				case "SAT":
				case "SATURDAY":
					result.add(DayOfWeek.SATURDAY);
					break;
				case "SUN":
				case "SUNDAY":
					result.add(DayOfWeek.SUNDAY);
					break;
				default:
					result.add(DayOfWeek.valueOf(t));
					break;
			}
		}
		return result.isEmpty() ? Collections.unmodifiableSet(EnumSet.allOf(DayOfWeek.class)) : Collections.unmodifiableSet(result);
	}
	
	private static int[] parseWindow(String raw)
	{
		if ((raw == null) || !raw.contains("-"))
		{
			return new int[]
			{
				0,
				1439
			};
		}
		
		final String[] parts = raw.split("-", 2);
		return new int[]
		{
			parseMinuteOfDay(parts[0].trim(), 0),
			parseMinuteOfDay(parts[1].trim(), 1439)
		};
	}
	
	private static int parseMinuteOfDay(String hhmm, int fallback)
	{
		try
		{
			final String[] hm = hhmm.split(":");
			final int h = Math.max(0, Math.min(23, Integer.parseInt(hm[0].trim())));
			final int m = Math.max(0, Math.min(59, Integer.parseInt(hm[1].trim())));
			return (h * 60) + m;
		}
		catch (Exception e)
		{
			return fallback;
		}
	}
	
	private static boolean isTimeOpen(Set<DayOfWeek> days, int startMin, int endMin)
	{
		final LocalDateTime now = LocalDateTime.now();
		final int curMin = (now.getHour() * 60) + now.getMinute();
		if (startMin <= endMin)
		{
			return days.contains(now.getDayOfWeek()) && (curMin >= startMin) && (curMin <= endMin);
		}
		// Overnight window: either after startMin on allowed day, or before endMin when yesterday was an allowed day.
		if (curMin >= startMin)
		{
			return days.contains(now.getDayOfWeek());
		}
		return (curMin <= endMin) && days.contains(now.getDayOfWeek().minus(1));
	}
	
	public static boolean isInstanceOpenNow(int templateId)
	{
		final ScheduleRule rule = INSTANCE_RULES.get(templateId);
		if (rule != null)
		{
			return rule.isOpenNow();
		}
		if (INSTANCES_ALWAYS_AVAILABLE)
		{
			return isTimeOpen(DEFAULT_ALLOWED_DAYS, DEFAULT_WINDOW_START_MIN, DEFAULT_WINDOW_END_MIN);
		}
		return true;
	}
	
	public static ScheduleRule getInstanceRule(int templateId)
	{
		return INSTANCE_RULES.get(templateId);
	}
	
	public static ScheduleRule getTimedZoneRule(int zoneId)
	{
		return TIMED_ZONE_RULES.get(zoneId);
	}
	
	public static boolean isTimedZoneOpenNow(int zoneId, boolean xmlFallbackOpen)
	{
		final ScheduleRule rule = TIMED_ZONE_RULES.get(zoneId);
		if (rule != null)
		{
			return rule.isOpenNow();
		}
		if (INSTANCES_ALWAYS_AVAILABLE)
		{
			return isTimeOpen(DEFAULT_ALLOWED_DAYS, DEFAULT_WINDOW_START_MIN, DEFAULT_WINDOW_END_MIN);
		}
		return xmlFallbackOpen;
	}
	
	public static boolean shouldHideSwapWeekZone(int zoneId, boolean xmlIsSwapWeek, boolean xmlIsEvenWeek, boolean serverEvenWeek)
	{
		if (INSTANCES_ALWAYS_AVAILABLE || TIMED_ZONE_RULES.containsKey(zoneId))
		{
			return false;
		}
		return xmlIsSwapWeek && (xmlIsEvenWeek != serverEvenWeek);
	}
	
	public static int getEffectiveInstanceDuration(int templateId, int xmlDuration)
	{
		final ScheduleRule rule = INSTANCE_RULES.get(templateId);
		if ((rule != null) && (rule.getMinutes() > 0))
		{
			return rule.getMinutes();
		}
		if (FORCE_DAILY_ONE_HOUR_LIMIT && (xmlDuration > 0))
		{
			return DEFAULT_DAILY_MINUTES;
		}
		return xmlDuration;
	}
	
	public static int getEffectiveTimedZoneInitialTimeMillis(int zoneId, int xmlInitialTimeMs)
	{
		final ScheduleRule rule = TIMED_ZONE_RULES.get(zoneId);
		if ((rule != null) && (rule.getMinutes() > 0))
		{
			return rule.getMinutes() * 60_000;
		}
		if (FORCE_DAILY_ONE_HOUR_LIMIT && (xmlInitialTimeMs > 0))
		{
			return DEFAULT_DAILY_MINUTES * 60_000;
		}
		return xmlInitialTimeMs;
	}
	
	public static int getEffectiveTimedZoneResetDelayMillis(int zoneId, int xmlResetDelayMs)
	{
		final ScheduleRule rule = TIMED_ZONE_RULES.get(zoneId);
		if (rule != null)
		{
			switch (rule.getResetMode())
			{
				case DAILY:
					return 86_400_000;
				case WEEKLY:
					return 604_800_000;
				default:
					return xmlResetDelayMs;
			}
		}
		if (FORCE_DAILY_ONE_HOUR_LIMIT || INSTANCES_ALWAYS_AVAILABLE)
		{
			return 86_400_000;
		}
		return xmlResetDelayMs;
	}
	
	public static boolean isEffectiveTimedZoneWeekly(int zoneId, boolean xmlWeekly)
	{
		final ScheduleRule rule = TIMED_ZONE_RULES.get(zoneId);
		if (rule != null)
		{
			if (rule.getResetMode() == ResetMode.DAILY)
			{
				return false;
			}
			if (rule.getResetMode() == ResetMode.WEEKLY)
			{
				return true;
			}
		}
		if (FORCE_DAILY_ONE_HOUR_LIMIT || INSTANCES_ALWAYS_AVAILABLE)
		{
			return false;
		}
		return xmlWeekly;
	}
	
	public static long getNextDailyResetMillis()
	{
		final LocalDate today = LocalDate.now();
		LocalDateTime next = LocalDateTime.of(today, LocalTime.of(DAILY_RESET_HOUR, DAILY_RESET_MINUTE));
		if (!next.isAfter(LocalDateTime.now()))
		{
			next = next.plusDays(1);
		}
		return next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
	}
	
	public static long getLastDailyResetMillis()
	{
		final LocalDate today = LocalDate.now();
		LocalDateTime last = LocalDateTime.of(today, LocalTime.of(DAILY_RESET_HOUR, DAILY_RESET_MINUTE));
		if (last.isAfter(LocalDateTime.now()))
		{
			last = last.minusDays(1);
		}
		return last.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
	}
	
	/**
	 * Checks whether a timed hunting zone should use continuous 24h availability without a narrow window HUD countdown.
	 */
	public static boolean isMatchingZoneContinuousOpen(int zoneId)
	{
		final ScheduleRule rule = TIMED_ZONE_RULES.get(zoneId);
		if (rule != null)
		{
			return rule.isFullDayWindow();
		}
		return INSTANCES_ALWAYS_AVAILABLE && (DEFAULT_ALLOWED_DAYS.size() == 7) && (DEFAULT_WINDOW_START_MIN == 0) && (DEFAULT_WINDOW_END_MIN >= 1439);
	}
}
