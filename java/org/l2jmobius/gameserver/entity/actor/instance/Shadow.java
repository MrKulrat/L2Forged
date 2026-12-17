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
import java.util.logging.Level;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Team;
import org.l2jmobius.gameserver.entity.actor.holders.creature.EffectList;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.mechanics.effects.EffectFlag;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameManager;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ExDamagePopUp;
import org.l2jmobius.gameserver.network.serverpackets.ExMagicAttackInfo;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Represents a shadow entity within the game world.<br>
 * This class handles the behavior and logic for shadows as an {@code Attackable} actor.
 * @author Liamxroy
 */
public class Shadow extends Attackable
{
	private ScheduledFuture<?> _attackTask = null;
	private Creature _attackTarget = null;
	
	/**
	 * Creates a new {@code Shadow} instance based on a template.<br>
	 * This constructor links the shadow to its owner and sets its initial position.<br>
	 * It also starts a periodic attack task for the shadow.
	 * @param template The {@code NpcTemplate} used to define the shadow's properties.
	 * @param owner The {@code Player} who owns this shadow.
	 */
	public Shadow(NpcTemplate template, Player owner)
	{
		super(template);
		setCloneObjId(owner.getObjectId());
		setClanId(owner.getClanId());
		setXYZInvisible(owner.getX() + Rnd.get(-100, 100), owner.getY() + Rnd.get(-100, 100), owner.getZ());
		_attackTask = ThreadPool.scheduleAtFixedRate(new skillRepeat(this, SkillData.getInstance().getSkill(87452, 1)), 2000, 2000);
	}
	
	/**
	 * Checks if this entity can be attacked by others.<br>
	 * This method currently always returns {@code true}.
	 * @return {@code true} if the entity is attackable, otherwise {@code false}.
	 */
	@Override
	public boolean isAttackable()
	{
		return true;
	}
	
	/**
	 * Checks if this entity can be targeted by other actors.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if the entity is targetable, otherwise {@code false}.
	 */
	@Override
	public boolean isTargetable()
	{
		return false;
	}
	
	/**
	 * Checks if the name of this entity should be displayed.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if the name is visible, {@code false} otherwise.
	 */
	@Override
	public boolean isShowName()
	{
		return false;
	}
	
	/**
	 * Checks if the health points of this entity are visible.<br>
	 * This method currently always returns {@code false}.
	 * @return {@code true} if health points are shown, {@code false} otherwise.
	 */
	public boolean isShowHp()
	{
		return false;
	}
	
	/**
	 * This method is called when the entity is first created in the world.<br>
	 * It initializes the entity by applying continuous skills and passives from its summoner.<br>
	 * The logic ensures that only valid, non-negative effects are applied to the {@code Shadow}.
	 */
	@Override
	public void onSpawn()
	{
		super.onSpawn();
		
		final Creature summoner = getSummoner();
		if (summoner != null)
		{
			final EffectList effectList = summoner.getEffectList();
			for (BuffInfo info : effectList.getBuffs())
			{
				final Skill skill = info.getSkill();
				if ((skill != null) && !isAffectedBySkill(skill.getId()) && !skill.hasNegativeEffect() && skill.isContinuous())
				{
					skill.applyEffects(this, this, false, info.getAbnormalTime());
				}
			}
			
			for (BuffInfo info : effectList.getPassives())
			{
				final Skill skill = info.getSkill();
				if ((skill != null) && !isAffectedBySkill(skill.getId()) && skill.isPassive())
				{
					addSkill(skill);
				}
			}
		}
	}
	
	/**
	 * Stops the current attack task for this entity.<br>
	 * It cancels the active {@code ScheduledFuture} and clears the target.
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
	 * Starts a repeating task to perform combat actions against a specific target.<br>
	 * This method stops any existing attack tasks before starting a new one.<br>
	 * The {@code thinkCombat} method is scheduled to run every 1000 milliseconds.
	 * @param target The {@code Creature} that the shadow will attack.
	 */
	public void startAttackTask(Creature target)
	{
		stopAttackTask();
		_attackTarget = target;
		_attackTask = ThreadPool.scheduleAtFixedRate(this::thinkCombat, 1000, 1000);
	}
	
	/**
	 * Handles the logic for the entity's combat behavior.<br>
	 * It checks if there is a valid {@code _attackTarget}.<br>
	 * If a target exists, it performs an auto attack on that target.
	 */
	private void thinkCombat()
	{
		if (_attackTarget == null)
		{
			stopAttackTask();
			return;
		}
		
		doAutoAttack(_attackTarget);
		// TODO: Cast skills.
	}
	
	/**
	 * Retrieves the PvP flag for this entity.<br>
	 * If a summoner exists, it returns the summoner's PvP flag.<br>
	 * Otherwise, it returns {@code 0}.
	 * @return The PvP flag as a {@code byte}.
	 */
	@Override
	public byte getPvpFlag()
	{
		return getSummoner() != null ? getSummoner().getPvpFlag() : 0;
	}
	
	/**
	 * Retrieves the team associated with this entity.<br>
	 * If the entity has a summoner, it returns the summoner's team.<br>
	 * Otherwise, it returns {@code Team.NONE}.
	 * @return the {@code Team} of the summoner or {@code Team.NONE}
	 */
	@Override
	public Team getTeam()
	{
		return getSummoner() != null ? getSummoner().getTeam() : Team.NONE;
	}
	
	/**
	 * Checks if the creature can be attacked by a specific attacker.<br>
	 * This method currently always returns {@code false}.
	 * @param attacker The {@code Creature} attempting to perform an attack.
	 * @return {@code false} regardless of the input.
	 */
	@Override
	public boolean isAutoAttackable(Creature attacker)
	{
		return false;
	}
	
	/**
	 * Executes an attack on a specific target.<br>
	 * This method processes the damage and sends a message to the target.
	 * @param damage The amount of damage to deal.
	 * @param target The {@code Creature} receiving the attack.
	 * @param skill The {@code Skill} being used for the attack.
	 * @param isDOT Whether the attack is a Damage Over Time effect.
	 * @param directlyToHp Whether the damage applies directly to health.
	 * @param critical Whether the attack is a critical hit.
	 * @param reflect Whether the attack should be reflected by the target.
	 */
	@Override
	public void doAttack(double damage, Creature target, Skill skill, boolean isDOT, boolean directlyToHp, boolean critical, boolean reflect)
	{
		super.doAttack(damage, target, skill, isDOT, directlyToHp, critical, reflect);
		sendDamageMessage(target, skill, (int) damage, 0, critical, false, false);
	}
	
	/**
	 * Sends a damage notification message to the target creature.<br>
	 * This method handles special cases like blocked attacks and olympiad notifications.<br>
	 * It prevents sending messages if the attack misses or involves certain summoner conditions.
	 * @param target The {@code Creature} receiving the damage.
	 * @param skill The {@code Skill} used to perform the attack.
	 * @param damage The amount of physical damage dealt.
	 * @param elementalDamage The amount of elemental damage dealt.
	 * @param crit Whether the hit was a critical strike.
	 * @param miss Whether the attack failed to hit the target.
	 * @param elementalCrit Whether the hit was an elemental critical strike.
	 */
	@Override
	public void sendDamageMessage(Creature target, Skill skill, int damage, double elementalDamage, boolean crit, boolean miss, boolean elementalCrit)
	{
		final int objectId = getObjectId();
		final int targetObjectId = target.getObjectId();
		if (miss || (getSummoner() == null) || !getSummoner().isPlayer())
		{
			sendPacket(new ExDamagePopUp(objectId, targetObjectId, 0, ExDamagePopUp.DODGE, skill));
			
			// target.sendPacket(new ExDamagePopUp(getObjectId(), target.getObjectId(), 0, ExDamagePopUp.DODGE));
			return;
		}
		
		// Prevents the double spam of system messages, if the target is the owning player.
		if (targetObjectId != getSummoner().getObjectId())
		{
			final Player player = asPlayer();
			if (player.isInOlympiadMode() && (target.isPlayer()) && target.asPlayer().isInOlympiadMode() && (target.asPlayer().getOlympiadGameId() == player.getOlympiadGameId()))
			{
				OlympiadGameManager.getInstance().notifyCompetitorDamage(getSummoner().asPlayer(), damage);
			}
			
			final SystemMessage sm;
			if ((target.isHpBlocked() && !target.isNpc()) || (target.isPlayer() && target.isAffected(EffectFlag.DUELIST_FURY) && !player.isAffected(EffectFlag.FACEOFF)))
			{
				if (skill == null)
				{
					sendPacket(new ExDamagePopUp(objectId, targetObjectId, 0, ExDamagePopUp.IMMUNE, skill));
					// target.sendPacket(new ExDamagePopUp(getObjectId(), target.getObjectId(), 0, ExDamagePopUp.IMMUNE));
				}
				else
				{
					sendPacket(new ExMagicAttackInfo(objectId, targetObjectId, ExMagicAttackInfo.RESISTED));
					// target.sendPacket(new ExMagicAttackInfo(getObjectId(), target.getObjectId(), ExMagicAttackInfo.RESISTED));
				}
				
				sm = new SystemMessage(SystemMessageId.THE_ATTACK_HAS_BEEN_BLOCKED);
			}
			else
			{
				if (crit)
				{
					sendPacket(new ExDamagePopUp(objectId, targetObjectId, damage, ExDamagePopUp.CRITICAL, skill));
					target.sendPacket(new ExDamagePopUp(objectId, targetObjectId, damage, ExDamagePopUp.CRITICAL, skill));
				}
				else if (skill != null)
				{
					sendPacket(new ExDamagePopUp(objectId, targetObjectId, damage, ExDamagePopUp.SKILL_HIT, skill));
					target.sendPacket(new ExDamagePopUp(objectId, targetObjectId, damage, ExDamagePopUp.SKILL_HIT, skill));
				}
				else
				{
					sendPacket(new ExDamagePopUp(objectId, targetObjectId, damage, ExDamagePopUp.NORMAL_ATTACK, skill));
					target.sendPacket(new ExDamagePopUp(objectId, targetObjectId, damage, ExDamagePopUp.NORMAL_ATTACK, skill));
				}
				
				sm = new SystemMessage(SystemMessageId.C1_HAS_DEALT_S3_DAMAGE_TO_C2);
				sm.addNpcName(this);
				sm.addString(target.getName());
				sm.addInt(damage);
				sm.addPopup(targetObjectId, objectId, (damage * -1));
			}
			
			sendPacket(sm);
		}
	}
	
	/**
	 * Reduces the current health of this entity based on the provided damage.<br>
	 * It also sends a system message to the summoner if the attacker is valid.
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
	 * This method checks if the entity has a summoner and returns that player.<br>
	 * If no summoner exists, it falls back to the default behavior.
	 * @return The {@code Player} associated with this entity or its summoner.
	 */
	@Override
	public Player asPlayer()
	{
		return getSummoner() != null ? getSummoner().asPlayer() : super.asPlayer();
	}
	
	/**
	 * Removes this entity from the game world.<br>
	 * This method stops any active attack tasks before deletion.
	 * @return {@code true} if the removal was successful, {@code false} otherwise.
	 */
	@Override
	public boolean deleteMe()
	{
		stopAttackTask();
		return super.deleteMe();
	}
	
	/**
	 * This method is called when the owner of this entity teleports.<br>
	 * It removes the {@code Shadow} from the game world.
	 */
	@Override
	public void onTeleported()
	{
		deleteMe(); // In retail, Shadows disappear when summoner teleports.
	}
	
	/**
	 * Sends a packet to the summoner of this entity.<br>
	 * This method checks if a summoner exists before sending.<br>
	 * If no summoner is found, nothing happens.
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
	 * Sends a system message to the summoner of this entity.<br>
	 * This method checks if a summoner exists before sending the packet.
	 * @param id The {@code SystemMessageId} to be sent.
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
	 * Returns a string representation of the {@code Shadow} instance.<br>
	 * This includes the base information and the summoner details.
	 * @return A formatted string containing the entity ID and summoner name.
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
	
	private static class skillRepeat implements Runnable
	{
		private final Shadow _shadow;
		private final Skill _skill;
		
		skillRepeat(Shadow shadow, Skill attack)
		{
			_shadow = shadow;
			_skill = attack;
		}
		
		@Override
		public void run()
		{
			try
			{
				_shadow.getAI().setIntentionIdle();
				_shadow.setTarget(_shadow);
				_shadow.doCast(_skill);
			}
			catch (Throwable e)
			{
				LOGGER.log(Level.SEVERE, "Shadow Error: ", e);
			}
		}
	}
}
