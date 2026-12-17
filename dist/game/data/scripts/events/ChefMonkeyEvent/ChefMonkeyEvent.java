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
package events.ChefMonkeyEvent;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;

/**
 * Handles the logic for the {@code ChefMonkeyEvent} world event.<br>
 * This class manages the lifecycle and mechanics of the monkey chef activity.
 * @URL https://eu.4gameforum.com/threads/603119/
 * @author Mobius
 */
public class ChefMonkeyEvent extends LongTimeEvent
{
	// NPC
	private static final int CHEF_MONKEY = 34292;
	
	/**
	 * Private constructor for the {@code ChefMonkeyEvent} class.<br>
	 * This constructor initializes the event with required NPC IDs.<br>
	 * It is not intended to be called from outside this class.
	 */
	private ChefMonkeyEvent()
	{
		addStartNpc(CHEF_MONKEY);
		addFirstTalkId(CHEF_MONKEY);
		addTalkId(CHEF_MONKEY);
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method determines which dialogue file should be displayed.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "34292-01.htm";
	}
	
	/**
	 * This is the entry point for the {@code ChefMonkeyEvent} class.<br>
	 * It initializes a new instance of the event to start the process.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new ChefMonkeyEvent();
	}
}
