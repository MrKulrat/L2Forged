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
package ai.others.OrcFortress;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles the AI behavior for runner orcs within the Orc Fortress.<br>
 * This script manages how these specific creatures interact with players and other entities.
 * @author Serenitty
 */
public class RunnersOrcs extends Script
{
	// NPCs
	private static final Set<Integer> ORC_GUARDS = new HashSet<>();
	static
	{
		ORC_GUARDS.add(22175);
		ORC_GUARDS.add(22176);
		ORC_GUARDS.add(22177);
		ORC_GUARDS.add(22178);
		ORC_GUARDS.add(22179);
		ORC_GUARDS.add(22180);
		ORC_GUARDS.add(22181);
	}
	private static final Set<Integer> ORC_GUARDS_ALL = new HashSet<>();
	static
	{
		ORC_GUARDS_ALL.add(22164);
		ORC_GUARDS_ALL.add(22165);
		ORC_GUARDS_ALL.add(22166);
		ORC_GUARDS_ALL.add(22167);
		ORC_GUARDS_ALL.add(22168);
		ORC_GUARDS_ALL.add(22169);
		ORC_GUARDS_ALL.add(22170);
		ORC_GUARDS_ALL.add(22171);
		ORC_GUARDS_ALL.add(22172);
		ORC_GUARDS_ALL.add(22173);
		ORC_GUARDS_ALL.add(22174);
		ORC_GUARDS_ALL.add(22175);
		ORC_GUARDS_ALL.add(22176);
		ORC_GUARDS_ALL.add(22177);
		ORC_GUARDS_ALL.add(22178);
		ORC_GUARDS_ALL.add(22179);
		ORC_GUARDS_ALL.add(22180);
		ORC_GUARDS_ALL.add(22181);
	}
	private static final int ORC_FORTRESS_FLAG = 18397;
	
	/**
	 * Initializes the {@code RunnersOrcs} script.<br>
	 * This constructor registers all required NPC IDs for creature detection.
	 */
	public RunnersOrcs()
	{
		addSpawnId(ORC_GUARDS);
		addCreatureSeeId(ORC_GUARDS_ALL);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It searches for visible objects with the {@code ORC_FORTRESS_FLAG} ID.<br>
	 * If found, it makes the {@code Npc} run toward that object and attack it.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		World.forEachVisibleObject(npc, Npc.class, flag ->
		{
			if ((flag.getId() == ORC_FORTRESS_FLAG))
			{
				npc.setRunning();
				npc.asAttackable().addDamageHate(flag, 0, 999999);
				npc.getAI().setIntentionAttack(flag);
			}
		});
	}
	
	/**
	 * This method is called when an {@code Npc} sees a {@code Creature}.<br>
	 * It checks if the seen creature is a {@code Player}.<br>
	 * If true, it makes all nearby players visible to the {@code Npc}.<br>
	 * The {@code Npc} then starts running and targets those players.
	 * @param npc The {@code Npc} that spotted the target.
	 * @param creature The {@code Creature} that was seen.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (creature.isPlayer())
		{
			World.forEachVisibleObjectInRange(npc, Player.class, 800, players ->
			{
				npc.setRunning();
				npc.asAttackable().addDamageHate(players, 0, 999999);
				npc.getAI().setIntentionAttack(players);
			});
		}
	}
	
	/**
	 * This is the main entry point for the {@code RunnersOrcs} script.<br>
	 * It initializes a new instance of the {@code RunnersOrcs} class.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new RunnersOrcs();
	}
}
