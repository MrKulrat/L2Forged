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
package org.l2jmobius.gameserver.entity.item.type;

/**
 * This enum defines the different types of crystals available in the game.<br>
 * It is used to categorize crystal items throughout the server.
 * @author Adry_85
 */
public enum CrystalType
{
	NONE(0, 0, 0, 0),
	D(1, 1458, 11, 90),
	C(2, 1459, 6, 45),
	B(3, 1460, 11, 67),
	A(4, 1461, 20, 145),
	S(5, 1462, 25, 250),
	S80(6, 1462, 25, 250),
	S84(7, 1462, 25, 250),
	R(8, 17371, 30, 500),
	R95(9, 17371, 30, 500),
	R99(10, 17371, 30, 500),
	EVENT(11, 0, 0, 0);
	
	private final int _level;
	private final int _crystalId;
	private final int _crystalEnchantBonusArmor;
	private final int _crystalEnchantBonusWeapon;
	
	/**
	 * Creates a new {@code CrystalType} instance.<br>
	 * This constructor initializes the properties of the crystal.
	 * @param level The numerical level of the crystal.
	 * @param crystalId The unique identification number for the crystal.
	 * @param crystalEnchantBonusArmor The amount of armor bonus provided by the enchantment.
	 * @param crystalEnchantBonusWeapon The amount of weapon bonus provided by the enchantment.
	 */
	CrystalType(int level, int crystalId, int crystalEnchantBonusArmor, int crystalEnchantBonusWeapon)
	{
		_level = level;
		_crystalId = crystalId;
		_crystalEnchantBonusArmor = crystalEnchantBonusArmor;
		_crystalEnchantBonusWeapon = crystalEnchantBonusWeapon;
	}
	
	/**
	 * Retrieves the level of this {@code CrystalType}.<br>
	 * This value represents the numerical rank of the crystal.
	 * @return The integer level associated with this crystal.
	 */
	public int getLevel()
	{
		return _level;
	}
	
	/**
	 * Retrieves the unique identification number for this {@code CrystalType}.<br>
	 * This value corresponds to the internal ID used by the game engine.
	 * @return The integer ID of the crystal.
	 */
	public int getCrystalId()
	{
		return _crystalId;
	}
	
	/**
	 * Retrieves the armor bonus provided by this crystal type.<br>
	 * This value is used during the enchantment process.
	 * @return the amount of bonus armor as an {@code int}.
	 */
	public int getCrystalEnchantBonusArmor()
	{
		return _crystalEnchantBonusArmor;
	}
	
	/**
	 * Retrieves the weapon enchantment bonus for this {@code CrystalType}.<br>
	 * This value represents the specific power boost applied to weapons.
	 * @return The integer value of the weapon enchantment bonus.
	 */
	public int getCrystalEnchantBonusWeapon()
	{
		return _crystalEnchantBonusWeapon;
	}
	
	/**
	 * Checks if this crystal has a higher level than another.<br>
	 * It compares the {@code _level} value of two {@code CrystalType} objects.
	 * @param crystalType The other crystal to compare against.
	 * @return {@code true} if this crystal's level is strictly greater than the provided crystal, otherwise {@code false}.
	 */
	public boolean isGreater(CrystalType crystalType)
	{
		return getLevel() > crystalType.getLevel();
	}
	
	/**
	 * Checks if this crystal type has a lower level than another.<br>
	 * It compares the {@code _level} value of two {@code CrystalType} constants.
	 * @param crystalType The other {@code CrystalType} to compare against.
	 * @return {@code true} if this crystal's level is strictly less than the provided type, {@code false} otherwise.
	 */
	public boolean isLesser(CrystalType crystalType)
	{
		return getLevel() < crystalType.getLevel();
	}
}
