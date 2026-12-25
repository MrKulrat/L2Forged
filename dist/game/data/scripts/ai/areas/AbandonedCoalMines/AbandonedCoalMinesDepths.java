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
package ai.areas.AbandonedCoalMines;

import java.util.Set;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * Handles Abandoned Coal Mines' Depths gatekeepers (Bronn 34706, Mardin 34707), Artisan's Special Energy buff, and mineral/Redscrew mechanics.
 * @author L2jMobius
 */
public class AbandonedCoalMinesDepths extends Script
{
	private static final int BRONN = 34706;
	private static final int MARDIN = 34707;
	private static final int SEALED_MINERAL_1 = 34701;
	private static final int SEALED_MINERAL_2 = 34702;
	private static final int REDSCREW_1 = 19795;
	private static final int REDSCREW_2 = 19796;
	private static final int GOLDEN_KING = 23399;
	private static final int MINING_GOLEM = 23400;
	
	private static final Set<Integer> COAL_MINES_MONSTERS = Set.of(
		23361, 23362, 23363, 23364, 23365, 23366, // Inner Area: Black Hammer
		23367, 23368, 23369, 23370, 23371 // Entrance: Golems
	);
	
	private static final SkillHolder ARTISANS_SPECIAL_ENERGY = new SkillHolder(49804, 2);
	private static final int BUFF_GRANT_CHANCE = 5; // % chance on kill to grant Artisan's Special Energy
	private static final int BUFF_SPAWN_CHANCE = 5; // % chance on kill while buff is active to spawn reward mob
	private static final int GOLDEN_KING_SHARE = 25; // % of buff spawns that are Golden King (rest Mining Golem)
	
	private static final Location DEPTHS_LOC = new Location(148866, -175827, -1520);
	private static final Location ENTRANCE_LOC = new Location(141715, -177212, -1536);
	
	private AbandonedCoalMinesDepths()
	{
		addStartNpc(BRONN, MARDIN);
		addFirstTalkId(BRONN, MARDIN);
		addTalkId(BRONN, MARDIN);
		addAttackId(SEALED_MINERAL_1, SEALED_MINERAL_2);
		addKillId(REDSCREW_1, REDSCREW_2);
		addKillId(COAL_MINES_MONSTERS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ((player == null) || (npc == null))
		{
			return null;
		}
		
		switch (event)
		{
			case "depths":
			{
				if (player.getLevel() < 85)
				{
					return npc.getId() + "-nolvl.htm";
				}
				player.teleToLocation(DEPTHS_LOC);
				return null;
			}
			case "entrance":
			{
				player.teleToLocation(ENTRANCE_LOC);
				return null;
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".htm";
	}
	
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final int id = npc.getId();
		if (((id == SEALED_MINERAL_1) || (id == SEALED_MINERAL_2)) && !npc.isScriptValue(1) && (Rnd.get(100) < 25))
		{
			npc.setScriptValue(1);
			final int spawnId = (Rnd.get(100) < 35) ? MINING_GOLEM : REDSCREW_1;
			final Npc mob = addSpawn(spawnId, npc.getX() + Rnd.get(-90, 90), npc.getY() + Rnd.get(-90, 90), npc.getZ(), 0, false, 180000);
			if ((mob != null) && (attacker != null))
			{
				addAttackPlayerDesire(mob, attacker);
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (killer == null)
		{
			return;
		}
		
		final int id = npc.getId();
		if (((id == REDSCREW_1) || (id == REDSCREW_2)) && (Rnd.get(100) < 15))
		{
			final Npc boss = addSpawn(GOLDEN_KING, npc.getX(), npc.getY(), npc.getZ(), 0, false, 300000);
			if (boss != null)
			{
				addAttackPlayerDesire(boss, killer);
			}
			return;
		}
		
		if (COAL_MINES_MONSTERS.contains(id))
		{
			if (!killer.isAffectedBySkill(ARTISANS_SPECIAL_ENERGY.getSkillId()))
			{
				if (Rnd.get(100) < BUFF_GRANT_CHANCE)
				{
					ARTISANS_SPECIAL_ENERGY.getSkill().applyEffects(killer, killer);
				}
			}
			else if (Rnd.get(100) < BUFF_SPAWN_CHANCE)
			{
				final int spawnId = (Rnd.get(100) < GOLDEN_KING_SHARE) ? GOLDEN_KING : MINING_GOLEM;
				final Npc rewardMob = addSpawn(spawnId, npc.getX() + Rnd.get(-90, 90), npc.getY() + Rnd.get(-90, 90), npc.getZ(), 0, false, 300000);
				if (rewardMob != null)
				{
					addAttackPlayerDesire(rewardMob, killer);
				}
			}
		}
	}
	
	public static void main(String[] args)
	{
		new AbandonedCoalMinesDepths();
	}
}
