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
package org.l2jmobius.gameserver.entity.actor.holders.player;

import static java.lang.Math.max;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.xml.ElementalSpiritData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.ElementalSpiritType;
import org.l2jmobius.gameserver.entity.item.holders.ElementalSpiritAbsorbItemHolder;
import org.l2jmobius.gameserver.entity.item.holders.ElementalSpiritDataHolder;
import org.l2jmobius.gameserver.entity.item.holders.ElementalSpiritTemplateHolder;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnElementalSpiritUpgrade;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.UserInfoType;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.network.serverpackets.UserInfo;
import org.l2jmobius.gameserver.network.serverpackets.elementalspirits.ElementalSpiritInfo;
import org.l2jmobius.gameserver.network.serverpackets.elementalspirits.ExElementalSpiritAttackType;
import org.l2jmobius.gameserver.network.serverpackets.elementalspirits.ExElementalSpiritGetExp;

/**
 * Represents the data and logic for a player's {@code ElementalSpirit}.<br>
 * This class manages spirit progression, experience, and various attributes.<br>
 * It handles interactions between the {@code Player} and their specific spirit type.
 * @author JoeAlisson
 */
public class ElementalSpirit
{
	private static final Logger LOGGER = Logger.getLogger(ElementalSpirit.class.getName());
	
	private static final String STORE_ELEMENTAL_SPIRIT_QUERY = "REPLACE INTO character_spirits (charId, type, level, stage, experience, attack_points, defense_points, crit_rate_points, crit_damage_points, in_use) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	
	private final Player _owner;
	private ElementalSpiritTemplateHolder _template;
	private final ElementalSpiritDataHolder _data;
	
	/**
	 * Creates a new {@code ElementalSpirit} instance for a specific player.<br>
	 * This constructor initializes the spirit data based on its type.
	 * @param type The {@code ElementalSpiritType} of the spirit to create.
	 * @param owner The {@code Player} who owns this spirit.
	 */
	public ElementalSpirit(ElementalSpiritType type, Player owner)
	{
		final byte typeId = type.getId();
		_data = new ElementalSpiritDataHolder(typeId, owner.getObjectId());
		_template = ElementalSpiritData.getInstance().getSpirit(typeId, _data.getStage());
		_owner = owner;
	}
	
	/**
	 * Creates a new {@code ElementalSpirit} instance using specific data.<br>
	 * This constructor initializes the spirit with its owner and template information.
	 * @param data The {@code ElementalSpiritDataHolder} containing the spirit's properties.
	 * @param owner The {@code Player} who owns this spirit.
	 */
	public ElementalSpirit(ElementalSpiritDataHolder data, Player owner)
	{
		_owner = owner;
		_data = data;
		_template = ElementalSpiritData.getInstance().getSpirit(data.getType(), data.getStage());
	}
	
	/**
	 * Adds a specific amount of experience to the {@code ElementalSpirit}.<br>
	 * This method updates the current experience and checks if a level up occurs.<br>
	 * It also sends necessary network packets to notify the owner of changes.
	 * @param experience The amount of experience to add.
	 */
	public void addExperience(int experience)
	{
		if ((_data.getLevel() == _template.getMaxLevel()) && (_data.getExperience() >= _template.getMaxExperienceAtLevel(_template.getMaxLevel())))
		{
			return;
		}
		
		_data.addExperience(experience);
		final long dataExp = _data.getExperience();
		_owner.sendPacket(new ExElementalSpiritGetExp(_data.getType(), dataExp));
		_owner.sendPacket(new SystemMessage(SystemMessageId.YOU_HAVE_ACQUIRED_S1_S2_ATTRIBUTE_XP).addInt(experience).addElementalSpiritName(_data.getType()));
		
		if (dataExp > getExperienceToNextLevel())
		{
			levelUp();
			_owner.sendPacket(new SystemMessage(SystemMessageId.S1_ATTRIBUTE_SPIRIT_HAS_REACHED_LV_S2).addElementalSpiritName(_data.getType()).addByte(_data.getLevel()));
			_owner.sendPacket(new ElementalSpiritInfo(_owner, (byte) 0));
			_owner.sendPacket(new ExElementalSpiritAttackType(_owner));
			final UserInfo userInfo = new UserInfo(_owner);
			userInfo.addComponentType(UserInfoType.ATT_SPIRITS);
			_owner.sendPacket(userInfo);
		}
	}
	
	/**
	 * Increases the level of the {@code ElementalSpirit}.<br>
	 * This method checks if the current level is below the maximum allowed.<br>
	 * It handles experience overflow by resetting it to the required amount for the next level.
	 */
	private void levelUp()
	{
		do
		{
			if (_data.getLevel() < _template.getMaxLevel())
			{
				_data.increaseLevel();
			}
			else
			{
				_data.setExperience(getExperienceToNextLevel());
			}
		}
		while (_data.getExperience() > getExperienceToNextLevel());
	}
	
	/**
	 * Decreases the level of the {@code ElementalSpirit} by one.<br>
	 * This method updates the experience to match the new level.<br>
	 * It also calls {@code resetCharacteristics()} to clear points.
	 */
	public void reduceLevel()
	{
		final int currentLevel = _data.getLevel();
		_data.setLevel(Math.max(1, currentLevel - 1));
		_data.setExperience(ElementalSpiritData.getInstance().getSpirit(_data.getType(), _data.getStage()).getMaxExperienceAtLevel(currentLevel - 1));
		resetCharacteristics();
	}
	
	/**
	 * Calculates the number of remaining characteristics points for this spirit.<br>
	 * It subtracts used points from the total allowed by the current stage and level.<br>
	 * The result is never less than {@code 0}.
	 * @return the amount of available characteristic points.
	 */
	public int getAvailableCharacteristicsPoints()
	{
		final int stage = _data.getStage();
		final int level = _data.getLevel();
		final int points = (stage > 3 ? ((stage - 2) * 20) : (stage - 1) * 10) + (stage > 2 ? (level * 2) : level * 1);
		return max(points - _data.getAttackPoints() - _data.getDefensePoints() - _data.getCritDamagePoints() - _data.getCritRatePoints(), 0);
	}
	
	/**
	 * Retrieves a specific absorption item from the list of available items.<br>
	 * It searches for an item that matches the provided {@code itemId}.
	 * @param itemId The unique identifier of the item to find.
	 * @return The matching {@code ElementalSpiritAbsorbItemHolder} or {@code null} if not found.
	 */
	public ElementalSpiritAbsorbItemHolder getAbsorbItem(int itemId)
	{
		for (ElementalSpiritAbsorbItemHolder absorbItem : getAbsorbItems())
		{
			if (absorbItem.getId() == itemId)
			{
				return absorbItem;
			}
		}
		
		return null;
	}
	
	/**
	 * Calculates the total number of fragments that can be extracted from this spirit.<br>
	 * It uses the current experience and level to determine the amount.
	 * @return The total extractable amount as an {@code int}.
	 */
	public int getExtractAmount()
	{
		int amount = Math.round(_data.getExperience() / ElementalSpiritData.FRAGMENT_XP_CONSUME);
		if (getLevel() > 1)
		{
			amount += ElementalSpiritData.getInstance().getSpirit(_data.getType(), _data.getStage()).getMaxExperienceAtLevel(getLevel() - 1) / ElementalSpiritData.FRAGMENT_XP_CONSUME;
		}
		
		return amount;
	}
	
	/**
	 * Resets the {@code ElementalSpirit} to its initial state.<br>
	 * This method sets the level to {@code 1}.<br>
	 * It also clears all experience and resets characteristics.
	 */
	public void resetStage()
	{
		_data.setLevel(1);
		_data.setExperience(0);
		resetCharacteristics();
	}
	
	/**
	 * Checks if the spirit is ready to evolve.<br>
	 * The spirit must be at stage {@code 4} or lower.<br>
	 * It must also be level {@code 10} with enough experience.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	public boolean canEvolve()
	{
		return (_data.getStage() < 5) && (_data.getLevel() == 10) && (_data.getExperience() == getExperienceToNextLevel());
	}
	
	/**
	 * Upgrades the {@code ElementalSpirit} to the next stage.<br>
	 * This method resets the level and experience to {@code 0}.<br>
	 * It also updates the template data based on the new stage.<br>
	 * Finally, it notifies any listeners of the upgrade event.
	 */
	public void upgrade()
	{
		_data.increaseStage();
		_data.setLevel(1);
		_data.setExperience(0);
		_template = ElementalSpiritData.getInstance().getSpirit(_data.getType(), _data.getStage());
		
		if (EventDispatcher.getInstance().hasListener(EventType.ON_ELEMENTAL_SPIRIT_UPGRADE, _owner))
		{
			EventDispatcher.getInstance().notifyEventAsync(new OnElementalSpiritUpgrade(_owner, this), _owner);
		}
	}
	
	/**
	 * Resets all characteristic points to {@code 0}.<br>
	 * This method clears the current values for attack, defense, critical rate, and critical damage.
	 */
	public void resetCharacteristics()
	{
		_data.setAttackPoints((byte) 0);
		_data.setDefensePoints((byte) 0);
		_data.setCritRatePoints((byte) 0);
		_data.setCritDamagePoints((byte) 0);
	}
	
	/**
	 * Retrieves the type of this elemental spirit.<br>
	 * This value is obtained from the underlying template.
	 * @return the {@code byte} type of the spirit.
	 */
	public byte getType()
	{
		return _template.getType();
	}
	
	/**
	 * Retrieves the current stage of the elemental spirit.<br>
	 * This value is obtained from the underlying template.
	 * @return The current stage as a {@code byte}.
	 */
	public byte getStage()
	{
		return _template.getStage();
	}
	
	/**
	 * Retrieves the unique identifier for the NPC associated with this spirit.<br>
	 * This value is fetched from the internal template.
	 * @return The {@code int} ID of the NPC.
	 */
	public int getNpcId()
	{
		return _template.getNpcId();
	}
	
	/**
	 * Retrieves the current experience points of this {@code ElementalSpirit}.
	 * @return The total amount of experience as a {@code long}.
	 */
	public long getExperience()
	{
		return _data.getExperience();
	}
	
	/**
	 * Calculates the total experience required to reach the next level.<br>
	 * This value is based on the current level of the {@code ElementalSpirit}.
	 * @return The amount of experience needed for the next level as a {@code long}.
	 */
	public long getExperienceToNextLevel()
	{
		return _template.getMaxExperienceAtLevel(_data.getLevel());
	}
	
	/**
	 * Retrieves the current level of the {@code ElementalSpirit}.<br>
	 * This value is fetched from the underlying data holder.
	 * @return the current level as an {@code int}.
	 */
	public int getLevel()
	{
		return _data.getLevel();
	}
	
	/**
	 * Retrieves the maximum level for this spirit.<br>
	 * This value is obtained from the underlying template.
	 * @return The maximum level as an {@code int}.
	 */
	public int getMaxLevel()
	{
		return _template.getMaxLevel();
	}
	
	/**
	 * Retrieves the total attack value of this spirit.<br>
	 * This calculation combines the base attack from the template and the bonus points.
	 * @return The total attack value as an {@code int}.
	 */
	public int getAttack()
	{
		return _template.getAttackAtLevel(_data.getLevel()) + (_data.getAttackPoints() * 5);
	}
	
	/**
	 * Retrieves the total defense value of the {@code ElementalSpirit}.<br>
	 * This calculation combines the base defense from the template and the points earned.
	 * @return The total defense as an {@code int}.
	 */
	public int getDefense()
	{
		return _template.getDefenseAtLevel(_data.getLevel()) + (_data.getDefensePoints() * 5);
	}
	
	/**
	 * Retrieves the maximum number of characteristics allowed for this spirit.<br>
	 * This value is fetched from the underlying {@code ElementalSpiritTemplateHolder}.
	 * @return The maximum characteristic points as an {@code int}.
	 */
	public int getMaxCharacteristics()
	{
		return _template.getMaxCharacteristics();
	}
	
	/**
	 * Retrieves the current attack points for this spirit.<br>
	 * This value is fetched from the underlying {@code ElementalSpiritData}.
	 * @return The number of attack points as an {@code int}.
	 */
	public int getAttackPoints()
	{
		return _data.getAttackPoints();
	}
	
	/**
	 * Retrieves the current defense points for this spirit.<br>
	 * This value is fetched from the underlying data holder.
	 * @return the number of defense points as an {@code int}
	 */
	public int getDefensePoints()
	{
		return _data.getDefensePoints();
	}
	
	/**
	 * Retrieves the number of points allocated to critical rate.<br>
	 * This value is stored in the {@code ElementalSpiritData}.
	 * @return The current critical rate points as an {@code int}.
	 */
	public int getCriticalRatePoints()
	{
		return _data.getCritRatePoints();
	}
	
	/**
	 * Retrieves the current critical damage points for this spirit.<br>
	 * This value is fetched from the internal data holder.
	 * @return the number of critical damage points as an {@code int}.
	 */
	public int getCriticalDamagePoints()
	{
		return _data.getCritDamagePoints();
	}
	
	/**
	 * Retrieves the list of items required for evolution.<br>
	 * This method fetches data from the underlying {@code ItemHolder} template.
	 * @return a {@code List} of {@code ItemHolder} objects needed to evolve.
	 */
	public List<ItemHolder> getItemsToEvolve()
	{
		return _template.getItemsToEvolve();
	}
	
	/**
	 * Retrieves the list of items used to absorb this spirit.<br>
	 * This method returns data from the underlying {@code ElementalSpiritTemplateHolder}.
	 * @return a {@code List} of {@code ElementalSpiritAbsorbItemHolder} objects.
	 */
	public List<ElementalSpiritAbsorbItemHolder> getAbsorbItems()
	{
		return _template.getAbsorbItems();
	}
	
	/**
	 * Retrieves the item ID used for extraction.<br>
	 * This value is obtained from the internal {@code _template}.
	 * @return The integer ID of the extract item.
	 */
	public int getExtractItem()
	{
		return _template.getExtractItem();
	}
	
	/**
	 * Saves the current state of the elemental spirit to the database.<br>
	 * This method updates all relevant statistics for the player's character.<br>
	 * It handles the connection and execution of the SQL query automatically.
	 */
	public void save()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(STORE_ELEMENTAL_SPIRIT_QUERY))
		{
			statement.setInt(1, _data.getCharId());
			statement.setInt(2, _data.getType());
			statement.setInt(3, _data.getLevel());
			statement.setInt(4, _data.getStage());
			statement.setLong(5, _data.getExperience());
			statement.setInt(6, _data.getAttackPoints());
			statement.setInt(7, _data.getDefensePoints());
			statement.setInt(8, _data.getCritRatePoints());
			statement.setInt(9, _data.getCritDamagePoints());
			statement.setInt(10, _data.isInUse() ? 1 : 0);
			statement.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "save: ", e);
		}
	}
	
	/**
	 * Increases the attack points of the {@code ElementalSpirit}.<br>
	 * This method updates the internal data associated with the spirit.
	 * @param attackPoints The amount of points to add.
	 */
	public void addAttackPoints(byte attackPoints)
	{
		_data.addAttackPoints(attackPoints);
	}
	
	/**
	 * Increases the defense points of the elemental spirit.<br>
	 * This method updates the internal data of the {@code ElementalSpirit}.
	 * @param defensePoints The amount of defense points to add.
	 */
	public void addDefensePoints(byte defensePoints)
	{
		_data.addDefensePoints(defensePoints);
	}
	
	/**
	 * Increases the critical rate points for this spirit.<br>
	 * This method updates the underlying data structure.
	 * @param critRatePoints The number of points to add to the critical rate.
	 */
	public void addCritRatePoints(byte critRatePoints)
	{
		_data.addCritRatePoints(critRatePoints);
	}
	
	/**
	 * Increases the critical damage points for this spirit.<br>
	 * This updates the underlying data of the {@code ElementalSpirit}.
	 * @param critDamagePoints The amount of damage to add.
	 */
	public void addCritDamage(byte critDamagePoints)
	{
		_data.addCritDamagePoints(critDamagePoints);
	}
	
	/**
	 * Calculates the total critical rate for this spirit.<br>
	 * It combines the base rate from the template with any additional points.
	 * @return The total critical rate as an {@code int}.
	 */
	public int getCriticalRate()
	{
		return _template.getCriticalRateAtLevel(_data.getLevel()) + getCriticalRatePoints();
	}
	
	/**
	 * Calculates the total critical damage for this spirit.<br>
	 * It combines the base value from the template and the added points.
	 * @return The total critical damage as an {@code int}.
	 */
	public int getCriticalDamage()
	{
		return _template.getCriticalDamageAtLevel(_data.getLevel()) + getCriticalDamagePoints();
	}
	
	/**
	 * Updates the usage status of the elemental spirit.<br>
	 * This method sets whether the spirit is currently active or in use.
	 * @param value The new status to set as {@code true} for in use or {@code false} otherwise.
	 */
	public void setInUse(boolean value)
	{
		_data.setInUse(value);
	}
	
	/**
	 * Checks if the current data is currently being used.
	 * @return {@code true} if the data is in use, {@code false} otherwise.
	 */
	public boolean isInUse()
	{
		return _data.isInUse();
	}
}
