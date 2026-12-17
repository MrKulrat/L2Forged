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
package ai.others.Subjugation.Yand;

import java.sql.Connection;
import java.sql.PreparedStatement;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.xml.MultisellData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.OnDailyReset;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the logic for the {@code Yand} script.<br>
 * It manages specific behaviors and interactions related to the Subjugation system.
 * @author Serenitty, Mobius
 */
public class Yand extends Script
{
	// NPC
	private static final int YAND = 34327;
	
	// Item
	private static final int MORGOS_MILITARY_SCROLL_MS = 90318605;
	
	// Location
	private static final Location TELEPORT_LOC = new Location(146915, -82589, -5128);
	
	// Misc
	private static final String MORGOS_MILITARY_FREE_VAR = "MORGOS_MILITARY_FREE";
	
	/**
	 * Initializes the {@code Yand} script.<br>
	 * Registers the required IDs for talking and spawning.
	 */
	private Yand()
	{
		addFirstTalkId(YAND);
		addTalkId(YAND);
		addSpawnId(YAND);
	}
	
	/**
	 * Handles specific script events for the {@code Yand} NPC.<br>
	 * It processes logic for teleporting players and sending items.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return A string representing the HTML file to display or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "GoToInsideMorgos":
			{
				final int military = player.getVariables().getInt(MORGOS_MILITARY_FREE_VAR, 1);
				if (military == 0)
				{
					return "34327-01.html";
				}
				
				player.teleToLocation(TELEPORT_LOC);
				player.getVariables().set(MORGOS_MILITARY_FREE_VAR, 0);
				break;
			}
			case "BuyScrollMorgos":
			{
				MultisellData.getInstance().separateAndSend(MORGOS_MILITARY_SCROLL_MS, player, null, false);
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method returns the name of the HTML file to display.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "34327.html";
	}
	
	/**
	 * Handles the logic for resetting variables when a daily reset occurs.<br>
	 * This method clears the {@code MORGOS_MILITARY_FREE} variable for both online and offline players.<br>
	 * It removes data from the database and updates current player accounts.
	 * @param event The {@code OnDailyReset} event object containing reset details.
	 */
	@RegisterEvent(EventType.ON_DAILY_RESET)
	@RegisterType(ListenerRegisterType.GLOBAL)
	public void onDailyReset(OnDailyReset event)
	{
		// Update data for offline players.
		try (Connection con = DatabaseFactory.getConnection())
		{
			try (PreparedStatement ps = con.prepareStatement("DELETE FROM account_gsdata WHERE var = ? AND account_name NOT IN (SELECT account_name FROM characters WHERE online = 1)"))
			{
				ps.setString(1, MORGOS_MILITARY_FREE_VAR);
				ps.execute();
			}
		}
		catch (Exception e)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Could not reset variables: " + e.getMessage());
		}
		
		// Update data for online players.
		for (Player player : World.getPlayers())
		{
			player.getAccountVariables().remove(MORGOS_MILITARY_FREE_VAR);
		}
		
		LOGGER.info("MorgosMilitaryBase has been reset.");
	}
	
	/**
	 * This is the entry point for the {@code Yand} script.<br>
	 * It initializes a new instance of the {@code Yand} class.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Yand();
	}
}
