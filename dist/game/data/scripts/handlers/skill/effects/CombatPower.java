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

import java.util.concurrent.atomic.AtomicInteger;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.StatModifierType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the {@code CombatPower} effect for skills.<br>
 * It manages how combat power modifiers are applied to a creature.
 * @author Naker
 */
public class CombatPower extends AbstractEffect
{
	private final int _amount;
	private final StatModifierType _mode;
	private final AtomicInteger _appliedAmount = new AtomicInteger(0);
	
	/**
	 * Creates a new {@code CombatPower} effect.<br>
	 * This constructor initializes the power amount and mode from the provided parameters.
	 * @param params The {@code StatSet} containing the configuration values.
	 */
	public CombatPower(StatSet params)
	{
		_amount = params.getInt("amount", 0);
		_mode = params.getEnum("mode", StatModifierType.class, StatModifierType.DIFF);
	}
	
	/**
	 * Calculates the final value of the combat power effect.<br>
	 * It checks if the mode is percentage or a flat value.<br>
	 * If it is a percentage, it calculates a portion of the {@code Player} total combat power.
	 * @param player The {@code Player} whose stats are being calculated.
	 * @return The final calculated amount as an {@code int}.
	 */
	private int computeAmount(Player player)
	{
		if (_mode == StatModifierType.PER)
		{
			final int totalCP = player.getCombatPower().getTotalCombatPower();
			return (int) Math.round(totalCP * (_amount / 100.0));
		}
		
		return _amount;
	}
	
	/**
	 * This method is called when the effect begins.<br>
	 * It applies a combat power bonus to the target player.<br>
	 * The calculation only occurs if the affected creature is a {@code Player}.
	 * @param effector The creature that triggered the effect.
	 * @param effected The creature receiving the effect.
	 * @param skill The {@code Skill} used to trigger the effect.
	 * @param item The {@code Item} used to trigger the effect.
	 */
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (!effected.isPlayer())
		{
			return;
		}
		
		final Player player = effected.asPlayer();
		final int apply = computeAmount(player);
		_appliedAmount.set(apply);
		player.getCombatPower().addSkillCombatPower(apply);
	}
	
	/**
	 * This method handles the removal of a combat power effect.<br>
	 * It is called when an effect expires or is removed from a target.<br>
	 * The logic only applies to {@code Player} entities.
	 * @param effector The creature that cast the skill.
	 * @param effected The creature that received the effect.
	 * @param skill The skill used to apply the effect.
	 */
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		if (!effected.isPlayer())
		{
			return;
		}
		
		final Player player = effected.asPlayer();
		final int remove = _appliedAmount.get();
		player.getCombatPower().addSkillCombatPower(-remove);
	}
}
