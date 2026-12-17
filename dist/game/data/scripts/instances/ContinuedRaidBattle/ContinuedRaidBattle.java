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
package instances.ContinuedRaidBattle;

import java.util.List;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.TeleportWhereType;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExSendUIEvent;

/**
 * Manages the logic for a continuous raid battle instance.<br>
 * This script handles the spawning of enemies and progression of the raid event.<br>
 * It ensures that players can participate in an ongoing combat scenario within the {@code Instance}.
 * @URL https://l2wiki.com/essence/events_and_promos/2040.html
 * @author Serenitty
 */
public class ContinuedRaidBattle extends InstanceScript
{
	// Items
	private static final int TRIAL_BAMIUM = 97784;
	private static final int TRIAL_BEHEMOTH = 97785;
	private static final int TRIAL_GLAKIAS = 97786;
	
	// NPCs
	private static final int BEIRON = 34195;
	private static final int BAIUM = 18913;
	private static final int IMMORTAL_BAIUM = 18914;
	private static final int BEHEMOTH = 18916;
	private static final int ULTIMATE_BEHEMOTH = 18917;
	private static final int GLAKIAS = 18827;
	private static final int GLAKIAS_DREADFUL = 18838;
	private static final int ZAKEN = 18909;
	private static final int QEEN_ANT = 18910;
	private static final int ORFEN = 18911;
	private static final int CORE = 18912;
	
	// Locations
	private static final Location TO_QUEEN_ANT_LOCATION = new Location(-21612, 183106, -5724);
	private static final Location TO_ORFEN_LOCATION = new Location(45217, 17127, -4398);
	private static final Location TO_CORE_LOCATION = new Location(17721, 110395, -6657);
	private static final Location TO_BAIUM_LOCATION = new Location(115432, 16396, 10077);
	private static final Location TO_BEHEMOTH_LOCATION = new Location(153698, 121570, -3809);
	private static final Location TO_GLAKIAS_LOCATION = new Location(114715, -114123, -11207);
	
	// Zones
	private static final ZoneType ZAKEN_PORTAL_ENTER_ID = ZoneManager.getInstance().getZoneByName("zaken_portal_enter");
	private static final ZoneType QEEN_ANT_PORTAL_ENTER_ID = ZoneManager.getInstance().getZoneByName("queen_ant_portal_enter");
	private static final ZoneType ORFEN_PORTAL_ENTER_ID = ZoneManager.getInstance().getZoneByName("orfen_portal_enter");
	private static final ZoneType CORE_PORTAL_ENTER_ID = ZoneManager.getInstance().getZoneByName("core_portal_enter");
	
	// Misc
	private static final long BOSS_COMBAT_LIMIT = 1 * 600_000; // 10 mins
	private static final int EVENT_PORTALCOLOR = 15987;
	private static final int TEMPLATE_ID = 2000;
	
	/**
	 * Initializes the {@code ContinuedRaidBattle} instance script.<br>
	 * Registers all necessary event IDs and NPC interactions.<br>
	 * Sets up the logic for zone entries, kills, and spawns.
	 */
	private ContinuedRaidBattle()
	{
		super(TEMPLATE_ID);
		
		addInstanceCreatedId(TEMPLATE_ID);
		addInstanceEnterId(TEMPLATE_ID);
		addInstanceLeaveId(TEMPLATE_ID);
		addInstanceDestroyId(TEMPLATE_ID);
		addSpawnId(EVENT_PORTALCOLOR, ZAKEN);
		addCreatureSeeId(EVENT_PORTALCOLOR);
		addKillId(ZAKEN, QEEN_ANT, ORFEN, CORE);
		addKillId(BAIUM, IMMORTAL_BAIUM, BEHEMOTH, GLAKIAS, GLAKIAS_DREADFUL);
		addEnterZoneId(ZAKEN_PORTAL_ENTER_ID.getId());
		addEnterZoneId(QEEN_ANT_PORTAL_ENTER_ID.getId());
		addEnterZoneId(ORFEN_PORTAL_ENTER_ID.getId());
		addEnterZoneId(CORE_PORTAL_ENTER_ID.getId());
		
		addTalkId(BEIRON);
		addFirstTalkId(BEIRON);
	}
	
	/**
	 * Handles specific script events for the Continued Raid Battle.<br>
	 * It manages instance entry, boss spawning, teleportation, and rewards.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} associated with the event.
	 * @param player The {@code Player} involved in the action.
	 * @return The result of the super method call or {@code null}.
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
					player.sendMessage("SYS: You have entered as GM/Admin to Continued Raid.");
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
			case "FINAL_BOSS":
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					final int randomChance = Rnd.get(100);
					final int worldId = world.getId();
					if (randomChance < 70)
					{
						addSpawn(GLAKIAS, 114713, -114799, -11209, 16145, false, 0, false, worldId);
						world.getParameters().set("finalLoc", 2);
					}
					else if (randomChance < 60)
					{
						addSpawn(BEHEMOTH, 154363, 121253, -3809, 16145, false, 0, false, worldId);
						world.getParameters().set("finalLoc", 3);
					}
					else if (randomChance < 20)
					{
						addSpawn(GLAKIAS_DREADFUL, 114713, -114799, -11209, 16145, false, 0, false, worldId);
						world.getParameters().set("finalLoc", 2);
					}
					else if (randomChance < 15)
					{
						addSpawn(IMMORTAL_BAIUM, 115740, 17146, 10075, 37604, false, 0, false, worldId);
						world.getParameters().set("finalLoc", 1);
					}
					else if (randomChance < 10)
					{
						addSpawn(ULTIMATE_BEHEMOTH, 154363, 121253, -3809, 16145, false, 0, false, worldId);
						world.getParameters().set("finalLoc", 3);
					}
					else
					{
						addSpawn(BAIUM, 115740, 17146, 10075, 37604, false, 0, false, worldId);
						world.getParameters().set("finalLoc", 1);
					}
					
					world.spawnGroup("Stage4_Core_portal");
				}
				break;
			}
			case "TELEPORT":
			{
				final Instance world = player.getInstanceWorld();
				if (world != null)
				{
					world.removePlayer(player);
					player.teleToLocation(TeleportWhereType.TOWN, null);
				}
				break;
			}
			case "REWARD":
			{
				if (!player.getVariables().getBoolean(PlayerVariables.DAILY_CONTINUED_RAID_GET_REWARD, false))
				{
					final Instance world = player.getInstanceWorld();
					if (world != null)
					{
						final int location = world.getParameters().getInt("finalLoc", 0);
						if (location == 1)
						{
							player.addItem(ItemProcessType.REWARD, TRIAL_BAMIUM, 1, player, true);
						}
						else if (location == 2)
						{
							player.addItem(ItemProcessType.REWARD, TRIAL_GLAKIAS, 1, player, true);
						}
						else
						{
							player.addItem(ItemProcessType.REWARD, TRIAL_BEHEMOTH, 1, player, true);
						}
						
						player.getVariables().set(PlayerVariables.DAILY_CONTINUED_RAID_GET_REWARD, true);
					}
				}
				else
				{
					player.sendMessage("You claimed the item.");
					return null;
				}
				break;
			}
			case "CHECK_TIME":
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					int currentStage = world.getParameters().getInt("continued_raid_stage", 0);
					int remainingTime = getRemainingTime(world);
					
					if ((remainingTime <= 600) && (currentStage <= 3))
					{
						world.finishInstance();
					}
				}
				break;
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles logic when a {@code Creature} enters a specific {@code ZoneType}.<br>
	 * This method teleports players to the next location based on the zone they entered.<br>
	 * It also triggers a UI event for the player after a short delay.
	 * @param creature The {@code Creature} that entered the zone.
	 * @param zone The type of {@code ZoneType} being entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		final Instance world = creature.getInstanceWorld();
		if (creature.isPlayer() && (world != null))
		{
			final int zoneId = zone.getId();
			
			// Zaken Portal -> Takes you to Queen Ant.
			if (zoneId == ZAKEN_PORTAL_ENTER_ID.getId())
			{
				creature.teleToLocation(TO_QUEEN_ANT_LOCATION, world);
			}
			// Queen Ant Portal -> Takes you to Orfen.
			else if (zoneId == QEEN_ANT_PORTAL_ENTER_ID.getId())
			{
				creature.teleToLocation(TO_ORFEN_LOCATION, world);
			}
			// Orfen Portal -> Takes you to the Core.
			else if (zoneId == ORFEN_PORTAL_ENTER_ID.getId())
			{
				creature.teleToLocation(TO_CORE_LOCATION, world);
			}
			// Core Portal -> Takes you to a Random Final Boss.
			else if (zoneId == CORE_PORTAL_ENTER_ID.getId())
			{
				final int location = world.getParameters().getInt("finalLoc", 0);
				if (location == 1)
				{
					creature.teleToLocation(TO_BAIUM_LOCATION, world);
				}
				else if (location == 2)
				{
					creature.teleToLocation(TO_GLAKIAS_LOCATION, world);
				}
				else if (location == 3)
				{
					creature.teleToLocation(TO_BEHEMOTH_LOCATION, world);
				}
			}
			
			sendUIEventWithDelay(creature.asPlayer(), world, 1);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It updates the raid stage and triggers specific rewards or events based on the NPC ID.<br>
	 * The logic handles portal spawning, messages, and instance completion.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		final int currentStage = world.getParameters().getInt("continued_raid_stage", 0);
		world.getParameters().set("continued_raid_stage", currentStage + 1);
		
		switch (npc.getId())
		{
			case ZAKEN:
			{
				world.spawnGroup("Stage1_zaken_portal");
				broadcastScreenMessageToPlayers(NpcStringId.A_DIMENSIONAL_DOOR_HAS_BEEN_OPENED_TO_THE_FOLLOWING_LOCATIONS, npc, 0);
				break;
			}
			case QEEN_ANT:
			{
				world.spawnGroup("Stage2_QueenAnt_portal");
				broadcastScreenMessageToPlayers(NpcStringId.A_DIMENSIONAL_DOOR_HAS_BEEN_OPENED_TO_THE_FOLLOWING_LOCATIONS, npc, 0);
				break;
			}
			case ORFEN:
			{
				world.spawnGroup("Stage3_Orfen_portal");
				broadcastScreenMessageToPlayers(NpcStringId.A_DIMENSIONAL_DOOR_HAS_BEEN_OPENED_TO_THE_FOLLOWING_LOCATIONS, npc, 0);
				break;
			}
			case CORE:
			{
				startQuestTimer("FINAL_BOSS", 1000, npc, killer);
				broadcastScreenMessageToPlayers(NpcStringId.A_DIMENSIONAL_DOOR_HAS_BEEN_OPENED_TO_THE_FOLLOWING_LOCATIONS, npc, 0);
				break;
			}
			case BAIUM:
			case IMMORTAL_BAIUM:
			{
				broadcastScreenMessageToPlayers(NpcStringId.YOU_HAVE_DEFEATED_BAIUM_GET_YOUR_REWARD_FROM_BEIRON, npc, 0);
				world.spawnGroup("beiron_baium_reward");
				break;
			}
			case ULTIMATE_BEHEMOTH:
			case BEHEMOTH:
			{
				broadcastScreenMessageToPlayers(NpcStringId.YOU_HAVE_DEFEATED_BEHEMOTH_GET_YOUR_REWARD_FROM_BEIRON, npc, 0);
				world.spawnGroup("beiron_behemoth_reward");
				break;
			}
			case GLAKIAS:
			case GLAKIAS_DREADFUL:
			{
				broadcastScreenMessageToPlayers(NpcStringId.YOU_HAVE_DEFEATED_GLAKIAS_GET_YOUR_REWARD_FROM_BEIRON, npc, 0);
				world.spawnGroup("beiron_glakias_reward");
				break;
			}
		}
		
		if (currentStage == 4)
		{
			world.finishInstance();
		}
		
		killer.sendPacket(new ExSendUIEvent(killer, false, false, 0, 0, NpcStringId.TIME_LEFT));
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It checks the ID of the spawned {@code Npc}.<br>
	 * If it is a specific boss, it starts a quest timer.<br>
	 * If it is a portal, it applies a display effect.
	 * @param npc The {@code Npc} that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final int npcId = npc.getId();
		if (npcId == ZAKEN)
		{
			startQuestTimer("CHECK_TIME", BOSS_COMBAT_LIMIT, npc, null);
		}
		
		if (npcId == EVENT_PORTALCOLOR)
		{
			npc.setDisplayEffect(1);
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} sees a {@code Creature}.<br>
	 * This method checks if the creature is a {@code Player}.<br>
	 * It updates the NPC display effect based on the current instance stage.
	 * @param npc The {@code Npc} that performs the action.
	 * @param creature The {@code Creature} being seen by the NPC.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (((creature == null) || !creature.isPlayer() || (npc == null)))
		{
			return;
		}
		
		final Instance world = creature.getInstanceWorld();
		int currentStage = world.getParameters().getInt("continued_raid_stage", 0);
		if (currentStage >= 1)
		{
			npc.setDisplayEffect(1);
		}
	}
	
	/**
	 * Sends a screen message to all players in the current instance.<br>
	 * This method handles displaying text based on the provided NPC and message type.
	 * @param message The {@code NpcStringId} representing the text to display.
	 * @param npc The {@code Npc} associated with the message.
	 * @param type The integer type used to determine how the message is displayed.
	 */
	private void broadcastScreenMessageToPlayers(NpcStringId message, Npc npc, int type)
	{
		// final Instance world = npc.getInstanceWorld();
		// if (world != null)
		// {
		// showOnScreenMsg(world, message, 2, 9000, true, new String[0]);
		// }
		//
		// if ((world != null) && (type == 2))
		// {
		// showOnScreenMsg(world, message, 2, 9000, false, new String[0]);
		// }
	}
	
	/**
	 * This method is called when a {@code Player} enters an {@code Instance}.<br>
	 * It checks if the instance is currently running and has time remaining.<br>
	 * If both conditions are met, it sends a UI event to the player showing the remaining time.
	 * @param player The {@code Player} who entered the instance.
	 * @param world The {@code Instance} being entered.
	 */
	@Override
	public void onInstanceEnter(Player player, Instance world)
	{
		if (world.getRemainingTime() > 0)
		{
			final boolean running = world.getParameters().getBoolean("Continued_Raid_Running", false);
			if (running)
			{
				final int remainingTimeInSeconds = getRemainingTime(world);
				player.sendPacket(new ExSendUIEvent(player, false, false, remainingTimeInSeconds, 0, NpcStringId.TIME_LEFT));
			}
		}
	}
	
	/**
	 * Calculates the time remaining for the current raid stage.<br>
	 * It adjusts the value based on the {@code continued_raid_stage} parameter.
	 * @param world The {@code Instance} object representing the current world.
	 * @return The remaining time in seconds as an {@code int}.
	 */
	private int getRemainingTime(Instance world)
	{
		final int currentStage = world.getParameters().getInt("continued_raid_stage", 0);
		if (currentStage <= 4)
		{
			return (int) (world.getRemainingTime() / 1000) - 600;
		}
		
		return (int) (world.getRemainingTime() / 1000);
	}
	
	/**
	 * Sends a UI event to a specific player after a set amount of time.<br>
	 * This method uses a thread pool to schedule the packet delivery.<br>
	 * It verifies that the player is still present in the correct {@code Instance}.
	 * @param player The {@code Player} who will receive the UI event.
	 * @param world The {@code Instance} where the event occurs.
	 * @param delayInSeconds The time to wait before sending the packet in seconds.
	 */
	private void sendUIEventWithDelay(Player player, Instance world, int delayInSeconds)
	{
		ThreadPool.schedule(() ->
		{
			if ((player != null) && (player.getInstanceWorld() == world))
			{
				player.sendPacket(new ExSendUIEvent(player, false, false, getRemainingTime(world), 0, NpcStringId.TIME_LEFT));
			}
		}, delayInSeconds * 1000L);
	}
	
	/**
	 * Initializes the instance parameters when it is first created.<br>
	 * Sets default values for location and raid stages.<br>
	 * Enables the {@code Continued_Raid_Running} parameter.
	 * @param world The {@code Instance} where the event occurs.
	 * @param player The {@code Player} who triggered the instance creation.
	 */
	@Override
	public void onInstanceCreated(Instance world, Player player)
	{
		world.getParameters().set("finalLoc", 0);
		world.getParameters().set("continued_raid_stage", 0);
		world.setParameter("Continued_Raid_Running", true);
	}
	
	/**
	 * Handles the logic when a {@code Player} leaves an {@code Instance}.<br>
	 * This method closes the remaining time UI for the player.
	 * @param player The {@code Player} who is leaving the instance.
	 * @param world The {@code Instance} being exited.
	 */
	@Override
	public void onInstanceLeave(Player player, Instance world)
	{
		player.sendPacket(new ExSendUIEvent(player, false, false, 0, 0, NpcStringId.TIME_LEFT));
	}
	
	/**
	 * Determines the correct dialogue file to display when a player talks to an {@code Npc} for the first time.<br>
	 * It checks if the {@code Npc} is {@code BEIRON} and inside an instance to return a specific file.<br>
	 * Otherwise, it returns a file based on the {@code Npc} ID.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the dialogue HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		if (npcId == BEIRON)
		{
			if (npc.isInInstance())
			{
				return "34195-1.htm";
			}
		}
		
		return npcId + ".htm";
	}
	
	/**
	 * This is the entry point for the {@code ContinuedRaidBattle} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new ContinuedRaidBattle();
	}
}
