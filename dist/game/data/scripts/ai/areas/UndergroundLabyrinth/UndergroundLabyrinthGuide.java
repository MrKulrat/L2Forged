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
package ai.areas.UndergroundLabyrinth;

import org.l2jmobius.gameserver.config.PrisonConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the logic for the guide NPC within the {@code UndergroundLabyrinth} area.<br>
 * It provides interaction scripts to assist players navigating this specific zone.
 * @author Liamxroy
 */
public class UndergroundLabyrinthGuide extends Script
{
	// NPCs
	private static final int ROBIN = 34360;
	
	// Items
	private static final int MARKS_OF_REPENTANCE = 97783;
	private static final int LCOIN = 91663;
	
	// Locations
	private static final Location ADEN = new Location(147433, 26627, -2205);
	
	/**
	 * Private constructor for the {@code UndergroundLabyrinthGuide} class.<br>
	 * It initializes the required NPCs and talk IDs for the script.
	 */
	private UndergroundLabyrinthGuide()
	{
		addStartNpc(ROBIN);
		addFirstTalkId(ROBIN);
		addTalkId(ROBIN);
	}
	
	/**
	 * Handles specific events triggered by the {@code UndergroundLabyrinthGuide}.<br>
	 * It processes actions like teleporting, paying marks, and spending coins.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A {@code null} value after processing the event.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "teleport_out":
			{
				if (!player.isPrisoner())
				{
					player.teleToLocation(ADEN);
				}
				else
				{
					player.sendMessage("You cannot teleport while you are a prisoner.");
				}
				break;
			}
			case "pay_marks":
			{
				final Item marks = player.getInventory().getItemByItemId(MARKS_OF_REPENTANCE);
				if ((marks == null) || (marks.getCount() < PrisonConfig.MARK_RELEASE_AMOUNT))
				{
					player.sendMessage("You don't have enough Mark of Repentance. Collect 100 and come back.");
					break;
				}
				
				if (player.destroyItemByItemId(ItemProcessType.FEE, MARKS_OF_REPENTANCE, PrisonConfig.MARK_RELEASE_AMOUNT, player, true))
				{
					player.setReputation(-135000);
					player.getPrisonerInfo().processFreedom(false);
				}
				break;
			}
			case "pay_lcoin":
			{
				final long count = PrisonConfig.LCOIN_RELEASE_AMOUNT;
				final Item lcoinItem = player.getInventory().getItemByItemId(LCOIN);
				if ((lcoinItem == null) || (lcoinItem.getCount() < count))
				{
					player.sendMessage("You don't have enough L-Coins for this transaction.");
					break;
				}
				
				if (player.destroyItemByItemId(ItemProcessType.FEE, LCOIN, count, player, true))
				{
					player.getPrisonerInfo().processFreedom(false);
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * This method handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It determines which dialogue file to display based on the NPC's unique ID.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} entity who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the main entry point for the {@code UndergroundLabyrinthGuide} class.<br>
	 * It initializes a new instance of the guide script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new UndergroundLabyrinthGuide();
	}
}
