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
package ai.others.OlyBuffer;

import org.l2jmobius.gameserver.config.OlympiadConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

/**
 * This class handles the artificial intelligence for an Olympiad buffer.<br>
 * It manages how the NPC provides buffs to players during competition events.
 * @author St3eT, Mobius
 */
public class OlyBuffer extends Script
{
	// NPC
	private static final int OLYMPIAD_BUFFER = 36402;
	
	// Skills
	private static final SkillHolder[] ALLOWED_BUFFS =
	{
		new SkillHolder(1086, 2), // Haste - Atk. Spd. +33%.
		new SkillHolder(1085, 3), // Acumen - Casting Spd. +30%.
		new SkillHolder(1204, 2), // Wind Walk - Speed +33.
		new SkillHolder(1068, 3), // Might - P. Atk. +230.
		new SkillHolder(1040, 3), // Shield - P. Def. +300.
		new SkillHolder(1036, 2), // Magic Barrier - M. Def. +350.
		new SkillHolder(1045, 4), // Blessed Body - Max HP +25%.
		new SkillHolder(1048, 4), // Blessed Soul - Max MP +25%.
		new SkillHolder(1062, 2), // Berserker Spirit - Max HP -15%, Max MP -15%, P. Atk. +10%, M. Atk. +20%, Atk. Spd. +8%, Casting Spd. +8% and Speed +8.
	};
	
	/**
	 * Private constructor for the {@code OlyBuffer} class.<br>
	 * This constructor initializes the script and registers necessary NPCs if Olympiad is enabled.
	 */
	private OlyBuffer()
	{
		if (OlympiadConfig.OLYMPIAD_ENABLED)
		{
			addStartNpc(OLYMPIAD_BUFFER);
			addFirstTalkId(OLYMPIAD_BUFFER);
			addTalkId(OLYMPIAD_BUFFER);
		}
	}
	
	/**
	 * Handles the initial interaction when a player talks to an {@code Npc}.<br>
	 * It determines which HTML file to display based on the NPC's script value.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the name of the HTML file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		String htmltext = null;
		if (npc.getScriptValue() < 5)
		{
			htmltext = "OlyBuffer-index.html";
		}
		
		return htmltext;
	}
	
	/**
	 * Handles specific events for the Olympiad Buffer NPC.<br>
	 * It applies different buffs based on the provided event name.<br>
	 * The method also sets a script value and schedules the NPC to be deleted.
	 * @param event The type of event to trigger, such as "guardian", "berserker", or "magician".
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} instance receiving the buffs.
	 * @return A {@code String} representing the HTML file to display.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		if (event.startsWith("giveBuff;") && (npc.getScriptValue() < 5))
		{
			final int buffId = Integer.parseInt(event.replace("giveBuff;", ""));
			if (ALLOWED_BUFFS[buffId] != null)
			{
				npc.setScriptValue(npc.getScriptValue() + 1);
				final Skill skill = ALLOWED_BUFFS[buffId].getSkill();
				player.sendPacket(new MagicSkillUse(npc, player, skill.getDisplayId(), skill.getLevel(), 0, 0));
				skill.applyEffects(npc, player);
				htmltext = "OlyBuffer-afterBuff.html";
			}
			
			if (npc.getScriptValue() >= 5)
			{
				htmltext = "OlyBuffer-noMore.html";
				getTimers().addTimer("DELETE_ME", 5000, evnt -> npc.deleteMe());
			}
		}
		
		return htmltext;
	}
	
	/**
	 * This is the entry point for the {@code OlyBuffer} application.<br>
	 * It initializes a new instance of the {@code OlyBuffer} class.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new OlyBuffer();
	}
}
