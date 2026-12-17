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
package ai.areas.UndergroundLabyrinth;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the AI behavior for monsters within the {@code UndergroundLabyrinth} area.<br>
 * It extends {@code Script} to define specific actions and logic for these entities.
 * @author Mobius
 * @URL https://l2central.info/essence/articles/1440.html?lang=en
 */
public class UndergroundLabyrinthMonsters extends Script
{
	// NPCs
	private static final int[] MONSTERS =
	{
		22541, // Labyrinth Executioner
		22542, // Lost Watchman
		22543, // Labyrinth Leader
		22544, // Herald of Purification
	};
	
	// Item
	private static final int MARK_OF_REPENTANCE = 97783;
	
	/**
	 * Initializes the monster IDs for this script.<br>
	 * It registers the specific {@code MONSTERS} array to the system.
	 */
	private UndergroundLabyrinthMonsters()
	{
		addKillId(MONSTERS);
	}
	
	/**
	 * This method handles the logic triggered when an {@code Npc} is killed.<br>
	 * It rewards the {@code Player} who dealt the killing blow.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who killed the entity.
	 * @param isSummon Indicates if the kill was from a summoned unit.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		giveItems(killer.asPlayer(), MARK_OF_REPENTANCE, 1);
	}
	
	/**
	 * This is the entry point for the {@code UndergroundLabyrinthMonsters} class.<br>
	 * It initializes a new instance of the script to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new UndergroundLabyrinthMonsters();
	}
}
