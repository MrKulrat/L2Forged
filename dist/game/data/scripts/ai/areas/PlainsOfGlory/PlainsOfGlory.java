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
package ai.areas.PlainsOfGlory;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the artificial intelligence for the {@code PlainsOfGlory} area.<br>
 * It defines the behaviors and logic for NPCs within this specific zone.
 * @author QuangNguyen
 */
public class PlainsOfGlory extends Script
{
	// Monsters
	private static final int VANOR_SILENOS = 20681;
	private static final int VANOR_SILENOS_SOLDIER = 20682;
	private static final int VANOR_SILENOS_SCOUT = 20683;
	private static final int VANOR_SILENOS_WARRIOR = 20684;
	private static final int VANOR_SILENOS_SHAMAN = 20685;
	private static final int VANOR_SILENOS_CHIEFTAIN = 20686;
	private static final int VANOR = 24014;
	
	// Guard
	private static final int GUARD_OF_HONOR = 22102;
	
	/**
	 * Private constructor for the {@code PlainsOfGlory} class.<br>
	 * This constructor initializes the script and registers specific monster IDs.<br>
	 * It ensures that the {@code addKillId} method is called during instantiation.
	 */
	private PlainsOfGlory()
	{
		addKillId(VANOR_SILENOS, VANOR_SILENOS_SOLDIER, VANOR_SILENOS_SCOUT, VANOR_SILENOS_WARRIOR, VANOR_SILENOS_SHAMAN, VANOR_SILENOS_CHIEFTAIN, VANOR);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles special logic for spawning a new entity.<br>
	 * The action occurs based on a random chance.
	 * @param npc The {@code Npc} that was just defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon A boolean indicating if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (getRandom(100) < 10)
		{
			final Npc spawnBanshee = addSpawn(GUARD_OF_HONOR, npc, false, 300000);
			final Playable attacker = isSummon ? killer.getServitors().values().stream().findFirst().orElse(killer.getPet()) : killer;
			addAttackPlayerDesire(spawnBanshee, attacker);
			npc.deleteMe();
		}
	}
	
	/**
	 * This is the main entry point for the {@code PlainsOfGlory} class.<br>
	 * It initializes a new instance of the {@code PlainsOfGlory} object.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new PlainsOfGlory();
	}
}
