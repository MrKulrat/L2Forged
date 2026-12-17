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

/**
 * This class holds the data associated with an {@code ElementalSpirit}.<br>
 * It serves as a container for properties specific to these entities.
 * @author JoeAlisson
 */
public class ElementalSpiritDataHolder
{
	private int _charId;
	private int _level = 1;
	private byte _type;
	private byte _stage = 1;
	private long _experience;
	private byte _attackPoints;
	private byte _defensePoints;
	private byte _critRatePoints;
	private byte _critDamagePoints;
	private boolean _inUse;
	
	/**
	 * Creates a new instance of {@code ElementalSpiritDataHolder}.<br>
	 * This constructor initializes the object with default values.
	 */
	public ElementalSpiritDataHolder()
	{
	}
	
	/**
	 * Creates a new instance of {@code ElementalSpiritDataHolder}.<br>
	 * This constructor initializes the spirit with a specific type and ID.
	 * @param type The category or kind of the elemental spirit.
	 * @param objectId The unique identifier for the character associated with this spirit.
	 */
	public ElementalSpiritDataHolder(byte type, int objectId)
	{
		_charId = objectId;
		_type = type;
	}
	
	/**
	 * Retrieves the unique identifier for the character.<br>
	 * This value is stored in the {@code _charId} field.
	 * @return The integer ID of the character.
	 */
	public int getCharId()
	{
		return _charId;
	}
	
	/**
	 * Sets the unique identifier for the character.<br>
	 * This value is stored in the {@code _charId} field.
	 * @param charId The unique ID of the character to assign.
	 */
	public void setCharId(int charId)
	{
		_charId = charId;
	}
	
	/**
	 * Retrieves the current level of the elemental spirit.<br>
	 * This value is stored in the {@code _level} field.
	 * @return The current level as an {@code int}.
	 */
	public int getLevel()
	{
		return _level;
	}
	
	/**
	 * Sets the current level of the elemental spirit.<br>
	 * This updates the {@code _level} field with a new value.
	 * @param level The new level to assign to the spirit.
	 */
	public void setLevel(int level)
	{
		_level = level;
	}
	
	/**
	 * Retrieves the type of the elemental spirit.<br>
	 * This value identifies which specific spirit is being held.
	 * @return The {@code byte} type of the spirit.
	 */
	public byte getType()
	{
		return _type;
	}
	
	/**
	 * Sets the type of the elemental spirit.<br>
	 * This updates the internal {@code _type} field.
	 * @param type The new type value to assign.
	 */
	public void setType(byte type)
	{
		_type = type;
	}
	
	/**
	 * Retrieves the current stage of the elemental spirit.<br>
	 * This value represents the progression level of the entity.
	 * @return The current {@code byte} stage value.
	 */
	public byte getStage()
	{
		return _stage;
	}
	
	/**
	 * Updates the current stage of the elemental spirit.<br>
	 * This method sets the {@code _stage} field to a new value.
	 * @param stage The new stage value to assign.
	 */
	public void setStage(byte stage)
	{
		_stage = stage;
	}
	
	/**
	 * Retrieves the current experience of the elemental spirit.<br>
	 * This value is stored as a {@code long}.
	 * @return The total experience amount.
	 */
	public long getExperience()
	{
		return _experience;
	}
	
	/**
	 * Updates the current experience value.<br>
	 * This method sets the {@code _experience} field to a new value.
	 * @param experience The new amount of experience to set.
	 */
	public void setExperience(long experience)
	{
		_experience = experience;
	}
	
	/**
	 * Retrieves the current attack points of the elemental spirit.<br>
	 * This value is stored as a {@code byte}.
	 * @return The current attack points.
	 */
	public byte getAttackPoints()
	{
		return _attackPoints;
	}
	
	/**
	 * Sets the current attack points for the spirit.<br>
	 * This updates the {@code _attackPoints} field.
	 * @param attackPoints The new value for attack points.
	 */
	public void setAttackPoints(byte attackPoints)
	{
		_attackPoints = attackPoints;
	}
	
	/**
	 * Retrieves the current defense points of the spirit.<br>
	 * This value represents the defensive strength of the {@code ElementalSpiritDataHolder}.
	 * @return The defense points as a {@code byte}.
	 */
	public byte getDefensePoints()
	{
		return _defensePoints;
	}
	
	/**
	 * Sets the defense points for the elemental spirit.<br>
	 * This updates the {@code _defensePoints} field.
	 * @param defensePoints The new value for defense points.
	 */
	public void setDefensePoints(byte defensePoints)
	{
		_defensePoints = defensePoints;
	}
	
	/**
	 * Retrieves the current critical rate points.<br>
	 * This value represents the bonus added to the character's critical hit chance.
	 * @return the {@code byte} value of critical rate points.
	 */
	public byte getCritRatePoints()
	{
		return _critRatePoints;
	}
	
	/**
	 * Sets the critical rate points for the elemental spirit.<br>
	 * This updates the {@code _critRatePoints} field in the {@code ElementalSpiritDataHolder}.
	 * @param critRatePoints The new value for the critical rate points.
	 */
	public void setCritRatePoints(byte critRatePoints)
	{
		_critRatePoints = critRatePoints;
	}
	
	/**
	 * Retrieves the current critical damage points.<br>
	 * This value represents the bonus damage applied during a critical hit.
	 * @return The {@code byte} value of critical damage points.
	 */
	public byte getCritDamagePoints()
	{
		return _critDamagePoints;
	}
	
	/**
	 * Sets the critical damage points for the {@code ElementalSpiritDataHolder}.<br>
	 * This value determines how much extra damage is dealt on a critical hit.
	 * @param critDamagePoints The number of points to set for critical damage.
	 */
	public void setCritDamagePoints(byte critDamagePoints)
	{
		_critDamagePoints = critDamagePoints;
	}
	
	/**
	 * Adds a specific amount of experience to the current total.<br>
	 * This updates the internal {@code _experience} value.
	 * @param experience The amount of experience to add.
	 */
	public void addExperience(long experience)
	{
		_experience += experience;
	}
	
	/**
	 * Increases the level of the elemental spirit.<br>
	 * This method increments the {@code _level} variable by 1.
	 */
	public void increaseLevel()
	{
		_level++;
	}
	
	/**
	 * Checks if this holder is currently being used.
	 * @return {@code true} if the holder is in use, {@code false} otherwise.
	 */
	public boolean isInUse()
	{
		return _inUse;
	}
	
	/**
	 * Updates the usage status of this holder.<br>
	 * Sets the {@code _inUse} flag to the specified value.
	 * @param value The new status to set as {@code true} or {@code false}.
	 */
	public void setInUse(boolean value)
	{
		_inUse = value;
	}
	
	/**
	 * Increases the current attack points.<br>
	 * This method adds a value to the existing {@code _attackPoints}.
	 * @param attackPoints The amount of points to add.
	 */
	public void addAttackPoints(byte attackPoints)
	{
		_attackPoints += attackPoints;
	}
	
	/**
	 * Increases the total defense points of the spirit.<br>
	 * This method adds the specified value to the current {@code _defensePoints}.
	 * @param defensePoints The amount of defense points to add.
	 */
	public void addDefensePoints(byte defensePoints)
	{
		_defensePoints += defensePoints;
	}
	
	/**
	 * Increases the current critical rate points.<br>
	 * This method adds the specified amount to the existing value.
	 * @param critRatePoints The number of points to add.
	 */
	public void addCritRatePoints(byte critRatePoints)
	{
		_critRatePoints += critRatePoints;
	}
	
	/**
	 * Adds a specific amount to the current critical damage points.<br>
	 * This updates the {@code _critDamagePoints} value of the holder.
	 * @param critDamagePoints The number of points to add.
	 */
	public void addCritDamagePoints(byte critDamagePoints)
	{
		_critDamagePoints += critDamagePoints;
	}
	
	/**
	 * Increases the current stage of the elemental spirit.<br>
	 * This method increments the {@code _stage} value by 1.
	 */
	public void increaseStage()
	{
		_stage++;
	}
}
