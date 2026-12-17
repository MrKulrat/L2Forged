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
package org.l2jmobius.gameserver.entity.item.enums;

/**
 * Defines the types of jewels that can be socketed into a brooch.<br>
 * This enum is used to identify specific jewel variants within the game world.
 * @author Mobius
 */
public enum BroochJewel
{
	// Working effect
	RUBY_LV1(70451, 17817, 1, 0.02, true, false),
	RUBY_LV2(70452, 17817, 1, 0.03, true, false),
	RUBY_LV3(70453, 17817, 1, 0.05, true, false),
	RUBY_LV4(70454, 17817, 1, 0.08, true, false),
	RUBY_LV5(70455, 17817, 1, 0.16, true, false),
	GREATER_RUBY_LV1(71368, 17817, 1, 0.17, true, false), // + 1% p atk
	GREATER_RUBY_LV2(71369, 17817, 1, 0.18, true, false), // + 2% p atk
	GREATER_RUBY_LV3(71370, 17817, 1, 0.19, true, false), // + 3% p atk
	GREATER_RUBY_LV4(71371, 17817, 1, 0.20, true, false), // + 5% p atk
	GREATER_RUBY_LV5(71372, 17817, 1, 0.20, true, false), // + 7% p atk + crit. p. rate +10%
	
	// Not show recharge effect - not used in classics maybe.
	RUBY_LV1_2(90328, 59150, 1, 0.02, true, false),
	RUBY_LV2_2(90329, 59150, 1, 0.03, true, false),
	RUBY_LV3_2(90330, 59150, 1, 0.05, true, false),
	RUBY_LV4_2(90331, 59150, 1, 0.08, true, false),
	RUBY_LV5_2(90332, 59150, 1, 0.16, true, false),
	GREATER_RUBY_LV1_2(91320, 59150, 1, 0.17, true, false), // + 1% p atk
	GREATER_RUBY_LV2_2(91321, 59150, 1, 0.18, true, false), // + 2% p atk
	GREATER_RUBY_LV3_2(91322, 59150, 1, 0.19, true, false), // + 3% p atk
	GREATER_RUBY_LV4_2(91323, 59150, 1, 0.20, true, false), // + 5% p atk
	GREATER_RUBY_LV5_2(91324, 59150, 1, 0.20, true, false), // + 7% p atk + crit. p. rate +10%
	
	// Onyx effect
	ONYX_LV1(92066, 50198, 1, 0.02, true, true), // Soulshot / Spiritshot damage +2%
	ONYX_LV2(92067, 50198, 2, 0.03, true, true), // Soulshot / Spiritshot damage +3%
	ONYX_LV3(92068, 50198, 3, 0.05, true, true), // Soulshot / Spiritshot damage +5%
	ONYX_LV4(92069, 50198, 4, 0.08, true, true), // Soulshot / Spiritshot damage +8%
	ONYX_LV5(94521, 50198, 5, 0.12, true, true), // Soulshot / Spiritshot damage +12%
	ONYX_LV6(92070, 50198, 6, 0.16, true, true), // Soulshot / Spiritshot damage +16%, P. Atk. +50, M. Atk. +50
	ONYX_LV7(92071, 50198, 7, 0.20, true, true), // Soulshot / Spiritshot damage +20%, P. Atk. +150, M. Atk. +150
	ONYX_LV8(92072, 50198, 8, 0.25, true, true), // Soulshot / Spiritshot damage +25%, P. Atk. +300, M. Atk. +300
	
	// Working effect
	SAPPHIRE_LV1(70456, 17821, 1, 0.02, false, true),
	SAPPHIRE_LV2(70457, 17821, 1, 0.03, false, true),
	SAPPHIRE_LV3(70458, 17821, 1, 0.05, false, true),
	SAPPHIRE_LV4(70459, 17821, 1, 0.08, false, true),
	SAPPHIRE_LV5(70460, 17821, 1, 0.16, false, true),
	GREATER_SAPPHIRE_LV1(71373, 17821, 1, 00.17, false, true), // + 2 % m attack
	GREATER_SAPPHIRE_LV2(71374, 17821, 1, 00.18, false, true), // + 4 % m attack
	GREATER_SAPPHIRE_LV3(71375, 17821, 1, 00.19, false, true), // + 6 % m attack
	GREATER_SAPPHIRE_LV4(71376, 17821, 1, 00.20, false, true), // + 10 % m attack
	GREATER_SAPPHIRE_LV5(71377, 17821, 1, 00.20, false, true), // + 14 % m attack + crit. m. rate +10%
	
	// Not show recharge effect - not used in classics maybe.
	SAPPHIRE_LV1_2(90333, 59151, 1, 0.02, false, true),
	SAPPHIRE_LV2_2(90334, 59151, 1, 0.03, false, true),
	SAPPHIRE_LV3_2(90335, 59151, 1, 0.05, false, true),
	SAPPHIRE_LV4_2(90336, 59151, 1, 0.08, false, true),
	SAPPHIRE_LV5_2(90337, 59151, 1, 0.16, false, true),
	GREATER_SAPPHIRE_LV1_2(91325, 59151, 1, 0.17, false, true), // + 2 % m attack
	GREATER_SAPPHIRE_LV2_2(91326, 59151, 1, 0.18, false, true), // + 4 % m attack
	GREATER_SAPPHIRE_LV3_2(91327, 59151, 1, 0.19, false, true), // + 6 % m attack
	GREATER_SAPPHIRE_LV4_2(91328, 59151, 1, 0.20, false, true), // + 10 % m attack
	GREATER_SAPPHIRE_LV5_2(91329, 59151, 1, 0.20, false, true); // + 14 % m attack + crit. m. ata +10%
	
	private final int _itemId;
	private final int _skillId;
	private final int _skillLevel;
	private final double _bonus;
	private final boolean _isRuby;
	private final boolean _isSapphire;
	
	/**
	 * Initializes a new {@code BroochJewel} instance.<br>
	 * Sets the internal properties for the jewel type.
	 * @param itemId The unique identifier for the item.
	 * @param skillId The ID of the skill associated with this jewel.
	 * @param skillLevel The level of the skill provided by the jewel.
	 * @param bonus The numerical bonus value applied to the skill.
	 * @param isRuby Set to {@code true} if the jewel is a Ruby type.
	 * @param isSapphire Set to {@code true} if the jewel is a Sapphire type.
	 */
	private BroochJewel(int itemId, int skillId, int skillLevel, double bonus, boolean isRuby, boolean isSapphire)
	{
		_itemId = itemId;
		_skillId = skillId;
		_skillLevel = skillLevel;
		_bonus = bonus;
		_isRuby = isRuby;
		_isSapphire = isSapphire;
	}
	
	/**
	 * Retrieves the unique identifier for this jewel.<br>
	 * This value corresponds to the internal item ID used by the game engine.
	 * @return The {@code int} representation of the item ID.
	 */
	public int getItemId()
	{
		return _itemId;
	}
	
	/**
	 * Retrieves the unique identifier for the skill associated with this jewel.<br>
	 * This value corresponds to the {@code _skillId} field.
	 * @return The integer ID of the skill.
	 */
	public int getSkillId()
	{
		return _skillId;
	}
	
	/**
	 * Retrieves the skill level associated with this {@code BroochJewel}.<br>
	 * This value represents the specific tier of the jewel.
	 * @return The integer value of the skill level.
	 */
	public int getSkillLevel()
	{
		return _skillLevel;
	}
	
	/**
	 * Retrieves the bonus value for this {@code BroochJewel}.<br>
	 * This value represents the specific multiplier assigned to the jewel.
	 * @return The bonus as a {@code double}.
	 */
	public double getBonus()
	{
		return _bonus;
	}
	
	/**
	 * Checks if the jewel type is a ruby.
	 * @return {@code true} if it is a ruby, {@code false} otherwise.
	 */
	public boolean isRuby()
	{
		return _isRuby;
	}
	
	/**
	 * Checks if the jewel type is a sapphire.<br>
	 * This method returns {@code true} for any sapphire variant.<br>
	 * It returns {@code false} for all other types.
	 * @return {@code true} if this is a sapphire, otherwise {@code false}.
	 */
	public boolean isSapphire()
	{
		return _isSapphire;
	}
}
