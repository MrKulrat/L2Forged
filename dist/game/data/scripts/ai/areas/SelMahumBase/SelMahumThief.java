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
package ai.areas.SelMahumBase;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Defines the AI behavior for the thief NPC in the SelMahumBase area.<br>
 * This {@code Script} handles specific actions and logic for this entity type.
 * @author petryxa
 */
public class SelMahumThief extends Script
{
	// NPCs
	private static final int THIEF = 22241; // Sel Mahum Thief
	private static final Set<Integer> MONSTERS = new HashSet<>();
	static
	{
		MONSTERS.add(22239);
		MONSTERS.add(22238);
		MONSTERS.add(22240);
		MONSTERS.add(22237);
		MONSTERS.add(22254);
	}
	
	// Misc
	private static final long DESPAWN_TIME = 5 * 60 * 1000; // 5 min
	
	/**
	 * Private constructor for the {@code SelMahumThief} class.<br>
	 * This constructor initializes the script by registering monster IDs.<br>
	 * It ensures that the {@code MONSTERS} set is correctly loaded.
	 */
	private SelMahumThief()
	{
		addKillId(MONSTERS);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the logic for spawning a new thief based on a random chance.
	 * @param npc The {@code Npc} that was just defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (getRandom(100) < 20)
		{
			final Npc spawn = addSpawn(THIEF, npc.getLocation(), false, DESPAWN_TIME);
			addAttackPlayerDesire(spawn, killer);
		}
	}
	
	/**
	 * This is the entry point for the {@code SelMahumThief} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new SelMahumThief();
	}
}
