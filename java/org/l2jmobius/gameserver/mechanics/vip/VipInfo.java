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
package org.l2jmobius.gameserver.mechanics.vip;

/**
 * This class stores and manages information related to a player's VIP status.<br>
 * It provides data used by the game server to determine VIP-specific privileges.
 * @author marciox25
 */
public class VipInfo
{
	private final byte _tier;
	private final long _pointsRequired;
	private final long _pointsDepreciated;
	private int _skill;
	
	/**
	 * Creates a new {@code VipInfo} object.<br>
	 * This constructor initializes the basic VIP requirements.
	 * @param tier The level of the VIP tier.
	 * @param pointsRequired The amount of points needed to reach this tier.
	 * @param pointsDepreciated The amount of points lost when moving down a tier.
	 */
	public VipInfo(byte tier, long pointsRequired, long pointsDepreciated)
	{
		_tier = tier;
		_pointsRequired = pointsRequired;
		_pointsDepreciated = pointsDepreciated;
	}
	
	/**
	 * Retrieves the current VIP tier level.<br>
	 * This value represents the rank of the {@code VipInfo}.
	 * @return The current tier as a {@code byte}.
	 */
	public byte getTier()
	{
		return _tier;
	}
	
	/**
	 * Retrieves the number of points needed for this VIP tier.<br>
	 * This value is used to determine if a player qualifies for the current level.
	 * @return The total points required as a {@code long}.
	 */
	public long getPointsRequired()
	{
		return _pointsRequired;
	}
	
	/**
	 * Retrieves the amount of points depreciated for this VIP tier.<br>
	 * This value represents the point reduction associated with the current level.
	 * @return The number of depreciated points as a {@code long}.
	 */
	public long getPointsDepreciated()
	{
		return _pointsDepreciated;
	}
	
	/**
	 * Retrieves the current skill level.<br>
	 * This value is stored in the {@code _skill} field.
	 * @return The integer value of the skill.
	 */
	public int getSkill()
	{
		return _skill;
	}
	
	/**
	 * Updates the skill level for this {@code VipInfo} instance.<br>
	 * This method sets the internal {@code _skill} value to the provided integer.
	 * @param skill The new skill level to assign.
	 */
	public void setSkill(int skill)
	{
		_skill = skill;
	}
}
