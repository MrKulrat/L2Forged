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
package events.BalthusFestival;

import java.io.File;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;

import org.w3c.dom.Document;

import org.l2jmobius.commons.time.SchedulingPattern;
import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.managers.events.BalthusEventManager;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.balthusevent.ExBalthusEvent;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the logic and lifecycle for the {@code BalthusFestival} event.<br>
 * This class handles event data loading from XML and processes various game mechanics during the festival.
 * @author Index
 */
public class BalthusFestival extends LongTimeEvent implements IXmlReader
{
	// NPC
	private static final int SIBI = 34262;
	
	// Misc
	private static final SchedulingPattern CRON_PATTERN = new SchedulingPattern("30 6 * * *");
	
	/**
	 * Initializes a new instance of the {@code BalthusFestival} class.<br>
	 * This constructor sets up the initial NPC IDs and triggers the data loading process.
	 */
	public BalthusFestival()
	{
		addStartNpc(SIBI);
		addFirstTalkId(SIBI);
		addTalkId(SIBI);
		load();
	}
	
	/**
	 * Loads the festival reward data from the configuration file.<br>
	 * This method initializes the necessary rewards for the {@code BalthusFestival}.
	 */
	@Override
	public synchronized void load()
	{
		parseDatapackFile("data/scripts/events/BalthusFestival/rewards.xml");
	}
	
	/**
	 * Parses the provided {@code Document} to configure event settings.<br>
	 * This method reads rewards and global configurations from an XML file.<br>
	 * It populates the {@code BalthusEventManager} with data from the {@code list} nodes.
	 * @param document The {@code Document} object containing the parsed XML content.
	 * @param file The {@code File} source of the configuration document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		final BalthusEventManager manager = BalthusEventManager.getInstance();
		manager.setEventPeriod(getStartDate(), getEndDate());
		forEach(document, "list", listNode ->
		{
			forEach(listNode, "parameters", parametersSet ->
			{
				final StatSet params = new StatSet();
				forEach(parametersSet, "param", paramNode ->
				{
					final StatSet paramSet = new StatSet(parseAttributes(paramNode));
					params.set(paramSet.getString("name"), paramSet.getString("value"));
				});
				manager.initParameters(params);
			});
			forEach(listNode, "reward", rewardNode ->
			{
				final StatSet periodSet = new StatSet(parseAttributes(rewardNode));
				final int from = periodSet.getInt("from", 0);
				final int to = periodSet.getInt("to", 0);
				final Entry<Integer, Integer> period = new SimpleEntry<>(from, to);
				forEach(rewardNode, "items", itemsNode ->
				{
					forEach(itemsNode, "item", itemNode ->
					{
						final StatSet itemSet = new StatSet(parseAttributes(itemNode));
						final int itemId = itemSet.getInt("id", 0);
						final long itemCount = itemSet.getLong("count", 1L);
						final double chanceToObtainByPlayer = itemSet.getDouble("chance", 0d);
						final int enchantLevel = itemSet.getInt("enchant", 0);
						final double chanceToNextGame = itemSet.getDouble("lotteryChance", 0d);
						final boolean redeemInAnyCase = itemSet.getBoolean("redeemInAnyCase", false);
						manager.addRewards(period, itemId, itemCount, chanceToObtainByPlayer, enchantLevel, chanceToNextGame, redeemInAnyCase);
					});
				});
			});
		});
		manager.init();
	}
	
	/**
	 * Handles specific logic for Balthus Festival events.<br>
	 * Checks if the event is active before processing any actions.<br>
	 * Manages rewards, item exchanges, and player notifications based on the event name.
	 * @param event The unique identifier or name of the event being triggered.
	 * @param npc The {@code Npc} instance associated with the event.
	 * @param player The {@code Player} instance interacting with the event.
	 * @return A string representing the HTML content to display, or {@code null} if no action is taken.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "34262-1.htm":
			{
				if (BalthusEventManager.getInstance().getDailySupplyItem() != null)
				{
					return "34262-1.htm";
				}
				
				return "34262-1b.htm";
			}
			case "34262-shop.htm":
			{
				return "34262-shop.htm";
			}
			case "giveSupplyBox":
			{
				final BalthusEventManager manager = BalthusEventManager.getInstance();
				if (manager.getDailySupplyItem() == null)
				{
					return "34262-1b.htm";
				}
				
				if (player.getLevel() < manager.getMinimumLevel())
				{
					return "34262-2.htm";
				}
				
				final long lastReceived = player.getVariables().getLong(PlayerVariables.BALTHUS_BAG, 0L);
				if (lastReceived > System.currentTimeMillis())
				{
					return "34262-3.htm";
				}
				
				final ItemHolder dailySupplyFeeItem = manager.getDailySupplyFeeItem();
				if ((dailySupplyFeeItem != null) && (player.getInventory().getInventoryItemCount(dailySupplyFeeItem.getId(), -1) < dailySupplyFeeItem.getCount()))
				{
					return "34262-2.htm";
				}
				
				if ((dailySupplyFeeItem != null) && !player.destroyItem(ItemProcessType.FEE, player.getInventory().getItemByItemId(dailySupplyFeeItem.getId()).getObjectId(), dailySupplyFeeItem.getCount(), npc, true))
				{
					return "34262-2.htm";
				}
				
				player.addItem(ItemProcessType.REWARD, manager.getDailySupplyItem().getId(), manager.getDailySupplyItem().getCount(), npc, true);
				player.getVariables().set(PlayerVariables.BALTHUS_BAG, CRON_PATTERN.next(System.currentTimeMillis()));
				break;
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles the initial interaction between a {@code Player} and an {@code Npc}.<br>
	 * It sends a specific HTML message to the player based on the NPC's ID.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return Returns {@code null} after sending the packet.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		player.sendPacket(new NpcHtmlMessage(npc.getObjectId(), 0, getHtm(player, "34262.htm"), 1));
		return null;
	}
	
	/**
	 * Handles logic when a player logs into the game.<br>
	 * This method checks if the event is active and updates player buffs.<br>
	 * It also registers the player in the {@code BalthusEventManager}.
	 * @param event The {@code OnPlayerLogin} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		if (!isEventPeriod())
		{
			return;
		}
		
		final Player player = event.getPlayer();
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(new ExBalthusEvent(player));
	}
	
	/**
	 * This is the entry point for the {@code BalthusFestival} class.<br>
	 * It initializes a new instance of the festival manager.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new BalthusFestival();
	}
}
