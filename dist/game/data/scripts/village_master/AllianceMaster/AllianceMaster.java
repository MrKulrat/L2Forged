/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package village_master.AllianceMaster;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the logic for the {@code AllianceMaster} NPC script.<br>
 * It manages interactions related to player alliances within the game world.
 * @author UnAfraid
 */
public class AllianceMaster extends Script
{
	// @formatter:off
	private static final int[] NPCS =
	{
		30026,30031,30037,30066,30070,30109,30115,30120,30154,30174,
		30175,30176,30187,30191,30195,30288,30289,30290,30297,30358,
		30373,30462,30474,30498,30499,30500,30503,30504,30505,30508,
		30511,30512,30513,30520,30525,30565,30594,30595,30676,30677,
		30681,30685,30687,30689,30694,30699,30704,30845,30847,30849,
		30854,30857,30862,30865,30894,30897,30900,30905,30910,30913,
	};
	// @formatter:on
	
	/**
	 * Private constructor for the {@code AllianceMaster} class.<br>
	 * This constructor initializes the script by registering NPCs and talk IDs.
	 */
	private AllianceMaster()
	{
		addStartNpc(NPCS);
		addTalkId(NPCS);
	}
	
	/**
	 * Handles specific events for the {@code AllianceMaster} script.<br>
	 * It checks if a player belongs to a clan before allowing certain actions.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} entity involved in the event.
	 * @param player The {@code Player} interacting with the script.
	 * @return The name of the HTML file to display or the original event name.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!"9001-01.htm".equals(event) && (player.getClan() == null))
		{
			return "9001-04.htm";
		}
		
		return event;
	}
	
	/**
	 * Handles the interaction when a player talks to an {@code Npc}.<br>
	 * It returns the path to the dialogue file.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the name of the HTML file to display.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		return "9001-01.htm";
	}
	
	/**
	 * This is the entry point for the {@code AllianceMaster} class.<br>
	 * It initializes a new instance of the {@code AllianceMaster} object.
	 * @param args A list of command line arguments.
	 */
	public static void main(String[] args)
	{
		new AllianceMaster();
	}
}
