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
package ai.areas.HotSprings;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles Snowy Hot Springs event ambush spawns (Baths Dwarf Ranger 23360).
 * @author L2jMobius
 */
public class SnowyHotSprings extends Script
{
	private static final int[] BATHS_MONSTERS =
	{
		23340, // Baths Rampike
		23341, // Baths Lacerator
		23342, // Baths Centaur Archer
		23343, // Baths Nepenthes
		23344, // Baths Dwarf Commander
		23345, // Baths Dwarf Fighter
	};
	private static final int BATHS_DWARF_RANGER = 23360;
	
	private SnowyHotSprings()
	{
		addKillId(BATHS_MONSTERS);
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if ((killer != null) && (Rnd.get(100) < 8))
		{
			final Npc ranger = addSpawn(BATHS_DWARF_RANGER, npc.getX() + Rnd.get(-100, 100), npc.getY() + Rnd.get(-100, 100), npc.getZ(), 0, false, 180000);
			if (ranger != null)
			{
				addAttackPlayerDesire(ranger, killer);
			}
		}
	}
	
	public static void main(String[] args)
	{
		new SnowyHotSprings();
	}
}
