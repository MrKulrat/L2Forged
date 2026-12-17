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
package ai.areas.LairOfAntharas;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the artificial intelligence behavior for the NPC {@code Pytan}.<br>
 * It handles the specific actions and logic for this entity within the Lair of Antharas area.
 * @author QuangNguyen
 */
public class Pytan extends Script
{
	// NPCs
	private static final int PYTAN = 20761;
	private static final int KNORIKS = 20405;
	
	/**
	 * Private constructor for the {@code Pytan} class.<br>
	 * This constructor registers the NPC ID for {@code PYTAN}.
	 */
	private Pytan()
	{
		addKillId(PYTAN);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles special logic for spawning new entities.<br>
	 * It determines the correct attacker based on whether a summon was used.
	 * @param npc The {@code Npc} that was just defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (getRandom(100) < 5)
		{
			final Npc spawnBanshee = addSpawn(KNORIKS, npc, false, 300000);
			final Playable attacker = isSummon ? killer.getServitors().values().stream().findFirst().orElse(killer.getPet()) : killer;
			addAttackPlayerDesire(spawnBanshee, attacker);
			npc.deleteMe();
		}
	}
	
	/**
	 * This is the entry point for the {@code Pytan} class.<br>
	 * It initializes a new instance of the {@code Pytan} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Pytan();
	}
}
