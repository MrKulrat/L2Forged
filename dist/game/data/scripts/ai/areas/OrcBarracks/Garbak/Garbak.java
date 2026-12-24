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
package ai.areas.OrcBarracks.Garbak;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Manages Garbak (34709) teleports and Summon Totem (17094) reinforcement spawns in Elite Orc Barracks.
 * @author L2jMobius
 */
public class Garbak extends Script
{
	private static final int GARBAK = 34709;
	private static final int SUMMON_TOTEM = 17094;
	private static final int REINFORCEMENT_SOLDIER = 23428;
	
	private static final Location OUTER_LOC = new Location(-94296, 109758, -3576);
	private static final Location INNER_LOC = new Location(-93255, 109021, -3696);
	
	private Garbak()
	{
		addStartNpc(GARBAK);
		addFirstTalkId(GARBAK);
		addTalkId(GARBAK);
		addAttackId(SUMMON_TOTEM);
		addKillId(SUMMON_TOTEM);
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
			case "inner":
			{
				if (player.getLevel() < 92)
				{
					return "34709-nolvl.htm";
				}
				player.teleToLocation(INNER_LOC);
				return null;
			}
			case "outer":
			{
				player.teleToLocation(OUTER_LOC);
				return null;
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "34709.htm";
	}
	
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if ((npc.getId() == SUMMON_TOTEM) && !npc.isScriptValue(1) && (Rnd.get(100) < 35))
		{
			npc.setScriptValue(1);
			for (int i = 0; i < 2; i++)
			{
				final Npc spawn = addSpawn(REINFORCEMENT_SOLDIER, npc.getX() + Rnd.get(-120, 120), npc.getY() + Rnd.get(-120, 120), npc.getZ(), 0, false, 180000);
				if ((spawn != null) && (attacker != null))
				{
					addAttackPlayerDesire(spawn, attacker);
				}
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.getId() == SUMMON_TOTEM)
		{
			npc.setScriptValue(0);
		}
	}
	
	public static void main(String[] args)
	{
		new Garbak();
	}
}
