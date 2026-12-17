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
package instances.DreamDungeon.GustavsManor;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Represents the wood horse NPC within the Gustavs Manor instance.<br>
 * This class handles the specific behaviors and interactions for this entity.
 * @author Index
 */
public class WoodHorse extends Script
{
	private static final int WOOD_HORSE_NPC_ID = 18673;
	
	/**
	 * Private constructor for the {@code WoodHorse} class.<br>
	 * This constructor initializes the NPC script and registers its first talk ID.<br>
	 * It prevents other classes from creating new instances of this class.
	 */
	private WoodHorse()
	{
		addFirstTalkId(WOOD_HORSE_NPC_ID);
	}
	
	/**
	 * Handles the logic when a {@code Player} talks to this {@code Npc} for the first time.<br>
	 * It checks if the interaction occurs within the correct instance zone.<br>
	 * If the conditions are met, it updates the instance status to start the boss fight.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return The result of the base {@code onFirstTalk} method.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance instance = ((player == null) || (npc == null)) ? null : player.getInstanceWorld();
		if ((instance == null) || (instance.getTemplateId() != GustavsManor.INSTANCE_ID))
		{
			return super.onFirstTalk(npc, player);
		}
		
		if (instance.getStatus() == GustavsManor.TALK_WITH_HORSIE_IN_MANOR)
		{
			instance.setStatus(GustavsManor.BOSS_FIGHT);
		}
		
		return super.onFirstTalk(npc, player);
	}
	
	/**
	 * This is the entry point for the {@code WoodHorse} class.<br>
	 * It initializes a new instance of the {@code WoodHorse} object.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new WoodHorse();
	}
}
