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
package ai.bosses.Vulcan;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.SystemMessageId;

/**
 * This class defines the AI behavior for the {@code FireSpirit} boss.<br>
 * It handles the logic for its unique actions and interactions within the game world.
 * @author Mobius
 */
public class FireSpirit extends Script
{
	// NPCs
	private static final int VALATION = 29246;
	private static final int VULCAN = 29247;
	private static final int ENRAGED_VULCAN = 29252;
	private static final int FIRE_SPIRIT = 34445;
	
	// Zone
	private static final ZoneType ENTRANCE_ZONE = ZoneManager.getInstance().getZoneByName("ancient_ruins_entrance_peace");
	private static final ZoneType VULKAN_FURNACE_ZONE = ZoneManager.getInstance().getZoneByName("vulcans_furnace_thz");
	private static final ZoneType VULKAN_LAIR_ZONE = ZoneManager.getInstance().getZoneByName("vulcans_lair_thz");
	
	// Locations
	private static final Location VULKAN_FURNACE = new Location(216686, -75268, -14594, 59899);
	private static final Location VULKAN_FURNACE_DEPTHS = new Location(217591, -86305, -14698, 24982);
	private static final Location VULKAN_LAIR = new Location(215941, -115111, -6641, 33324);
	private static final Location VULKAN_SPAWN = new Location(212586, -115234, -6631, 64342);
	
	// Other
	private static final int VULKAN_FURNACE_COST = 50000;
	private static final int VULKAN_FURNACE_DEPTHS_COST = 100000;
	private static final int FIRE_SPIRIT_DESPAWN_DELAY = 1800000; // 30 minutes.
	private static final int ENRAGED_SPAWN_CHANCE = 10;
	
	/**
	 * Private constructor for the {@code FireSpirit} class.<br>
	 * This constructor initializes the script IDs.<br>
	 * It registers the first talk ID and kill IDs.
	 */
	private FireSpirit()
	{
		addFirstTalkId(FIRE_SPIRIT);
		addKillId(VALATION, VULCAN, ENRAGED_VULCAN);
	}
	
	/**
	 * Handles specific events triggered by the {@code FireSpirit} NPC.<br>
	 * This method processes teleportation and currency checks based on the event name.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance triggering the event.
	 * @param player The {@code Player} instance involved in the action.
	 * @return A {@code null} value after processing the logic.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ((npc == null) || (npc.getId() != FIRE_SPIRIT))
		{
			return null;
		}
		
		switch (event)
		{
			case "ENTER_FURNACE":
			{
				if (player.getAdena() >= VULKAN_FURNACE_COST)
				{
					player.reduceAdena(ItemProcessType.FEE, VULKAN_FURNACE_COST, npc, true);
					player.teleToLocation(VULKAN_FURNACE);
				}
				else
				{
					player.sendPacket(SystemMessageId.NOT_ENOUGH_ADENA_2);
				}
				break;
			}
			case "ENTER_FURNACE_DEPTHS":
			{
				if (player.getAdena() >= VULKAN_FURNACE_DEPTHS_COST)
				{
					player.reduceAdena(ItemProcessType.FEE, VULKAN_FURNACE_DEPTHS_COST, npc, true);
					player.teleToLocation(VULKAN_FURNACE_DEPTHS);
				}
				else
				{
					player.sendPacket(SystemMessageId.NOT_ENOUGH_ADENA_2);
				}
				break;
			}
			case "FIGHT_VULCAN":
			{
				if (VULKAN_FURNACE_ZONE.isCharacterInZone(player))
				{
					player.teleToLocation(VULKAN_LAIR);
				}
				break;
			}
			case "EXIT_VULCAN":
			{
				if (VULKAN_LAIR_ZONE.isCharacterInZone(player))
				{
					player.teleToLocation(VULKAN_FURNACE);
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Determines the correct dialogue file to show when a player talks to an {@code Npc} for the first time.<br>
	 * The result depends on which zone the {@code Player} is currently standing in.
	 * @param npc The {@code Npc} entity that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (ENTRANCE_ZONE.isCharacterInZone(player))
		{
			return "34445-01.htm";
		}
		
		if (VULKAN_LAIR_ZONE.isCharacterInZone(player))
		{
			return "34445-03.htm";
		}
		
		return "34445-02.htm";
	}
	
	/**
	 * Handles the logic triggered when an {@code Npc} is killed.<br>
	 * This method manages specific spawn behaviors based on the kill event.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the kill was caused by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if ((npc.getId() == VALATION) && (World.getNpc(VULCAN) == null) && (World.getNpc(ENRAGED_VULCAN) == null))
		{
			addSpawn(getRandom(100) < ENRAGED_SPAWN_CHANCE ? ENRAGED_VULCAN : VULCAN, VULKAN_SPAWN);
		}
		
		addSpawn(FIRE_SPIRIT, npc, true, FIRE_SPIRIT_DESPAWN_DELAY);
	}
	
	/**
	 * This is the entry point for the {@code FireSpirit} class.<br>
	 * It initializes a new instance of {@code FireSpirit}.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new FireSpirit();
	}
}
