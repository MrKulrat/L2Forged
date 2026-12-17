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
package village_master.FirstClassTransferTalk;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.instance.VillageMasterFighter;
import org.l2jmobius.gameserver.entity.actor.instance.VillageMasterPriest;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This script manages the dialogs for headmasters in all newbie villages.<br>
 * These NPCs do not perform actual class transfers and only provide information about them.
 * @author jurchiks, xban1x
 */
public class FirstClassTransferTalk extends Script
{
	private static final Map<Integer, Race> MASTERS = new HashMap<>();
	static
	{
		MASTERS.put(30026, Race.HUMAN); // Blitz, TI Fighter Guild Head Master
		MASTERS.put(30031, Race.HUMAN); // Biotin, TI Einhasad Temple High Priest
		MASTERS.put(30154, Race.ELF); // Asterios, Elven Village Tetrarch
		MASTERS.put(30358, Race.DARK_ELF); // Thifiell, Dark Elf Village Tetrarch
		MASTERS.put(30565, Race.ORC); // Kakai, Orc Village Flame Lord
		MASTERS.put(30520, Race.DWARF); // Reed, Dwarven Village Warehouse Chief
		MASTERS.put(30525, Race.DWARF); // Bronk, Dwarven Village Head Blacksmith
	}
	
	/**
	 * Private constructor for the {@code FirstClassTransferTalk} class.<br>
	 * This constructor initializes the script by registering NPCs and talk IDs.<br>
	 * It ensures that the village masters are correctly mapped to their respective races.
	 */
	private FirstClassTransferTalk()
	{
		final Set<Integer> mastersKeys = MASTERS.keySet();
		addStartNpc(mastersKeys);
		addTalkId(mastersKeys);
	}
	
	/**
	 * Handles specific events triggered by the script.<br>
	 * This method processes the logic for a given {@code event}.<br>
	 * It returns the original event string to the system.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} entity involved in the event.
	 * @param player The {@code Player} entity interacting with the script.
	 * @return The original {@code event} string.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		return event;
	}
	
	/**
	 * Handles the dialogue logic when a {@code Player} talks to an {@code Npc}.<br>
	 * It determines which HTML file to display based on the player's race and class.
	 * @param npc The {@code Npc} entity that is being spoken to.
	 * @param player The {@code Player} entity who is initiating the conversation.
	 * @return A {@code String} containing the path to the HTML dialogue file.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		String htmltext = npcId + "_";
		if (MASTERS.get(npcId) != player.getRace())
		{
			return htmltext += "no.html";
		}
		
		final Race race = MASTERS.get(npcId);
		switch (race)
		{
			case HUMAN:
			{
				if (player.getPlayerClass().level() == 0)
				{
					if (player.isMageClass())
					{
						if (npc instanceof VillageMasterPriest)
						{
							htmltext += "mystic.html";
						}
						else
						{
							htmltext += "no.html";
						}
					}
					else if (npc instanceof VillageMasterFighter)
					{
						htmltext += "fighter.html";
					}
					else
					{
						htmltext += "no.html";
					}
				}
				else if (player.getPlayerClass().level() == 1)
				{
					htmltext += "transfer_1.html";
				}
				else
				{
					htmltext += "transfer_2.html";
				}
				break;
			}
			case ELF:
			case DARK_ELF:
			case ORC:
			{
				if (player.getPlayerClass().level() == 0)
				{
					if (player.isMageClass())
					{
						htmltext += "mystic.html";
					}
					else
					{
						htmltext += "fighter.html";
					}
				}
				else if (player.getPlayerClass().level() == 1)
				{
					htmltext += "transfer_1.html";
				}
				else
				{
					htmltext += "transfer_2.html";
				}
				break;
			}
			case DWARF:
			{
				if (player.getPlayerClass().level() == 0)
				{
					htmltext += "fighter.html";
				}
				else if (player.getPlayerClass().level() == 1)
				{
					htmltext += "transfer_1.html";
				}
				else
				{
					htmltext += "transfer_2.html";
				}
				break;
			}
			default:
			{
				htmltext += "no.html";
				break;
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code FirstClassTransferTalk} script.<br>
	 * It initializes a new instance of the class to start the program.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new FirstClassTransferTalk();
	}
}
