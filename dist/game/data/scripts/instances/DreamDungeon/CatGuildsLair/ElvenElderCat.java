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
package instances.DreamDungeon.CatGuildsLair;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the script logic for the {@code ElvenElderCat} NPC.<br>
 * It defines the interactions and behaviors for this specific entity within the Cat Guilds Lair instance.
 * @author Index
 */
public class ElvenElderCat extends Script
{
	private static final List<Integer> INSTANCE_IDS = new ArrayList<>(List.of(221, 222, 223, 224));
	public static final int ELVEN_ELDER_CAT = 18677;
	
	/**
	 * Private constructor for the {@code ElvenElderCat} class.<br>
	 * This constructor initializes the script and registers the first talk ID.
	 */
	private ElvenElderCat()
	{
		addFirstTalkId(ELVEN_ELDER_CAT);
	}
	
	/**
	 * Handles the logic when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method checks if the current instance is valid and updates its status.<br>
	 * It transitions the state to {@code BOSS_FIGHT} if the player meets specific conditions.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return The result of the base {@code onFirstTalk} method call.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance instance = ((player == null) || (npc == null)) ? null : player.getInstanceWorld();
		if ((instance == null) || !INSTANCE_IDS.contains(instance.getTemplateId()))
		{
			return super.onFirstTalk(npc, player);
		}
		
		if (instance.getStatus() == CatGuildsLair.TALK_WITH_ELVEN_ELDER_CAT)
		{
			instance.setStatus(CatGuildsLair.BOSS_FIGHT);
		}
		
		return super.onFirstTalk(npc, player);
	}
	
	/**
	 * This is the entry point for the {@code ElvenElderCat} class.<br>
	 * It initializes a new instance of the {@code ElvenElderCat} object.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new ElvenElderCat();
	}
}
