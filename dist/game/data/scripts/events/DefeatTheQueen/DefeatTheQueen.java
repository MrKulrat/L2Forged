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
package events.DefeatTheQueen;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * Handles the logic for the "Defeat The Queen" world event.<br>
 * This class manages the progression and mechanics of the encounter.
 * @author Mobius
 */
public class DefeatTheQueen extends LongTimeEvent
{
	// NPCs
	private static final int ANTRI = 34184;
	private static final int JIO = 34185;
	
	// Skill
	private static final SkillHolder ANT_PROPHECY = new SkillHolder(48200, 1);
	
	// Teleport
	private static final Location ANT_NEST = new Location(-9997, 175533, -4152);
	
	// Misc
	private static final int MIN_LEVEL = 65;
	
	/**
	 * Initializes the {@code DefeatTheQueen} event.<br>
	 * Registers the starting NPCs and their associated talk IDs.
	 */
	private DefeatTheQueen()
	{
		addStartNpc(ANTRI, JIO);
		addFirstTalkId(ANTRI, JIO);
		addTalkId(ANTRI, JIO);
	}
	
	/**
	 * Handles specific logic for different event types.<br>
	 * This method checks if the event is active before processing.<br>
	 * It manages teleportation, instance exits, and skill triggers.
	 * @param event The unique identifier for the event to trigger.
	 * @param npc The {@code Npc} entity involved in the interaction.
	 * @param player The {@code Player} who triggered the action.
	 * @return A {@code String} representing the result or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!isEventPeriod())
		{
			return null;
		}
		
		switch (event)
		{
			case "34184.htm":
			case "34184-1.htm":
			{
				return event;
			}
			case "TeleportToAntNest":
			{
				if ((npc != null) && (npc.getId() == ANTRI))
				{
					player.teleToLocation(ANT_NEST);
				}
				break;
			}
			case "ExitInstance":
			{
				if ((npc != null) && (npc.getId() == JIO) && npc.isInInstance())
				{
					npc.getInstanceWorld().ejectPlayer(player);
				}
				break;
			}
			case "GiveAntProphecy":
			{
				if ((npc != null) && (npc.getId() == JIO) && npc.isInInstance())
				{
					SkillCaster.triggerCast(npc, player, ANT_PROPHECY.getSkill());
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Determines the correct dialogue file to show when a player talks to an {@code Npc} for the first time.<br>
	 * It checks the {@code Npc} ID, instance status, and the {@code Player} level to select the output.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		if (npcId == JIO)
		{
			if (npc.isInInstance())
			{
				return "34185-2.htm";
			}
			
			if (player.getLevel() < MIN_LEVEL)
			{
				return "34185-1.htm";
			}
		}
		
		return npcId + ".htm";
	}
	
	/**
	 * This is the entry point for the {@code DefeatTheQueen} class.<br>
	 * It initializes a new instance of the event.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new DefeatTheQueen();
	}
}
