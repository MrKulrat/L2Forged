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
package org.l2jmobius.gameserver.data.holders;

/**
 * This class acts as a data holder for skills specific to the Aden Lab.<br>
 * It stores and manages skill-related information used within this specific game zone.
 * @author SaltyMike
 */
public class AdenLabSkillHolder
{
	private int _id;
	private int _lvl;
	
	/**
	 * Creates a new instance of {@code AdenLabSkillHolder}.<br>
	 * This constructor initializes the object with default values.
	 */
	public AdenLabSkillHolder()
	{
	}
	
	/**
	 * Creates a new {@code AdenLabSkillHolder} instance.<br>
	 * This constructor initializes the skill ID and level.
	 * @param id The unique identifier for the skill.
	 * @param lvl The current level of the skill.
	 */
	public AdenLabSkillHolder(int id, int lvl)
	{
		_id = id;
		_lvl = lvl;
	}
	
	/**
	 * Retrieves the unique identifier for this skill.<br>
	 * This value is stored in the {@code _id} field.
	 * @return The integer ID of the skill.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the current level of the skill.<br>
	 * This value is stored in the {@code _lvl} field.
	 * @return The integer level of the skill.
	 */
	public int getLvl()
	{
		return _lvl;
	}
	
	/**
	 * Sets the unique identifier for this {@code AdenLabSkillHolder}.<br>
	 * This value is used to identify a specific skill.
	 * @param id The new integer ID to assign.
	 */
	public void setId(int id)
	{
		_id = id;
	}
	
	/**
	 * Sets the level of the skill.<br>
	 * This updates the {@code _lvl} field with a new value.
	 * @param lvl The new level to assign to the skill.
	 */
	public void setLvl(int lvl)
	{
		_lvl = lvl;
	}
}
