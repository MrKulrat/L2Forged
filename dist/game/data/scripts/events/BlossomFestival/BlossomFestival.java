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
package events.BlossomFestival;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;

/**
 * Manages the logic and progression for the {@code BlossomFestival} event.<br>
 * This class handles all script-related actions associated with this specific long-term event.
 * @author Mobius
 */
public class BlossomFestival extends LongTimeEvent
{
	// NPC
	private static final int AUGUSTINA = 34163;
	
	// Item
	private static final int REWARD = 94448;
	
	// Misc
	private static final String REWARD_VAR = "AUGUSTINA_REWARD_VAR";
	
	/**
	 * Private constructor for the {@code BlossomFestival} class.<br>
	 * It initializes the required IDs for NPCs and events.<br>
	 * This method is not intended to be called from outside this class.
	 */
	private BlossomFestival()
	{
		addFirstTalkId(AUGUSTINA);
		addTalkId(AUGUSTINA);
		addSpawnId(AUGUSTINA);
	}
	
	/**
	 * Handles specific logic for the Blossom Festival event.<br>
	 * It checks the {@code event} type to determine which dialogue or action to perform.<br>
	 * This method manages reward distribution and cooldowns based on player level and variables.
	 * @param event The unique identifier for the current event step.
	 * @param npc The {@code Npc} entity triggering the event.
	 * @param player The {@code Player} interacting with the NPC.
	 * @return A {@code String} representing the next dialogue ID or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "34163-02.html":
			case "34163-03.html":
			{
				return event;
			}
			case "reward":
			{
				if (player.getLevel() < 60)
				{
					return "34163-04.html";
				}
				
				synchronized (player)
				{
					final long currentTime = System.currentTimeMillis();
					if (player.getVariables().getLong(REWARD_VAR, 0) < currentTime)
					{
						player.getVariables().set(REWARD_VAR, currentTime + 86400000); // 24 hours
						giveItems(player, REWARD, 1);
					}
					else
					{
						return "34163-05.html";
					}
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the dialogue when a {@code Player} speaks to an {@code Npc} for the first time.<br>
	 * This method returns the specific HTML file path for the initial conversation.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "34163-01.html";
	}
	
	/**
	 * This is the entry point for the {@code BlossomFestival} class.<br>
	 * It initializes a new instance of the event.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new BlossomFestival();
	}
}
