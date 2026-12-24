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
package ai.areas.CrumaTower.Sloot;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles teleportation between Cruma Tower 3rd Floor and Cruma Tower Depths via Sloot (34710).
 * @author L2jMobius
 */
public class Sloot extends Script
{
	private static final int SLOOT = 34710;
	
	private static final Location DEPTHS_LOC = new Location(17785, 110602, -14984);
	private static final Location FLOOR_3_LOC = new Location(17726, 114838, -11696);
	
	private Sloot()
	{
		addStartNpc(SLOOT);
		addFirstTalkId(SLOOT);
		addTalkId(SLOOT);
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
				if (player.getLevel() < 90)
				{
					return "34710-nolvl.htm";
				}
				player.teleToLocation(DEPTHS_LOC);
				return null;
			}
			case "floor3":
			{
				player.teleToLocation(FLOOR_3_LOC);
				return null;
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "34710.htm";
	}
	
	public static void main(String[] args)
	{
		new Sloot();
	}
}
