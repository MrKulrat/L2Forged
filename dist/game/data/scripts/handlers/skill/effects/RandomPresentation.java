/*
 * This file is part of the L2jMobius project.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package handlers.skill.effects;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Periodically plays a presentation skill at random while the passive effect is active.
 */
public class RandomPresentation extends AbstractEffect
{
	private static final Map<Long, ScheduledFuture<?>> ACTIVE_TASKS = new ConcurrentHashMap<>();
	
	private final SkillHolder _skill;
	private final int _chance;
	private final long _intervalMs;
	
	/**
	 * Creates a new {@code RandomPresentation} effect.
	 * @param params parameters containing {@code skillId}, optional {@code skillLevel}, {@code chance}, and {@code intervalMs}
	 */
	public RandomPresentation(StatSet params)
	{
		_skill = new SkillHolder(params.getInt("skillId"), params.getInt("skillLevel", 1), params.getInt("skillSubLevel", 0));
		_chance = params.getInt("chance", 30);
		_intervalMs = params.getLong("intervalMs", 15000L);
	}
	
	private static long taskKey(Creature creature, int skillId)
	{
		return ((long) creature.getObjectId() << 32) | (skillId & 0xFFFFFFFFL);
	}
	
	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effected == null) || !effected.isPlayer())
		{
			return;
		}
		
		final long key = taskKey(effected, _skill.getSkillId());
		final ScheduledFuture<?> prev = ACTIVE_TASKS.remove(key);
		if (prev != null)
		{
			prev.cancel(false);
		}
		
		final ScheduledFuture<?> task = ThreadPool.scheduleAtFixedRate(() ->
		{
			if (!effected.isPlayer() || !effected.asPlayer().isOnline())
			{
				final ScheduledFuture<?> self = ACTIVE_TASKS.remove(key);
				if (self != null)
				{
					self.cancel(false);
				}
				return;
			}
			
			if (!effected.isSpawned() || effected.isDead() || effected.isInCombat() || effected.isAffectedBySkill(_skill.getSkillId()))
			{
				return;
			}
			
			if (Rnd.get(100) < _chance)
			{
				final Skill pres = _skill.getSkill();
				if (pres != null)
				{
					effected.broadcastPacket(new MagicSkillUse(effected, effected, pres.getId(), pres.getLevel(), pres.getHitTime(), 0));
					if (pres.isContinuous())
					{
						pres.applyEffects(effected, effected);
					}
				}
			}
		}, _intervalMs, _intervalMs);
		
		ACTIVE_TASKS.put(key, task);
	}
	
	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		if (effected == null)
		{
			return;
		}
		
		final long key = taskKey(effected, _skill.getSkillId());
		final ScheduledFuture<?> prev = ACTIVE_TASKS.remove(key);
		if (prev != null)
		{
			prev.cancel(false);
		}
		
		effected.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, _skill.getSkillId());
	}
}
