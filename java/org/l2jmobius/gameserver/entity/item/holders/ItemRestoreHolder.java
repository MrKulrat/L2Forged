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
package org.l2jmobius.gameserver.entity.item.holders;

import java.util.Objects;

/**
 * This class manages the restoration of items for an entity.<br>
 * It handles the logic required to return items to their original state or location.
 */
public class ItemRestoreHolder
{
	private final int _ownerId;
	private final int _destroyedItemId;
	private int _repairItemId;
	private final short _enchantLevel;
	private final long _destroyDate;
	private boolean _needToStore;
	
	/**
	 * Creates a new instance of {@code ItemRestoreHolder}.<br>
	 * This constructor initializes the data for a destroyed item that can be restored.
	 * @param ownerId The unique identifier of the player who owned the item.
	 * @param destroyedItemId The unique identifier of the item that was destroyed.
	 * @param enchantLevel The enchantment level of the original item.
	 * @param destroyDate The timestamp indicating when the item was destroyed.
	 * @param needToStore A boolean flag indicating if the item needs to be stored.
	 */
	public ItemRestoreHolder(int ownerId, int destroyedItemId, short enchantLevel, long destroyDate, boolean needToStore)
	{
		_ownerId = ownerId;
		_destroyedItemId = destroyedItemId;
		_repairItemId = destroyedItemId;
		_enchantLevel = enchantLevel;
		_destroyDate = destroyDate;
		_needToStore = needToStore;
	}
	
	/**
	 * Retrieves the unique identifier of the owner.<br>
	 * This ID belongs to the player who owns this {@code ItemRestoreHolder}.
	 * @return The {@code int} value representing the owner's ID.
	 */
	public int getOwnerId()
	{
		return _ownerId;
	}
	
	/**
	 * Retrieves the unique identifier of the destroyed item.<br>
	 * This value is stored within the {@code ItemRestoreHolder}.
	 * @return The {@code int} ID of the destroyed item.
	 */
	public int getDestroyedItemId()
	{
		return _destroyedItemId;
	}
	
	/**
	 * Sets the unique identifier for the repair item.<br>
	 * This value is stored in the {@code _repairItemId} field.
	 * @param itemId The new ID to assign to the repair item.
	 */
	public void setRepairItemId(int itemId)
	{
		_repairItemId = itemId;
	}
	
	/**
	 * Retrieves the unique identifier for the repair item.<br>
	 * This value is used to identify which item was used for restoration.
	 * @return The {@code int} ID of the repair item.
	 */
	public int getRepairItemId()
	{
		return _repairItemId;
	}
	
	/**
	 * Retrieves the enchantment level of the restored item.<br>
	 * This value is stored as a {@code short}.
	 * @return The current enchantment level.
	 */
	public short getEnchantLevel()
	{
		return _enchantLevel;
	}
	
	/**
	 * Retrieves the timestamp when the item was destroyed.<br>
	 * This value is stored as a {@code long}.
	 * @return The destruction date of the item.
	 */
	public long getDestroyDate()
	{
		return _destroyDate;
	}
	
	/**
	 * Checks if the item needs to be stored.<br>
	 * This method returns the current value of the {@code _needToStore} flag.
	 * @return {@code true} if the item must be stored, {@code false} otherwise.
	 */
	public boolean needToStore()
	{
		return _needToStore;
	}
	
	/**
	 * Sets whether the item needs to be stored.<br>
	 * This updates the {@code _needToStore} field.
	 * @param needToStore The value to set for storage requirement.
	 */
	public void setNeedToStore(boolean needToStore)
	{
		_needToStore = needToStore;
	}
	
	/**
	 * Compares this object with another object for equality.<br>
	 * Two objects are considered equal if they have the same values.<br>
	 * This method returns {@code true} if the objects are identical.<br>
	 * It returns {@code false} otherwise.
	 * @param obj The object to compare this instance against.
	 * @return {@code true} if the two objects are equal, {@code false} otherwise.
	 */
	@Override
	public boolean equals(Object obj)
	{
		if (this == obj)
		{
			return true;
		}
		
		if ((obj == null) || (getClass() != obj.getClass()))
		{
			return false;
		}
		
		final ItemRestoreHolder other = (ItemRestoreHolder) obj;
		return (_ownerId == other._ownerId) && (_destroyedItemId == other._destroyedItemId) && (_repairItemId == other._repairItemId) && (_enchantLevel == other._enchantLevel) && (_destroyDate == other._destroyDate);
	}
	
	/**
	 * Returns a hash code value for this object.<br>
	 * This value is used in hash-based collections like {@code HashSet}.<br>
	 * It is calculated using the primary fields of the {@code ItemRestoreHolder} class.
	 * @return The integer hash code of this object.
	 */
	@Override
	public int hashCode()
	{
		return Objects.hash(_ownerId, _destroyedItemId, _repairItemId, _enchantLevel, _destroyDate);
	}
}
