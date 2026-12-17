/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.entity.item.enums;

/**
 * Defines the different types of shots used by projectiles and weapons.<br>
 * This enumeration helps determine how specific items behave during combat.
 * @author UnAfraid
 */
public enum ShotType
{
	SOULSHOTS,
	SPIRITSHOTS,
	BLESSED_SOULSHOTS,
	BLESSED_SPIRITSHOTS,
	FISH_SOULSHOTS;
	
	private final int _mask;
	
	/**
	 * Private constructor for the {@code ShotType} enum.<br>
	 * It initializes the internal {@code _mask} value based on the ordinal position.
	 */
	private ShotType()
	{
		_mask = 1 << ordinal();
	}
	
	/**
	 * Retrieves the bitmask associated with this {@code ShotType}.<br>
	 * This value is used to identify specific types of shots.
	 * @return The integer mask for the current shot type.
	 */
	public int getMask()
	{
		return _mask;
	}
}
