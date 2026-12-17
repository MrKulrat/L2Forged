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

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.effects.EffectFlag;
import org.l2jmobius.gameserver.mechanics.effects.EffectType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.FlyType;
import org.l2jmobius.gameserver.mechanics.stats.Formulas;
import org.l2jmobius.gameserver.network.serverpackets.FlyToLocation;
import org.l2jmobius.gameserver.network.serverpackets.ValidateLocation;
import org.l2jmobius.gameserver.util.LocationUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the knockback mechanic for skills.<br>
 * This class ensures that the effect is not counted as a stun.<br>
 * It manages the physical displacement of an entity when hit.
 * @author UnAfraid, Mobius, Atronic
 */
public class KnockBack extends AbstractEffect
{
	private final int _distance;
	private final int _speed;
	private final int _delay;
	private final int _animationSpeed;
	private final int _chance;
	private final boolean _knockDown;
	private final FlyType _type;
	
	private static final Set<Creature> ACTIVE_KNOCKBACKS = ConcurrentHashMap.newKeySet();
	
	/**
	 * Creates a new {@code KnockBack} effect using the provided statistics.<br>
	 * This constructor initializes values like distance, speed, and chance from the {@code StatSet}.
	 * @param params The {@code StatSet} containing all configuration values for this effect.
	 */
	public KnockBack(StatSet params)
	{
		_distance = params.getInt("distance", 50);
		_speed = params.getInt("speed", 0);
		_delay = params.getInt("delay", 0);
		_animationSpeed = params.getInt("animationSpeed", 0);
		_chance = params.getInt("chance", 100);
		_knockDown = params.getBoolean("knockDown", false);
		_type = params.getEnum("type", FlyType.class, _knockDown ? FlyType.PUSH_DOWN_HORIZONTAL : FlyType.PUSH_HORIZONTAL);
	}
	
	/**
	 * Determines if the effect should be applied successfully.<br>
	 * It checks if the {@code _knockDown} flag is true.<br>
	 * Otherwise, it calculates the success based on a probability formula.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill being used to trigger the effect.
	 * @return {@code true} if the effect succeeds, {@code false} otherwise.
	 */
	@Override
	public boolean calcSuccess(Creature effector, Creature effected, Skill skill)
	{
		return _knockDown || Formulas.calcProbability(_chance, effector, effected, skill);
	}
	
	/**
	 * Checks if the effect is applied instantly.<br>
	 * Returns {@code true} if the effect does not cause a knock down.<br>
	 * Returns {@code false} otherwise.
	 * @return {@code true} if the effect is instant, {@code false} otherwise.
	 */
	@Override
	public boolean isInstant()
	{
		return !_knockDown;
	}
	
	/**
	 * Retrieves the current effect flags for this action.<br>
	 * It checks if the {@code _knockDown} state is active.<br>
	 * If true, it returns the mask for {@code EffectFlag.BLOCK_ACTIONS}.<br>
	 * Otherwise, it returns the flags from the parent class.
	 * @return The bitmask of active effect flags as a {@code long}.
	 */
	@Override
	public long getEffectFlags()
	{
		return _knockDown ? EffectFlag.BLOCK_ACTIONS.getMask() : super.getEffectFlags();
	}
	
	/**
	 * Retrieves the type of effect for this action.<br>
	 * It checks if the {@code _knockDown} flag is active.<br>
	 * If true, it returns {@code EffectType.BLOCK_ACTIONS}.<br>
	 * Otherwise, it returns the base effect type from the parent class.
	 * @return The current {@code EffectType} of this effect.
	 */
	@Override
	public EffectType getEffectType()
	{
		return _knockDown ? EffectType.BLOCK_ACTIONS : super.getEffectType();
	}
	
	/**
	 * Applies an instant effect to a target creature.<br>
	 * This method triggers the knock-back logic if the target is not knocked down.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill being used to trigger the effect.
	 * @param item The item associated with the skill execution.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (!_knockDown)
		{
			knockBack(effector, effected);
		}
	}
	
	/**
	 * Checks if the effect can be applied to the target.<br>
	 * Raid bosses are immune, checked here so that the effect flag is not applied to them either.
	 * @param effector The {@code Creature} casting the skill.
	 * @param effected The {@code Creature} receiving the effect.
	 * @param skill The {@code Skill} being used.
	 * @return {@code true} if the effect can start, otherwise {@code false}.
	 */
	@Override
	public boolean canStart(Creature effector, Creature effected, Skill skill)
	{
		return (effected != null) && !effected.isRaid();
	}
	
	/**
	 * Applies a continuous instant effect to the target.<br>
	 * This method paralyzes the {@code effected} creature.<br>
	 * It also triggers a knockback if the effect is configured for it.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill being used to trigger the effect.
	 * @param item The item associated with the skill execution.
	 */
	@Override
	public void continuousInstant(Creature effector, Creature effected, Skill skill, Item item)
	{
		// Raids are immune to the knock down, this runs before canStart is consulted.
		if (effected.isRaid())
		{
			return;
		}
		
		effected.startParalyze();
		
		if (_knockDown)
		{
			knockBack(effector, effected);
		}
	}
	
	/**
	 * This method is called when a knockback effect ends.<br>
	 * It removes the active status from the {@code effected} creature.<br>
	 * It updates the visual effects for the target.<br>
	 * If the target is not a player, it notifies the AI to think again.
	 * @param effector The creature that cast the skill.
	 * @param effected The creature that received the effect.
	 * @param skill The {@code Skill} used to apply the effect.
	 */
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		ACTIVE_KNOCKBACKS.remove(effected);
		effected.updateAbnormalVisualEffects();
		
		if (!effected.isPlayer())
		{
			effected.getAI().notifyActionThink();
		}
	}
	
	/**
	 * Applies a physical knockback effect to a target creature.<br>
	 * This method calculates the new position based on the distance and angle from the effector.<br>
	 * It validates that the target is alive and not protected by specific status effects.<br>
	 * The target is moved to the new location and notified via network packets.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the knockback effect.
	 */
	private void knockBack(Creature effector, Creature effected)
	{
		if ((effector == null) || (effected == null))
		{
			return;
		}
		
		if (effected.isDead())
		{
			return;
		}
		
		// Prevent knocking back raids, town NPCs, immobilized or invulnerable targets.
		if (effected.isRaid() || (effected.isNpc() && !effected.isAttackable()) || effected.isImmobilized() || effected.isInvul())
		{
			return;
		}
		
		if (!ACTIVE_KNOCKBACKS.add(effected))
		{
			return;
		}
		
		try
		{
			final double radians = Math.toRadians(LocationUtil.calculateAngleFrom(effector, effected));
			final int x = (int) (effected.getX() + (_distance * Math.cos(radians)));
			final int y = (int) (effected.getY() + (_distance * Math.sin(radians)));
			final int z = effected.getZ();
			final Location loc = GeoEngine.getInstance().getValidLocation(effected.getX(), effected.getY(), effected.getZ(), x, y, z, effected.getInstanceWorld());
			
			effected.getAI().setIntentionIdle();
			effected.broadcastPacket(new FlyToLocation(effected, loc, _type, _speed, _delay, _animationSpeed));
			if (_knockDown)
			{
				effected.setHeading(LocationUtil.calculateHeadingFrom(effected, effector));
			}
			
			effected.setXYZ(loc);
			effected.broadcastPacket(new ValidateLocation(effected));
			effected.revalidateZone(true);
		}
		finally
		{
			if (!_knockDown)
			{
				final int unlockDelay = Math.max(300, _delay + _animationSpeed + 200);
				ThreadPool.schedule(() -> ACTIVE_KNOCKBACKS.remove(effected), unlockDelay);
			}
		}
	}
}
