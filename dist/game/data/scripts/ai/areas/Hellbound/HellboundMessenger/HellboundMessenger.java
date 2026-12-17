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
package ai.areas.Hellbound.HellboundMessenger;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the script logic for the {@code HellboundMessenger} NPC.<br>
 * It manages interactions and behaviors specific to this messenger within the {@code Hellbound} area.
 * @author Mobius
 */
public class HellboundMessenger extends Script
{
	// NPC
	private static final int MESSENGER = 34196;
	
	// Location
	private static final Location IVORY_TOWER = new Location(86722, 15389, -3515);
	
	// Misc
	private static final int MINIMUM_LEVEL = 85;
	
	/**
	 * Private constructor for the {@code HellboundMessenger} class.<br>
	 * This constructor initializes the required NPC IDs and talk IDs.<br>
	 * It prevents other classes from creating new instances of this script.
	 */
	private HellboundMessenger()
	{
		addStartNpc(MESSENGER);
		addTalkId(MESSENGER);
		addFirstTalkId(MESSENGER);
	}
	
	/**
	 * Handles specific events triggered by the {@code HellboundMessenger}.<br>
	 * This method checks for teleport requests and level requirements.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} instance that triggered the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A string representing the HTML file to display or {@code null} if successful.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ((npc.getId() == MESSENGER) && event.equals("teleport"))
		{
			if (player.getLevel() < MINIMUM_LEVEL)
			{
				return "34196-02.htm";
			}
			
			player.teleToLocation(IVORY_TOWER);
			return null;
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles the dialogue when a {@code Player} speaks to an {@code Npc} for the first time.<br>
	 * This method returns the filename of the initial HTML dialog.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the name of the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "34196-01.htm";
	}
	
	/**
	 * This is the entry point for the {@code HellboundMessenger} class.<br>
	 * It initializes a new instance of the script to start the application.
	 * @param args Command line arguments passed during startup.
	 */
	public static void main(String[] args)
	{
		new HellboundMessenger();
	}
}
