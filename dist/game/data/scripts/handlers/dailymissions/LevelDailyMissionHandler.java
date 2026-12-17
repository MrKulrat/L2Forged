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

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.DailyMissionStatus;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionDataHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionPlayerEntry;
import org.l2jmobius.gameserver.handler.AbstractDailyMissionHandler;
import org.l2jmobius.gameserver.mechanics.events.Containers;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLevelChanged;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;

/**
 * This class handles daily missions that are triggered by a player's level changes.<br>
 * It listens for {@code OnPlayerLevelChanged} events to update the progress of specific missions.
 * @author Sdw, Mobius
 */
public class LevelDailyMissionHandler extends AbstractDailyMissionHandler
{
	private final int _level;
	private final boolean _dualclass;
	
	/**
	 * Creates a new instance of {@code LevelDailyMissionHandler}.<br>
	 * This constructor initializes the handler using data from a {@code DailyMissionDataHolder}.<br>
	 * It sets the required level and dual-class status for the mission.
	 * @param holder The data holder containing the mission parameters.
	 */
	public LevelDailyMissionHandler(DailyMissionDataHolder holder)
	{
		super(holder);
		_level = holder.getParams().getInt("minLevel");
		_dualclass = holder.getParams().getBoolean("dualclass", false);
	}
	
	/**
	 * Sets up the necessary event listeners for this handler.<br>
	 * It registers a listener to detect when a {@code Player} level changes.<br>
	 * This method should be called during the initialization phase.
	 */
	@Override
	public void init()
	{
		Containers.Players().addListener(new ConsumerEventListener(this, EventType.ON_PLAYER_LEVEL_CHANGED, (OnPlayerLevelChanged event) -> onPlayerLevelChanged(event), this));
	}
	
	/**
	 * Checks if the daily mission is available for a specific player.<br>
	 * It verifies the player's level and dual-class status.<br>
	 * If requirements are met, it updates the mission status to {@code AVAILABLE}.
	 * @param player The {@code Player} to check.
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
				case NOT_AVAILABLE:
				{
					if ((player.getLevel() >= _level) && (player.isDualClassActive() == _dualclass))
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
	 * Resets the progress of this specific mission.<br>
	 * This method does nothing for level-based rewards.<br>
	 * The internal state is cleared to its default values.
	 */
	@Override
	public void reset()
	{
		// Level rewards doesn't reset daily.
	}
	
	/**
	 * Returns the required level for this daily mission.<br>
	 * This value is used to check if a {@code Player} meets the requirements.
	 * @param player The {@code Player} object to check.
	 * @return The integer value of the required level.
	 */
	@Override
	public int getProgress(Player player)
	{
		return _level;
	}
	
	/**
	 * This method handles the logic when a player's level changes.<br>
	 * It checks if the player meets the required level and dual-class status.<br>
	 * If requirements are met, it updates the mission status to {@code AVAILABLE}.
	 * @param event The {@code OnPlayerLevelChanged} event containing the player data.
	 */
	private void onPlayerLevelChanged(OnPlayerLevelChanged event)
	{
		final Player player = event.getPlayer();
		if ((player.getLevel() >= _level) && (player.isDualClassActive() == _dualclass))
		{
			final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), true);
			if (entry.getStatus() == DailyMissionStatus.NOT_AVAILABLE)
			{
				entry.setStatus(DailyMissionStatus.AVAILABLE);
				storePlayerEntry(entry);
			}
		}
	}
}
