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
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureKilled;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the logic for triggering a specific skill when an enemy dies.<br>
 * It listens for the {@code OnCreatureKilled} event to execute the associated effect.
 * @author Prink
 */
public class CallSkillOnEnemyDeath extends AbstractEffect
{
	private final int _chance;
	private final SkillHolder _skill;
	private final SkillHolder _attackSkill;
	
	/**
	 * Initializes a new effect that triggers skills when an enemy dies.<br>
	 * It reads the required values from the provided {@code StatSet}.
	 * @param params The {@code StatSet} containing configuration data like chance and skill IDs.
	 */
	public CallSkillOnEnemyDeath(StatSet params)
	{
		_chance = params.getInt("chance", 100);
		_skill = new SkillHolder(params.getInt("skillId", 0), params.getInt("skillLevel", 0));
		_attackSkill = new SkillHolder(params.getInt("attackSkillId"), params.getInt("attackSkillLevel", 1));
	}
	
	/**
	 * This method is called when an effect finishes.<br>
	 * It removes the death event listener from the {@code effected} creature.<br>
	 * This ensures that the skill logic does not trigger multiple times.
	 * @param effector The creature that triggered the effect.
	 * @param effected The creature that was affected by the effect.
	 * @param skill The skill associated with this effect.
	 */
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		effected.removeListenerIf(EventType.ON_CREATURE_KILLED, listener -> listener.getOwner() == this);
	}
	
	/**
	 * This method is called when the effect begins.<br>
	 * It registers a listener to detect when the target creature dies.
	 * @param effector The {@code Creature} that triggered the effect.
	 * @param effected The {@code Creature} receiving the effect.
	 * @param skill The {@code Skill} used to trigger this effect.
	 * @param item The {@code Item} associated with the action, if any.
	 */
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		effected.addListener(new ConsumerEventListener(effected, EventType.ON_CREATURE_KILLED, (OnCreatureKilled event) -> onCreatureKilled(event), this));
	}
	
	/**
	 * Handles the logic when a creature is killed.<br>
	 * This method checks if the attacker is a {@code Player}.<br>
	 * It verifies the skill requirements and random chance before triggering a new skill.
	 * @param event The {@code OnCreatureKilled} event containing the kill details.
	 */
	private void onCreatureKilled(OnCreatureKilled event)
	{
		final Creature attacker = event.getAttacker();
		if ((attacker == null) || !attacker.isPlayer())
		{
			return;
		}
		
		if ((_chance == 0) || (_skill.getSkillId() == 0) || (_skill.getSkillLevel() == 0))
		{
			return;
		}
		
		if (Rnd.get(100) >= _chance)
		{
			return;
		}
		
		final Player player = attacker.asPlayer();
		if (player.getLastSkillUsed().getId() != _attackSkill.getSkill().getId())
		{
			return;
		}
		
		SkillCaster.triggerCast(player, player, _skill.getSkill());
	}
}
