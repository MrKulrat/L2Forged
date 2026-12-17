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
package ai.areas.AztacanTemple;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.BuyListData;
import org.l2jmobius.gameserver.data.xml.SpawnData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.entity.spawns.NpcSpawnTemplate;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.entity.spawns.SpawnGroup;
import org.l2jmobius.gameserver.entity.spawns.SpawnTemplate;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.buylist.ProductList;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.siege.CastleTaxType;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.BuyList;
import org.l2jmobius.gameserver.network.serverpackets.ExBuySellList;
import org.l2jmobius.gameserver.network.serverpackets.ExSendUIEvent;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * Manages the specific logic and behaviors for the {@code AztacanTemple} area.<br>
 * This class handles environmental scripts, NPC spawning, and zone-specific mechanics.
 * @author Serenitty
 */
public class AztacanArea extends Script
{
	// NPCs
	private static final int AZTACAN_BOSS = 29228; // Aztacan Boss
	private static final int TRAZENTA = 18970; // Trazenta Boss
	private static final int INIS = 18968; // Inis Boss
	private static final int KAZTAR = 18971; // Kaztar Boss
	private static final int ARCHEON = 18969; // Archeon Boss
	private static final int DEFENSIVE_TOTEM = 18966;
	private static final int SIBEN = 34414; // Teleporter
	
	// Teleports
	private static final Location MIDWAY_GATE = new Location(16794, 218468, -14808);
	private static final Location EASTERN_GATE = new Location(20077, 214846, -14888);
	private static final Location WESTERN_GATE = new Location(13858, 215575, -14897);
	
	// Zone
	private static final ZoneType AZTACAN_ZONE = ZoneManager.getInstance().getZoneById(2922800);
	
	// Misc
	private static final AtomicReference<SpawnTemplate> SPAWNED_MONSTERS = new AtomicReference<>();
	private static final long COMBAT_DURATION = 3600000; // 1 hour
	private static final int[][] RAID_TIMES =
	{
		// @formatter:off
		{ 6, 0 },
		{ 12, 00 },
		{ 18, 00 },
		{ 00, 00 }
		// @formatter:on
	};
	
	private static ArrayList<Npc> _totems = new ArrayList<>();
	private int _totemDefeatCount = 0;
	private Npc _bossInstance;
	
	private static long _eventStartTime = 0;
	private static long _eventEndTime = 0;
	
	private static ScheduledFuture<?> _despawnTask;
	
	private static boolean _inProgress = false;
	
	/**
	 * Initializes the {@code AztacanArea} instance.<br>
	 * Registers all necessary zone IDs and entity interactions.<br>
	 * Schedules the initial area preparation tasks.
	 */
	public AztacanArea()
	{
		final int AZTACAN_ZONEId = AZTACAN_ZONE.getId();
		addExitZoneId(AZTACAN_ZONEId);
		addEnterZoneId(AZTACAN_ZONEId);
		addKillId(TRAZENTA, INIS, KAZTAR, ARCHEON);
		addKillId(AZTACAN_BOSS, DEFENSIVE_TOTEM);
		addAttackId(AZTACAN_BOSS);
		addSpawnId(AZTACAN_BOSS);
		addFirstTalkId(SIBEN);
		
		schedulePreparation();
	}
	
	/**
	 * Handles specific events triggered within the area.<br>
	 * This method processes gate teleports and shop interactions.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the event.
	 * @return The result of the superclass {@code onEvent} method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "The_Midway_Gate":
			{
				teleportCheck(player, 1);
				break;
			}
			case "The_Eastern_Gate":
			{
				teleportCheck(player, 2);
				break;
			}
			case "The_Western_Gate":
			{
				teleportCheck(player, 3);
				break;
			}
			case "Mineral_shop":
			{
				player.setInventoryBlockingStatus(true);
				final ProductList buyList = BuyListData.getInstance().getBuyList(3441401);
				player.sendPacket(new BuyList(buyList, player, npc.getCastleTaxRate(CastleTaxType.BUY)));
				player.sendPacket(new ExBuySellList(player, false));
				break;
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Initializes the monster spawning for the area.<br>
	 * Sets the active spawn data to {@code Before_Mobs}.<br>
	 * Triggers the {@code startBossSpawn()} method.
	 */
	private void spawnMonsters()
	{
		SPAWNED_MONSTERS.set(SpawnData.getInstance().getSpawnByName("Before_Mobs"));
		startBossSpawn();
	}
	
	/**
	 * Initializes the boss spawning sequence for the event.<br>
	 * Clears existing monster groups and creates the {@code AZTACAN_BOSS}.<br>
	 * Sets initial boss states to invulnerable and immobilized.<br>
	 * Schedules the {@code despawnBoss} task after the combat duration.
	 */
	private void startBossSpawn()
	{
		_inProgress = true;
		SPAWNED_MONSTERS.get().getGroups().forEach(SpawnGroup::despawnAll);
		
		_bossInstance = addSpawn(AZTACAN_BOSS, 16793, 215571, -15150, 50874, false, 0, true);
		_bossInstance.setInvul(true);
		_bossInstance.setImmobilized(true);
		_bossInstance.setTargetable(false);
		startSpawnRelicGuards();
		
		_eventStartTime = System.currentTimeMillis();
		_eventEndTime = _eventStartTime + COMBAT_DURATION;
		
		_despawnTask = ThreadPool.schedule(this::despawnBoss, COMBAT_DURATION);
	}
	
	/**
	 * Removes the boss and related entities from the area.<br>
	 * Resets the internal state of the event.<br>
	 * Schedules a task to restore the area after 20000 milliseconds.
	 */
	private void despawnBoss()
	{
		_inProgress = false;
		despawnTotems();
		slowShowUI();
		deSpawnRelicGuard();
		_eventEndTime = 0;
		deleteBoss();
		ThreadPool.schedule(this::restoreArea, 20000);
	}
	
	/**
	 * Initializes the spawning of relic guards.<br>
	 * This method retrieves the {@code boss_guardianmobs} spawn template.<br>
	 * It spawns all NPCs in each group and disables their respawn logic.
	 */
	private void startSpawnRelicGuards()
	{
		final SpawnTemplate defensiveTotems = SpawnData.getInstance().getSpawnByName("boss_guardianmobs");
		if (defensiveTotems != null)
		{
			for (SpawnGroup spawnGroup : defensiveTotems.getGroups())
			{
				spawnGroup.spawnAll();
				for (NpcSpawnTemplate nst : spawnGroup.getSpawns())
				{
					for (Npc npc : nst.getSpawnedNpcs())
					{
						final Spawn spawn = npc.getSpawn();
						if (spawn != null)
						{
							spawn.stopRespawn();
						}
					}
				}
			}
		}
	}
	
	/**
	 * Removes all active relic guard mobs from the world.<br>
	 * This method finds the {@code boss_guardianmobs} spawn template.<br>
	 * It then calls {@code despawnAll()} on every group within that template.
	 */
	private void deSpawnRelicGuard()
	{
		final SpawnTemplate defensiveTotems = SpawnData.getInstance().getSpawnByName("boss_guardianmobs");
		if (defensiveTotems != null)
		{
			for (SpawnGroup spawnGroup : defensiveTotems.getGroups())
			{
				spawnGroup.despawnAll();
			}
		}
	}
	
	/**
	 * Resets the area to its default state.<br>
	 * This method triggers the spawning of all monsters in {@code SPAWNED_MONSTERS}.
	 */
	private void restoreArea()
	{
		SPAWNED_MONSTERS.get().getGroups().forEach(SpawnGroup::spawnAll);
	}
	
	/**
	 * This method is called when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * It checks if the creature is a {@code Player} and shows a UI if an event is in progress.
	 * @param creature The {@code Creature} that entered the zone.
	 * @param zone The type of the {@code ZoneType} being entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer() && (_inProgress))
		{
			slowShowUI();
		}
	}
	
	/**
	 * This method is called when a {@code Creature} leaves a specific {@code ZoneType}.<br>
	 * It checks if the creature is a {@code Player}.<br>
	 * If it is a player, it sends a UI event regarding the ritual end time.
	 * @param creature The {@code Creature} that is leaving the zone.
	 * @param zone The {@code ZoneType} that was just exited.
	 */
	@Override
	public void onExitZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer())
		{
			final Player player = creature.asPlayer();
			player.sendPacket(new ExSendUIEvent(player, true, false, 0, 0, NpcStringId.TIME_TILL_THE_RITUAL_END));
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns in the area.<br>
	 * It broadcasts a ritual message to all players.<br>
	 * It also spawns several defensive totems and schedules a UI display.
	 * @param npc The {@code Npc} instance that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		broadcastScreenMessageToPlayers(NpcStringId.AZTACAN_BEGINS_HIS_RITUAL, 0);
		spawnAndConfigureTotem(DEFENSIVE_TOTEM, 15906, 216533, -15153, 56337, NpcStringId.TRAZENTA);
		spawnAndConfigureTotem(DEFENSIVE_TOTEM, 17736, 216477, -15150, 41088, NpcStringId.INIS);
		spawnAndConfigureTotem(DEFENSIVE_TOTEM, 17717, 214547, -15149, 23561, NpcStringId.KAZTAR);
		spawnAndConfigureTotem(DEFENSIVE_TOTEM, 15835, 214668, -15153, 8696, NpcStringId.ARCHEON);
		ThreadPool.schedule(this::slowShowUI, 6000);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles specific logic for different types of NPCs.<br>
	 * It updates totem states and manages boss conditions.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who killed the NPC.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		switch (npcId)
		{
			case TRAZENTA:
			case INIS:
			case KAZTAR:
			case ARCHEON:
			{
				handleTotemKill(npc);
				final NpcStringId stringId = getNpcStringIdByNpcId(npcId);
				if (stringId != null)
				{
					updateTotemByStringId(stringId);
				}
				break;
			}
			case DEFENSIVE_TOTEM:
			{
				_totemDefeatCount += 1;
				if (_totemDefeatCount == 4)
				{
					_totemDefeatCount = 0;
					_bossInstance.setTargetable(true);
					_bossInstance.setInvul(false);
					_bossInstance.setImmobilized(false);
					broadcastScreenMessageToPlayers(NpcStringId.WHO_DARES_TO_DISTURB_MY_RITUAL, 2);
				}
				break;
			}
			case AZTACAN_BOSS:
			{
				despawnBoss();
				break;
			}
		}
	}
	
	/**
	 * Sends a screen message to all players currently inside the {@code AZTACAN_ZONE}.<br>
	 * It uses the provided {@code NpcStringId} and determines behavior based on the {@code type}.
	 * @param message The unique identifier for the text to display.
	 * @param type The integer used to determine specific message settings.
	 */
	private void broadcastScreenMessageToPlayers(NpcStringId message, int type)
	{
		for (Player player : AZTACAN_ZONE.getPlayersInside())
		{
			if (player != null)
			{
				player.sendPacket(new ExShowScreenMessage(message, ExShowScreenMessage.TOP_CENTER, 6000, true));
				if (type == 2)
				{
					player.sendPacket(new ExShowScreenMessage(message, ExShowScreenMessage.TOP_CENTER, 8000, false));
				}
			}
		}
	}
	
	/**
	 * Spawns a totem NPC at the specified coordinates.<br>
	 * Configures the totem to be invulnerable and non-targetable.<br>
	 * Sets the title string and adds it to the internal list.
	 * @param npcId The unique identifier for the NPC type.
	 * @param x The X coordinate for spawning.
	 * @param y The Y coordinate for spawning.
	 * @param z The Z coordinate for spawning.
	 * @param h The height value for spawning.
	 * @param titleStringId The ID of the string to use as a title.
	 */
	private void spawnAndConfigureTotem(int npcId, int x, int y, int z, int h, NpcStringId titleStringId)
	{
		final Npc totem = addSpawn(npcId, x, y, z, h, false, 0, true);
		totem.setDisplayEffect(1);
		totem.setInvul(true);
		totem.setImmobilized(true);
		totem.setTargetable(false);
		totem.setRandomWalking(false);
		totem.setTitleString(titleStringId);
		totem.setTitle(totem.getName());
		totem.broadcastInfo();
		_totems.add(totem);
	}
	
	/**
	 * Removes all active totems from the game world.<br>
	 * This method iterates through the {@code _totems} list.<br>
	 * It deletes any totem that is not already dead.<br>
	 * Finally, it clears the {@code _totems} collection.
	 */
	private void despawnTotems()
	{
		for (Npc totem : _totems)
		{
			if ((totem != null) && !totem.isDead())
			{
				totem.deleteMe();
			}
		}
		
		_totems.clear();
	}
	
	/**
	 * Handles the logic when a totem is destroyed.<br>
	 * It broadcasts a specific message to all players based on the totem type.<br>
	 * It also stops the respawn for that specific totem.
	 * @param totem The {@code Npc} object representing the totem that was killed.
	 */
	private void handleTotemKill(Npc totem)
	{
		if (totem != null)
		{
			NpcStringId message = null;
			switch (totem.getId())
			{
				case TRAZENTA:
				{
					message = NpcStringId.TRAZENTA_S_SPIRIT_TRAZENTA_S_GUARDIAN_TOTEM_CAN_BE_DESTROYED;
					break;
				}
				case INIS:
				{
					message = NpcStringId.INIS_SPIRIT_INIS_GUARDIAN_TOTEM_CAN_BE_DESTROYED;
					break;
				}
				case KAZTAR:
				{
					message = NpcStringId.KAZTAR_S_SPIRIT_KAZTAR_S_GUARDIAN_TOTEM_CAN_BE_DESTROYED;
					break;
				}
				case ARCHEON:
				{
					message = NpcStringId.ARCHEON_S_SPIRIT_ARCHEON_S_GUARDIAN_TOTEM_CAN_BE_DESTROYED;
					break;
				}
			}
			
			if (message != null)
			{
				broadcastScreenMessageToPlayers(message, 0);
			}
			
			totem.getSpawn().stopRespawn();
		}
	}
	
	/**
	 * Retrieves the {@code NpcStringId} associated with a specific NPC ID.<br>
	 * This method maps internal IDs to their corresponding network string identifiers.
	 * @param npcId The unique identifier of the NPC to look up.
	 * @return The matching {@code NpcStringId}, or {@code null} if no match is found.
	 */
	private NpcStringId getNpcStringIdByNpcId(int npcId)
	{
		switch (npcId)
		{
			case TRAZENTA:
			{
				return NpcStringId.TRAZENTA;
			}
			case INIS:
			{
				return NpcStringId.INIS;
			}
			case KAZTAR:
			{
				return NpcStringId.KAZTAR;
			}
			case ARCHEON:
			{
				return NpcStringId.ARCHEON;
			}
			default:
			{
				return null;
			}
		}
	}
	
	/**
	 * Removes the current boss instance from the game world.<br>
	 * This method checks if {@code _bossInstance} exists and calls its delete method.<br>
	 * It also cancels the active {@code _despawnTask} if it is not {@code null}.
	 */
	private void deleteBoss()
	{
		if (_bossInstance != null)
		{
			_bossInstance.deleteMe();
		}
		
		if (_despawnTask != null)
		{
			_despawnTask.cancel(true);
		}
	}
	
	/**
	 * Updates the status of a totem based on its unique string identifier.<br>
	 * This method finds a specific totem in the list and makes it interactable.<br>
	 * It removes invulnerability and immobilization from the matching totem.
	 * @param stringId The {@code NpcStringId} used to identify which totem to update.
	 */
	private void updateTotemByStringId(NpcStringId stringId)
	{
		for (Npc totem : _totems)
		{
			if ((totem != null) && (totem.getTitleString() == stringId))
			{
				totem.setTargetable(true);
				totem.setInvul(false);
				totem.setImmobilized(false);
				break;
			}
		}
	}
	
	/**
	 * Updates the user interface for players inside the {@code AZTACAN_ZONE}.<br>
	 * It displays the remaining time if an event is in progress.<br>
	 * If no event is active, it shows that the ritual has ended.
	 */
	private void slowShowUI()
	{
		if (_inProgress)
		{
			final long currentTime = System.currentTimeMillis();
			final long remainingTime = _eventEndTime - currentTime;
			final int combatDurationInSeconds = (int) (remainingTime / 1000);
			for (Player player : AZTACAN_ZONE.getPlayersInside())
			{
				if (player != null)
				{
					AZTACAN_ZONE.broadcastPacket(new ExSendUIEvent(player, false, false, combatDurationInSeconds, 0, NpcStringId.TIME_TILL_THE_RITUAL_END));
				}
			}
		}
		else
		{
			for (Player player : AZTACAN_ZONE.getPlayersInside())
			{
				if (player != null)
				{
					AZTACAN_ZONE.broadcastPacket(new ExSendUIEvent(player, true, false, 0, 0, NpcStringId.TIME_TILL_THE_RITUAL_END));
					broadcastScreenMessageToPlayers(NpcStringId.AZTACAN_S_RITUAL_IS_OVER, 0);
				}
			}
		}
	}
	
	/**
	 * Handles the dialogue for a player's first interaction with an {@code Npc}.<br>
	 * This method checks if the {@code npc} is the specific character {@code SIBEN}.<br>
	 * If it matches, it returns the corresponding HTML file content.<br>
	 * Otherwise, it returns {@code null}.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the dialogue text or {@code null}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (npc.getId() == SIBEN)
		{
			return getHtm(player, "34414.htm");
		}
		
		return null;
	}
	
	/**
	 * Checks if a player can teleport to a specific location based on the {@code locationId}.<br>
	 * It verifies if the player has enough adena to pay the required fee.<br>
	 * If successful, it teleports the player to the destination.
	 * @param player The {@code Player} attempting to use the teleport.
	 * @param locationId The unique identifier for the target destination.
	 */
	public void teleportCheck(Player player, int locationId)
	{
		int requiredMoney = 0;
		Location location = null;
		switch (locationId)
		{
			case 1:
			{
				requiredMoney = 100000;
				location = MIDWAY_GATE;
				break;
			}
			case 2:
			{
				requiredMoney = 100000;
				location = EASTERN_GATE;
				break;
			}
			case 3:
			{
				requiredMoney = 100000;
				location = WESTERN_GATE;
				break;
			}
			case 4:
			{
				// TODO: Multisell
				break;
			}
			default:
			{
				return;
			}
		}
		
		if (!player.destroyItemByItemId(ItemProcessType.FEE, Inventory.ADENA_ID, requiredMoney, player, true))
		{
			player.sendPacket(SystemMessageId.NOT_ENOUGH_MONEY_TO_USE_THE_FUNCTION);
			return;
		}
		
		player.teleToLocation(location);
	}
	
	/**
	 * Schedules the monster spawning events based on the defined raid times.<br>
	 * It calculates the delay until the next occurrence for each scheduled time.<br>
	 * The {@code spawnMonsters} method is then queued to run periodically.
	 */
	private void schedulePreparation()
	{
		for (int i = 0; i < RAID_TIMES.length; i++)
		{
			final int hour = RAID_TIMES[i][0];
			final int minute = RAID_TIMES[i][1];
			final long currentTimeMillis = System.currentTimeMillis();
			
			final Calendar calendar = Calendar.getInstance();
			calendar.set(Calendar.HOUR_OF_DAY, hour);
			calendar.set(Calendar.MINUTE, minute);
			calendar.set(Calendar.SECOND, 0);
			
			if (calendar.getTimeInMillis() <= currentTimeMillis)
			{
				calendar.add(Calendar.DAY_OF_YEAR, 1);
			}
			
			final long timeUntilNextExecution = calendar.getTimeInMillis() - currentTimeMillis;
			ThreadPool.scheduleAtFixedRate(this::spawnMonsters, timeUntilNextExecution, TimeUnit.DAYS.toMillis(1));
		}
	}
	
	/**
	 * This is the main entry point for the {@code AztacanArea} class.<br>
	 * It initializes a new instance of the area manager.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new AztacanArea();
	}
}
