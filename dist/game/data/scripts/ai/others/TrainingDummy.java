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
package ai.others;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Represents a non-player character used for player training.<br>
 * This {@code TrainingDummy} allows players to practice combat skills against a stationary target.
 * @author Mobius
 */
public class TrainingDummy extends Script
{
	// NPCs
	private static final int[] TRAINING_DUMMIES =
	{
		22183,
		22324,
		23130
	};
	
	/**
	 * Private constructor for the {@code TrainingDummy} class.<br>
	 * This constructor registers the spawn ID for the dummy entity.
	 */
	private TrainingDummy()
	{
		addSpawnId(TRAINING_DUMMIES);
	}
	
	/**
	 * This method is called when a new {@code Npc} enters the world.<br>
	 * It disables the core AI for the entity.<br>
	 * It also sets the entity to an immobilized state.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		npc.disableCoreAI(true);
		npc.setImmobilized(true);
	}
	
	/**
	 * This is the entry point for the {@code TrainingDummy} class.<br>
	 * It initializes a new instance of the {@code TrainingDummy}.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new TrainingDummy();
	}
}
