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
package org.l2jmobius.gameserver.entity.item.henna;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * Represents the potential attributes and effects of a Henna dye.<br>
 * This class stores data related to how dyes modify item properties or skills.
 * @author Serenitty
 */
public class DyePotential
{
	private final int _id;
	private final int _slotId;
	private final int _skillId;
	private final Skill[] _skills;
	private final int _maxSkillLevel;
	
	/**
	 * Creates a new {@code DyePotential} instance.<br>
	 * This constructor initializes the potential data for a specific skill.<br>
	 * It populates the skills array based on the provided ID and maximum level.
	 * @param id The unique identifier for the dye potential.
	 * @param slotId The identifier for the item slot.
	 * @param skillId The unique identifier of the skill associated with this potential.
	 * @param maxSkillLevel The maximum level that this skill can reach.
	 */
	public DyePotential(int id, int slotId, int skillId, int maxSkillLevel)
	{
		_id = id;
		_slotId = slotId;
		_skillId = skillId;
		_skills = new Skill[maxSkillLevel];
		for (int i = 1; i <= maxSkillLevel; i++)
		{
			_skills[i - 1] = SkillData.getInstance().getSkill(skillId, i);
		}
		
		_maxSkillLevel = maxSkillLevel;
	}
	
	/**
	 * Retrieves the unique identifier for this {@code DyePotential}.<br>
	 * This value is used to identify the specific potential in the database.
	 * @return The unique integer ID of the {@code DyePotential}.
	 */
	public int getId()
	{
		return _id;
	}
	
	/**
	 * Retrieves the unique identifier for the slot.<br>
	 * This value identifies where the potential is located.
	 * @return the {@code int} slot ID.
	 */
	public int getSlotId()
	{
		return _slotId;
	}
	
	/**
	 * Retrieves the unique identifier for the skill associated with this dye potential.<br>
	 * This value corresponds to the {@code skillId} defined in the data.
	 * @return The {@code int} ID of the skill.
	 */
	public int getSkillId()
	{
		return _skillId;
	}
	
	/**
	 * Retrieves a specific {@code Skill} based on the provided level.<br>
	 * The method uses a 1-based index for the level parameter.
	 * @param level The level of the skill to retrieve.
	 * @return The {@code Skill} object corresponding to the given level.
	 */
	public Skill getSkill(int level)
	{
		return _skills[level - 1];
	}
	
	/**
	 * Retrieves the maximum skill level for this dye potential.<br>
	 * This value represents the upper limit of the skill level.
	 * @return the maximum skill level as an {@code int}.
	 */
	public int getMaxSkillLevel()
	{
		return _maxSkillLevel;
	}
}
