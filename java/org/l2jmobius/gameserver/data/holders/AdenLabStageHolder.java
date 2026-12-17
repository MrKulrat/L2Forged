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

import java.util.ArrayList;
import java.util.List;

/**
 * This class serves as a data holder for the stages within the Aden Lab.<br>
 * It stores and manages information related to specific lab progression levels.
 * @author SaltyMike
 */
public class AdenLabStageHolder
{
	private int _stageLevel;
	private int _combatPower;
	private float _stageChance;
	private final ArrayList<AdenLabSkillHolder> _skills = new ArrayList<>();
	
	/**
	 * Creates a new instance of {@code AdenLabStageHolder}.<br>
	 * This constructor initializes the holder with default values.
	 */
	public AdenLabStageHolder()
	{
	}
	
	/**
	 * Retrieves the current level of the stage.<br>
	 * This value represents the progression step in the {@code AdenLabStageHolder}.
	 * @return The integer value of the stage level.
	 */
	public int getStageLevel()
	{
		return _stageLevel;
	}
	
	/**
	 * Retrieves the current combat power of the stage.<br>
	 * This value represents the difficulty level of the area.
	 * @return The {@code int} value of the combat power.
	 */
	public int getCombatPower()
	{
		return _combatPower;
	}
	
	/**
	 * Retrieves the probability of a stage occurring.<br>
	 * This value is stored as a {@code float}.
	 * @return The current stage chance.
	 */
	public float getStageChance()
	{
		return _stageChance;
	}
	
	/**
	 * Retrieves the list of skills for this stage.<br>
	 * This method returns all {@code AdenLabSkillHolder} objects associated with the holder.
	 * @return a {@code List} containing all {@code AdenLabSkillHolder} objects.
	 */
	public List<AdenLabSkillHolder> getSkills()
	{
		return _skills;
	}
	
	/**
	 * Sets the current level of the Aden Lab stage.<br>
	 * This updates the {@code _stageLevel} field within the {@code AdenLabStageHolder}.
	 * @param stageLevel The new integer value for the stage level.
	 */
	public void setStageLevel(int stageLevel)
	{
		_stageLevel = stageLevel;
	}
	
	/**
	 * Updates the combat power for this stage.<br>
	 * This method sets the {@code _combatPower} field to a new value.
	 * @param combatPower The new integer value for the combat power.
	 */
	public void setCombatPower(int combatPower)
	{
		_combatPower = combatPower;
	}
	
	/**
	 * Sets the probability of a specific stage occurring.<br>
	 * This value is stored in the {@code _stageChance} field.
	 * @param stageChance The chance value to set for this stage.
	 */
	public void setStageChance(float stageChance)
	{
		_stageChance = stageChance;
	}
	
	/**
	 * Adds a list of skills to the current stage.<br>
	 * This method updates the internal collection of {@code AdenLabSkillHolder} objects.
	 * @param skills The list of skills to be added.
	 */
	public void addSkills(List<AdenLabSkillHolder> skills)
	{
		_skills.addAll(skills);
	}
	
	/**
	 * Adds a new skill to the current stage.<br>
	 * This method updates the internal list of skills for the {@code AdenLabStageHolder}.
	 * @param skill The {@code AdenLabSkillHolder} object to be added.
	 */
	public void addSkill(AdenLabSkillHolder skill)
	{
		_skills.add(skill);
	}
}
