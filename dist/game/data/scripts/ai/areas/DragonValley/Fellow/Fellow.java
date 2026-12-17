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
package ai.areas.DragonValley.Fellow;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.CommandChannel;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

/**
 * This class handles the AI behavior for the {@code Fellow} NPC in Dragon Valley.<br>
 * It manages interactions and scripts specific to this entity.
 * @author RobikBobik
 */
public class Fellow extends Script
{
	// NPC
	private static final int FELLOW = 31713;
	
	// Location - Antharas Heart
	private static final Location TELEPORT_LOC = new Location(154376, 121290, -3807);
	
	// Misc
	private static final NpcStringId[] TEXT =
	{
		NpcStringId.LET_S_JOIN_OUR_FORCES_AND_FACE_THIS_TOGETHER,
		NpcStringId.BALTHUS_KNIGHTS_ARE_LOOKING_FOR_MERCENARIES
	};
	
	/**
	 * Private constructor for the {@code Fellow} class.<br>
	 * This constructor initializes the script IDs.<br>
	 * It registers the required talk and spawn identifiers.
	 */
	private Fellow()
	{
		addFirstTalkId(FELLOW);
		addTalkId(FELLOW);
		addSpawnId(FELLOW);
	}
	
	/**
	 * Handles specific events for the {@code Fellow} script.<br>
	 * It processes teleportation requests and periodic chat messages.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A string representing the HTML file to display or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "teleToAntharas":
			{
				final CommandChannel commandChannel = player.getCommandChannel();
				if ((commandChannel == null) || (commandChannel.getLeader() != player) || (commandChannel.getMemberCount() < 27) || (commandChannel.getMemberCount() > 300))
				{
					return "31713-01.html";
				}
				
				for (Player member : commandChannel.getMembers())
				{
					if ((member != null) && (member.getLevel() > 70))
					{
						member.teleToLocation(TELEPORT_LOC);
					}
				}
				break;
			}
			case "CHAT_TIMER":
			{
				npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, getRandomEntry(TEXT)));
				startQuestTimer("CHAT_TIMER", 30000, npc, null);
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * This method is triggered when a player speaks to the NPC for the first time.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} entity who initiated the conversation.
	 * @return A string representing the HTML file path to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "31713.html";
	}
	
	/**
	 * This method is called when the {@code Npc} first appears in the world.<br>
	 * It initializes a quest timer for the NPC.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		startQuestTimer("CHAT_TIMER", 5000, npc, null);
	}
	
	/**
	 * This is the entry point for the application.<br>
	 * It initializes a new instance of the {@code Fellow} class.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new Fellow();
	}
}
