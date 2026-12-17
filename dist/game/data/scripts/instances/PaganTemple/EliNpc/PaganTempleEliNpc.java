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
package instances.PaganTemple.EliNpc;

import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.util.StatSet;

import instances.PaganTemple.PaganTempleManager;

/**
 * This class handles the logic for the {@code EliNpc} within the Pagan Temple instance.<br>
 * It manages interactions and behaviors specific to this NPC character.
 * @author Index
 */
public class PaganTempleEliNpc extends Script
{
	private static final int ELI_NPC_ID = 34379;
	private static final int TRIOLS_REVALATION = 15993;
	
	private static final List<Entry<Long, Location>> TELEPORT_LOCATIONS = new ArrayList<>();
	static
	{
		TELEPORT_LOCATIONS.add(new SimpleEntry<>(0L, new Location(-16352, -43522, -10729)));
		TELEPORT_LOCATIONS.add(new SimpleEntry<>(500_000L, new Location(-16385, -49975, -10921)));
		TELEPORT_LOCATIONS.add(new SimpleEntry<>(Long.MAX_VALUE, null));
		TELEPORT_LOCATIONS.add(new SimpleEntry<>(1_500_000L, new Location(-16387, -52229, -10607)));
		TELEPORT_LOCATIONS.add(new SimpleEntry<>(1_000_000L, new Location(-18006, -50719, -11017)));
		TELEPORT_LOCATIONS.add(new SimpleEntry<>(1_000_000L, new Location(-14795, -50695, -11017)));
	}
	
	/**
	 * Initializes the {@code PaganTempleEliNpc} script.<br>
	 * Registers the required talk IDs for the NPC.
	 */
	public PaganTempleEliNpc()
	{
		addFirstTalkId(ELI_NPC_ID);
		addTalkId(ELI_NPC_ID);
	}
	
	/**
	 * Handles various events triggered by the {@code PaganTempleEliNpc}.<br>
	 * It processes talk actions and teleport requests.<br>
	 * It also checks for altar access based on world status.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return A string representing the response or HTML file to display.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final Instance world = (player == null) || (npc == null) ? null : player.getInstanceWorld();
		if ((event == null) || (npc == null) || (world == null) || (world.getTemplateId() != PaganTempleManager.INSTANCE_TEMPLATE_ID))
		{
			return super.onEvent(event, npc, player);
		}
		
		if (event.startsWith("TALK"))
		{
			return handleTalkAction(event, npc, player, world);
		}
		else if (!PaganTempleManager.isAvailableToEnter(player))
		{
			return ELI_NPC_ID + "-no.htm";
		}
		else if (event.startsWith("TELEPORT_ME_TO"))
		{
			return handleTeleportAction(event, npc, player, world);
		}
		else if (event.equalsIgnoreCase("ALTAR_REQUEST"))
		{
			return ELI_NPC_ID + (world.getStatus() >= PaganTempleManager.ANDREAS_BOSS ? "-altar-select" : "-altar-no-time") + ".htm";
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Processes the interaction between a {@code Player} and an {@code Npc}.<br>
	 * It determines which HTML file to display based on the provided {@code event}.<br>
	 * The method checks if the player is allowed to enter the area.
	 * @param event The action identifier sent by the client.
	 * @param npc The {@code Npc} entity involved in the interaction.
	 * @param player The {@code Player} performing the action.
	 * @param world The {@code Instance} where the action occurs.
	 * @return The name of the HTML file to be displayed.
	 */
	private static String handleTalkAction(String event, Npc npc, Player player, Instance world)
	{
		if (!PaganTempleManager.isAvailableToEnter(player))
		{
			return ELI_NPC_ID + "-no.htm";
		}
		
		final int talkLength = "TALK".length();
		final int index = event.length() <= talkLength ? 0 : Integer.parseInt(event.substring(talkLength + 1));
		if (index == 1)
		{
			return ELI_NPC_ID + "-info.htm";
		}
		
		return ELI_NPC_ID + ".htm";
	}
	
	/**
	 * Processes teleport requests from a {@code Player} interacting with an {@code Npc}.<br>
	 * It validates the requested index, player adena, and world status.<br>
	 * Returns specific HTML messages if requirements are not met.
	 * @param event The action string containing the teleport index.
	 * @param npc The {@code Npc} entity involved in the interaction.
	 * @param player The {@code Player} requesting the teleport.
	 * @param world The {@code Instance} where the action occurs.
	 * @return A string containing an HTML message or {@code null} if successful.
	 */
	private static String handleTeleportAction(String event, Npc npc, Player player, Instance world)
	{
		int index = event.length() == "TELEPORT_ME_TO".length() ? -1 : Integer.parseInt(event.substring("TELEPORT_ME_TO".length() + 1));
		index = (index == -1) || (TELEPORT_LOCATIONS.size() <= index) ? -1 : index;
		
		if ((index == -1) || (index == 2))
		{
			world.ejectPlayer(player);
			return null;
		}
		
		if ((index >= 3) && (world.getStatus() < PaganTempleManager.ANDREAS_BOSS))
		{
			return ELI_NPC_ID + "-altar-no-time" + ".htm";
		}
		
		final Entry<Long, Location> loc = TELEPORT_LOCATIONS.get(index);
		if ((loc == null) || ((loc.getValue() == null) && ((loc.getKey() != 0) && (player.getAdena() < loc.getKey()))))
		{
			return ELI_NPC_ID + "-no-adena" + ".htm";
		}
		
		if (index >= 3)
		{
			if (!checkAndDecreaseTriolsRevalation(world))
			{
				return ELI_NPC_ID + "-altar-no-time" + ".htm";
			}
			else if (!teleportById(world, player, npc, index))
			{
				return ELI_NPC_ID + "-no-adena" + ".htm";
			}
			
			addNewFighter(world, player);
		}
		else if (!teleportById(world, player, npc, index))
		{
			return ELI_NPC_ID + "-no-adena" + ".htm";
		}
		
		return null;
	}
	
	/**
	 * Teleports a {@code Player} to a specific location based on an index.<br>
	 * Checks if the player has enough adena to pay for the teleport.<br>
	 * Deducts the cost from the player's inventory if successful.
	 * @param world The {@code Instance} where the action occurs.
	 * @param player The {@code Player} who will be teleported.
	 * @param npc The {@code Npc} triggering the teleport.
	 * @param index The list index of the target location.
	 * @return {@code true} if the teleport was successful, {@code false} otherwise.
	 */
	private static boolean teleportById(Instance world, Player player, Npc npc, int index)
	{
		final Entry<Long, Location> loc = TELEPORT_LOCATIONS.get(index);
		if ((loc.getKey() <= 0L) || ((player.getAdena() >= loc.getKey()) && player.getInventory().reduceAdena(ItemProcessType.FEE, loc.getKey(), player, npc)))
		{
			player.teleToLocation(loc.getValue(), false, world);
			return true;
		}
		
		return false;
	}
	
	/**
	 * Checks if the Triols Revalation NPC exists and manages its spawn count.<br>
	 * It increases a counter in {@code PaganTempleManager}.<br>
	 * If the limit is reached, it despawns or deletes the NPC group.
	 * @param world The current {@code Instance} where the check occurs.
	 * @return {@code true} if the NPC was found and processed, otherwise {@code false}.
	 */
	private static boolean checkAndDecreaseTriolsRevalation(Instance world)
	{
		final Npc triolsRavalation = world.getNpc(TRIOLS_REVALATION);
		if (triolsRavalation == null)
		{
			return false;
		}
		
		if (world.getParameters().increaseInt(PaganTempleManager.VARIABLE_TRIOLS_REVALATION_USES, 0, 1) >= 10)
		{
			final int scriptValue = triolsRavalation.getScriptValue();
			if (scriptValue > 0)
			{
				PaganTempleManager.deSpawnNpcGroup(world, "TRIOLS_REVALATION_" + scriptValue);
			}
			else
			{
				triolsRavalation.deleteMe();
			}
			
			world.getParameters().set(PaganTempleManager.VARIABLE_TRIOLS_REVALATION_USES, 0);
		}
		
		return true;
	}
	
	/**
	 * Checks if a player is currently in a fight.<br>
	 * It verifies the {@code Player} ID against the list stored in the {@code Instance} parameters.
	 * @param world The current {@code Instance} where the check occurs.
	 * @param player The {@code Player} to check for combat status.
	 * @return {@code true} if the player is in a fight, otherwise {@code false}.
	 */
	private static boolean isFightBefore(Instance world, Player player)
	{
		if ((world == null) || (player == null))
		{
			return false;
		}
		
		final StatSet params = world.getParameters();
		if (params.contains(PaganTempleManager.VARIABLE_PLAYERS_FIGHT_LIST))
		{
			final List<Integer> playerList = params.getIntegerList(PaganTempleManager.VARIABLE_PLAYERS_FIGHT_LIST);
			if (playerList.contains(player.getObjectId()))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Adds a {@code Player} to the active fight list within an {@code Instance}.<br>
	 * This method checks if the {@code Player} is already in the list before adding them.<br>
	 * It updates the parameters of the {@code world} with the new list.
	 * @param world The current {@code Instance} where the action occurs.
	 * @param player The {@code Player} to be added to the fight list.
	 */
	private static void addNewFighter(Instance world, Player player)
	{
		if ((world == null) || (player == null))
		{
			return;
		}
		
		final List<Integer> playerList = world.getParameters().contains(PaganTempleManager.VARIABLE_PLAYERS_FIGHT_LIST) ? world.getParameters().getIntegerList(PaganTempleManager.VARIABLE_PLAYERS_FIGHT_LIST) : new ArrayList<>();
		final int objectId = player.getObjectId();
		if (!playerList.contains(objectId))
		{
			playerList.add(objectId);
		}
		
		world.getParameters().setIntegerList(PaganTempleManager.VARIABLE_PLAYERS_FIGHT_LIST, playerList);
	}
	
	/**
	 * Handles the logic for when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * It checks if the player is allowed to enter the temple and determines which dialogue file to show.
	 * @param npc The {@code Npc} entity that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance world = (player == null) || (npc == null) ? null : player.getInstanceWorld();
		if ((npc == null) || (world == null) || (world.getTemplateId() != PaganTempleManager.INSTANCE_TEMPLATE_ID))
		{
			return super.onFirstTalk(npc, player);
		}
		
		if (!PaganTempleManager.isAvailableToEnter(player))
		{
			return npc.getId() + "-no" + ".htm";
		}
		
		if (isFightBefore(world, player))
		{
			return ELI_NPC_ID + "-ex" + ".htm";
		}
		
		return ELI_NPC_ID + ".htm";
	}
	
	/**
	 * This is the main entry point for the {@code PaganTempleEliNpc} class.<br>
	 * It initializes a new instance of the NPC script.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new PaganTempleEliNpc();
	}
}
