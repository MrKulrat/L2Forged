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
package custom.HighLevelLoot;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.npc.DropType;
import org.l2jmobius.gameserver.entity.actor.holders.npc.DropHolder;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;

/**
 * Custom global loot script for Lv 90+ monsters.<br>
 * 1) Injects global spoil (default: Stone of Purity 106849) into eligible monsters.<br>
 * 2) Handles daily level-capped drop (default: Master's Seal 106850) per character.
 */
public class HighLevelLoot extends Script
{
	private static final Logger LOGGER = Logger.getLogger(HighLevelLoot.class.getName());
	private static final String CONFIG_FILE = "./config/Custom/HighLevelLoot.ini";
	
	private static final String VAR_DAILY_DATE = "MASTERS_SEAL_DAILY_DATE";
	private static final String VAR_DAILY_COUNT = "MASTERS_SEAL_DAILY_COUNT";
	
	// Daily reset boundary
	private int _resetHour = 6;
	private int _resetMinute = 30;
	
	// Stone of Purity global spoil
	private boolean _spoilEnabled = true;
	private int _spoilItemId = 106849;
	private int _spoilMinMobLevel = 90;
	private long _spoilMinCount = 1;
	private long _spoilMaxCount = 1;
	private double _spoilChance = 0.0003;
	private boolean _spoilSkipIfExists = true;
	private boolean _spoilIncludeRaidBoss = false;
	private boolean _spoilIncludeGrandBoss = false;
	private final Set<Integer> _spoilExcludedIds = new HashSet<>();
	
	// Master's Seal daily drop
	private boolean _sealEnabled = true;
	private int _sealItemId = 106850;
	private int _sealMinMobLevel = 90;
	private boolean _sealIncludeRaidBoss = false;
	private boolean _sealIncludeGrandBoss = false;
	private final Set<Integer> _sealExcludedIds = new HashSet<>();
	private final List<LevelTier> _sealTiers = new ArrayList<>();
	private boolean _sealDropDirectToInventory = true;
	private boolean _sealNotifyLimitReached = true;
	
	private static final class LevelTier
	{
		final int minLevel;
		final int maxLevel;
		final double chancePercent;
		final int dailyLimit;
		
		LevelTier(int minLevel, int maxLevel, double chancePercent, int dailyLimit)
		{
			this.minLevel = minLevel;
			this.maxLevel = maxLevel;
			this.chancePercent = chancePercent;
			this.dailyLimit = dailyLimit;
		}
		
		boolean matches(int level)
		{
			return (level >= minLevel) && (level <= maxLevel);
		}
	}
	
	private HighLevelLoot()
	{
		loadConfig();
		applyGlobalSpoil();
		registerMastersSealHooks();
	}
	
	private void loadConfig()
	{
		final File file = new File(CONFIG_FILE);
		if (!file.exists())
		{
			LOGGER.warning(getClass().getSimpleName() + ": Config file not found (" + CONFIG_FILE + "), using defaults.");
			parseTiers("92-92:0.04:30,93-93:0.05:50,94-94:0.06:100,95-95:0.07:150,96-96:0.08:200,97-99:0.09:200");
			return;
		}
		
		final Properties props = new Properties();
		try (FileInputStream fis = new FileInputStream(file);
			InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8))
		{
			props.load(isr);
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Failed to load " + CONFIG_FILE + ", using defaults.", e);
			parseTiers("92-92:0.04:30,93-93:0.05:50,94-94:0.06:100,95-95:0.07:150,96-96:0.08:200,97-99:0.09:200");
			return;
		}
		
		_resetHour = getInt(props, "DailyResetHour", 6);
		_resetMinute = getInt(props, "DailyResetMinute", 30);
		
		_spoilEnabled = getBoolean(props, "StoneOfPuritySpoilEnabled", true);
		_spoilItemId = getInt(props, "StoneOfPurityItemId", 106849);
		_spoilMinMobLevel = getInt(props, "StoneOfPurityMinMobLevel", 90);
		_spoilMinCount = getLong(props, "StoneOfPurityMinCount", 1);
		_spoilMaxCount = getLong(props, "StoneOfPurityMaxCount", 1);
		_spoilChance = getDouble(props, "StoneOfPurityChance", 0.0003);
		_spoilSkipIfExists = getBoolean(props, "StoneOfPuritySkipIfExists", true);
		_spoilIncludeRaidBoss = getBoolean(props, "StoneOfPurityIncludeRaidBoss", false);
		_spoilIncludeGrandBoss = getBoolean(props, "StoneOfPurityIncludeGrandBoss", false);
		parseIdSet(props.getProperty("StoneOfPurityExcludedNpcIds", ""), _spoilExcludedIds);
		
		_sealEnabled = getBoolean(props, "MastersSealEnabled", true);
		_sealItemId = getInt(props, "MastersSealItemId", 106850);
		_sealMinMobLevel = getInt(props, "MastersSealMinMobLevel", 90);
		_sealIncludeRaidBoss = getBoolean(props, "MastersSealIncludeRaidBoss", false);
		_sealIncludeGrandBoss = getBoolean(props, "MastersSealIncludeGrandBoss", false);
		parseIdSet(props.getProperty("MastersSealExcludedNpcIds", ""), _sealExcludedIds);
		parseTiers(props.getProperty("MastersSealTiers", "92-92:0.04:30,93-93:0.05:50,94-94:0.06:100,95-95:0.07:150,96-96:0.08:200,97-99:0.09:200"));
		_sealDropDirectToInventory = getBoolean(props, "MastersSealDropDirectToInventory", true);
		_sealNotifyLimitReached = getBoolean(props, "MastersSealNotifyLimitReached", true);
	}
	
	private void applyGlobalSpoil()
	{
		if (!_spoilEnabled)
		{
			return;
		}
		
		final int[] addedCount = { 0 };
		final int[] skippedCount = { 0 };
		
		NpcData.getInstance().getTemplates(tpl -> isEligible(tpl, _spoilMinMobLevel, _spoilIncludeRaidBoss, _spoilIncludeGrandBoss, _spoilExcludedIds)).forEach(tpl ->
		{
			if (_spoilSkipIfExists && hasSpoilItem(tpl, _spoilItemId))
			{
				skippedCount[0]++;
				return;
			}
			
			tpl.addSpoil(new DropHolder(DropType.SPOIL, _spoilItemId, _spoilMinCount, _spoilMaxCount, _spoilChance));
			addedCount[0]++;
		});
		
		LOGGER.info(getClass().getSimpleName() + ": Added spoil item " + _spoilItemId + " (" + _spoilChance + "%) to " + addedCount[0] + " NPCs Lv " + _spoilMinMobLevel + "+ (skipped existing: " + skippedCount[0] + ").");
	}
	
	private void registerMastersSealHooks()
	{
		if (!_sealEnabled || _sealTiers.isEmpty())
		{
			return;
		}
		
		final int[] hookedCount = { 0 };
		NpcData.getInstance().getTemplates(tpl -> isEligible(tpl, _sealMinMobLevel, _sealIncludeRaidBoss, _sealIncludeGrandBoss, _sealExcludedIds)).forEach(tpl ->
		{
			addKillId(tpl.getId());
			hookedCount[0]++;
		});
		
		LOGGER.info(getClass().getSimpleName() + ": Registered Master's Seal (" + _sealItemId + ") daily drop on " + hookedCount[0] + " NPCs Lv " + _sealMinMobLevel + "+ across " + _sealTiers.size() + " level tiers.");
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (!_sealEnabled || (killer == null) || (npc == null))
		{
			return;
		}
		
		final LevelTier tier = findTier(killer.getLevel());
		if (tier == null)
		{
			return;
		}
		
		final PlayerVariables vars = killer.getVariables();
		final String todayKey = getCurrentResetDayKey();
		final String savedDate = vars.getString(VAR_DAILY_DATE, "");
		int currentCount = 0;
		if (todayKey.equals(savedDate))
		{
			currentCount = vars.getInt(VAR_DAILY_COUNT, 0);
		}
		else
		{
			vars.set(VAR_DAILY_DATE, todayKey);
			vars.set(VAR_DAILY_COUNT, 0);
		}
		
		if (currentCount >= tier.dailyLimit)
		{
			return;
		}
		
		if (ThreadLocalRandom.current().nextDouble(100.0) >= tier.chancePercent)
		{
			return;
		}
		
		final int newCount = currentCount + 1;
		vars.set(VAR_DAILY_DATE, todayKey);
		vars.set(VAR_DAILY_COUNT, newCount);
		
		if (_sealDropDirectToInventory)
		{
			killer.addItem(ItemProcessType.LOOT, _sealItemId, 1, npc, true);
		}
		else
		{
			npc.dropItem(killer, _sealItemId, 1);
		}
		
		if (_sealNotifyLimitReached && (newCount >= tier.dailyLimit))
		{
			killer.sendMessage("You have reached your daily Master's Seal limit (" + newCount + "/" + tier.dailyLimit + ").");
		}
	}
	
	private boolean isEligible(NpcTemplate tpl, int minLevel, boolean includeRaid, boolean includeGrand, Set<Integer> excluded)
	{
		if ((tpl == null) || (tpl.getLevel() < minLevel) || excluded.contains(tpl.getId()))
		{
			return false;
		}
		
		if (tpl.isType("Monster"))
		{
			return true;
		}
		if (includeRaid && tpl.isType("RaidBoss"))
		{
			return true;
		}
		if (includeGrand && tpl.isType("GrandBoss"))
		{
			return true;
		}
		return false;
	}
	
	private boolean hasSpoilItem(NpcTemplate tpl, int itemId)
	{
		final List<DropHolder> spoilList = tpl.getSpoilList();
		if ((spoilList == null) || spoilList.isEmpty())
		{
			return false;
		}
		for (DropHolder drop : spoilList)
		{
			if (drop.getItemId() == itemId)
			{
				return true;
			}
		}
		return false;
	}
	
	private LevelTier findTier(int playerLevel)
	{
		for (LevelTier tier : _sealTiers)
		{
			if (tier.matches(playerLevel))
			{
				return tier;
			}
		}
		return null;
	}
	
	private String getCurrentResetDayKey()
	{
		return LocalDateTime.now().minusHours(_resetHour).minusMinutes(_resetMinute).toLocalDate().toString();
	}
	
	private void parseIdSet(String raw, Set<Integer> target)
	{
		if ((raw == null) || raw.trim().isEmpty())
		{
			return;
		}
		for (String part : raw.split(","))
		{
			final String trimmed = part.trim();
			if (!trimmed.isEmpty())
			{
				try
				{
					target.add(Integer.parseInt(trimmed));
				}
				catch (NumberFormatException e)
				{
					LOGGER.warning(getClass().getSimpleName() + ": Invalid NPC ID in exclusion list: " + trimmed);
				}
			}
		}
	}
	
	private void parseTiers(String raw)
	{
		_sealTiers.clear();
		if ((raw == null) || raw.trim().isEmpty())
		{
			return;
		}
		for (String entry : raw.split("[,;]"))
		{
			final String trimmed = entry.trim();
			if (trimmed.isEmpty())
			{
				continue;
			}
			final String[] parts = trimmed.split(":");
			if (parts.length != 3)
			{
				LOGGER.warning(getClass().getSimpleName() + ": Invalid tier format (expected min-max:chance:limit): " + trimmed);
				continue;
			}
			try
			{
				final String[] range = parts[0].trim().split("-");
				final int minLevel = Integer.parseInt(range[0].trim());
				final int maxLevel = (range.length > 1) ? Integer.parseInt(range[1].trim()) : minLevel;
				final double chance = Double.parseDouble(parts[1].trim());
				final int limit = Integer.parseInt(parts[2].trim());
				_sealTiers.add(new LevelTier(minLevel, maxLevel, chance, limit));
			}
			catch (Exception e)
			{
				LOGGER.warning(getClass().getSimpleName() + ": Failed to parse tier entry: " + trimmed);
			}
		}
	}
	
	private static boolean getBoolean(Properties props, String key, boolean def)
	{
		final String val = props.getProperty(key);
		return (val == null) ? def : Boolean.parseBoolean(val.trim());
	}
	
	private static int getInt(Properties props, String key, int def)
	{
		final String val = props.getProperty(key);
		if (val == null)
		{
			return def;
		}
		try
		{
			return Integer.parseInt(val.trim());
		}
		catch (NumberFormatException e)
		{
			return def;
		}
	}
	
	private static long getLong(Properties props, String key, long def)
	{
		final String val = props.getProperty(key);
		if (val == null)
		{
			return def;
		}
		try
		{
			return Long.parseLong(val.trim());
		}
		catch (NumberFormatException e)
		{
			return def;
		}
	}
	
	private static double getDouble(Properties props, String key, double def)
	{
		final String val = props.getProperty(key);
		if (val == null)
		{
			return def;
		}
		try
		{
			return Double.parseDouble(val.trim());
		}
		catch (NumberFormatException e)
		{
			return def;
		}
	}
	
	public static void main(String[] args)
	{
		new HighLevelLoot();
	}
}
