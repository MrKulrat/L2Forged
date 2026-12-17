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
package org.l2jmobius.gameserver.mechanics.skill.holders;

/**
 * This class acts as a data container for skill enchantment information.<br>
 * It stores specific properties related to enchanted skills within the game mechanics.
 * @author Serenitty
 */
public class SkillEnchantHolder
{
	private final int _id;
	private final int _starLevel;
	private final int _maxEnchantLevel;
	
	/**
	 * Creates a new instance of {@code SkillEnchantHolder}.<br>
	 * This constructor initializes the skill properties.
	 * @param id The unique identifier for the skill.
	 * @param starLevel The current star level of the skill.
	 * @param maxEnchantLevel The maximum possible enchantment level.
	 */
	public SkillEnchantHolder(int id, int starLevel, int maxEnchantLevel)
	{
		_id = id;
		_starLevel = starLevel;
		_maxEnchantLevel = maxEnchantLevel;
	}
	
	/**
	 * Retrieves the unique identifier for this {@code SkillEnchantHolder}.<br>
	 * This value is used to identify the specific enchantment.
	 * @return The {@code int} ID of the enchantment.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the current star level of the skill.<br>
	 * This value represents how many stars have been applied to the enchantment.
	 * @return The current {@code int} star level.
	 */
	public int getStarLevel()
	{
		return _starLevel;
	}
	
	/**
	 * Retrieves the maximum enchantment level for this skill.<br>
	 * This value is stored in the {@code _maxEnchantLevel} field.
	 * @return The maximum enchantment level as an {@code int}.
	 */
	public int getMaxEnchantLevel()
	{
		return _maxEnchantLevel;
	}
}
