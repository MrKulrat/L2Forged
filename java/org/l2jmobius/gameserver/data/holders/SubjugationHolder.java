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

import java.util.List;
import java.util.Map;

/**
 * This class acts as a data container for subjugation information.<br>
 * It stores and manages the state of subjugated entities within the game world.
 * @author Berezkin Nikolay
 */
public class SubjugationHolder
{
	private final int _category;
	private final List<int[]> _hottimes;
	private final Map<Integer, Integer> _npcs;
	
	/**
	 * Creates a new instance of {@code SubjugationHolder}.<br>
	 * This constructor initializes the holder with specific data.
	 * @param category The unique identifier for the category.
	 * @param hottimes A list containing time intervals for hot times.
	 * @param npcs A map linking NPC IDs to their respective values.
	 */
	public SubjugationHolder(int category, List<int[]> hottimes, Map<Integer, Integer> npcs)
	{
		_category = category;
		_hottimes = hottimes;
		_npcs = npcs;
	}
	
	/**
	 * Retrieves the category of this {@code SubjugationHolder}.<br>
	 * This value identifies which group the holder belongs to.
	 * @return The integer value representing the category.
	 */
	public int getCategory()
	{
		return _category;
	}
	
	/**
	 * Retrieves the list of hot times for this subjugation.<br>
	 * Each {@code int[]} in the list contains specific time data.
	 * @return a {@code List} of {@code int[]} arrays representing hot times.
	 */
	public List<int[]> getHottimes()
	{
		return _hottimes;
	}
	
	/**
	 * Retrieves the map of NPCs associated with this holder.<br>
	 * Each entry maps an NPC ID to its corresponding value.
	 * @return a {@code Map<Integer, Integer>} containing the NPC data.
	 */
	public Map<Integer, Integer> getNpcs()
	{
		return _npcs;
	}
}
