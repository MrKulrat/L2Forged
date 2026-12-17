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

import org.l2jmobius.gameserver.data.xml.HennaPatternPotentialData;

/**
 * Represents the potential data for a {@code Henna} item.<br>
 * This class handles the specific attributes and effects associated with different henna patterns.
 * @author Serenitty
 */
public class HennaPoten
{
	private Henna _henna;
	private int _potenId;
	private int _enchantLevel = 1;
	private int _enchantExp;
	private int _slotPosition;
	private int _unlockSlot = 1;
	
	/**
	 * Creates a new instance of the {@code HennaPoten} class.<br>
	 * This constructor initializes a new potential object for a henna item.
	 */
	public HennaPoten()
	{
	}
	
	/**
	 * Sets the {@code Henna} object for this potential.<br>
	 * This method updates the internal {@code _henna} field.
	 * @param henna The {@code Henna} object to assign.
	 */
	public void setHenna(Henna henna)
	{
		_henna = henna;
	}
	
	/**
	 * Retrieves the {@code Henna} object associated with this potential.
	 * @return the {@code Henna} instance.
	 */
	public Henna getHenna()
	{
		return _henna;
	}
	
	/**
	 * Sets the unique identifier for the potential. <br>
	 * This value is stored in the {@code _potenId} field.
	 * @param val The new potential ID to assign.
	 */
	public void setPotenId(int val)
	{
		_potenId = val;
	}
	
	/**
	 * Retrieves the current position of the slot.<br>
	 * This value indicates where the potential is located.
	 * @return the {@code int} value representing the slot position.
	 */
	public int getSlotPosition()
	{
		return _slotPosition;
	}
	
	/**
	 * Sets the position of the slot for this {@code HennaPoten}.<br>
	 * This value determines where the potential is placed.
	 * @param val The new slot position to assign.
	 */
	public void setSlotPosition(int val)
	{
		_slotPosition = val;
	}
	
	/**
	 * Retrieves the unique identifier for the potential. <br>
	 * This value corresponds to a specific {@code HennaPatternPotentialData}.
	 * @return The current {@code int} ID of the potential.
	 */
	public int getPotenId()
	{
		return _potenId;
	}
	
	/**
	 * Sets the current enchantment level for this {@code HennaPoten}.<br>
	 * This updates the internal value of the enchantment level.
	 * @param val The new integer value for the enchantment level.
	 */
	public void setEnchantLevel(int val)
	{
		_enchantLevel = val;
	}
	
	/**
	 * Retrieves the current enchantment level.<br>
	 * This value represents how many times the item has been enchanted.
	 * @return The current {@code int} level of the enchantment.
	 */
	public int getEnchantLevel()
	{
		return _enchantLevel;
	}
	
	/**
	 * Sets the current enchantment experience value.<br>
	 * This updates the {@code _enchantExp} field for the {@code HennaPoten} object.
	 * @param val The new experience value to set.
	 */
	public void setEnchantExp(int val)
	{
		_enchantExp = val;
	}
	
	/**
	 * Retrieves the current enchantment experience for this potential.<br>
	 * This method ensures the value does not exceed the maximum allowed limit.<br>
	 * If the value is too high, it is capped at {@code HennaPatternPotentialData.getInstance().getMaxPotenExp()}.
	 * @return The current enchantment experience as an {@code int}.
	 */
	public int getEnchantExp()
	{
		final int maxPotenExp = HennaPatternPotentialData.getInstance().getMaxPotenExp();
		if (_enchantExp > maxPotenExp)
		{
			_enchantExp = maxPotenExp;
			return _enchantExp;
		}
		
		return _enchantExp;
	}
	
	/**
	 * Returns the current active step of the potential.<br>
	 * This value depends on the enchantment level and experience.<br>
	 * It returns {@code 0} if no potential is available.
	 * @return The current active step as an {@code int}.
	 */
	public int getActiveStep()
	{
		if (_enchantExp == HennaPatternPotentialData.getInstance().getMaxPotenExp())
		{
			return Math.min(_enchantLevel, _unlockSlot);
		}
		
		return Math.min(_enchantLevel - 1, _unlockSlot);
	}
	
	/**
	 * Retrieves the current unlock slot value.<br>
	 * This method returns the integer stored in {@code _unlockSlot}.
	 * @return The current unlock slot as an {@code int}.
	 */
	public int getUnlockSlot()
	{
		return _unlockSlot;
	}
	
	/**
	 * Sets the unlock slot for this {@code HennaPoten}.<br>
	 * This updates the internal {@code _unlockSlot} value.
	 * @param slot The new slot number to set.
	 */
	public void setUnlockSlot(int slot)
	{
		_unlockSlot = slot;
	}
}
