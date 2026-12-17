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
package ai.areas.OrcBarracks.Tarba;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Defines the AI behavior and logic for NPCs located in the Tarba area.<br>
 * This {@code Script} handles specific interactions and movements for entities within this zone.
 * @author Mobius
 */
public class Tarba extends Script
{
	// NPC
	private static final int TARBA = 34134;
	
	// Location
	private static final Location LOCATION = new Location(-93255, 109021, -3696);
	
	// Misc
	private static final String TARBA_TIME_VAR = "TARBA_TIME";
	
	/**
	 * Private constructor for the {@code Tarba} class.<br>
	 * This constructor initializes the script by registering necessary NPC IDs.<br>
	 * It sets up the start, talk, and first talk identifiers.
	 */
	private Tarba()
	{
		addStartNpc(TARBA);
		addTalkId(TARBA);
		addFirstTalkId(TARBA);
	}
	
	/**
	 * Handles specific events triggered by an {@code Npc} and a {@code Player}.<br>
	 * It manages teleportation logic based on a cooldown timer.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return A string representing the result or a file path, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("teleport"))
		{
			final long currentTime = System.currentTimeMillis();
			if ((npc.getId() == TARBA) && ((player.getVariables().getLong(TARBA_TIME_VAR, 0) + 86400000) < currentTime))
			{
				player.getVariables().set(TARBA_TIME_VAR, currentTime);
				player.teleToLocation(LOCATION);
				return null;
			}
			
			return "34134-02.htm";
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles the dialogue when a {@code Player} speaks to an {@code Npc} for the first time.<br>
	 * This method returns the filename of the initial dialogue window.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return The name of the HTML file to display as a {@code String}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "34134-01.htm";
	}
	
	/**
	 * This is the entry point for the {@code Tarba} script.<br>
	 * It initializes a new instance of the {@code Tarba} class.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Tarba();
	}
}
