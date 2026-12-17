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
package org.l2jmobius.gameserver.entity.actor.holders.creature;

import org.l2jmobius.gameserver.data.enums.EvolveLevel;

/**
 * This class holds the evolution data for a pet.<br>
 * It tracks the current {@code EvolveLevel} of the creature.
 * @author Berezkin Nikolay
 */
public class PetEvolveHolder
{
	private final int _index;
	private final int _level;
	private final EvolveLevel _evolve;
	private final long _exp;
	private final String _name;
	
	/**
	 * Creates a new {@code PetEvolveHolder} instance.<br>
	 * This constructor initializes the pet's evolution data.
	 * @param index The unique identifier for the pet.
	 * @param evolve The integer value corresponding to the {@code EvolveLevel}.
	 * @param name The display name of the pet.
	 * @param level The current level of the pet.
	 * @param exp The current experience points of the pet.
	 */
	public PetEvolveHolder(int index, int evolve, String name, int level, long exp)
	{
		_index = index;
		_evolve = EvolveLevel.values()[evolve];
		_level = level;
		_exp = exp;
		_name = name;
	}
	
	/**
	 * Retrieves the unique index of this {@code PetEvolveHolder}.<br>
	 * This value identifies the specific evolution entry.
	 * @return The integer index of the holder.
	 */
	public int getIndex()
	{
		return _index;
	}
	
	/**
	 * Retrieves the current evolution level of the pet.<br>
	 * This method returns the {@code EvolveLevel} associated with this holder.
	 * @return the {@code EvolveLevel} of the pet.
	 */
	public EvolveLevel getEvolve()
	{
		return _evolve;
	}
	
	/**
	 * Retrieves the current level of the pet.<br>
	 * This value is stored in the {@code _level} field.
	 * @return The integer level of the pet.
	 */
	public int getLevel()
	{
		return _level;
	}
	
	/**
	 * Retrieves the current experience points of the pet.<br>
	 * This value is stored as a {@code long}.
	 * @return The total experience points.
	 */
	public long getExp()
	{
		return _exp;
	}
	
	/**
	 * Retrieves the name of the pet.<br>
	 * This value is stored in the {@code PetEvolveHolder} instance.
	 * @return The name as a {@code String}.
	 */
	public String getName()
	{
		return _name;
	}
}
