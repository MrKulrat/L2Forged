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
package org.l2jmobius.gameserver.mechanics.prison;

import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.PrisonConfig;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.network.serverpackets.prison.ExPrisonUserDonation;

/**
 * Represents a player who is currently incarcerated within the prison system.<br>
 * This class manages the state and actions of a {@code Player} while they are imprisoned.
 * @author Liamxroy
 */
public class Prisoner
{
	private long _sentenceTime = 0L;
	private long _timeSpent = 0L;
	private ScheduledFuture<?> sentenceTask = null;
	private int _charId = 0;
	private ItemHolder _bailHolder = null;
	private ItemHolder _donationBailHolder = null;
	private int _currentBail = 0;
	private int _zoneId = 0;
	
	/**
	 * Creates a new instance of the {@code Prisoner} class.<br>
	 * This initializes a prisoner with default values.
	 */
	public Prisoner()
	{
	}
	
	/**
	 * Creates a new {@code Prisoner} instance.<br>
	 * This constructor initializes the prisoner with their unique ID and location.<br>
	 * It also sets the initial sentence duration to the provided value.
	 * @param charId The unique identifier for the character.
	 * @param zoneId The ID of the prison zone where the character is held.
	 * @param sentenceTime The total duration of the prisoner's sentence in milliseconds.
	 */
	public Prisoner(int charId, int zoneId, long sentenceTime)
	{
		_charId = charId;
		_zoneId = zoneId;
		_sentenceTime = sentenceTime;
		_timeSpent = 0L;
		loadBailHolder(zoneId);
		_currentBail = 0;
	}
	
	/**
	 * Creates a new {@code Prisoner} instance with specific details.<br>
	 * This constructor initializes the character, zone, and sentence information.<br>
	 * It also sets the initial bail amount to {@code 0}.
	 * @param charId The unique identifier for the character.
	 * @param zoneId The ID of the prison zone.
	 * @param sentenceTime The total duration of the sentence in milliseconds.
	 * @param timeSpent The amount of time already served in milliseconds.
	 * @param bailAmount The initial amount required for bail.
	 */
	public Prisoner(int charId, int zoneId, long sentenceTime, long timeSpent, int bailAmount)
	{
		_charId = charId;
		_zoneId = zoneId;
		_sentenceTime = sentenceTime;
		_timeSpent = timeSpent;
		_currentBail = 0;
		loadBailHolder(zoneId);
	}
	
	/**
	 * Starts a background timer to track the prisoner's sentence.<br>
	 * This method updates the time spent every 60 seconds.<br>
	 * It sends messages to the {@code Player} regarding remaining time.<br>
	 * The task automatically completes when the sentence time is reached.
	 * @param player The {@code Player} who is currently serving the sentence.
	 */
	public void startSentenceTimer(Player player)
	{
		sentenceTask = ThreadPool.scheduleAtFixedRate(() ->
		{
			_timeSpent += 60000;
			if ((player != null) && player.isOnline())
			{
				World.getPlayer(_charId).sendMessage("Time left in Underground Labyrinth: " + ((_sentenceTime - _timeSpent) / 60000) + " minutes.");
			}
			
			if (_timeSpent >= _sentenceTime)
			{
				if ((player != null) && player.isOnline())
				{
					World.getPlayer(_charId).sendMessage("Your time in Underground Labyrinth is over, next time be careful!");
				}
				
				processFreedom(true);
				sentenceTask.cancel(false);
			}
		}, 60000, 60000);
	}
	
	/**
	 * Stops the active sentence timer for this prisoner.<br>
	 * This method cancels the {@code ScheduledFuture} task.<br>
	 * It also sets the {@code sentenceTask} to {@code null}.
	 */
	public void stopSentenceTimer()
	{
		sentenceTask.cancel(true);
		sentenceTask = null;
	}
	
	/**
	 * Finishes the current sentence for the prisoner.<br>
	 * This method cancels any active {@code ScheduledFuture} task associated with the sentence.
	 */
	public void endSentence()
	{
		if (sentenceTask != null)
		{
			sentenceTask.cancel(true);
		}
	}
	
	/**
	 * Retrieves the total duration of the prisoner's sentence.<br>
	 * This value represents the full time assigned to the prisoner.
	 * @return The total sentence time as a {@code long}.
	 */
	public long getSentenceTime()
	{
		return _sentenceTime;
	}
	
	/**
	 * Retrieves the unique identifier for the prison zone.<br>
	 * This value identifies where the prisoner is currently held.
	 * @return The {@code int} ID of the zone.
	 */
	public int getZoneId()
	{
		return _zoneId;
	}
	
	/**
	 * Retrieves the total time a prisoner has spent in prison.<br>
	 * This value is returned as a {@code long}.
	 * @return The amount of time spent in prison.
	 */
	public long getTimeSpent()
	{
		return _timeSpent;
	}
	
	/**
	 * Calculates the remaining time for the prisoner's sentence.<br>
	 * The result is returned in seconds.
	 * @return The number of seconds left until the sentence ends.
	 */
	public long getTimeLeft()
	{
		return (_sentenceTime - _timeSpent) / 1000;
	}
	
	/**
	 * Loads the bail holder and donation bail holder based on a zone ID.<br>
	 * This method sets the correct {@code ItemHolder} objects from {@code PrisonConfig}.
	 * @param id The zone identifier used to determine which bail holders to load.
	 */
	private void loadBailHolder(int id)
	{
		switch (id)
		{
			case 1:
			{
				setBailHolder(PrisonConfig.BAIL_ZONE_1);
				setDonationBailHolder(PrisonConfig.DONATION_BAIL_ZONE_1);
				break;
			}
			case 2:
			{
				setBailHolder(PrisonConfig.BAIL_ZONE_2);
				setDonationBailHolder(PrisonConfig.DONATION_BAIL_ZONE_2);
				break;
			}
			default:
			{
				setBailHolder(PrisonConfig.BAIL_ZONE_1);
				setDonationBailHolder(new ItemHolder(57, 2000000000));
				break;
			}
		}
	}
	
	/**
	 * Allows a player to request freedom from prison by donating an item.<br>
	 * This method checks if the required donation item exists in the {@code _donationBailHolder}.<br>
	 * If successful, it processes the prisoner's freedom and sends a success packet.<br>
	 * If the item is missing, it sends a failure packet to the player.
	 * @param player The {@code Player} attempting to request freedom.
	 */
	public void requestFreedomByDonation(Player player)
	{
		if (!player.destroyItemByItemId(ItemProcessType.FEE, _donationBailHolder.getId(), _donationBailHolder.getCount(), player, true))
		{
			player.sendPacket(new ExPrisonUserDonation(false));
		}
		else
		{
			player.getPrisonerInfo().processFreedom(false);
			player.sendPacket(new ExPrisonUserDonation(true));
		}
	}
	
	/**
	 * Handles the logic for releasing a prisoner from their sentence.<br>
	 * This method updates the player's reputation and teleports them to the release location.<br>
	 * It also clears the prisoner's data and removes them from the active list.
	 * @param fromTimer Indicates if the freedom was granted by the completion of a timer.
	 */
	public void processFreedom(boolean fromTimer)
	{
		Player player = World.getPlayer(_charId);
		if (player != null)
		{
			_sentenceTime = 0L;
			_timeSpent = 0L;
			player.setReputation(PrisonManager.getRepPointsReceived(_zoneId));
			player.teleToLocation(PrisonManager.getReleaseLoc(_zoneId), 250);
			_zoneId = 0;
			setBailHolder(null);
			PrisonManager.PRISONERS.remove(_charId);
			
			if (!fromTimer && (sentenceTask != null))
			{
				sentenceTask.cancel(true);
				sentenceTask = null;
			}
		}
	}
	
	/**
	 * Retrieves the current bail amount for the prisoner.<br>
	 * This value represents the total amount of currency currently held as bail.
	 * @return The current bail amount as an {@code int}.
	 */
	public int getCurrentBail()
	{
		return _currentBail;
	}
	
	/**
	 * Updates the amount of bail currently held by the prisoner.<br>
	 * This method sets the {@code _currentBail} field to a new value.
	 * @param currentBail The new bail amount to set.
	 */
	public void setCurrentBail(int currentBail)
	{
		_currentBail = currentBail;
	}
	
	/**
	 * Increases the current bail amount for the prisoner.<br>
	 * This method checks if the new total meets the requirements for release.<br>
	 * If the conditions are met, it triggers the freedom process.
	 * @param amount The amount to add to the current bail.
	 */
	public void increaseCurrentBail(int amount)
	{
		_currentBail += amount;
		
		if ((_currentBail >= _bailHolder.getCount()) && (_timeSpent >= _sentenceTime))
		{
			processFreedom(false);
		}
	}
	
	/**
	 * Retrieves the {@code ItemHolder} associated with the prisoner's bail.<br>
	 * This object contains the items used to secure the prisoner's release.
	 * @return the {@code ItemHolder} for the bail, or {@code null} if none exists.
	 */
	public ItemHolder getBailHolder()
	{
		return _bailHolder;
	}
	
	/**
	 * Sets the {@code ItemHolder} for the prisoner's bail.<br>
	 * This updates the internal reference to the bail item holder.
	 * @param bailHolder The {@code ItemHolder} to set as the bail holder.
	 */
	public void setBailHolder(ItemHolder bailHolder)
	{
		_bailHolder = bailHolder;
	}
	
	/**
	 * Retrieves the holder for items donated as bail.<br>
	 * This returns the {@code ItemHolder} associated with donations.
	 * @return the {@code ItemHolder} for donation bail, or {@code null} if none exists.
	 */
	public ItemHolder getDonationBailHolder()
	{
		return _donationBailHolder;
	}
	
	/**
	 * Sets the holder for the donation bail.<br>
	 * This method updates the {@code _donationBailHolder} field.
	 * @param donationBailHolder The {@code ItemHolder} to be set.
	 */
	public void setDonationBailHolder(ItemHolder donationBailHolder)
	{
		_donationBailHolder = donationBailHolder;
	}
}
