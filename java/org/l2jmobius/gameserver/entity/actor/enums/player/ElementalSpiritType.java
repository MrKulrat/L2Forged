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
package org.l2jmobius.gameserver.entity.actor.enums.player;

import org.l2jmobius.gameserver.mechanics.stats.Stat;

/**
 * Defines the different types of elemental spirits available to players.<br>
 * This enumeration is used to categorize spirit attributes and their associated effects.
 * @author JoeAlisson, Mobius
 */
public enum ElementalSpiritType
{
	NONE,
	FIRE,
	WATER,
	WIND,
	EARTH;
	
	/**
	 * Returns the unique identifier for this {@code ElementalSpiritType}.<br>
	 * The value corresponds to the position of the constant in the enum.
	 * @return the {@code byte} ID of the spirit type.
	 */
	public byte getId()
	{
		return (byte) (ordinal());
	}
	
	/**
	 * Converts a raw byte ID into its corresponding {@code ElementalSpiritType}.<br>
	 * This is a helper method to map numeric IDs to enum constants.
	 * @param elementId The unique identifier for the spirit type.
	 * @return The matching {@code ElementalSpiritType} constant.
	 */
	public static ElementalSpiritType of(byte elementId)
	{
		return values()[elementId];
	}
	
	/**
	 * Checks if the current spirit type is superior to another.<br>
	 * This method compares the current instance against the {@code targetType}.
	 * @param targetType The spirit type to compare against.
	 * @return {@code true} if this type is superior, otherwise {@code false}.
	 */
	public boolean isSuperior(ElementalSpiritType targetType)
	{
		return this == superior(targetType);
	}
	
	/**
	 * Checks if the provided {@code targetType} is weaker than this element.<br>
	 * This method compares the current element against its known superior.
	 * @param targetType The {@code ElementalSpiritType} to compare against.
	 * @return {@code true} if the target is inferior, otherwise {@code false}.
	 */
	public boolean isInferior(ElementalSpiritType targetType)
	{
		return targetType == superior(this);
	}
	
	/**
	 * Returns the element that is stronger than this one.<br>
	 * This method uses the {@code superior()} helper to find the next type in the hierarchy.
	 * @return the {@code ElementalSpiritType} that is considered superior to the current instance.
	 */
	public ElementalSpiritType getSuperior()
	{
		return superior(this);
	}
	
	/**
	 * Gets the element that is stronger than the given type.<br>
	 * This follows a specific cycle of elemental strengths.
	 * @param elementalType The {@code ElementalSpiritType} to check.
	 * @return The {@code ElementalSpiritType} that is superior.
	 */
	public static ElementalSpiritType superior(ElementalSpiritType elementalType)
	{
		switch (elementalType)
		{
			case FIRE:
			{
				return WATER;
			}
			case WATER:
			{
				return WIND;
			}
			case WIND:
			{
				return EARTH;
			}
			case EARTH:
			{
				return FIRE;
			}
			default:
			{
				return NONE;
			}
		}
	}
	
	/**
	 * Retrieves the attack statistic associated with this spirit type.<br>
	 * The returned {@code Stat} depends on the specific enum constant.<br>
	 * Returns {@code null} if no stat is defined.
	 * @return the {@code Stat} for the attack of this element.
	 */
	public Stat getAttackStat()
	{
		switch (this)
		{
			case EARTH:
			{
				return Stat.ELEMENTAL_SPIRIT_EARTH_ATTACK;
			}
			case WIND:
			{
				return Stat.ELEMENTAL_SPIRIT_WIND_ATTACK;
			}
			case FIRE:
			{
				return Stat.ELEMENTAL_SPIRIT_FIRE_ATTACK;
			}
			case WATER:
			{
				return Stat.ELEMENTAL_SPIRIT_WATER_ATTACK;
			}
			default:
			{
				return null;
			}
		}
	}
	
	/**
	 * Retrieves the defense statistic associated with this spirit type.<br>
	 * It returns a {@code Stat} value based on the current enum constant.
	 * @return the {@code Stat} for the specific element or {@code null} if not applicable.
	 */
	public Stat getDefenseStat()
	{
		switch (this)
		{
			case EARTH:
			{
				return Stat.ELEMENTAL_SPIRIT_EARTH_DEFENSE;
			}
			case WIND:
			{
				return Stat.ELEMENTAL_SPIRIT_WIND_DEFENSE;
			}
			case FIRE:
			{
				return Stat.ELEMENTAL_SPIRIT_FIRE_DEFENSE;
			}
			case WATER:
			{
				return Stat.ELEMENTAL_SPIRIT_WATER_DEFENSE;
			}
			default:
			{
				return null;
			}
		}
	}
	
	/**
	 * Retrieves the display name of the {@code ElementalSpiritType}.<br>
	 * This method returns a human-readable string for each element.
	 * @return The name of the spirit type as a {@code String}.
	 */
	public String getName()
	{
		switch (this)
		{
			case FIRE:
			{
				return "Fire";
			}
			case WATER:
			{
				return "Water";
			}
			case WIND:
			{
				return "Wind";
			}
			case EARTH:
			{
				return "Earth";
			}
			default:
			{
				return "None";
			}
		}
	}
}
