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
package instances.DwellingOfSpirits;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.TeleportWhereType;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExSendUIEvent;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.OnEventTrigger;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the logic and events for the {@code DwellingOfSpirits} instance.<br>
 * This class manages player interactions, NPC spawns, and script triggers within this specific zone.
 * @author Serenitty
 */
public class DwellingOfSpirits extends InstanceScript
{
	private static final int PORTAL_OPEN_CHANCE = 40;
	
	// CRITICAL NPCs
	private static final int RUIP = 22273;
	private static final int FAIRY_C1 = 22271;
	private static final int FAIRY_C2 = 22272;
	private static final int SEALSTONE = 34178;
	private static final int ANIMAEL = 34176;
	private static final int PORTAL_EVENT_FIRE = 15969;
	private static final int PORTAL_EVENT_WATER = 15970;
	private static final int PORTAL_EVENT_EARTH = 15972;
	private static final int PORTAL_EVENT_WIND = 15971;
	
	private static final int KING_PROCELLA = 29107;
	private static final int KING_PETRAM = 29108;
	private static final int KING_IGNIS = 29105;
	private static final int KING_NEBULA = 29106;
	
	// Entrace Portal Triggers
	private static final int WIND_FIRST_TRIGGER_1 = 16158880;
	private static final int WIND_FIRST_TRIGGER_2 = 16158882;
	private static final int EARTH_FIRST_TRIGGER_1 = 16156660;
	private static final int EARTH_FIRST_TRIGGER_2 = 16156662;
	private static final int FIRE_FIRST_TRIGGER_1 = 16155550;
	private static final int FIRE_FIRST_TRIGGER_2 = 16155552;
	private static final int WATER_FIRST_TRIGGER_1 = 16157770;
	private static final int WATER_FIRST_TRIGGER_2 = 16157772;
	
	// @formatter:off
	private static final int[][] PORTAL_TRIGGER_IDS = 
	{
	    { 16158880, 16158882 },
	    { 16156660, 16156662 },
	    { 16155550, 16155552 },
	    { 16157770, 16157772 }
	};
	
	private static final Location IGNIS_FIRE_L = new Location(202374, 168153, -15485);
	private static final Location PETRAM_EARTH_L = new Location(222081, 190538, -15485);
	private static final Location NEBULA_WATER_L = new Location(222149, 168087, -15485);
	private static final Location PROCELLA_WIN_L = new Location(212884, 178847, -15485);
	
	private static final Location PETRAM_EARTH_RETURN_L = new Location(-114321, -77262, -11445);
	private static final Location IGNIS_FIRE_RETURN_L = new Location(-114322, -77262, -11445);
	private static final Location NEBULA_WATER_RETURN_L = new Location(-114323, -77262, -11445);
	private static final Location PROCELLA_WIN_RETURN_L = new Location(-114324, -77262, -11445);
	
	private static final int[][][] portalConfigs = 
	{
	    {{EARTH_FIRST_TRIGGER_1, EARTH_FIRST_TRIGGER_2, KING_PETRAM}},
	    {{FIRE_FIRST_TRIGGER_1, FIRE_FIRST_TRIGGER_2, KING_IGNIS}},
	    {{WATER_FIRST_TRIGGER_1, WATER_FIRST_TRIGGER_2, KING_NEBULA}},
	    {{WIND_FIRST_TRIGGER_1, WIND_FIRST_TRIGGER_2, KING_PROCELLA}}
	};

	private static final int[][] portalSpawnCoordinates = 
	{
	    {222063, 191514, -15486, 50142},  
	    {202350, 169121, -15484, 48103},  
	    {222127, 169057, -15486, 48730},  
	    {212862, 179828, -15489, 48103}   
	};
	// @formatter:on
	
	private static final int TEMPLATE_ID = 214;
	
	private static final Map<Integer, NpcStringId> PORTAL_MSG = new HashMap<>();
	static
	{
		PORTAL_MSG.put(0, NpcStringId.DIMENSIONAL_DOOR_TO_THE_SPIRIT_OF_EARTH_IS_OPEN);
		PORTAL_MSG.put(1, NpcStringId.DIMENSIONAL_DOOR_TO_THE_SPIRIT_OF_FIRE_IS_OPEN);
		PORTAL_MSG.put(2, NpcStringId.DIMENSIONAL_DOOR_TO_THE_SPIRIT_OF_WATER_IS_OPEN);
		PORTAL_MSG.put(3, NpcStringId.DIMENSIONAL_DOOR_TO_THE_SPIRIT_OF_WIND_IS_OPEN);
		PORTAL_MSG.put(4, NpcStringId.SEAL_STONE_DISAPPEARS_AFTER_RESONATING_WITH_THE_STATUE);
	}
	
	// Zone
	private static final int DWELLING_CENTRAL = 21400000;
	
	private static final int IGNIS_PORTAL_ENTER_ID = 202201;
	private static final int PETRAM_PORTAL_ENTER_ID = 202202;
	private static final int NEBULA_PORTAL_ENTER_ID = 202203;
	private static final int PROCELLA_PORTAL_ENTER_ID = 202204;
	
	// Portals return IDs
	private static final int IGNIS_PORTAL_RETURN_ID = 202205;
	private static final int PETRAM_PORTAL_RETURN_ID = 202206;
	private static final int NEBULA_PORTAL_RETURN_ID = 202207;
	private static final int PROCELLA_PORTAL_RETURN_ID = 202208;
	
	/**
	 * Initializes the {@code DwellingOfSpirits} instance script.<br>
	 * This constructor registers all required NPCs, zones, and events.<br>
	 * It sets up the logic for boss encounters and portal transitions.
	 */
	public DwellingOfSpirits()
	{
		super(TEMPLATE_ID);
		addKillId(KING_PETRAM, KING_NEBULA, KING_PROCELLA, KING_IGNIS);
		addKillId(FAIRY_C1, FAIRY_C2, RUIP);
		addAttackId(KING_PETRAM, KING_NEBULA, KING_PROCELLA, KING_IGNIS);
		addSpawnId(KING_NEBULA);
		addFirstTalkId(ANIMAEL, SEALSTONE);
		addTalkId(ANIMAEL);
		addStartNpc(SEALSTONE);
		addCreatureSeeId(ANIMAEL);
		addEnterZoneId(DWELLING_CENTRAL);
		addEnterZoneId(IGNIS_PORTAL_ENTER_ID, IGNIS_PORTAL_RETURN_ID);
		addEnterZoneId(PETRAM_PORTAL_ENTER_ID, PETRAM_PORTAL_RETURN_ID);
		addEnterZoneId(NEBULA_PORTAL_ENTER_ID, NEBULA_PORTAL_RETURN_ID);
		addEnterZoneId(PROCELLA_PORTAL_ENTER_ID, PROCELLA_PORTAL_RETURN_ID);
		addInstanceEnterId(TEMPLATE_ID);
		addInstanceLeaveId(TEMPLATE_ID);
	}
	
	/**
	 * Handles specific events triggered within the instance.<br>
	 * It processes logic for entering the instance and teleporting players.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "ENTER":
			{
				if (player.isInParty())
				{
					final Party party = player.getParty();
					final boolean isInCC = party.isInCommandChannel();
					final List<Player> members = (isInCC) ? party.getCommandChannel().getMembers() : party.getMembers();
					for (Player member : members)
					{
						if (!member.isInsideRadius3D(npc, 1000))
						{
							player.sendMessage("Player " + member.getName() + " must go closer to Parme.");
						}
						
						enterInstance(member, npc, TEMPLATE_ID);
					}
				}
				else if (player.isGM())
				{
					enterInstance(player, npc, TEMPLATE_ID);
					player.sendMessage("SYS: You have entered as GM/Admin to Dwelling.");
				}
				else
				{
					if (!player.isInsideRadius3D(npc, 1000))
					{
						player.sendMessage("You must go closer to Parme.");
					}
					
					enterInstance(player, npc, TEMPLATE_ID);
				}
				break;
			}
			case "TELEPORT":
			{
				final Instance instance = player.getInstanceWorld();
				if (instance != null)
				{
					instance.finishInstance();
					player.teleToLocation(TeleportWhereType.TOWN, null);
				}
				break;
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles logic triggered when an {@code Npc} is killed.<br>
	 * This method checks for specific boss kills to open portals or progress the instance.<br>
	 * It updates world parameters and triggers portal spawning based on random chances.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance instance = npc.getInstanceWorld();
		final StatSet worldParameters = instance.getParameters();
		final int totalBossDefeatCount = worldParameters.getInt("totalBossDefeatCount", 0);
		switch (npc.getId())
		{
			case RUIP:
			case FAIRY_C1:
			case FAIRY_C2:
			{
				if (Rnd.get(100) <= PORTAL_OPEN_CHANCE)
				{
					int portalId = Rnd.get(4);
					boolean isPortalOpened = worldParameters.getBoolean("portal" + portalId + "Opened", false);
					
					if (!isPortalOpened)
					{
						final int status = instance.getStatus();
						if (status > totalBossDefeatCount)
						{
							return;
						}
						
						instance.setStatus(status + 1);
						openPortal(player, portalId, instance);
						worldParameters.set("portal" + portalId + "Opened", true);
					}
				}
				break;
			}
			case KING_PETRAM:
			case KING_PROCELLA:
			case KING_IGNIS:
			case KING_NEBULA:
			{
				spawnExitPortal(instance, player, npc.getId());
				checkGeneralResidenceStages(npc, instance);
				break;
			}
		}
	}
	
	/**
	 * Handles logic when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * This method checks if the creature is a player and updates world parameters.<br>
	 * It also manages teleportation for portals based on zone IDs and residence status.
	 * @param creature The {@code Creature} entering the zone.
	 * @param zone The {@code ZoneType} that was entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		final Instance instance = creature.getInstanceWorld();
		if ((instance != null) && creature.isPlayer())
		{
			final StatSet worldParameters = instance.getParameters();
			final int zoneId = zone.getId();
			if (zoneId == DWELLING_CENTRAL)
			{
				worldParameters.set("InsideResidence", true);
				handleCentralZone(instance, worldParameters);
			}
			
			final int portalId = getPortalIdByZone(zoneId);
			final Location[] locations = getLocationsForPortal(portalId);
			if ((portalId >= 0) && (locations[0] != null))
			{
				final boolean isPortalOpened = worldParameters.getBoolean("portal" + portalId + "Opened", false);
				final boolean isPortalExitOpened = worldParameters.getBoolean("portalExit" + portalId, false);
				final boolean insideResidence = worldParameters.getBoolean("InsideResidence", false);
				if (isPortalOpened && (insideResidence))
				{
					creature.teleToLocation(locations[0], instance);
					worldParameters.set("InsideResidence", false);
				}
				
				if (isPortalExitOpened && (!insideResidence))
				{
					creature.teleToLocation(locations[1], instance);
				}
			}
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} speaks to an {@code Npc} for the first time.<br>
	 * It checks if the NPC is {@code ANIMAEL} and returns a specific dialogue file.<br>
	 * If it is not, it initializes the instance event for the player.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the dialogue file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (npc.getId() == ANIMAEL)
		{
			return "34176.htm";
		}
		
		if (!player.getInstanceWorld().getParameters().getBoolean("PlayerEnter", false))
		{
			player.getInstanceWorld().setParameter("PlayerEnter", true);
			player.getInstanceWorld().setDuration(org.l2jmobius.gameserver.config.custom.InstanceSchedulesConfig.getEffectiveInstanceDuration(player.getInstanceWorld().getTemplateId(), 30));
			startEvent(npc, player);
		}
		
		return super.onFirstTalk(npc, player);
	}
	
	/**
	 * Opens a specific portal for a player within an instance.<br>
	 * This method spawns the required NPC and sets necessary parameters.<br>
	 * It also sends a screen message to the player if one exists for the ID.
	 * @param player The {@code Player} who is interacting with the portal.
	 * @param id The unique identifier of the portal to open.
	 * @param instance The {@code Instance} where the portal will be spawned.
	 */
	private void openPortal(Player player, int id, Instance instance)
	{
		if ((id >= 0) && (id < portalSpawnCoordinates.length))
		{
			final int[] coordinates = portalSpawnCoordinates[id];
			final int trigger1 = portalConfigs[id][0][0];
			final int trigger2 = portalConfigs[id][0][1];
			final int kingId = portalConfigs[id][0][2];
			
			if ((id >= 0) && (id < PORTAL_MSG.size()))
			{
				NpcStringId portalMessage = PORTAL_MSG.get(id);
				player.sendPacket(new ExShowScreenMessage(2, -1, 2, 0, 0, 0, 0, true, 8000, false, null, portalMessage, null));
			}
			
			addSpawn(kingId, coordinates[0], coordinates[1], coordinates[2], coordinates[3], false, 0, false, instance.getId());
			
			instance.setParameter("TRIGGER_1_" + id, trigger1);
			instance.setParameter("TRIGGER_2_" + id, trigger2);
			
			instance.broadcastPacket(new OnEventTrigger(trigger1, true));
			instance.broadcastPacket(new OnEventTrigger(trigger2, true));
		}
	}
	
	/**
	 * Spawns the exit portal based on a specific boss defeat.<br>
	 * It updates the world parameters and places the NPC at the correct location.
	 * @param instance The {@code Instance} where the portal will be spawned.
	 * @param player The {@code Player} who triggered the event.
	 * @param bossId The unique identifier of the defeated boss.
	 */
	private void spawnExitPortal(Instance instance, Player player, int bossId)
	{
		final Npc portal;
		final int portalId;
		final Location portalLocation;
		
		final StatSet worldParameters = instance.getParameters();
		worldParameters.set("portalExit" + getPortalByBossId(bossId), true);
		
		switch (bossId)
		{
			case KING_PROCELLA:
			{
				portalId = PORTAL_EVENT_WIND;
				portalLocation = new Location(212863, 181090, -15487);
				break;
			}
			case KING_PETRAM:
			{
				portalId = PORTAL_EVENT_EARTH;
				portalLocation = new Location(222065, 192767, -15488);
				break;
			}
			case KING_IGNIS:
			{
				portalId = PORTAL_EVENT_FIRE;
				portalLocation = new Location(202349, 170533, -15488);
				break;
			}
			case KING_NEBULA:
			{
				portalId = PORTAL_EVENT_WATER;
				portalLocation = new Location(222127, 170488, -15488);
				break;
			}
			default:
			{
				return;
			}
		}
		
		portal = addSpawn(portalId, portalLocation, false, 0, false, instance.getId());
		if (portal != null)
		{
			portal.setDisplayEffect(1);
		}
	}
	
	/**
	 * Retrieves the specific portal ID associated with a boss. <br>
	 * It maps each boss to its corresponding exit point.
	 * @param bossId The unique identifier of the boss.
	 * @return The integer ID of the portal, or -1 if no match is found.
	 */
	private int getPortalByBossId(int bossId)
	{
		switch (bossId)
		{
			case KING_PETRAM:
			{
				return 0;
			}
			case KING_IGNIS:
			{
				return 1;
			}
			case KING_NEBULA:
			{
				return 2;
			}
			case KING_PROCELLA:
			{
				return 3;
			}
			default:
			{
				return -1;
			}
		}
	}
	
	/**
	 * Retrieves the specific portal identifier based on a given zone ID.<br>
	 * This method maps various entrance and return zones to their corresponding portal numbers.<br>
	 * It returns -1 if the provided {@code zoneId} does not match any known portal zone.
	 * @param zoneId The unique identifier of the zone to check.
	 * @return The integer ID of the portal, or -1 if no match is found.
	 */
	private int getPortalIdByZone(int zoneId)
	{
		switch (zoneId)
		{
			case PETRAM_PORTAL_ENTER_ID:
			case PETRAM_PORTAL_RETURN_ID:
			{
				return 0;
			}
			case IGNIS_PORTAL_ENTER_ID:
			case IGNIS_PORTAL_RETURN_ID:
			{
				return 1;
			}
			case NEBULA_PORTAL_ENTER_ID:
			case NEBULA_PORTAL_RETURN_ID:
			{
				return 2;
			}
			case PROCELLA_PORTAL_ENTER_ID:
			case PROCELLA_PORTAL_RETURN_ID:
			{
				return 3;
			}
			default:
			{
				return -1;
			}
		}
	}
	
	/**
	 * Retrieves the specific coordinates for a given portal.<br>
	 * This method maps a {@code portalId} to its corresponding entry and return points.
	 * @param portalId The unique identifier of the portal to look up.
	 * @return An array of {@code Location} objects containing the start and end points.
	 */
	private Location[] getLocationsForPortal(int portalId)
	{
		final Location[] locations = new Location[2];
		
		switch (portalId)
		{
			case 0:
			{
				locations[0] = PETRAM_EARTH_L;
				locations[1] = PETRAM_EARTH_RETURN_L;
				break;
			}
			case 1:
			{
				locations[0] = IGNIS_FIRE_L;
				locations[1] = IGNIS_FIRE_RETURN_L;
				break;
			}
			case 2:
			{
				locations[0] = NEBULA_WATER_L;
				locations[1] = NEBULA_WATER_RETURN_L;
				break;
			}
			case 3:
			{
				locations[0] = PROCELLA_WIN_L;
				locations[1] = PROCELLA_WIN_RETURN_L;
				break;
			}
		}
		
		return locations;
	}
	
	/**
	 * Checks the current progress of the residence stages.<br>
	 * It updates the defeat count for specific bosses in the {@code Instance}.<br>
	 * If enough bosses are defeated, it triggers a group spawn and despawns others.
	 * @param npc The {@code Npc} being interacted with to identify the boss.
	 * @param instance The current {@code Instance} where the logic is applied.
	 */
	private void checkGeneralResidenceStages(Npc npc, Instance instance)
	{
		final StatSet worldParameters = instance.getParameters();
		final int portalId = getPortalByBossId(npc.getId());
		if ((portalId >= 0) && (portalId < portalConfigs.length))
		{
			final String bossDefeatCountKey = "bossOfPortal_" + portalId + "_defeat_count";
			final int currentDefeatCount = worldParameters.getInt(bossDefeatCountKey, 0);
			final int newDefeatCount = currentDefeatCount + 1;
			worldParameters.set(bossDefeatCountKey, newDefeatCount);
		}
		
		int totalBossDefeatCount = 0;
		for (int i = 0; i < portalConfigs.length; i++)
		{
			final String bossDefeatCountKey = "bossOfPortal_" + i + "_defeat_count";
			totalBossDefeatCount += worldParameters.getInt(bossDefeatCountKey, 0);
		}
		
		worldParameters.set("totalBossDefeatCount", totalBossDefeatCount);
		
		if (totalBossDefeatCount >= 4)
		{
			instance.spawnGroup("animael");
			instance.despawnGroup("ruipwave_1");
			instance.despawnGroup("NormalMobs");
		}
	}
	
	/**
	 * Processes the logic for the central zone of the instance.<br>
	 * It iterates through all defined portal trigger IDs.<br>
	 * If both triggers are valid in {@code worldParameters}, it broadcasts an {@code OnEventTrigger} to the instance.
	 * @param instance The current {@code Instance} object.
	 * @param worldParameters The {@code StatSet} containing configuration values.
	 */
	private void handleCentralZone(Instance instance, StatSet worldParameters)
	{
		for (int id = 0; id < PORTAL_TRIGGER_IDS.length; id++)
		{
			final int trigger1 = worldParameters.getInt("TRIGGER_1_" + id, -1);
			final int trigger2 = worldParameters.getInt("TRIGGER_2_" + id, -1);
			if ((trigger1 != -1) && (trigger2 != -1))
			{
				instance.broadcastPacket(new OnEventTrigger(trigger1, true));
				instance.broadcastPacket(new OnEventTrigger(trigger2, true));
			}
		}
	}
	
	/**
	 * Starts the instance event sequence.<br>
	 * Updates the instance state to running and broadcasts a UI update to the player.<br>
	 * Spawns specific mob groups and handles special NPC logic.
	 * @param npc The {@code Npc} that triggered the event.
	 * @param player The {@code Player} who initiated the action.
	 */
	private void startEvent(Npc npc, Player player)
	{
		final Instance instance = player.getInstanceWorld();
		instance.setParameter("Running", true);
		player.getInstanceWorld().broadcastPacket(new ExSendUIEvent(player, false, false, (int) (instance.getRemainingTime() / 1000), 0, NpcStringId.TIME_LEFT));
		player.sendPacket(new ExShowScreenMessage(2, -1, 2, 0, 0, 0, 0, true, 8000, false, null, PORTAL_MSG.get(4), null));
		instance.spawnGroup("ruipwave_1");
		instance.spawnGroup("NormalMobs");
		
		if (npc.getId() == SEALSTONE)
		{
			instance.despawnGroup("sealstone");
		}
	}
	
	/**
	 * This method is called when a {@code Player} enters an {@code Instance}.<br>
	 * It checks if the instance is currently running and has time remaining.<br>
	 * If both conditions are met, it sends a UI event to show the remaining time.
	 * @param player The {@code Player} who entered the instance.
	 * @param instance The {@code Instance} being entered.
	 */
	@Override
	public void onInstanceEnter(Player player, Instance instance)
	{
		if ((instance.getRemainingTime() > 0) && instance.getParameters().getBoolean("Running", false))
		{
			player.sendPacket(new ExSendUIEvent(player, false, false, (int) (instance.getRemainingTime() / 1000), 0, NpcStringId.TIME_LEFT));
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} leaves an {@code Instance}.<br>
	 * This method sends a UI event to hide the time remaining display.
	 * @param player The {@code Player} who is leaving the instance.
	 * @param instance The {@code Instance} that was just exited.
	 */
	@Override
	public void onInstanceLeave(Player player, Instance instance)
	{
		player.sendPacket(new ExSendUIEvent(player, false, false, 0, 0, NpcStringId.TIME_LEFT));
	}
	
	/**
	 * This is the entry point for the {@code DwellingOfSpirits} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new DwellingOfSpirits();
	}
}
