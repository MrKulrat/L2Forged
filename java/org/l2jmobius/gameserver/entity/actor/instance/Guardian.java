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
package org.l2jmobius.gameserver.entity.actor.instance;

import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.ai.Intention;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Team;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Represents a {@code Guardian} entity within the game world.<br>
 * This class handles the specific behaviors and logic for this type of {@code Attackable} actor.
 * @author Liamxroy
 */
public class Guardian extends Attackable
{
	private ScheduledFuture<?> _attackTask = null;
	private Creature _attackTarget = null;
	
	/**
	 * Creates a new {@code Guardian} instance.<br>
	 * This constructor initializes the guardian with its owner and template.<br>
	 * It sets up the initial position, team, and starts the attack task.
	 * @param template The {@code NpcTemplate} used to define the guardian's stats.
	 * @param owner The {@code Player} who owns this guardian.
	 * @param isClone Set to {@code true} if the guardian should share an object ID with the owner.
	 */
	public Guardian(NpcTemplate template, Player owner, boolean isClone)
	{
		super(template);
		
		setSummoner(owner);
		if (isClone)
		{
			setCloneObjId(owner.getObjectId());
		}
		
		setClanId(owner.getClanId());
		setInstance(owner.getInstanceWorld()); // Set instance to same as owner.
		setXYZInvisible(owner.getX() + Rnd.get(-100, 100), owner.getY() + Rnd.get(-100, 100), owner.getZ());
		followSummoner(true);
		startAttackTask();
	}
	
	/*
	 * @Override protected CreatureAI initAI() { //return new GuardianAI(this); }
	 */
	
	/**
	 * This method is called when the {@code Guardian} is first created in the world.<br>
	 * It initializes the summoner relationship and applies relevant skills from the owner.<br>
	 * If no summoner is found, the entity will be deleted.
	 */
	@Override
	public void onSpawn()
	{
		super.onSpawn();
		
		final Creature summoner = getSummoner();
		if (summoner != null)
		{
			followSummoner(true);
			for (BuffInfo info : summoner.getEffectList().getBuffs())
			{
				final Skill skill = info.getSkill();
				if ((skill != null) && !isAffectedBySkill(skill.getId()) && !skill.hasNegativeEffect() && skill.isContinuous())
				{
					skill.applyEffects(this, this, false, info.getAbnormalTime());
				}
			}
			
			for (BuffInfo info : summoner.getEffectList().getPassives())
			{
				final Skill skill = info.getSkill();
				if ((skill != null) && !isAffectedBySkill(skill.getId()) && skill.isPassive())
				{
					addSkill(skill);
				}
			}
		}
		else
		{
			deleteMe();
		}
	}
	
	/**
	 * Updates the behavior of the guardian regarding its summoner.<br>
	 * This method sets the target to the owner and adjusts the AI intention.<br>
	 * If {@code followSummoner} is {@code true}, the guardian will move toward the summoner.<br>
	 * If {@code followSummoner} is {@code false}, it may switch to an idle state.
	 * @param followSummoner Determines whether the guardian should follow its summoner.
	 */
	public void followSummoner(boolean followSummoner)
	{
		if (isMoving())
		{
			return;
		}
		
		final Player summoner = getSummoner().asPlayer();
		setTarget(summoner);
		
		if (!summoner.isOnline() && !summoner.getOfflineMode().isPlayRunning())
		{
			deleteMe();
		}
		
		if (followSummoner)
		{
			final Intention intention = getAI().getIntention();
			if ((intention == Intention.IDLE) || (intention == Intention.ACTIVE))
			{
				setRunning();
				getAI().setIntentionFollow(getSummoner());
			}
			else
			{
				getAI().setIntentionFollow(getSummoner());
			}
		}
		else if (getAI().getIntention() == Intention.FOLLOW)
		{
			getAI().setIntentionIdle();
		}
		
		broadcastMoveToLocation(true);
	}
	
	/**
	 * Stops the current attack task for this {@code Guardian}.<br>
	 * It cancels the active {@code ScheduledFuture} and clears the {@code _attackTarget}.
	 */
	public void stopAttackTask()
	{
		if ((_attackTask != null) && !_attackTask.isCancelled() && !_attackTask.isDone())
		{
			_attackTask.cancel(false);
			_attackTask = null;
			_attackTarget = null;
		}
	}
	
	/**
	 * Starts the periodic combat logic for this entity.<br>
	 * It stops any existing task before scheduling a new one.<br>
	 * The {@code thinkCombat} method runs every {@code 1000} milliseconds.
	 */
	public void startAttackTask()
	{
		stopAttackTask();
		_attackTask = ThreadPool.scheduleAtFixedRate(this::thinkCombat, 1000, 1000);
	}
	
	/**
	 * Handles the combat logic for the {@code Guardian}.<br>
	 * Checks if the summoner is online and manages target selection.<br>
	 * Determines whether to attack a target or follow the summoner based on distance.
	 */
	private void thinkCombat()
	{
		if (!getSummoner().asPlayer().isOnline() && !getSummoner().asPlayer().getOfflineMode().isPlayRunning())
		{
			deleteMe();
		}
		
		if (isCastingNow())
		{
			return;
		}
		
		if (isControlBlocked())
		{
			return;
		}
		
		final Creature summoner = getSummoner();
		if (calculateDistance3D(summoner) > 400)
		{
			setTarget(summoner);
			getAI().setTarget(summoner);
			abortAttack();
			followSummoner(true);
			broadcastInfo();
		}
		
		if (_attackTarget == null)
		{
			if ((summoner != null) && !summoner.isDead())
			{
				final WorldObject target = summoner.getTarget();
				if ((target == null) || target.asCreature().isDead())
				{
					_attackTarget = null;
				}
				else if (target.isCreature() && target.isAutoAttackable(summoner))
				{
					_attackTarget = target.asCreature();
				}
			}
			
			if (_attackTarget == null)
			{
				followSummoner(true);
				return;
			}
		}
	}
	
	/**
	 * Retrieves the PvP flag for this guardian.<br>
	 * If the guardian has a summoner, it returns the summoner's flag.<br>
	 * Otherwise, it returns {@code 0}.
	 * @return The PvP flag as a {@code byte}.
	 */
	@Override
	public byte getPvpFlag()
	{
		final Creature summoner = getSummoner();
		return summoner != null ? summoner.getPvpFlag() : 0;
	}
	
	/**
	 * Retrieves the team associated with this guardian.<br>
	 * If there is no summoner, it returns {@code Team.NONE}.
	 * @return the {@code Team} of the summoner or {@code Team.NONE} if null
	 */
	@Override
	public Team getTeam()
	{
		final Creature summoner = getSummoner();
		return summoner != null ? summoner.getTeam() : Team.NONE;
	}
	
	/**
	 * Checks if the creature can be attacked by a specific attacker.<br>
	 * This method delegates the check to the summoner if one exists.<br>
	 * Otherwise, it uses the default behavior of the {@code Attackable} class.
	 * @param attacker The {@code Creature} attempting to perform an attack.
	 * @return {@code true} if the creature can be attacked, {@code false} otherwise.
	 */
	@Override
	public boolean isAutoAttackable(Creature attacker)
	{
		final Creature summoner = getSummoner();
		if (summoner != null)
		{
			return summoner.isAutoAttackable(attacker);
		}
		
		return super.isAutoAttackable(attacker);
	}
	
	/**
	 * Reduces the current health of this entity based on the provided damage.<br>
	 * It also sends a system message to the summoner if specific conditions are met.
	 * @param damage The amount of damage to subtract from the health.
	 * @param attacker The {@code Creature} that initiated the attack.
	 * @param skill The {@code Skill} used to perform the attack.
	 */
	@Override
	public void reduceCurrentHp(double damage, Creature attacker, Skill skill)
	{
		super.reduceCurrentHp(damage, attacker, skill);
		
		if ((getSummoner() != null) && getSummoner().isPlayer() && (attacker != null) && !isDead() && !isHpBlocked())
		{
			final SystemMessage sm = new SystemMessage(SystemMessageId.C1_HAS_RECEIVED_S3_DAMAGE_FROM_C2);
			sm.addNpcName(this);
			sm.addString(attacker.getName());
			sm.addInt((int) damage);
			sm.addPopup(getObjectId(), attacker.getObjectId(), (int) -damage);
			sendPacket(sm);
		}
	}
	
	/**
	 * Converts the current entity into a {@code Player} object.<br>
	 * This method returns the owner if it is a player.<br>
	 * If the entity has a summoner, it returns that summoner as a {@code Player}.
	 * @return The {@code Player} associated with this entity.
	 */
	@Override
	public Player asPlayer()
	{
		return getSummoner() != null ? getSummoner().asPlayer() : super.asPlayer();
	}
	
	/**
	 * Removes this entity from the summoner's list.<br>
	 * Stops any active attack tasks.<br>
	 * Calls the parent {@code deleteMe()} method to finalize removal.
	 * @return {@code true} if the deletion was successful, {@code false} otherwise.
	 */
	@Override
	public boolean deleteMe()
	{
		getSummoner().asPlayer().removeServitor(getObjectId());
		stopAttackTask();
		return super.deleteMe();
	}
	
	/**
	 * Sends a {@code ServerPacket} to the summoner.<br>
	 * This method checks if the guardian has an active summoner.<br>
	 * If a summoner exists, it forwards the packet to them.
	 * @param packet The {@code ServerPacket} to be sent.
	 */
	@Override
	public void sendPacket(ServerPacket packet)
	{
		if (getSummoner() != null)
		{
			getSummoner().sendPacket(packet);
		}
	}
	
	/**
	 * Sends a system message to the summoner.<br>
	 * This method checks if the entity has a valid summoner.<br>
	 * If a summoner exists, it calls {@code sendPacket(SystemMessageId)} on that summoner.
	 * @param id The unique identifier for the system message to be sent.
	 */
	@Override
	public void sendPacket(SystemMessageId id)
	{
		if (getSummoner() != null)
		{
			getSummoner().sendPacket(id);
		}
	}
	
	/**
	 * Returns a string representation of the {@code Guardian}.<br>
	 * This includes the base information and the summoner name.
	 * @return A string describing the current {@code Guardian} instance.
	 */
	@Override
	public String toString()
	{
		final StringBuilder sb = new StringBuilder();
		sb.append(super.toString());
		sb.append('(');
		sb.append(getId());
		sb.append(") Summoner: ");
		sb.append(getSummoner());
		return sb.toString();
	}
}
