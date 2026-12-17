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

import org.l2jmobius.gameserver.entity.actor.enums.player.AchievementBoxStateType;
import org.l2jmobius.gameserver.entity.actor.enums.player.AchievementBoxType;

/**
 * This class holds the data related to a player's achievement box.<br>
 * It stores information such as the {@code AchievementBoxType} and its current state.<br>
 * Use this holder to manage achievement progress for individual players.
 * @author Serenitty
 */
public class AchievementBoxInfoHolder
{
	private final int _slotId;
	private AchievementBoxStateType _boxState;
	private AchievementBoxType _boxType;
	
	/**
	 * Creates a new {@code AchievementBoxInfoHolder} instance.<br>
	 * This constructor initializes the box data using provided integer IDs.
	 * @param slotId The unique identifier for the inventory slot.
	 * @param boxState The integer index of the {@code AchievementBoxStateType}.
	 * @param boxType The integer index of the {@code AchievementBoxType}.
	 */
	public AchievementBoxInfoHolder(int slotId, int boxState, int boxType)
	{
		_slotId = slotId;
		_boxState = AchievementBoxStateType.values()[boxState];
		_boxType = AchievementBoxType.values()[boxType];
	}
	
	/**
	 * Updates the current state of the achievement box.<br>
	 * This method sets the {@code _boxState} field to a new value.
	 * @param value The new {@code AchievementBoxStateType} to assign.
	 */
	public void setState(AchievementBoxStateType value)
	{
		_boxState = value;
	}
	
	/**
	 * Retrieves the current state of the achievement box.<br>
	 * This method returns the {@code AchievementBoxStateType} associated with this holder.
	 * @return The current {@code AchievementBoxStateType}.
	 */
	public AchievementBoxStateType getState()
	{
		return _boxState;
	}
	
	/**
	 * Retrieves the type of the achievement box.<br>
	 * This method returns the {@code AchievementBoxType} associated with this holder.
	 * @return the current {@code AchievementBoxType}
	 */
	public AchievementBoxType getType()
	{
		return _boxType;
	}
	
	/**
	 * Sets the type of the achievement box.<br>
	 * This updates the {@code _boxType} field with a new value.
	 * @param value The new {@code AchievementBoxType} to assign.
	 */
	public void setType(AchievementBoxType value)
	{
		_boxType = value;
	}
	
	/**
	 * Retrieves the unique identifier for the achievement box slot.<br>
	 * This ID determines where the box is located in the player's inventory.
	 * @return The {@code int} value of the slot ID.
	 */
	public int getSlotId()
	{
		return _slotId;
	}
}
