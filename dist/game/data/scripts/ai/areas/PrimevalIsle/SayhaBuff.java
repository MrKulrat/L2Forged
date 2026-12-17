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
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the buff logic for the NPC {@code Sayha} on Primeval Isle.<br>
 * It manages how players receive specific status effects from this entity.
 * @author petryxa
 */
public class SayhaBuff extends Script
{
	// NPCs
	private static final int[] MONSTERS =
	{
		21962, // Wild Strider
		21963, // Elroki
		21964, // Pachycephalosaurus
		21966, // Ornithomimus
		21968, // Ornithomimus
		21969, // Deinonychus
		21971, // Velociraptor
		21974, // Ornithomimus
		21976, // Deinonychus
		21978, // Tyrannosaurus
		22056, // Pachycephalosaurus
		22057, // Strider
		22058, // Ornithomimus
		22059, // Pterosaur
	};
	
	// Skill
	private static final SkillHolder BENEFACTION_OF_BLUE_HAWK = new SkillHolder(50123, 1);
	
	/**
	 * Initializes the {@code SayhaBuff} script.<br>
	 * This constructor registers the required monster IDs for the buff logic.
	 */
	private SayhaBuff()
	{
		addKillId(MONSTERS);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It checks if the {@code Player} has a specific buff.<br>
	 * If they do not have it, the buff is applied to them.
	 * @param npc The {@code Npc} that was killed.
	 * @param attacker The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the kill was from a summon.
	 */
	@Override
	public void onKill(Npc npc, Player attacker, boolean isSummon)
	{
		if (!attacker.isAffectedBySkill(BENEFACTION_OF_BLUE_HAWK))
		{
			BENEFACTION_OF_BLUE_HAWK.getSkill().applyEffects(attacker, attacker);
		}
	}
	
	/**
	 * This is the entry point for the {@code SayhaBuff} class.<br>
	 * It initializes a new instance of the script to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new SayhaBuff();
	}
}
