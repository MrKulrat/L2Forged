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

import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;

/**
 * This class serves as a data holder for pet extraction information.<br>
 * It stores the necessary state required to handle the process of extracting pets from items.
 * @author Geremy
 */
public class PetExtractionHolder
{
	private final int _petId;
	private final int _petLevel;
	private final long _extractExp;
	private final int _extractItem;
	private final ItemHolder _defaultCost;
	private final ItemHolder _extractCost;
	
	/**
	 * Creates a new {@code PetExtractionHolder} instance.<br>
	 * This constructor initializes all extraction data for a specific pet.
	 * @param petId The unique identifier of the pet.
	 * @param petLevel The level of the pet being extracted.
	 * @param extractExp The experience points gained from extraction.
	 * @param extractItem The ID of the item received upon extraction.
	 * @param defaultCost The standard cost for extraction as an {@code ItemHolder}.
	 * @param extractCost The specific cost for extraction as an {@code ItemHolder}.
	 */
	public PetExtractionHolder(int petId, int petLevel, long extractExp, int extractItem, ItemHolder defaultCost, ItemHolder extractCost)
	{
		_petId = petId;
		_petLevel = petLevel;
		_extractExp = extractExp;
		_extractItem = extractItem;
		_defaultCost = defaultCost;
		_extractCost = extractCost;
	}
	
	/**
	 * Retrieves the unique identifier for the pet.<br>
	 * This value is stored in the {@code PetExtractionHolder}.
	 * @return The {@code int} ID of the pet.
	 */
	public int getPetId()
	{
		return _petId;
	}
	
	/**
	 * Retrieves the level of the pet.<br>
	 * This value is stored in the {@code PetExtractionHolder}.
	 * @return The current level of the pet as an {@code int}.
	 */
	public int getPetLevel()
	{
		return _petLevel;
	}
	
	/**
	 * Retrieves the experience points required for extraction.<br>
	 * This value is specific to the pet defined in this {@code PetExtractionHolder}.
	 * @return The amount of experience needed as a {@code long}.
	 */
	public long getExtractExp()
	{
		return _extractExp;
	}
	
	/**
	 * Retrieves the ID of the item received from extraction.<br>
	 * This value is stored in the {@code _extractItem} field.
	 * @return The unique identifier for the extracted item.
	 */
	public int getExtractItem()
	{
		return _extractItem;
	}
	
	/**
	 * Retrieves the default cost for pet extraction.<br>
	 * This value is used when no specific cost is defined.
	 * @return the {@code ItemHolder} representing the default cost.
	 */
	public ItemHolder getDefaultCost()
	{
		return _defaultCost;
	}
	
	/**
	 * Retrieves the cost required to extract a pet.<br>
	 * This value is stored as an {@code ItemHolder}.
	 * @return the {@code ItemHolder} representing the extraction cost.
	 */
	public ItemHolder getExtractCost()
	{
		return _extractCost;
	}
}
