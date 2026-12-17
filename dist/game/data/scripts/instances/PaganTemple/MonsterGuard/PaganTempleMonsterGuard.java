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
package instances.PaganTemple.MonsterGuard;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.LocationUtil;

import instances.PaganTemple.PaganTempleManager;

/**
 * Handles the logic for monster guards within the {@code PaganTemple} instance.<br>
 * This script manages how these entities behave and interact with players.
 * @author Index
 */
public class PaganTempleMonsterGuard extends Script
{
	private static final int TRIOL_PRIEST = 22651;
	private static final int TRIOL_HIGH_PRIEST = 22656;
	
	private static final int TRIOL_PRIEST_GUARD_01 = 22657;
	private static final int TRIOL_PRIEST_GUARD_WARRIOR_02 = 22658;
	
	private static final int ANDREAS_PRAETORIAN_01 = 29215;
	private static final int ANDREAS_PRAETORIAN_02 = 29216;
	private static final int ANDREAS_PRAETORIAN_03 = 29226;
	
	/**
	 * Initializes the monster guard script.<br>
	 * This constructor registers specific attack and kill IDs for the instance.
	 */
	public PaganTempleMonsterGuard()
	{
		addAttackId(TRIOL_PRIEST);
		addAttackId(TRIOL_HIGH_PRIEST);
		addKillId(TRIOL_PRIEST, TRIOL_HIGH_PRIEST);
		addKillId(ANDREAS_PRAETORIAN_01, ANDREAS_PRAETORIAN_02, ANDREAS_PRAETORIAN_03);
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method spawns additional guards if the {@code Npc} health falls below 80%.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack comes from a summoned unit.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		if (!npc.isDead() && (npc.getCurrentHpPercent() <= 80) && !npc.getVariables().getBoolean("GUARD_SPAWNED", false))
		{
			final List<Player> aggroPlayers = new ArrayList<>(0);
			for (Creature creature : npc.asMonster().getAggroList().keySet())
			{
				final Player player = creature.asPlayer();
				if ((player != null) && !aggroPlayers.contains(player))
				{
					aggroPlayers.add(player);
				}
			}
			
			npc.getVariables().set("GUARD_SPAWNED", true);
			final int npcX = npc.getX();
			final int npcY = npc.getY();
			final int npcZ = npc.getZ();
			final int npcInstanceId = npc.getInstanceId();
			
			for (int index = 0; index < 3; index++)
			{
				final Npc guard = addSpawn(npc, TRIOL_PRIEST_GUARD_01, npcX/* + (Rnd.nextBoolean() ? Rnd.get(20, 50) : Rnd.get(-50, -20)) */, npcY/* + (Rnd.nextBoolean() ? Rnd.get(20, 50) : Rnd.get(-50, -20)) */, npcZ, LocationUtil.calculateHeadingFrom(npcX, npcY), true, 0L, false, npcInstanceId);
				
				// npc.addSummonedNpc(guard);
				addAttackPlayerDesire(guard, aggroPlayers.get(Rnd.get(aggroPlayers.size())));
			}
			
			for (int index = 0; index < 2; index++)
			{
				final Npc guard = addSpawn(npc, TRIOL_PRIEST_GUARD_WARRIOR_02, npcX/* + (Rnd.nextBoolean() ? Rnd.get(20, 50) : Rnd.get(-50, -20)) */, npcY/* + (Rnd.nextBoolean() ? Rnd.get(20, 50) : Rnd.get(-50, -20)) */, npcZ, LocationUtil.calculateHeadingFrom(npcX, npcY), true, 0L, false, npcInstanceId);
				
				// npc.addSummonedNpc(guard);
				addAttackPlayerDesire(guard, aggroPlayers.get(Rnd.get(aggroPlayers.size())));
			}
		}
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method manages specific spawn behaviors for the Pagan Temple instance.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summoned entity.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance world = (killer == null) || (npc == null) ? null : killer.getInstanceWorld();
		if ((npc == null) || (world == null) || (world.getTemplateId() != PaganTempleManager.INSTANCE_TEMPLATE_ID))
		{
			return;
		}
		
		final int npcId = npc.getId();
		switch (npcId)
		{
			case TRIOL_PRIEST:
			case TRIOL_HIGH_PRIEST:
			{
				for (Npc guard : npc.getSummonedNpcs())
				{
					guard.deleteMe();
				}
				break;
			}
			case ANDREAS_PRAETORIAN_01:
			case ANDREAS_PRAETORIAN_02:
			case ANDREAS_PRAETORIAN_03:
			{
				for (int index = 1; index <= 10; index++)
				{
					if (world.getNpcsOfGroup("TRIOLS_REVALATION_" + index).isEmpty())
					{
						final Npc triolRevalation = PaganTempleManager.spawnNpcGroup(world, "TRIOLS_REVALATION_" + index, false, true);
						if (triolRevalation != null)
						{
							triolRevalation.setScriptValue(index);
							break;
						}
					}
				}
				break;
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code PaganTempleMonsterGuard} class.<br>
	 * It initializes a new instance of the script to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new PaganTempleMonsterGuard();
	}
}
