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
package handlers.dailymissions;

import java.util.function.Consumer;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.DailyMissionStatus;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionDataHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionPlayerEntry;
import org.l2jmobius.gameserver.handler.AbstractDailyMissionHandler;
import org.l2jmobius.gameserver.mechanics.events.Containers;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerHennaEnchant;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;

/**
 * Handles the logic for the daily mission related to enchanting Henna.<br>
 * It listens for {@code OnPlayerHennaEnchant} events to track player progress.
 * @author Liamxroy
 */
public class EnchantHennaDailyMissionHandler extends AbstractDailyMissionHandler
{
	private final int _amount;
	
	/**
	 * Initializes the handler for the Henna Enchant daily mission.<br>
	 * This constructor sets up the required completion amount from the provided data.
	 * @param holder The {@code DailyMissionDataHolder} containing the mission configuration.
	 */
	public EnchantHennaDailyMissionHandler(DailyMissionDataHolder holder)
	{
		super(holder);
		_amount = holder.getRequiredCompletions();
	}
	
	/**
	 * Checks if the player can currently perform this daily mission.<br>
	 * It verifies if the mission status is set to {@code AVAILABLE}.<br>
	 * This may involve checking if the required progress amount has been met.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if the mission is available, otherwise {@code false}.
	 */
	@Override
	public boolean isAvailable(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		if (entry != null)
		{
			switch (entry.getStatus())
			{
				case NOT_AVAILABLE: // Initial state
				{
					if (entry.getProgress() >= _amount)
					{
						entry.setStatus(DailyMissionStatus.AVAILABLE);
						storePlayerEntry(entry);
					}
					break;
				}
				case AVAILABLE:
				{
					return true;
				}
			}
		}
		
		return false;
	}
	
	/**
	 * Initializes the handler by registering necessary event listeners.<br>
	 * This method sets up the {@code ON_PLAYER_HENNA_ENCHANT} listener.<br>
	 * It ensures that mission progress is tracked correctly.
	 */
	@Override
	public void init()
	{
		Containers.Players().addListener(new ConsumerEventListener(this, EventType.ON_PLAYER_HENNA_ENCHANT, (Consumer<OnPlayerHennaEnchant>) this::onPlayerHennaEnchant, this));
	}
	
	/**
	 * Handles the logic when a player enchants henna.<br>
	 * This method retrieves the player's daily mission data.<br>
	 * It then calls {@code processMission} to update the progress.
	 * @param event The {@code OnPlayerHennaEnchant} event containing the player information.
	 */
	private void onPlayerHennaEnchant(OnPlayerHennaEnchant event)
	{
		final Player player = event.getPlayer();
		final DailyMissionPlayerEntry missionData = getPlayerEntry(player.getObjectId(), true);
		processMission(missionData, player);
	}
	
	/**
	 * Updates the progress of a specific daily mission for a player.<br>
	 * This method checks if the mission is currently unavailable.<br>
	 * It increases the progress and changes the status to {@code AVAILABLE} if the required amount is met.
	 * @param missionData The data entry containing the current mission progress.
	 * @param player The {@code Player} object associated with the mission.
	 */
	private void processMission(DailyMissionPlayerEntry missionData, Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), true);
		if (entry.getStatus() == DailyMissionStatus.NOT_AVAILABLE)
		{
			if (entry.increaseProgress() >= _amount)
			{
				entry.setStatus(DailyMissionStatus.AVAILABLE);
			}
			
			storePlayerEntry(entry);
		}
	}
}
