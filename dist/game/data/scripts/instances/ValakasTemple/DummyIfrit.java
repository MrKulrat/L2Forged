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
package instances.ValakasTemple;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the behavior for a dummy {@code Ifrit} NPC within the Valakas Temple instance.<br>
 * It manages specific interactions and logic for this entity as part of the instance script.
 * @author Index
 */
public class DummyIfrit extends Script
{
	private static final int DUMMY_IFRIT_NPC_ID = 25966;
	// private static final int BLAZING_DRAGON_NPC_ID = 25967;
	
	/**
	 * Initializes the {@code DummyIfrit} script.<br>
	 * Registers the required spawn and attack IDs for this NPC.
	 */
	private DummyIfrit()
	{
		addSpawnId(DUMMY_IFRIT_NPC_ID);
		addAttackId(DUMMY_IFRIT_NPC_ID);
	}
	
	/**
	 * Handles specific events for the {@code DummyIfrit} NPC.<br>
	 * This method checks the current instance status and updates timers or gates.<br>
	 * It ensures logic only runs within the correct instance zone.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} object involved in the event.
	 * @param player The {@code Player} object interacting with the NPC.
	 * @return A {@code String} result or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world == null) || (world.getTemplateId() != ValakasTemple.VALAKAS_TEMPLE_INSTANCE_ID))
		{
			return null;
		}
		
		if (world.getStatus() == ValakasTemple.GOTO_DUMMY_IFRIT)
		{
			if ((World.getFirstVisibleObjectInRange(npc, Player.class, 400) == null))
			{
				startQuestTimer("CHECK_STATUS", 2_000, npc, null);
			}
			else
			{
				world.setStatus(ValakasTemple.OPEN_GATE_TIMER);
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It checks if the NPC is in the correct instance world.<br>
	 * It sets the movement and immortality status of the NPC based on the current world state.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world == null) || (world.getTemplateId() != ValakasTemple.VALAKAS_TEMPLE_INSTANCE_ID))
		{
			return;
		}
		
		if (world.getStatus() == ValakasTemple.GOTO_DUMMY_IFRIT)
		{
			npc.setImmobilized(true);
			startQuestTimer("CHECK_STATUS", 10_000, npc, null);
		}
		else
		{
			npc.setImmobilized(false);
			npc.setUndying(true);
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks if the NPC should spawn a dragon based on its health.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt to the NPC.
	 * @param isSummon Whether the attack was initiated by a summon.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world == null) || (world.getTemplateId() != ValakasTemple.VALAKAS_TEMPLE_INSTANCE_ID))
		{
			return;
		}
		
		if (npc.isUndying() && (npc.getCurrentHpPercent() <= 50))
		{
			npc.setUndying(false);
			if (getRandom(100) < 15)
			{
				final Npc blazzingDragon = world.spawnGroup("blazzing_dragon").get(0);
				blazzingDragon.addAttackerToAttackByList(attacker);
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code DummyIfrit} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new DummyIfrit();
	}
}
