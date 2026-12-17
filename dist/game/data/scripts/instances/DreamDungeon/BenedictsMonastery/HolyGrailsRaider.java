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
package instances.DreamDungeon.BenedictsMonastery;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles the logic for the {@code HolyGrailsRaider} NPC within the Benedicts Monastery instance.<br>
 * This script manages specific interactions and behaviors for this entity during gameplay.
 * @author Index
 */
public class HolyGrailsRaider extends Script
{
	private static final int HOLY_GRAILS_RIDER = 34313;
	
	/**
	 * This is a private constructor for the {@code HolyGrailsRaider} class.<br>
	 * It initializes the script by registering the first talk ID.<br>
	 * The registered ID is {@code 34313}.
	 */
	private HolyGrailsRaider()
	{
		addFirstTalkId(HOLY_GRAILS_RIDER);
	}
	
	/**
	 * Handles the logic when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method updates the instance status based on current progress.<br>
	 * It ensures the interaction only happens within the correct instance zone.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return The result of the base {@code onFirstTalk} method.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance instance = ((player == null) || (npc == null)) ? null : player.getInstanceWorld();
		if ((instance == null) || (instance.getTemplateId() != BenedictsMonastery.INSTANCE_ID))
		{
			return super.onFirstTalk(npc, player);
		}
		
		switch (instance.getStatus())
		{
			case BenedictsMonastery.TALK_WITH_HOLY_GRAILS_RAIDER_NPC_ON_START:
			{
				instance.setStatus(BenedictsMonastery.KILL_FOUR_DREAM_WATCHERS_INSIDE);
				break;
			}
			case BenedictsMonastery.TALK_WITH_HOLY_GRAILS_RAIDER_NPC_TO_OPEN_DOORS:
			{
				instance.setStatus(BenedictsMonastery.TALK_WITH_HOLY_GRAIL_BEFORE_BOSS);
				break;
			}
			case BenedictsMonastery.FINISH_INSTANCE:
			{
				instance.destroy();
				break;
			}
		}
		
		return super.onFirstTalk(npc, player);
	}
	
	/**
	 * This is the entry point for the {@code HolyGrailsRaider} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new HolyGrailsRaider();
	}
}
