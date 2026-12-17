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
package ai.bosses.Balok;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicReference;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.GrandBossConfig;
import org.l2jmobius.gameserver.data.xml.SpawnData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.Mail;
import org.l2jmobius.gameserver.entity.spawns.SpawnGroup;
import org.l2jmobius.gameserver.entity.spawns.SpawnTemplate;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.BattleWithBalokManager;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.managers.MailManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.MailType;
import org.l2jmobius.gameserver.network.holders.MailMessage;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.network.serverpackets.balok.BalrogWarBossInfo;
import org.l2jmobius.gameserver.network.serverpackets.balok.BalrogWarHud;

/**
 * This class handles the artificial intelligence and logic for the {@code Balok} boss.<br>
 * It manages combat behaviors, special mechanics, and interactions with players during the encounter.
 * @author Serenitty
 */
public class Balok extends Script
{
	// Monsters
	private static final int SCORPION = 22416;
	private static final Set<Integer> NORMAL_MOBS = new HashSet<>();
	static
	{
		NORMAL_MOBS.add(22413);
		NORMAL_MOBS.add(22415);
		NORMAL_MOBS.add(22414);
		NORMAL_MOBS.add(22416);
	}
	
	// Intermid bosses
	private static final int KESMA = 25956;
	private static final int PRAIS = 25957;
	private static final int VIRA = 25958;
	private static final int HEEDER = 25959;
	private static final int HEARAK = 25960;
	private static final Set<Integer> INTERMID_BOSSES = new HashSet<>();
	static
	{
		INTERMID_BOSSES.add(KESMA);
		INTERMID_BOSSES.add(PRAIS);
		INTERMID_BOSSES.add(VIRA);
		INTERMID_BOSSES.add(HEEDER);
		INTERMID_BOSSES.add(HEARAK);
	}
	
	// Final boss
	private static final int BALOK1 = 29157; // Balok red normal
	private static final int BALOK2 = 29161; // Balok aqua
	private static final int BALOK3 = 29165; // Balok yellow
	private static final int LORD_BALOK = 29169;
	private static final Set<Integer> FINAL_BOSSES = new HashSet<>();
	static
	{
		FINAL_BOSSES.add(BALOK1);
		FINAL_BOSSES.add(BALOK2);
		FINAL_BOSSES.add(BALOK3);
		FINAL_BOSSES.add(LORD_BALOK);
	}
	
	// Locations
	private static final Location KESMA_LOC = new Location(-17370, 184479, -3991, 49942);
	private static final Location PRAIS_LOC = new Location(-21765, 178790, -4077, 7662);
	private static final Location VIRA_LOC = new Location(-21375, 182516, -3969, 58095);
	private static final Location HEEDER_LOC = new Location(-15210, 178553, -4277, 25134);
	private static final Location HEARAK_LOC = new Location(-13947, 181909, -4348, 32883);
	private static final Location BALOK_LOC = new Location(-18392, 181079, -3845, 48678);
	
	// Zone
	private static final ZoneType BALOK_BATTLE_ZONE = ZoneManager.getInstance().getZoneByName("balok_area");
	
	// Misc
	private static final AtomicReference<SpawnTemplate> NORMAL_BATTLE_MOBS = new AtomicReference<>();
	private static final Set<Npc> BOSS_SPAWNED = ConcurrentHashMap.newKeySet();
	private static final int BATTLE_TIME = 1800000; // 30 min
	private static final int PREPARATION_TIME = 1200000; // 20 min
	private static final int REWARD_TIME = 2400000; // 40 min
	
	private int _status = 0;
	private int _stage = 0;
	private int _globalPoints = 0;
	private int _midbossDefeatCount = 0;
	private int _kesmaStatus = 1;
	private int _praisStatus = 1;
	private int _viraStatus = 1;
	private int _heederStatus = 0;
	private int _hearakStatus = 0;
	private int _finalBalokType = 1;
	private int _finalBalokStatus = 1;
	private boolean _inProgress = false;
	private boolean _balokKilled = false;
	private boolean _firstWaveKilled = false;
	private boolean _secondWaveKilled = false;
	private boolean _midBossFirstSpawn = false;
	private boolean _midBossSecondSpawn = false;
	private int _firstKillBalokId = 0;
	ScheduledFuture<?> _rewardTask;
	
	/**
	 * Initializes the {@code Balok} event manager.<br>
	 * Registers required kill IDs and zone transitions.<br>
	 * Calculates the next scheduled start time based on configuration.<br>
	 * Schedules the recurring event to run every 24 hours.
	 */
	private Balok()
	{
		addKillId(VIRA, KESMA, PRAIS, HEEDER, HEARAK);
		addKillId(FINAL_BOSSES);
		addKillId(NORMAL_MOBS);
		final int BALOK_BATTLE_ZONEId = BALOK_BATTLE_ZONE.getId();
		addExitZoneId(BALOK_BATTLE_ZONEId);
		addEnterZoneId(BALOK_BATTLE_ZONEId);
		
		final long currentTime = System.currentTimeMillis();
		final Calendar startTime = Calendar.getInstance();
		startTime.set(Calendar.HOUR_OF_DAY, GrandBossConfig.BALOK_HOUR);
		startTime.set(Calendar.MINUTE, GrandBossConfig.BALOK_MINUTE);
		startTime.set(Calendar.SECOND, 0);
		if (startTime.getTimeInMillis() < currentTime)
		{
			startTime.add(Calendar.DAY_OF_YEAR, 1);
		}
		
		ThreadPool.scheduleAtFixedRate(this::startEvent, startTime.getTimeInMillis() - currentTime, 86400000); // 86400000 = 1 day
	}
	
	/**
	 * Initializes the event state and starts the preparation phase.<br>
	 * Sets the remaining time using {@code PREPARATION_TIME}.<br>
	 * Updates the global status and stage via {@code BattleWithBalokManager}.<br>
	 * Sets the progress to {@code true} and calls {@code inPreparation}.
	 */
	private void startEvent()
	{
		GlobalVariablesManager.getInstance().set(GlobalVariablesManager.BALOK_REMAIN_TIME, System.currentTimeMillis() + PREPARATION_TIME);
		BattleWithBalokManager.getInstance().setGlobalStatus(_globalPoints);
		BattleWithBalokManager.getInstance().setGlobalStage(_stage);
		setInProgress(true);
		inPreparation();
	}
	
	/**
	 * Sets the event status to {@code 1}.<br>
	 * Broadcasts a new {@code BalrogWarHud} to all online players.<br>
	 * Sends a system message notifying players that the battle starts in 20 minutes.<br>
	 * Schedules the {@code inPreparation10} method to run after 600,000 milliseconds.
	 */
	private void inPreparation()
	{
		setStatus(1);
		World.broadcastToAllOnlinePlayers(new BalrogWarHud(_status, 0));
		World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.THE_BOSS_EXTERMINATION_STARTS_IN_20_MIN));
		ThreadPool.schedule(this::inPreparation10, 600000); // 10 minutes
	}
	
	/**
	 * This method initiates the final countdown for the event.<br>
	 * It broadcasts a system message to all online players.<br>
	 * It sets the required spawn data from {@code SpawnData}.<br>
	 * It schedules the {@code inPreparationSoon} task to run after 540000 milliseconds.
	 */
	private void inPreparation10()
	{
		World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.THE_BOSS_EXTERMINATION_STARTS_IN_10_MIN));
		NORMAL_BATTLE_MOBS.set(SpawnData.getInstance().getSpawnByName("BalokBattleground"));
		ThreadPool.schedule(this::inPreparationSoon, 540000); // 9 minutes
	}
	
	/**
	 * Sends a message to all online players that the event is starting soon.<br>
	 * Schedules the {@code startSpawnMobs} method to run after 60000 milliseconds.
	 */
	private void inPreparationSoon()
	{
		World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.THE_BOSS_EXTERMINATION_IS_ABOUT_TO_BEGIN));
		ThreadPool.schedule(this::startSpawnMobs, 60000); // 1 minute
	}
	
	/**
	 * Initializes the battle sequence for the Balok event.<br>
	 * This method resets the stage and sets the battle status to active.<br>
	 * It broadcasts messages to all online players.<br>
	 * It spawns the initial group of mobs and schedules the reward task.
	 */
	private void startSpawnMobs()
	{
		GlobalVariablesManager.getInstance().remove(GlobalVariablesManager.BALOK_REMAIN_TIME);
		_stage = 1;
		setStatus(2);
		BattleWithBalokManager.getInstance().setInBattle(true);
		GlobalVariablesManager.getInstance().set(GlobalVariablesManager.BALOK_REMAIN_TIME, System.currentTimeMillis() + BATTLE_TIME);
		World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.MONSTERS_ARE_SPAWNING_ON_THE_BOSS_EXTERMINATION_BATTLEFIELD));
		World.broadcastToAllOnlinePlayers(new BalrogWarHud(_status, _stage));
		NORMAL_BATTLE_MOBS.get().getGroups().forEach(SpawnGroup::spawnAll);
		_rewardTask = ThreadPool.schedule(this::finishAndReward, BATTLE_TIME); // 30 minutes
	}
	
	/**
	 * Spawns the first wave of intermediate bosses.<br>
	 * Checks if the first wave has already been triggered.<br>
	 * Adds {@code KESMA}, {@code PRAIS}, and {@code VIRA} to the spawn list.<br>
	 * Updates the boss status and broadcasts a message to all players.
	 */
	private void spawnInterBossesFirstWave()
	{
		if (!_midBossFirstSpawn && !_firstWaveKilled)
		{
			BOSS_SPAWNED.add(addSpawn(KESMA, KESMA_LOC));
			BOSS_SPAWNED.add(addSpawn(PRAIS, PRAIS_LOC));
			BOSS_SPAWNED.add(addSpawn(VIRA, VIRA_LOC));
			setMidBossFirstSpawn(true);
			BALOK_BATTLE_ZONE.broadcastPacket(new SystemMessage(SystemMessageId.THREE_INTERMEDIATE_BOSSES_HAVE_SPAWNED));
			World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
		}
	}
	
	/**
	 * Spawns the second wave of intermediate bosses.<br>
	 * This method checks if the second wave has already been triggered.<br>
	 * It adds {@code HEARAK} and {@code HEEDER} to the spawn list.<br>
	 * It updates the status flags and broadcasts a message to all players.
	 */
	private void spawnInterBossesSecondWave()
	{
		if (!_midBossSecondSpawn && !_secondWaveKilled)
		{
			BOSS_SPAWNED.add(addSpawn(HEARAK, HEARAK_LOC));
			BOSS_SPAWNED.add(addSpawn(HEEDER, HEEDER_LOC));
			setMidBossSecondSpawn(true);
			_heederStatus = 1;
			_hearakStatus = 1;
			BALOK_BATTLE_ZONE.broadcastPacket(new SystemMessage(SystemMessageId.TWO_INTERMEDIATE_BOSSES_HAVE_SPAWNED));
			World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
		}
	}
	
	/**
	 * This method determines which final boss stage to trigger.<br>
	 * It uses a random check to decide between {@code finalBossPlus} and {@code finalBoss}.<br>
	 * The method updates the global stage and broadcasts information to all players.
	 */
	private void bypassRandomStage()
	{
		if (!_midBossSecondSpawn && (getRandom(100) < 3))
		{
			finalBossPlus();
			_stage = 5;
		}
		else
		{
			finalBoss();
			_stage = 4;
		}
		
		BOSS_SPAWNED.clear();
		setSecondWaveKilled(true);
		BattleWithBalokManager.getInstance().setGlobalStage(_stage);
		World.broadcastToAllOnlinePlayers(new BalrogWarHud(_status, _stage));
		World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
	}
	
	/**
	 * Updates the status of intermediate bosses during the event.<br>
	 * Checks if the {@code _midbossDefeatCount} has reached specific thresholds.<br>
	 * Sets the first wave as killed when required.<br>
	 * Broadcasts current boss information to all online players if the stage is below 4.
	 */
	private void interBossesStatus()
	{
		if (_midbossDefeatCount == 3)
		{
			setFirstWaveKilled(true);
		}
		
		if (_midbossDefeatCount == 5)
		{
			setFirstWaveKilled(true);
		}
		
		if (_stage < 4)
		{
			World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
		}
	}
	
	/**
	 * Spawns the final {@code Balok} boss into the world.<br>
	 * Determines a random type for the boss based on weighted probabilities.<br>
	 * Updates the global status and broadcasts messages to all online players.
	 */
	private void spawnBalok()
	{
		final int random = getRandom(100);
		int balokType = -1;
		if (random < 50)
		{
			balokType = BALOK3;
			setFinalBaloktype(BALOK3); // Yellow Balok
		}
		else if (random < 75)
		{
			balokType = BALOK2;
			setFinalBaloktype(BALOK2); // Aqua Balok
		}
		else
		{
			balokType = BALOK1;
			setFinalBaloktype(BALOK1);
		}
		
		BOSS_SPAWNED.add(addSpawn(balokType, BALOK_LOC));
		setFinalBalokStatus(1);
		World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.THE_FINAL_BOSS_HAS_APPEARED));
		World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
	}
	
	/**
	 * Handles the logic for spawning the final boss.<br>
	 * It checks if specific victory conditions are met to trigger {@code finalBossPlus()}.<br>
	 * If the requirements are not met, it calls {@code spawnBalok()} instead.
	 */
	private void finalBoss()
	{
		if (((_stage == 4) && (getMidbossDefeatCount() == 5) && (_firstKillBalokId == KESMA)) || (_globalPoints > 1500000))
		{
			finalBossPlus();
		}
		else
		{
			spawnBalok();
		}
	}
	
	/**
	 * Handles the final stage of the boss encounter.<br>
	 * Sets the boss type to {@code LORD_BALOK}.<br>
	 * Updates the current stage to {@code 5}.<br>
	 * Broadcasts messages and spawns the final boss.
	 */
	private void finalBossPlus()
	{
		_stage = 5;
		setFinalBaloktype(LORD_BALOK);
		setFinalBalokStatus(1);
		World.broadcastToAllOnlinePlayers(new BalrogWarHud(_status, _stage));
		World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.QUEEN_ISTINA_IS_HERE));
		addSpawn(LORD_BALOK, BALOK_LOC, false);
		World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
	}
	
	/**
	 * Determines the reward item based on the current stage and boss status.<br>
	 * It sets the reward ID in {@code BattleWithBalokManager}.<br>
	 * The logic handles consolation prizes and specific treasure chests.
	 */
	private void rewardType()
	{
		int rewardId = -1;
		if (_stage < 4)
		{
			rewardId = 91641; // Sayha's Blessing, consolation item reward.
		}
		
		if ((_stage <= 5) && !_balokKilled)
		{
			rewardId = 91641; // Sayha's Blessing, consolation item reward
		}
		
		if ((_stage == 5) && _balokKilled)
		{
			rewardId = 97087; // Lord Balok's Treasure Chest
		}
		
		if ((_stage == 4) && _balokKilled)
		{
			rewardId = (Rnd.get(97075, 97086)); // Balok's Treasure Chest
		}
		
		BattleWithBalokManager.getInstance().setReward(rewardId);
	}
	
	/**
	 * Gives a random reward to the {@code Player} for landing the last hit.<br>
	 * The method selects an item based on a random percentage.<br>
	 * It also broadcasts a message to the battle zone.
	 * @param player The {@code Player} who received the reward.
	 */
	private void lastHitRewardMonsters(Player player)
	{
		final int rnd = Rnd.get(100);
		int reward = 0;
		if (rnd < 5)
		{
			reward = 33809; // Improved Scroll: Enchant A-grade Weapon
			BALOK_BATTLE_ZONE.broadcastPacket(new ExShowScreenMessage(NpcStringId.S1_HAS_OBTAINED_SCROLL_ENCHANT_WEAPON, ExShowScreenMessage.BOTTOM_RIGHT, 10000, false, player.getName()));
		}
		else if (rnd < 15)
		{
			reward = 729; // Scroll: Enchant A-grade Weapon
			BALOK_BATTLE_ZONE.broadcastPacket(new ExShowScreenMessage(NpcStringId.S1_HAS_OBTAINED_SCROLL_ENCHANT_WEAPON, ExShowScreenMessage.BOTTOM_RIGHT, 10000, false, player.getName()));
		}
		else
		{
			reward = 730; // Scroll: Enchant A-grade Armor
			BALOK_BATTLE_ZONE.broadcastPacket(new ExShowScreenMessage(NpcStringId.S1_HAS_OBTAINED_SCROLL_ENCHANT_ARMOR, ExShowScreenMessage.BOTTOM_RIGHT, 10000, false, player.getName()));
		}
		
		player.addItem(ItemProcessType.REWARD, reward, 1, player, true);
	}
	
	/**
	 * Handles the reward logic for a player who deals the last hit to a specific {@code Npc}.<br>
	 * It checks if the {@code Npc} is part of the final bosses.<br>
	 * If it is, the player receives an Improved Scroll: Enchant A-grade Weapon.<br>
	 * A broadcast message is sent to all players in the battle zone.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who dealt the last hit.
	 */
	private void lastHitRewardBalok(Npc npc, Player player)
	{
		int reward = 0;
		if (FINAL_BOSSES.contains(npc.getId()))
		{
			reward = 33809; // Improved Scroll: Enchant A-grade Weapon
		}
		
		if (reward > 0)
		{
			player.addItem(ItemProcessType.REWARD, reward, 1, player, true);
		}
		
		BALOK_BATTLE_ZONE.broadcastPacket(new ExShowScreenMessage(NpcStringId.S1_HAS_OBTAINED_SCROLL_ENCHANT_WEAPON, ExShowScreenMessage.BOTTOM_RIGHT, 10000, false, player.getName()));
	}
	
	/**
	 * Updates the current progress status of the event.<br>
	 * This method sets the {@code _inProgress} flag to the provided value.
	 * @param value The new status to set as {@code true} or {@code false}.
	 */
	private void setInProgress(boolean value)
	{
		_inProgress = value;
	}
	
	/**
	 * Updates the status of whether {@code Balok} has been defeated.<br>
	 * This method sets the internal flag to either {@code true} or {@code false}.
	 * @param value The new kill status for the boss.
	 */
	private void setBalokKilled(boolean value)
	{
		_balokKilled = value;
	}
	
	/**
	 * Updates the status of the first wave completion.<br>
	 * Sets the {@code _firstWaveKilled} flag to the provided {@code value}.
	 * @param value The new state for the first wave killed status.
	 */
	private void setFirstWaveKilled(boolean value)
	{
		_firstWaveKilled = value;
	}
	
	/**
	 * Updates the status of the second wave completion.<br>
	 * Sets the {@code _secondWaveKilled} flag to the provided value.
	 * @param value The new status for the second wave killed state.
	 */
	private void setSecondWaveKilled(boolean value)
	{
		_secondWaveKilled = value;
	}
	
	/**
	 * Updates the status of the first mid-boss spawn.<br>
	 * This method sets whether the first mid-boss has appeared.
	 * @param value The boolean state to set for the first mid-boss spawn.
	 */
	private void setMidBossFirstSpawn(boolean value)
	{
		_midBossFirstSpawn = value;
	}
	
	/**
	 * Checks if the first mid-boss has already spawned.<br>
	 * This method returns the current state of {@code _midBossFirstSpawn}.
	 * @return {@code true} if the mid-boss has spawned, {@code false} otherwise.
	 */
	public boolean midBossSpawn()
	{
		return _midBossFirstSpawn;
	}
	
	/**
	 * Updates the status of the second mid-boss spawn.<br>
	 * This method sets whether the second wave of mid-bosses has been triggered.
	 * @param value The new state to set for the second mid-boss spawn.
	 */
	private void setMidBossSecondSpawn(boolean value)
	{
		_midBossSecondSpawn = value;
	}
	
	/**
	 * Checks if the second mid-boss has spawned.
	 * @return {@code true} if the second mid-boss is currently spawned, {@code false} otherwise.
	 */
	public boolean midBossSecondSpawn()
	{
		return _midBossSecondSpawn;
	}
	
	/**
	 * Updates the current status of the boss.<br>
	 * This method sets the internal {@code _status} variable to a new value.
	 * @param value The new status integer to assign.
	 */
	private void setStatus(int value)
	{
		_status = value;
	}
	
	/**
	 * Updates the total global points.<br>
	 * This method adds a specific amount to the current score.
	 * @param value The number of points to add.
	 */
	private void addGlobalPoints(int value)
	{
		_globalPoints += value;
	}
	
	/**
	 * Retrieves the current number of midbosses defeated.
	 * @return the total count of defeated midbosses as an {@code int}.
	 */
	private int getMidbossDefeatCount()
	{
		return _midbossDefeatCount;
	}
	
	/**
	 * Increases the total count of defeated midbosses.<br>
	 * This method also broadcasts updated boss information to all online players.
	 * @param value The amount to add to the current defeat count.
	 */
	private void addMidbossDefeatCount(int value)
	{
		_midbossDefeatCount += value;
		World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
	}
	
	/**
	 * Sets the type of the final {@code Balok}.<br>
	 * This value determines which variant is used for the last stage.
	 * @param value The integer ID representing the specific boss type.
	 */
	private void setFinalBaloktype(int value)
	{
		_finalBalokType = value;
	}
	
	/**
	 * Updates the current status of the final Balok.<br>
	 * This method sets the {@code _finalBalokStatus} field to a new value.
	 * @param value The new status integer to assign.
	 */
	private void setFinalBalokStatus(int value)
	{
		_finalBalokStatus = value;
	}
	
	/**
	 * This method handles the logic triggered when an {@code Npc} is killed by a {@code Player}.<br>
	 * It updates global points, manages boss progression stages, and triggers rewards.<br>
	 * The method also checks for specific conditions to spawn new waves of enemies or final bosses.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates whether the kill was from a summoned entity.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final int npcId = npc.getId();
		if (NORMAL_MOBS.contains(npcId))
		{
			BattleWithBalokManager.getInstance().addPointsForPlayer(player, npcId == SCORPION);
			addGlobalPoints(npcId == SCORPION ? GrandBossConfig.BALOK_POINTS_PER_MONSTER * 10 : GrandBossConfig.BALOK_POINTS_PER_MONSTER);
			BattleWithBalokManager.getInstance().setGlobalPoints(_globalPoints);
		}
		
		if (INTERMID_BOSSES.contains(npcId) && (_firstKillBalokId == 0)) // to lord balok plus
		{
			_firstKillBalokId = npcId;
		}
		
		if (FINAL_BOSSES.contains(npcId))
		{
			if (_stage == 5)
			{
				World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.YOU_HAVE_WON_THE_BATTLE_WITH_QUEEN_ISTINA));
			}
			else
			{
				World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.YOU_HAVE_WON_THE_BOSS_BATTLE));
			}
			
			setFinalBalokStatus(2);
			setBalokKilled(true);
			lastHitRewardBalok(npc, player);
			finishAndReward();
		}
		
		if (npcId == KESMA)
		{
			addMidbossDefeatCount(1);
			_kesmaStatus = 2;
			interBossesStatus();
			lastHitRewardMonsters(player);
		}
		
		if (npcId == PRAIS)
		{
			addMidbossDefeatCount(1);
			_praisStatus = 2;
			interBossesStatus();
			lastHitRewardMonsters(player);
		}
		
		if (npcId == VIRA)
		{
			addMidbossDefeatCount(1);
			_viraStatus = 2;
			interBossesStatus();
			lastHitRewardMonsters(player);
		}
		
		if (npcId == HEARAK)
		{
			addMidbossDefeatCount(1);
			_hearakStatus = 2;
			interBossesStatus();
			lastHitRewardMonsters(player);
		}
		
		if (npcId == HEEDER)
		{
			addMidbossDefeatCount(1);
			_heederStatus = 2;
			interBossesStatus();
			lastHitRewardMonsters(player);
		}
		
		if ((_stage == 1) && (_globalPoints >= 250000))
		{
			_stage = 2;
			BattleWithBalokManager.getInstance().setGlobalStage(_stage);
			World.broadcastToAllOnlinePlayers(new BalrogWarHud(_status, _stage));
			World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
		}
		
		if ((_stage == 2) && (_globalPoints >= 320000) && !_firstWaveKilled && !_midBossFirstSpawn)
		{
			spawnInterBossesFirstWave();
		}
		
		if ((_stage == 2) && (_midbossDefeatCount == 3) && _firstWaveKilled)
		{
			_stage = 3;
			BOSS_SPAWNED.clear();
			BattleWithBalokManager.getInstance().setGlobalStage(_stage);
			World.broadcastToAllOnlinePlayers(new BalrogWarHud(_status, _stage));
			World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
		}
		
		if ((_stage == 3) && (_globalPoints >= 800000) && !_secondWaveKilled && !_midBossSecondSpawn)
		{
			spawnInterBossesSecondWave();
			BattleWithBalokManager.getInstance().setGlobalStage(_stage);
			World.broadcastToAllOnlinePlayers(new BalrogWarHud(_status, _stage));
			World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
		}
		
		if ((_stage == 3) && (_midbossDefeatCount == 5))
		{
			_stage = 4;
			BOSS_SPAWNED.clear();
			setSecondWaveKilled(true);
			BattleWithBalokManager.getInstance().setGlobalStage(_stage);
			finalBoss();
			World.broadcastToAllOnlinePlayers(new BalrogWarHud(_status, _stage));
			World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
		}
		
		if ((_stage == 1) && (_globalPoints < 3000) && (getRandom(5000) < 10))
		{
			bypassRandomStage();
		}
	}
	
	/**
	 * Ends the current battle and distributes rewards.<br>
	 * Updates all boss statuses to a finished state.<br>
	 * Clears active mobs and broadcasts the final results to players.<br>
	 * Schedules the top ranking reward distribution after 40 minutes.
	 */
	public void finishAndReward()
	{
		_status = 3;
		rewardType();
		GlobalVariablesManager.getInstance().set(GlobalVariablesManager.BALOK_REMAIN_TIME, System.currentTimeMillis() + REWARD_TIME);
		NORMAL_BATTLE_MOBS.get().getGroups().forEach(SpawnGroup::despawnAll);
		BOSS_SPAWNED.forEach(Npc::deleteMe);
		BOSS_SPAWNED.clear();
		World.broadcastToAllOnlinePlayers(new BalrogWarHud(_status, _stage));
		if (!_balokKilled && (_stage == 4))
		{
			_finalBalokStatus = 3;
			World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.YOU_HAVE_LOST_THE_BOSS_BATTLE));
		}
		
		if (!_balokKilled && (_stage == 5))
		{
			_finalBalokStatus = 3;
			World.broadcastToAllOnlinePlayers(new SystemMessage(SystemMessageId.YOU_HAVE_LOST_THE_BATTLE_WITH_QUEEN_ISTINA));
		}
		
		if (_kesmaStatus != 2)
		{
			_kesmaStatus = 3;
		}
		
		if (_praisStatus != 2)
		{
			_praisStatus = 3;
		}
		
		if (_viraStatus != 2)
		{
			_viraStatus = 3;
		}
		
		if ((_heederStatus != 2) && (_stage >= 3) && (_globalPoints >= 800000))
		{
			_heederStatus = 3;
		}
		
		if ((_hearakStatus != 2) && (_stage >= 3) && (_globalPoints >= 800000))
		{
			_hearakStatus = 3;
		}
		
		interBossesStatus();
		World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
		for (Player player : World.getPlayers())
		{
			if (BattleWithBalokManager.getInstance().getMonsterPoints(player) < 1000)
			{
				return;
			}
			
			player.getVariables().set(PlayerVariables.BALOK_AVAILABLE_REWARD, 1);
		}
		
		if (_rewardTask != null)
		{
			_rewardTask.cancel(true);
		}
		
		ThreadPool.schedule(this::topRankingRewardFinish, 2400000); // 40 minutes
	}
	
	/**
	 * Sends rewards to the top players of the Balok battle.<br>
	 * This method identifies the top 30 rankers using {@code BattleWithBalokManager}.<br>
	 * It creates a special mail for each player and adds a reward item.<br>
	 * The mail is then sent via {@code MailManager}.
	 */
	public void sendRankingReward()
	{
		for (Entry<Integer, Integer> ranker : BattleWithBalokManager.getInstance().getTopPlayers(30).entrySet())
		{
			if (ranker == null)
			{
				return;
			}
			
			final int charId = ranker.getKey();
			final MailMessage mail = new MailMessage(charId, "Battle with Balok Ranker Special Reward", "A special Reward given to rankers who contributed greatly in the balok Battle.", MailType.BALOK_RANKING_REWARD);
			final Mail attachement = mail.createAttachments();
			attachement.addItem(ItemProcessType.REWARD, 91690, 100, null, null); // Special HP Recovery Potion
			MailManager.getInstance().sendMessage(mail);
		}
	}
	
	/**
	 * Finalizes the reward distribution for top-ranking players.<br>
	 * This method calls {@code sendRankingReward()} to grant prizes.<br>
	 * It also removes the {@code BALOK_REMAIN_TIME} from {@code GlobalVariablesManager}.
	 */
	private void topRankingRewardFinish()
	{
		sendRankingReward();
		GlobalVariablesManager.getInstance().remove(GlobalVariablesManager.BALOK_REMAIN_TIME);
	}
	
	/**
	 * Handles the logic when a player logs into the game.<br>
	 * It checks if an event is currently in progress.<br>
	 * If active, it sends a HUD packet to the {@code Player}.<br>
	 * It also broadcasts boss information to all online players.
	 * @param event The {@code OnPlayerLogin} event containing player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (!_inProgress)
		{
			return;
		}
		
		player.sendPacket(new BalrogWarHud(_status, _stage));
		World.broadcastToAllOnlinePlayers(new BalrogWarBossInfo(_finalBalokType, _finalBalokStatus, _kesmaStatus, _praisStatus, _viraStatus, _hearakStatus, _heederStatus));
	}
	
	/**
	 * This is the main entry point for the {@code Balok} class.<br>
	 * It initializes a new instance of the {@code Balok} object.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Balok();
	}
}
