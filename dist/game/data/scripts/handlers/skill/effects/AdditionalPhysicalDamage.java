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
package handlers.skill.effects;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.EffectFlag;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the application of extra physical damage to a target.<br>
 * It extends {@code PhysicalDamage} to provide specific logic for additional hit values.
 * @author Geremy
 */
public class AdditionalPhysicalDamage extends PhysicalDamage
{
	private final int _chance;
	
	/**
	 * Creates a new instance of {@code AdditionalPhysicalDamage}.<br>
	 * This constructor initializes the damage using values from a {@code StatSet}.<br>
	 * It sets the chance to the value defined in the parameters.<br>
	 * If no chance is provided, it defaults to {@code 100}.
	 * @param params The {@code StatSet} containing the configuration data.
	 */
	public AdditionalPhysicalDamage(StatSet params)
	{
		super(params);
		_chance = params.getInt("chance", 100);
	}
	
	/**
	 * Applies an instant physical damage effect to a target.<br>
	 * This method checks for specific conditions before applying the damage.<br>
	 * It uses a random chance based on the internal configuration.
	 * @param effector The {@code Creature} performing the action.
	 * @param effected The {@code Creature} receiving the damage.
	 * @param skill The {@code Skill} being used.
	 * @param item The {@code Item} associated with the effect.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effector.isPlayer() && effector.hasAbnormalType(AbnormalType.SEAL_OF_DAMAGE)) || effector.isAffected(EffectFlag.BLOCK_ADDITIONAL_ATTACKS))
		{
			return;
		}
		
		if (Rnd.get(100) < _chance)
		{
			super.instant(effector, effected, skill, item);
		}
	}
}
