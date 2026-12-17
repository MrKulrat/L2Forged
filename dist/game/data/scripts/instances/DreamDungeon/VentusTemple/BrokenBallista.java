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
package instances.DreamDungeon.VentusTemple;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class defines the behavior for a broken ballista object within the Ventus Temple instance.<br>
 * It handles specific interactions and logic triggered by players when they encounter this entity.
 * @author Index
 */
public class BrokenBallista extends Script
{
	private static final int BROKEN_BALLISTA_NPC_ID = 18675;
	
	/**
	 * This is a private constructor for the {@code BrokenBallista} class.<br>
	 * It initializes the required spawn and talk IDs.<br>
	 * This method should not be called directly from outside this class.
	 */
	private BrokenBallista()
	{
		addSpawnId(BROKEN_BALLISTA_NPC_ID);
		addFirstTalkId(BROKEN_BALLISTA_NPC_ID);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It checks if the NPC is in the correct instance zone.<br>
	 * If the zone status is set to shoot, it enables a random animation for the NPC.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc == null ? null : npc.getInstanceWorld();
		if ((instance == null) || (instance.getTemplateId() != VentusTemple.INSTANCE_ID))
		{
			return;
		}
		
		if ((instance.getStatus() == VentusTemple.SHOOT_FROM_BALLISTA) && (npc != null))
		{
			npc.setRandomAnimation(true);
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method checks if the current instance is in the correct state.<br>
	 * It transitions the instance status and updates targetable states if conditions are met.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} who initiated the interaction.
	 * @return The result of the {@code super.onFirstTalk(npc, player)} call.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if ((player == null) || (npc == null))
		{
			return super.onFirstTalk(npc, player);
		}
		
		final Instance instance = player.getInstanceWorld();
		if ((instance == null) || (instance.getTemplateId() != VentusTemple.INSTANCE_ID))
		{
			return super.onFirstTalk(npc, player);
		}
		
		if (instance.getStatus() == VentusTemple.SHOOT_FROM_BALLISTA)
		{
			instance.setStatus(VentusTemple.BOSS_FIGHT);
			npc.setTargetable(false);
			player.setTarget(null);
		}
		
		return super.onFirstTalk(npc, player);
	}
	
	/**
	 * This is the entry point for the {@code BrokenBallista} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new BrokenBallista();
	}
}
