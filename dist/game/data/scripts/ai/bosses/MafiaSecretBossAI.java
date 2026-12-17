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
package ai.bosses;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDamageReceived;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

import instances.TimedHunting.MafiaSecretHideout.MafiaSecretLootManager;

/**
 * This class manages the artificial intelligence for the boss in the Mafia's Secret Hideout instance.<br>
 * It handles combat behaviors and logic by extending the {@code Script} class.
 * @author Galagard
 */
public class MafiaSecretBossAI extends Script
{
	// NPCs
	private static final int LORENCI_ID = 19496;
	private static final int LUCIANO_ID = 19497;
	private static final int MONIK_ID = 19491;
	private static final int EMILY_ID = 19495;
	private static final int MARIK_ID = 19493;
	
	// Skills
	private static final SkillHolder SKILL_RAID_BOSS = new SkillHolder(4494, 2); // Passive Raid Boss
	private static final SkillHolder SKILL_KNOCKBACK = new SkillHolder(1048134, 1); // Parabolic knockback
	private static final SkillHolder SKILL_BOMB = new SkillHolder(1048107, 1); // Ranged bomb
	private static final SkillHolder SKILL_VICIOUS = new SkillHolder(1048105, 1); // Monik: Vicious Strike
	private static final SkillHolder SKILL_MACE = new SkillHolder(1048109, 1); // Lorenci / Luciano: Mace Attack
	private static final SkillHolder SKILL_AVALANCHE = new SkillHolder(1048126, 1); // Luciano: Avalanche AoE
	
	// Internal event name for the post-cast skill rescheduling timer.
	private static final String EVENT_MANAGE_SKILLS = "MANAGE_BOSS_SKILLS";
	
	/**
	 * Initializes the boss AI script.<br>
	 * Registers all required NPC IDs for spawning, attacking, and spell completion events.
	 */
	private MafiaSecretBossAI()
	{
		addSpawnId(MONIK_ID, LORENCI_ID, LUCIANO_ID, EMILY_ID, MARIK_ID);
		addAttackId(MONIK_ID, LORENCI_ID, LUCIANO_ID, EMILY_ID, MARIK_ID);
		addSpellFinishedId(MONIK_ID, LORENCI_ID, LUCIANO_ID, EMILY_ID, MARIK_ID);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the skills and listeners for specific bosses.<br>
	 * It assigns unique abilities based on the NPC ID.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		// Passive Raid Boss curse on all bosses.
		npc.addSkill(SKILL_RAID_BOSS.getSkill());
		
		// Damage listener for attacker tracking (reward distribution via LootManager)
		npc.addListener(new ConsumerEventListener(npc, EventType.ON_CREATURE_DAMAGE_RECEIVED, (OnCreatureDamageReceived event) -> MafiaSecretLootManager.onBossDamage(event), this));
		
		switch (npc.getId())
		{
			case MONIK_ID:
			{
				npc.addSkill(SKILL_KNOCKBACK.getSkill());
				npc.addSkill(SKILL_VICIOUS.getSkill());
				npc.addSkill(SKILL_BOMB.getSkill());
				break;
			}
			case LORENCI_ID:
			{
				npc.addSkill(SKILL_KNOCKBACK.getSkill());
				npc.addSkill(SKILL_MACE.getSkill());
				npc.addSkill(SKILL_BOMB.getSkill());
				break;
			}
			case MARIK_ID:
			case EMILY_ID:
			{
				npc.addSkill(SKILL_KNOCKBACK.getSkill());
				npc.addSkill(SKILL_BOMB.getSkill());
				break;
			}
			case LUCIANO_ID:
			{
				npc.addSkill(SKILL_KNOCKBACK.getSkill());
				npc.addSkill(SKILL_MACE.getSkill());
				npc.addSkill(SKILL_AVALANCHE.getSkill());
				npc.addSkill(SKILL_BOMB.getSkill());
				break;
			}
		}
		
		super.onSpawn(npc);
	}
	
	/**
	 * Handles the logic when an {@code Npc} receives an attack.<br>
	 * This method triggers skill management after a successful hit.<br>
	 * It ensures that skills are only managed if the NPC is not currently casting.
	 * @param npc The {@code Npc} receiving the damage.
	 * @param attacker The {@code Player} who performed the attack.
	 * @param damage The amount of damage dealt to the NPC.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 * @param skill The {@code Skill} used to perform the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		if (npc.isCastingNow() || npc.isCoreAIDisabled())
		{
			super.onAttack(npc, attacker, damage, isSummon, skill);
			return;
		}
		
		super.onAttack(npc, attacker, damage, isSummon, skill);
		
		Creature target = npc.asAttackable().getMostHated();
		if (target == null)
		{
			target = attacker;
		}
		
		manageSkills(npc, target);
	}
	
	/**
	 * This method is called when a spell cast by an {@code Npc} on a {@code Player} has finished.<br>
	 * It starts a quest timer to manage the boss skills.<br>
	 * It then calls the superclass implementation of {@code onSpellFinished}.
	 * @param npc The {@code Npc} that cast the spell.
	 * @param player The {@code Player} who was targeted by the spell.
	 * @param skill The {@code Skill} that was just completed.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		startQuestTimer(EVENT_MANAGE_SKILLS, 1000, npc, null);
		super.onSpellFinished(npc, player, skill);
	}
	
	/**
	 * Handles specific events for the boss AI.<br>
	 * This method checks if the {@code event} is {@code EVENT_MANAGE_SKILLS}.<br>
	 * If valid, it triggers skill management based on the most hated target.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance triggering the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return The result of the superclass {@code onEvent} method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals(EVENT_MANAGE_SKILLS) && (npc != null) && !npc.isDead())
		{
			final Creature target = npc.asAttackable().getMostHated();
			if (target != null)
			{
				manageSkills(npc, target);
			}
		}
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles the logic for choosing and casting skills based on the NPC type.<br>
	 * This method checks if the {@code Npc} is available to cast a skill.<br>
	 * It selects a random skill from specific sets assigned to different boss IDs.<br>
	 * If conditions are met, it sets the target and executes the chosen skill.
	 * @param npc The {@code Npc} performing the action.
	 * @param target The {@code Creature} being targeted by the NPC.
	 */
	private void manageSkills(Npc npc, Creature target)
	{
		if (npc.isCastingNow() || npc.isCoreAIDisabled())
		{
			return;
		}
		
		final int npcId = npc.getId();
		final int rand = getRandom(100);
		SkillHolder chosen = null;
		
		switch (npcId)
		{
			case MONIK_ID:
			{
				// Monik: Vicious Strike 30% | Knockback 40% | Bomb 30%.
				if (rand < 30)
				{
					chosen = SKILL_VICIOUS;
				}
				else if (rand < 70)
				{
					chosen = SKILL_KNOCKBACK;
				}
				else
				{
					chosen = SKILL_BOMB;
				}
				break;
			}
			case LORENCI_ID:
			{
				// Lorenci: Knockback 40% | Mace Attack 35% | Bomb 25%.
				if (rand < 40)
				{
					chosen = SKILL_KNOCKBACK;
				}
				else if (rand < 75)
				{
					chosen = SKILL_MACE;
				}
				else
				{
					chosen = SKILL_BOMB;
				}
				break;
			}
			case MARIK_ID:
			case EMILY_ID:
			{
				// Marik / Emily: Knockback 50% | Bomb 50%.
				chosen = (rand < 50) ? SKILL_KNOCKBACK : SKILL_BOMB;
				break;
			}
			case LUCIANO_ID:
			{
				// Mafia Leader Luciano: Avalanche 20% | Knockback 35% | Mace Attack 30% | Bomb 15%
				if (rand < 20)
				{
					chosen = SKILL_AVALANCHE;
				}
				else if (rand < 55)
				{
					chosen = SKILL_KNOCKBACK;
				}
				else if (rand < 85)
				{
					chosen = SKILL_MACE;
				}
				else
				{
					chosen = SKILL_BOMB;
				}
				break;
			}
		}
		
		if ((chosen != null) && SkillCaster.checkUseConditions(npc, chosen.getSkill()))
		{
			npc.setTarget(target);
			npc.doCast(chosen.getSkill());
		}
	}
	
	/**
	 * This is the entry point for the {@code MafiaSecretBossAI} class.<br>
	 * It initializes a new instance of the boss AI script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new MafiaSecretBossAI();
	}
}
