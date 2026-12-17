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
package ai.others.OrcFortress;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.managers.FortManager;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the logic for the gatekeeper NPC in the Orc Fortress.<br>
 * It manages player interactions and access permissions at the fortress entrance.
 * @author Serenitty
 */
public class GateKeeper extends Script
{
	private static final int GATEKEEPER = 34146;
	
	/**
	 * Private constructor for the {@code GateKeeper} class.<br>
	 * This constructor registers the unique ID for the first talk script.<br>
	 * It prevents other classes from creating new instances of this class.
	 */
	private GateKeeper()
	{
		addFirstTalkId(GATEKEEPER);
	}
	
	/**
	 * Handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * This method checks if the player belongs to the clan that owns the Orc Fortress.<br>
	 * If the requirements are not met, it returns a specific HTML file.<br>
	 * Otherwise, it proceeds with the default script behavior.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} containing the HTML content to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Clan clan = FortManager.getInstance().getFortById(FortManager.ORC_FORTRESS).getOwnerClan();
		if ((clan == null) || (player.getClan() == null) || (player.getClan().getId() != clan.getId()))
		{
			return "noclan.html";
		}
		
		return super.onFirstTalk(npc, player);
	}
	
	/**
	 * This is the entry point for the {@code GateKeeper} class.<br>
	 * It initializes a new instance of the {@code GateKeeper} object.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new GateKeeper();
	}
}
