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
package ai.areas.Giran.EvasAvatar;

import java.util.Calendar;
import java.util.GregorianCalendar;

import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the AI behavior for the {@code EvasAvatar} NPC in Giran.<br>
 * It manages specific script actions and interactions for this entity.
 * @author Liamxroy
 */
public class EvasAvatar extends Script
{
	// NPC
	private static final int EVAS_AVATAR = 34455;
	
	// Skills
	private static final SkillHolder[] BLESSING_OF_WATER =
	{
		new SkillHolder(48934, 1),
		new SkillHolder(48934, 2),
		new SkillHolder(48934, 3),
		new SkillHolder(48934, 4),
		new SkillHolder(48934, 5),
		new SkillHolder(48934, 6),
	};
	
	// Items
	private static final int WONDROUS = 100884; // Wondrous Water of Life (Time-limited) Sealed
	private static final int TREE_LEAF = 100886; // Young Mother Tree's Leaf (Time-limited) Sealed
	
	// Misc
	private static final double TREE_LEAF_PROBABILITY = 5;
	
	/**
	 * Private constructor for the {@code EvasAvatar} class.<br>
	 * This constructor initializes the required NPC IDs and talk IDs.<br>
	 * It ensures that the script is correctly registered in the game world.
	 */
	private EvasAvatar()
	{
		addStartNpc(EVAS_AVATAR);
		addFirstTalkId(EVAS_AVATAR);
		addTalkId(EVAS_AVATAR);
	}
	
	/**
	 * Handles specific events triggered by the {@code EvasAvatar} script.<br>
	 * This method processes logic such as giving buffs and items to players.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance interacting with the NPC.
	 * @return A string representing the HTML file to display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("giveBuff"))
		{
			if (!hasQuestItems(player, WONDROUS))
			{
				return "34455-01.html";
			}
			
			takeItems(player, WONDROUS, 1);
			
			final Skill buffSkill = getBuffForDay().getSkill();
			SkillCaster.triggerCast(npc, player, buffSkill);
			
			// Buff players around
			World.forEachVisibleObjectInRange(npc, Player.class, 500, target ->
			{
				if ((target != player) && (target != null) && !target.isDead() && GeoEngine.getInstance().canSeeTarget(npc, target))
				{
					buffSkill.applyEffects(npc, target);
				}
			});
			
			// Check probability for receiving Young Mother Tree's Leaf.
			if (getRandom(100) < TREE_LEAF_PROBABILITY)
			{
				giveItems(player, TREE_LEAF, 1);
			}
		}
		
		return null;
	}
	
	/**
	 * Determines which skill buff to provide based on the current day of the week.<br>
	 * It maps each day to a specific {@code SkillHolder} from the {@code BLESSING_OF_WATER} array.
	 * @return The {@code SkillHolder} corresponding to the current day.
	 */
	private SkillHolder getBuffForDay()
	{
		final GregorianCalendar date = new GregorianCalendar();
		final int dayOfWeek = date.get(Calendar.DAY_OF_WEEK);
		switch (dayOfWeek)
		{
			case Calendar.MONDAY:
			{
				return BLESSING_OF_WATER[0];
			}
			case Calendar.TUESDAY:
			{
				return BLESSING_OF_WATER[1];
			}
			case Calendar.WEDNESDAY:
			{
				return BLESSING_OF_WATER[2];
			}
			case Calendar.THURSDAY:
			{
				return BLESSING_OF_WATER[3];
			}
			case Calendar.FRIDAY:
			{
				return BLESSING_OF_WATER[4];
			}
			case Calendar.SATURDAY:
			case Calendar.SUNDAY:
			{
				return BLESSING_OF_WATER[5];
			}
			default:
			{
				return BLESSING_OF_WATER[0];
			}
		}
	}
	
	/**
	 * This method handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It determines which HTML file to display based on the NPC's unique ID.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} entity who initiated the interaction.
	 * @return A {@code String} representing the path to the HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the entry point for the {@code EvasAvatar} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new EvasAvatar();
	}
}
