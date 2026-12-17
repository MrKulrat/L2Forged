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
package org.l2jmobius.gameserver.network.holders;

import java.util.List;

import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;

/**
 * This class holds the data required for acquiring a pet skill.<br>
 * It serves as a data container for network communication regarding pet skills.
 * @author Berezkin Nikolay, Liamxroy
 */
public class PetSkillAcquireHolder
{
	private final int _skillId;
	private final int _skillLevel;
	private final int _reqLvl;
	private final int _evolve;
	private final List<ItemHolder> _items;
	
	/**
	 * Creates a new {@code PetSkillAcquireHolder} object.<br>
	 * This constructor initializes the requirements for acquiring a pet skill.
	 * @param skillId The unique identifier for the skill.
	 * @param skillLevel The level of the skill to be acquired.
	 * @param reqLvl The minimum character level required.
	 * @param evolve The evolution stage required for this skill.
	 * @param items A list of {@code ItemHolder} objects needed for acquisition.
	 */
	public PetSkillAcquireHolder(int skillId, int skillLevel, int reqLvl, int evolve, List<ItemHolder> items)
	{
		_skillId = skillId;
		_skillLevel = skillLevel;
		_reqLvl = reqLvl;
		_evolve = evolve;
		_items = items;
	}
	
	/**
	 * Retrieves the unique identifier for the pet skill.<br>
	 * This value corresponds to the {@code skillId} assigned to this holder.
	 * @return The integer ID of the skill.
	 */
	public int getSkillId()
	{
		return _skillId;
	}
	
	/**
	 * Retrieves the current level of the pet skill.<br>
	 * This value is stored within the {@code PetSkillAcquireHolder}.
	 * @return The integer level of the skill.
	 */
	public int getSkillLevel()
	{
		return _skillLevel;
	}
	
	/**
	 * Retrieves the required level for a pet skill.<br>
	 * This value is stored in the {@code _reqLvl} field.
	 * @return The minimum level required to acquire the skill.
	 */
	public int getReqLvl()
	{
		return _reqLvl;
	}
	
	/**
	 * Retrieves the evolution level of the pet skill.<br>
	 * This value represents how many times the skill has evolved.
	 * @return The current evolution level as an {@code int}.
	 */
	public int getEvolve()
	{
		return _evolve;
	}
	
	/**
	 * Retrieves the list of items required for this skill.
	 * @return a {@code List} of {@code ItemHolder} objects.
	 */
	public List<ItemHolder> getItems()
	{
		return _items;
	}
}
