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

import org.l2jmobius.gameserver.ai.Intention;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Monsters with the AttackLowLevel parameter look around while they fight and turn on characters far below their level.<br>
 * Every 7 seconds of combat, a player within 300 range who is more than 15 levels lower becomes their only target.
 * @author Mobius
 */
public class AttackLowLevelMonsters extends Script
{
	private static final int[] NPCS =
	{
		20621, // Death Wave
		20623, // Plando
		20627, // Maluk Lord
		20812, // Shooter of Despair
		20815, // Hallate's Hound
		20817, // Corrupted Sage
		20821, // Erin Ediunce
		20826, // Platinum Tribe Archer
		20828, // Platinum Tribe Shaman
		20830, // Guardian Angel
		20985, // Bound Shooter
		21066, // Platinum Tribe Guardian Shaman
		21067, // Guardian Archangel
		21070, // Sealed Archangel
		21085, // Bloody Sniper
		21086, // Drake Scout
		21088, // Drake Chief
		21090, // Maluk Guardian
	};
	private static final String TIMER = "LOOK_AROUND";
	
	private AttackLowLevelMonsters()
	{
		addAttackId(NPCS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!event.equals(TIMER) || (npc == null) || npc.isDead())
		{
			return null;
		}
		
		final Intention intention = npc.getAI().getIntention();
		if ((intention != Intention.ATTACK) && (intention != Intention.CAST))
		{
			return null;
		}
		
		for (Player nearby : World.getVisibleObjectsInRange(npc, Player.class, 300))
		{
			if (!nearby.isDead() && ((nearby.getLevel() + 15) < npc.getLevel()))
			{
				npc.asAttackable().clearAggroList();
				addAttackPlayerDesire(npc, nearby, 700);
				break;
			}
		}
		
		startQuestTimer(TIMER, 7000, npc, null);
		return null;
	}
	
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if (getQuestTimer(TIMER, npc, null) == null)
		{
			startQuestTimer(TIMER, 7000, npc, null);
		}
	}
	
	public static void main(String[] args)
	{
		new AttackLowLevelMonsters();
	}
}
