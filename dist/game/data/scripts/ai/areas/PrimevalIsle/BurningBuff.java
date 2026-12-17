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
package ai.areas.PrimevalIsle;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the logic for applying a burning effect to entities.<br>
 * It manages how the {@code BurningBuff} interacts with players and NPCs in the Primeval Isle area.
 * @author petryxa
 */
public class BurningBuff extends Script
{
	// NPC
	private static final int TYRANNOSAURUS = 21978;
	
	// Skill
	private static final SkillHolder BURNING = new SkillHolder(48054, 1);
	
	/**
	 * Private constructor for the {@code BurningBuff} class.<br>
	 * It initializes the script by registering the required attack ID.
	 */
	private BurningBuff()
	{
		addAttackId(TYRANNOSAURUS);
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks if the {@code Player} has the burning effect.<br>
	 * If they do not, it applies the burning effect to them.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt by the attack.
	 * @param isSummon Indicates if the attacker is a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		if (!attacker.isAffectedBySkill(BURNING))
		{
			BURNING.getSkill().applyEffects(attacker, attacker);
		}
	}
	
	/**
	 * This is the entry point for the {@code BurningBuff} class.<br>
	 * It initializes a new instance of the script to start execution.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new BurningBuff();
	}
}
