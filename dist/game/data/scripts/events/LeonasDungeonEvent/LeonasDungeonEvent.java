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
package events.LeonasDungeonEvent;

import java.util.Map.Entry;
import java.util.Set;

import org.l2jmobius.gameserver.data.sql.PlayerInfoTable;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerInventory;
import org.l2jmobius.gameserver.managers.events.LeonasDungeonManager;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * Handles the logic for the Leonas Dungeon event.<br>
 * This class manages periodic tasks and interactions related to this specific dungeon event.
 * @URL https://l2wiki.com/essence/events_and_promos/2170.html
 * @author Serenitty, Mobius
 */
public class LeonasDungeonEvent extends LongTimeEvent
{
	// NPC
	private static final int LEONA = 15985;
	
	/**
	 * This is a private constructor for the {@code LeonasDungeonEvent} class.<br>
	 * It initializes the required talk IDs for the NPC.<br>
	 * The method registers the ID for {@code LEONA}.
	 */
	private LeonasDungeonEvent()
	{
		addFirstTalkId(LEONA);
		addTalkId(LEONA);
	}
	
	/**
	 * Handles specific events triggered within the Leonas Dungeon.<br>
	 * This method processes logic based on the provided event name.<br>
	 * It can display a ranking table to the player if requested.
	 * @param event The name of the event to be processed.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return A {@code null} value after processing the event.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ("showRanking".equals(event))
		{
			final Set<Entry<Integer, Integer>> topPlayers = LeonasDungeonManager.getInstance().getTopPlayers(20).entrySet();
			final StringBuilder html = new StringBuilder();
			html.append("<html><title>Leona's Dungeon Ranking</title><body><table border=0 cellpadding=0 cellspacing=0 width=290 height=355 background=\"L2UI_CT1.Windows_DF_TooltipBG\"><tr><td align=center><br><center><table border=0 cellpadding=0 cellspacing=0 width=270><tr><td><button value=\"Rank\" width=40 height=27 back=\"L2UI_CT1.ListCTRL_DF_Title_Down\" fore=\"L2UI_CT1.ListCTRL_DF_Title\"/></td><td><button value=\"Player Name\" width=100 height=27 back=\"L2UI_CT1.ListCTRL_DF_Title_Down\" fore=\"L2UI_CT1.ListCTRL_DF_Title\"/></td><td><button value=\"Level\" width=40 height=27 back=\"L2UI_CT1.ListCTRL_DF_Title_Down\" fore=\"L2UI_CT1.ListCTRL_DF_Title\"/></td><td><button value=\"Score\" width=100 height=27 back=\"L2UI_CT1.ListCTRL_DF_Title_Down\" fore=\"L2UI_CT1.ListCTRL_DF_Title\"/></td></tr></table><table border=0 cellspacing=0 cellpadding=0 height=24 width=270>");
			
			int rank = 0;
			for (Entry<Integer, Integer> entry : topPlayers)
			{
				rank++;
				final int playerObjectId = entry.getKey();
				final int score = entry.getValue();
				final String playerName = PlayerInfoTable.getInstance().getNameById(playerObjectId);
				final int level = PlayerInfoTable.getInstance().getLevelById(playerObjectId);
				html.append("<tr><td FIXWIDTH=40 align=center>");
				html.append(rank);
				html.append("</td><td FIXWIDTH=100 align=center>");
				html.append(playerName);
				html.append("</td><td FIXWIDTH=40 align=center>");
				html.append(level);
				html.append("</td><td FIXWIDTH=100 align=center>");
				html.append(score);
				html.append("</td></tr>");
			}
			html.append("</table></center></td></tr></table></center></body></html>");
			
			player.sendPacket(new NpcHtmlMessage(html.toString()));
		}
		
		return null;
	}
	
	/**
	 * Handles the logic when a player talks to an {@code Npc} for the first time.<br>
	 * This method returns the name of the HTML file to display.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML message.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "15985.htm";
	}
	
	/**
	 * Handles logic when a player logs into the game.<br>
	 * This method checks for specific items in the player's inventory.<br>
	 * If found, it destroys those items from the {@code PlayerInventory}.
	 * @param event The {@code OnPlayerLogin} event containing the {@code Player} data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		if (player == null)
		{
			return;
		}
		
		final PlayerInventory inventory = player.getInventory();
		if (inventory.getItemByItemId(97508) != null)
		{
			player.destroyItemByItemId(ItemProcessType.DESTROY, 97508, inventory.getItemByItemId(97508).getCount(), player, false);
		}
		
		if (inventory.getItemByItemId(97509) != null)
		{
			player.destroyItemByItemId(ItemProcessType.DESTROY, 97509, inventory.getItemByItemId(97509).getCount(), player, false);
		}
	}
	
	/**
	 * This is the entry point for the {@code LeonasDungeonEvent} class.<br>
	 * It initializes a new instance of the event to start the process.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new LeonasDungeonEvent();
	}
}
