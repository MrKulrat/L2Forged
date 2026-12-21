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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.HuntPassConfig;
import org.l2jmobius.gameserver.data.xml.HuntPassData;
import org.l2jmobius.gameserver.data.xml.HuntPassData.HuntPassRewardEntry;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.ExL2PassInfoInit;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.ExL2PassInfoMain;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.ExL2PassNotiRewardAcquirable;

/**
 * Manages the logic and state for a player's hunt pass.<br>
 * This class handles the activation, expiration, and data retrieval of {@code HuntPassData}.
 * @author Serenitty
 */
public class HuntPass
{
	private static final Logger LOGGER = Logger.getLogger(HuntPass.class.getName());
	
	private static final String INSERT_SEASONPASS = "REPLACE INTO huntpass (`account_name`, `current_step`, `points`, `reward_step`, `is_plus`, `is_premium`, `premium_reward_step`, `weekly_points`, `loop_reward_count`, `sayha_points_available`, `sayha_points_used`, `unclaimed_reward`) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	private static final String RESTORE_SEASONPASS = "SELECT * FROM huntpass WHERE account_name=?";
	
	private final Player _user;
	private int _availableSayhaTime;
	private int _points;
	private int _weeklyPoints;
	private int _loopRewardCount;
	private boolean _isPlus = false;
	private boolean _isPremium = false;
	private boolean _rewardAlert = false;
	
	private int _rewardStep;
	private int _currentStep;
	private int _premiumRewardStep;
	
	private boolean _toggleSayha = false;
	private ScheduledFuture<?> _sayhasSustentionTask = null;
	private int _toggleStartTime = 0;
	private int _usedSayhaTime;
	
	private static int _seasonBegin = 0;
	private static int _dayEnd = 0;
	
	/**
	 * Creates a new {@code HuntPass} instance for a specific player.<br>
	 * This constructor initializes the pass by restoring data from the database.<br>
	 * It also calculates the season boundaries and saves the initial state.
	 * @param user The {@code Player} who owns this hunt pass.
	 */
	public HuntPass(Player user)
	{
		_user = user;
		restoreHuntPass();
		huntPassDayEnd();
		store();
	}
	
	/**
	 * Loads the hunt pass data from the database.<br>
	 * This method updates all local fields using the account name.<br>
	 * It handles errors by logging a severe message if the operation fails.
	 */
	public void restoreHuntPass()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(RESTORE_SEASONPASS))
		{
			statement.setString(1, getAccountName());
			try (ResultSet rset = statement.executeQuery())
			{
				if (rset.next())
				{
					setCurrentStep(rset.getInt("current_step"));
					setPoints(rset.getInt("points"));
					_rewardStep = rset.getInt("reward_step");
					setPremium(rset.getBoolean("is_premium"));
					_premiumRewardStep = rset.getInt("premium_reward_step");
					_isPlus = rset.getBoolean("is_plus") || (_premiumRewardStep > 0);
					_weeklyPoints = Math.max(0, rset.getInt("weekly_points"));
					_loopRewardCount = Math.max(0, rset.getInt("loop_reward_count"));
					setAvailableSayhaTime(rset.getInt("sayha_points_available"));
					setUsedSayhaTime(rset.getInt("sayha_points_used"));
					setRewardAlert(rset.getBoolean("unclaimed_reward"));
				}
				
				rset.close();
				statement.close();
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not restore Season Pass for playerId: " + _user.getAccountName());
		}
	}
	
	/**
	 * Resets all hunt pass data to their default values.<br>
	 * This method clears points, steps, and pass tier flags.<br>
	 * It also updates the database via {@code store()}.
	 */
	public void resetHuntPass()
	{
		setPoints(0);
		_weeklyPoints = 0;
		_loopRewardCount = 0;
		setCurrentStep(0);
		_rewardStep = 0;
		setPlus(false);
		setPremium(false);
		_premiumRewardStep = 0;
		setAvailableSayhaTime(0);
		setUsedSayhaTime(0);
		setRewardAlert(false);
		store();
	}
	
	/**
	 * Retrieves the name of the account associated with this {@code HuntPass}.<br>
	 * This value is obtained from the linked {@code Player} object.
	 * @return The account name as a {@code String}.
	 */
	public String getAccountName()
	{
		return _user.getAccountName();
	}
	
	/**
	 * Saves the current {@code HuntPass} data to the database.<br>
	 * It uses a {@code REPLACE} statement to update all player progress fields.<br>
	 * If a {@code SQLException} occurs, it logs a severe error message.
	 */
	public void store()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(INSERT_SEASONPASS))
		{
			statement.setString(1, getAccountName());
			statement.setInt(2, getCurrentStep());
			statement.setInt(3, getPoints());
			statement.setInt(4, _rewardStep);
			statement.setBoolean(5, _isPlus);
			statement.setBoolean(6, isPremium());
			statement.setInt(7, _isPlus ? 1 : 0);
			statement.setInt(8, _weeklyPoints);
			statement.setInt(9, _loopRewardCount);
			statement.setInt(10, getAvailableSayhaTime());
			statement.setInt(11, getUsedSayhaTime());
			statement.setBoolean(12, hasAcquirableReward());
			statement.execute();
			statement.close();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Could not store Season-Pass data for Account " + _user.getAccountName() + ": ", e);
		}
	}
	
	/**
	 * Retrieves the begin timestamp (epoch seconds) for the current hunt pass season.
	 * @return The begin time as an {@code int}.
	 */
	public int getSeasonBegin()
	{
		return _seasonBegin;
	}
	
	/**
	 * Retrieves the end time (epoch seconds) for the current hunt pass season.
	 * @return The end time as an {@code int}.
	 */
	public int getSeasonEnd()
	{
		return _dayEnd;
	}
	
	/**
	 * Retrieves the end time for the current hunt pass day.
	 * @return The end time as an {@code int}.
	 */
	public int getHuntPassDayEnd()
	{
		return _dayEnd;
	}
	
	/**
	 * Calculates the start and end epoch seconds of the current hunt pass season.<br>
	 * Ensures {@code _seasonBegin <= now < _dayEnd} so the 591 client displays the L2Pass SideBar icon.
	 */
	public void huntPassDayEnd()
	{
		final long nowMs = System.currentTimeMillis();
		final Calendar endCal = Calendar.getInstance();
		endCal.setTimeInMillis(nowMs);
		final int targetDay = Math.min(HuntPassConfig.HUNT_PASS_PERIOD, endCal.getActualMaximum(Calendar.DAY_OF_MONTH));
		endCal.set(Calendar.DAY_OF_MONTH, targetDay);
		endCal.set(Calendar.HOUR_OF_DAY, 6);
		endCal.set(Calendar.MINUTE, 30);
		endCal.set(Calendar.SECOND, 0);
		endCal.set(Calendar.MILLISECOND, 0);
		if (endCal.getTimeInMillis() <= nowMs)
		{
			endCal.add(Calendar.MONTH, 1);
			endCal.set(Calendar.DAY_OF_MONTH, Math.min(HuntPassConfig.HUNT_PASS_PERIOD, endCal.getActualMaximum(Calendar.DAY_OF_MONTH)));
		}
		
		final Calendar beginCal = (Calendar) endCal.clone();
		beginCal.add(Calendar.MONTH, -1);
		
		_seasonBegin = (int) (beginCal.getTimeInMillis() / 1000L);
		_dayEnd = (int) (endCal.getTimeInMillis() / 1000L);
	}
	
	/**
	 * Checks the current state of the Sayha toggle.<br>
	 * This method returns whether the feature is currently enabled or disabled.
	 * @return {@code true} if the toggle is active, {@code false} otherwise.
	 */
	public boolean toggleSayha()
	{
		return _toggleSayha;
	}
	
	/**
	 * Retrieves the current number of points for the current hunt pass step.
	 * @return the total amount of {@code int} points.
	 */
	public int getPoints()
	{
		return _points;
	}
	
	/**
	 * Returns the step index sent to 591 {@code L2PassWnd} ({@code 0..maxSteps}, or {@code maxSteps + 1} when at least one Loop Reward is ready).
	 * @return display step index for {@code ExL2PassInfoMain}.
	 */
	public int getDisplayStep()
	{
		final int maxSteps = HuntPassData.getInstance().getPassStepsCount();
		if ((maxSteps > 0) && (_currentStep > maxSteps))
		{
			return Math.min(maxSteps + 1, 31);
		}
		return _currentStep;
	}
	
	/**
	 * Scales the current step's point progress to the 0..1000 range expected by 591 {@code L2PassWnd}.
	 * @return scaled step points in {@code [0, 1000]}.
	 */
	public int getScaledStepPoints()
	{
		final int maxSteps = HuntPassData.getInstance().getPassStepsCount();
		if ((maxSteps > 0) && (_currentStep > maxSteps))
		{
			return 1000;
		}
		
		final int required = ((maxSteps > 0) && (_currentStep == maxSteps)) ? Math.max(1, HuntPassConfig.HUNT_PASS_LOOP_REWARD_POINTS) : Math.max(1, HuntPassConfig.HUNT_PASS_POINTS_FOR_STEP);
		return Math.max(0, Math.min(1000, (int) ((_points * 1000L) / required)));
	}
	
	/**
	 * Calculates the effective weekly cap matching 591 {@code L2PassWnd.GetWeeklyPointMax()}.<br>
	 * Normal = 1x, Burning OR Premium = 2x, Burning AND Premium = 3x.
	 * @return effective weekly point cap.
	 */
	public int getWeeklyPointMax()
	{
		final boolean burning = HuntPassConfig.isBurningActive();
		final int multiplier = (burning && _isPremium) ? 3 : ((burning || _isPremium) ? 2 : 1);
		return HuntPassConfig.HUNT_PASS_WEEKLY_POINT_MAX * multiplier;
	}
	
	/**
	 * Calculates the point gain multiplier matching 591 {@code L2PassWnd.GetGainMulti()}.<br>
	 * Burning adds 2x and Premium adds 2x (4x combined).
	 * @return point multiplier (1, 2, or 4).
	 */
	public int getPointMultiplier()
	{
		int multiplier = 1;
		if (HuntPassConfig.isBurningActive())
		{
			multiplier *= 2;
		}
		if (_isPremium)
		{
			multiplier *= 2;
		}
		return multiplier;
	}
	
	/**
	 * Returns total weekly points accumulated for the UI gauge.
	 * @return weekly points.
	 */
	public int getWeeklyPoints()
	{
		return Math.min(_weeklyPoints, getWeeklyPointMax());
	}
	
	/**
	 * Resets weekly hunt pass points without clearing seasonal step/tier progress.
	 */
	public void resetWeeklyPoints()
	{
		_weeklyPoints = 0;
		store();
		sendSyncPackets();
	}
	
	/**
	 * Sends {@code ExL2PassInfoInit} and {@code ExL2PassInfoMain} to refresh the online client's HuntPass UI.
	 */
	public void sendSyncPackets()
	{
		if ((_user != null) && _user.isOnline())
		{
			_user.sendPacket(new ExL2PassInfoInit(_user));
			_user.sendPacket(new ExL2PassInfoMain(_user));
		}
	}
	
	/**
	 * Increments the player's hunt pass points on monster kill.<br>
	 * Grants {@code PointsPerTimedZoneKill} inside Timed Hunting Zones or {@code PointsPerKill} otherwise.
	 */
	public void addPassPoint()
	{
		final int basePoints = _user.isInTimedHuntingZone() ? HuntPassConfig.HUNT_PASS_POINTS_PER_TIMED_ZONE_KILL : HuntPassConfig.HUNT_PASS_POINTS_PER_KILL;
		addPassPoints(basePoints);
	}
	
	/**
	 * Grants HuntPass points for entering a Transcendent / Solo instance zone.
	 */
	public void addTranscendentInstancePoints()
	{
		addPassPoints(HuntPassConfig.HUNT_PASS_POINTS_TRANSCENDENT_INSTANCE);
	}
	
	/**
	 * Grants HuntPass points for entering the Training Zone.
	 */
	public void addTrainingZonePoints()
	{
		addPassPoints(HuntPassConfig.HUNT_PASS_POINTS_TRAINING_ZONE);
	}
	
	/**
	 * Grants HuntPass points for completing a daily mission.
	 */
	public void addDailyMissionPoints()
	{
		addPassPoints(HuntPassConfig.HUNT_PASS_POINTS_DAILY_MISSION);
	}
	
	/**
	 * Adds {@code basePoints} scaled by Burning (2x) and Premium (2x), clamped to {@link #getWeeklyPointMax()},<br>
	 * advancing seasonal steps (0..maxSteps) and accumulating repeatable Loop Rewards beyond the final step.
	 * @param basePoints unscaled mission/kill points to add.
	 */
	public void addPassPoints(int basePoints)
	{
		if (!HuntPassConfig.ENABLE_HUNT_PASS || (basePoints <= 0))
		{
			return;
		}
		
		final int weeklyMax = getWeeklyPointMax();
		final int remainingWeekly = Math.max(0, weeklyMax - _weeklyPoints);
		if (remainingWeekly <= 0)
		{
			return;
		}
		
		final int scaledGain = Math.min(remainingWeekly, basePoints * getPointMultiplier());
		if (scaledGain <= 0)
		{
			return;
		}
		
		final int maxSteps = HuntPassData.getInstance().getPassStepsCount();
		final int loopReq = Math.max(1, HuntPassConfig.HUNT_PASS_LOOP_REWARD_POINTS);
		_weeklyPoints += scaledGain;
		
		int points = getPoints() + scaledGain;
		boolean hasNewLevel = false;
		while ((_currentStep < maxSteps) && (points >= HuntPassConfig.HUNT_PASS_POINTS_FOR_STEP))
		{
			points -= HuntPassConfig.HUNT_PASS_POINTS_FOR_STEP;
			setCurrentStep(getCurrentStep() + 1);
			hasNewLevel = true;
		}
		
		if (maxSteps > 0)
		{
			while ((_currentStep >= maxSteps) && (points >= loopReq))
			{
				points -= loopReq;
				setCurrentStep(getCurrentStep() + 1);
				hasNewLevel = true;
			}
		}
		
		setPoints(points);
		
		if (hasNewLevel)
		{
			updateRewardAlert();
			store();
			if ((_user != null) && _user.isOnline())
			{
				_user.sendPacket(ExL2PassNotiRewardAcquirable.STATIC_PACKET);
				_user.sendPacket(new ExL2PassInfoInit(_user));
			}
		}
		
		if ((_user != null) && _user.isOnline())
		{
			_user.sendPacket(new ExL2PassInfoMain(_user));
		}
	}
	
	/**
	 * Checks whether at least one post-Step-30 Loop Reward is unlocked and claimable (requires Plus or Premium).
	 * @return {@code true} if a Loop Reward can be claimed.
	 */
	public boolean canClaimLoopReward()
	{
		final int maxSteps = HuntPassData.getInstance().getPassStepsCount();
		return (maxSteps > 0) && (_currentStep > maxSteps) && (_isPlus || _isPremium);
	}
	
	/**
	 * Consumes one banked Loop Reward slot and increments the total claimed counter.
	 */
	public void consumeLoopReward()
	{
		final int maxSteps = HuntPassData.getInstance().getPassStepsCount();
		if (_currentStep > maxSteps)
		{
			_currentStep--;
			_loopRewardCount++;
		}
	}
	
	/**
	 * Returns how many post-Step-30 Loop Rewards have been claimed in the current season.
	 * @return loop reward claim count.
	 */
	public int getLoopRewardCount()
	{
		return _loopRewardCount;
	}
	
	/**
	 * Returns how many Loop Rewards are currently ready to claim.
	 * @return available loop reward count.
	 */
	public int getAvailableLoopRewardCount()
	{
		final int maxSteps = HuntPassData.getInstance().getPassStepsCount();
		return Math.max(0, _currentStep - maxSteps);
	}
	
	/**
	 * Updates the current point balance.<br>
	 * This method sets the internal {@code _points} value to the provided amount.
	 * @param points The new number of points to set.
	 */
	public void setPoints(int points)
	{
		_points = points;
	}
	
	/**
	 * Retrieves the current progress step of the hunt pass.
	 * @return The current step as an {@code int}.
	 */
	public int getCurrentStep()
	{
		return _currentStep;
	}
	
	/**
	 * Updates the current progress step of the hunt pass.<br>
	 * The value is clamped between 0 and the maximum rewards count.
	 * @param step The new step value to set.
	 */
	public void setCurrentStep(int step)
	{
		_currentStep = Math.max(0, step);
	}
	
	/**
	 * Returns the 32-bit reward claim bitmask ({@code (mask & (1 << index)) != 0}) expected by 591 {@code L2PassWnd}.
	 * @return reward status bitmask.
	 */
	public int getRewardStatusMask()
	{
		return _rewardStep;
	}
	
	/**
	 * Checks whether reward slot {@code index} (0-based) has already been claimed.
	 * @param index 0-based reward slot index.
	 * @return {@code true} if claimed.
	 */
	public boolean isRewardClaimed(int index)
	{
		if ((index < 0) || (index >= 31))
		{
			return false;
		}
		return (_rewardStep & (1 << index)) != 0;
	}
	
	/**
	 * Marks reward slot {@code index} (0-based) as claimed in the bitmask.
	 * @param index 0-based reward slot index.
	 */
	public void markRewardClaimed(int index)
	{
		if ((index >= 0) && (index < 31))
		{
			_rewardStep |= (1 << index);
		}
	}
	
	/**
	 * Checks if the player's unlocked tier permits claiming a reward of {@code passType}.
	 * @param passType 0 = Normal, 1 = Plus, 2 = Premium.
	 * @return {@code true} if allowed.
	 */
	public boolean canClaimPassType(int passType)
	{
		return switch (passType)
		{
			case 0 -> true;
			case 1 -> _isPlus;
			case 2 -> _isPremium;
			default -> false;
		};
	}
	
	/**
	 * Checks whether at least one unlocked reward slot is open and unclaimed.
	 * @return {@code true} if any reward can be claimed right now.
	 */
	public boolean hasAcquirableReward()
	{
		final List<HuntPassRewardEntry> steps = HuntPassData.getInstance().getPassSteps();
		final int limit = Math.min(_currentStep, Math.min(steps.size(), 30));
		for (int i = 0; i < limit; i++)
		{
			if (!isRewardClaimed(i) && canClaimPassType(steps.get(i).getPassType()))
			{
				return true;
			}
		}
		return canClaimLoopReward();
	}
	
	/**
	 * Synchronizes {@code _rewardAlert} with current acquirable reward state.
	 */
	public void updateRewardAlert()
	{
		_rewardAlert = hasAcquirableReward();
	}
	
	/**
	 * Retrieves the legacy reward step / bitmask value.
	 * @return The current {@code int} value of {@code _rewardStep}.
	 */
	public int getRewardStep()
	{
		return _rewardStep;
	}
	
	/**
	 * Sets the reward step value (legacy callers).
	 * @param step The new reward step to set.
	 */
	public void setRewardStep(int step)
	{
		_rewardStep = Math.max(0, step);
	}
	
	/**
	 * Checks if Plus tier is unlocked.
	 * @return {@code true} if Plus tier is unlocked.
	 */
	public boolean isPlus()
	{
		return _isPlus;
	}
	
	/**
	 * Updates the Plus tier unlock state.
	 * @param plus {@code true} to unlock Plus tier.
	 */
	public void setPlus(boolean plus)
	{
		_isPlus = plus;
	}
	
	/**
	 * Checks if the current hunt pass is premium.
	 * @return {@code true} if the status is premium, {@code false} otherwise.
	 */
	public boolean isPremium()
	{
		return _isPremium;
	}
	
	/**
	 * Updates the premium status of the hunt pass.<br>
	 * Sets the {@code _isPremium} field to the provided value.
	 * @param premium The new premium status to set.
	 */
	public void setPremium(boolean premium)
	{
		_isPremium = premium;
	}
	
	/**
	 * Retrieves the current step for premium rewards (legacy field used to persist Plus flag).
	 * @return The current {@code int} value of {@code _premiumRewardStep}.
	 */
	public int getPremiumRewardStep()
	{
		return _premiumRewardStep;
	}
	
	/**
	 * Sets the current premium reward step for the player.
	 * @param step The new premium reward step to set.
	 */
	public void setPremiumRewardStep(int step)
	{
		_premiumRewardStep = Math.max(0, step);
	}
	
	/**
	 * Checks if the reward alert is currently enabled.
	 * @return {@code true} if the alert is active, {@code false} otherwise.
	 */
	public boolean rewardAlert()
	{
		return _rewardAlert || hasAcquirableReward();
	}
	
	/**
	 * Enables or disables the reward alert notification.<br>
	 * This method updates the {@code _rewardAlert} status.
	 * @param enable The boolean value to set for the alert.
	 */
	public void setRewardAlert(boolean enable)
	{
		_rewardAlert = enable;
	}
	
	/**
	 * Retrieves the amount of available Sayha time.<br>
	 * This value represents the remaining time for the current session.
	 * @return The number of seconds of available Sayha time.
	 */
	public int getAvailableSayhaTime()
	{
		return _availableSayhaTime;
	}
	
	/**
	 * Sets the amount of available Sayha time.<br>
	 * This updates the {@code _availableSayhaTime} field for the player.
	 * @param time The new amount of time to set.
	 */
	public void setAvailableSayhaTime(int time)
	{
		_availableSayhaTime = time;
	}
	
	/**
	 * Adds a specific amount of time to the available {@code Sayha} duration.<br>
	 * The input value is treated as minutes and converted to seconds for storage.
	 * @param time The number of minutes to add to the current total.
	 */
	public void addSayhaTime(int time)
	{
		// Microsec to sec to database. 1 hour 3600 sec.
		_availableSayhaTime += time * 60;
	}
	
	/**
	 * Retrieves the total amount of {@code sayha} time that has been used.
	 * @return The amount of used {@code sayha} time as an {@code int}.
	 */
	public int getUsedSayhaTime()
	{
		return _usedSayhaTime;
	}
	
	/**
	 * Handles the logic when the {@code _availableSayhaTime} reaches zero.<br>
	 * This method disables the Sayha sustention status for the player.
	 */
	private void onSayhaEndTime()
	{
		setSayhasSustention(false);
	}
	
	/**
	 * Sets the amount of used {@code Sayha} time.<br>
	 * This updates the internal value for the player's consumed duration.
	 * @param time The amount of time to set as used.
	 */
	public void setUsedSayhaTime(int time)
	{
		_usedSayhaTime = time;
	}
	
	/**
	 * Increases the total amount of used sustention time.<br>
	 * This method updates the internal counter for spent time.
	 * @param time The amount of time to add to the total.
	 */
	public void addSayhasSustentionTimeUsed(int time)
	{
		_usedSayhaTime += time;
	}
	
	/**
	 * Retrieves the start time of the toggle.
	 * @return The {@code int} value representing the start time.
	 */
	public int getToggleStartTime()
	{
		return _toggleStartTime;
	}
	
	/**
	 * Enables or disables the vitality sustention effect for the season pass.<br>
	 * If {@code true}, it starts consuming available time and schedules a task to end the effect.<br>
	 * If {@code false}, it stops the consumption and calculates the time used during activation.
	 * @param active The state to set for the sustention effect.
	 */
	public void setSayhasSustention(boolean active)
	{
		_toggleSayha = active;
		if (active)
		{
			_toggleStartTime = (int) (System.currentTimeMillis() / 1000);
			if (_sayhasSustentionTask != null)
			{
				_sayhasSustentionTask.cancel(true);
				_sayhasSustentionTask = null;
			}
			
			_user.sendPacket(SystemMessageId.SAYHA_S_GRACE_SUSTENTION_EFFECT_OF_THE_SEASON_PASS_IS_ACTIVATED_AVAILABLE_SAYHA_S_GRACE_SUSTENTION_TIME_IS_BEING_CONSUMED);
			_sayhasSustentionTask = ThreadPool.schedule(this::onSayhaEndTime, Math.max(0, getAvailableSayhaTime() - getUsedSayhaTime()) * 1000L);
		}
		else
		{
			if (_sayhasSustentionTask != null)
			{
				addSayhasSustentionTimeUsed((int) ((System.currentTimeMillis() / 1000) - _toggleStartTime));
				_toggleStartTime = 0;
				_sayhasSustentionTask.cancel(true);
				_sayhasSustentionTask = null;
				_user.sendPacket(SystemMessageId.SAYHA_S_GRACE_SUSTENTION_EFFECT_OF_THE_SEASON_PASS_HAS_BEEN_DEACTIVATED_THE_SUSTENTION_TIME_YOU_HAVE_DOES_NOT_DECREASE);
			}
		}
	}
}
