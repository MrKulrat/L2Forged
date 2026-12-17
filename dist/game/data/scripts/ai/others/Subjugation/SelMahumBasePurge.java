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
package ai.others.Subjugation;

import java.util.Calendar;

import org.l2jmobius.gameserver.data.holders.SubjugationHolder;
import org.l2jmobius.gameserver.data.xml.SubjugationData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.PlayerPurgeHolder;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.serverpackets.subjugation.ExSubjugationSidebar;

/**
 * Handles the logic for purging a Sel Mahum base.<br>
 * This script manages the transition of the base state and updates relevant player data.<br>
 * It ensures that {@code PlayerPurgeHolder} values are correctly synchronized during the process.
 * @author Berezkin Nikolay, Serenitty
 */
public class SelMahumBasePurge extends Script
{
	private static final int CATEGORY = 6;
	private static final int MAX_KEYS = 40;
	private static final int PURGE_MAX_POINT = 1000000;
	private static final SubjugationHolder PURGE_DATA = SubjugationData.getInstance().getSubjugation(CATEGORY);
	
	/**
	 * Private constructor for the {@code SelMahumBasePurge} class.<br>
	 * This constructor initializes the script and registers required NPC IDs.<br>
	 * It uses the data from {@code PURGE_DATA} to populate the kill list.
	 */
	private SelMahumBasePurge()
	{
		addKillId(PURGE_DATA.getNpcs().keySet().stream().mapToInt(it -> it).toArray());
	}
	
	/**
	 * Handles the logic when an {@code Npc} is killed.<br>
	 * This method updates the player's purge points and keys.<br>
	 * It also checks for hot time multipliers and sends a sidebar packet.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (killer.getVitalityPoints() > 0)
		{
			boolean isHotTime = false;
			for (int[] it : SubjugationData.getInstance().getSubjugation(CATEGORY).getHottimes())
			{
				final int minHour = it[0];
				final int maxHour = it[1];
				final int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
				if ((currentHour >= minHour) && (maxHour > currentHour))
				{
					isHotTime = true;
				}
			}
			
			final int npcId = npc.getId();
			final int pointsForMob = isHotTime ? PURGE_DATA.getNpcs().get(npcId) * 2 : PURGE_DATA.getNpcs().get(npcId);
			final PlayerPurgeHolder purgeData = (killer.getPurgePoints().get(CATEGORY) == null) ? null : killer.getPurgePoints().get(CATEGORY);
			final int currentPurgePoints = (purgeData == null) ? 0 : purgeData.getPoints();
			final int currentKeys = (purgeData == null) ? 0 : purgeData.getKeys();
			final int remainingKeys = (purgeData == null) ? 0 : purgeData.getRemainingKeys();
			killer.getPurgePoints().put(CATEGORY, new PlayerPurgeHolder(Math.min(PURGE_MAX_POINT, currentPurgePoints + pointsForMob), currentKeys, remainingKeys));
			lastCategory(killer);
			checkPurgeComplete(killer);
			killer.sendPacket(new ExSubjugationSidebar(killer, killer.getPurgePoints().get(CATEGORY)));
		}
	}
	
	/**
	 * Checks if the player has completed a purge action.<br>
	 * It verifies if the points meet the {@code PURGE_MAX_POINT} threshold.<br>
	 * It also ensures the player has enough remaining keys.<br>
	 * If conditions are met, it updates the player's purge points and keys.
	 * @param player The {@code Player} object to check.
	 */
	private void checkPurgeComplete(Player player)
	{
		final int points = player.getPurgePoints().get(CATEGORY).getPoints();
		final int keys = player.getPurgePoints().get(CATEGORY).getKeys();
		if ((points >= PURGE_MAX_POINT) && (keys < MAX_KEYS))
		{
			player.getPurgePoints().put(CATEGORY, new PlayerPurgeHolder(points - PURGE_MAX_POINT, keys + 1, player.getPurgePoints().get(CATEGORY).getRemainingKeys() - 1));
		}
	}
	
	/**
	 * Updates the last processed category for a player.<br>
	 * This method checks if the current category is already set.<br>
	 * If not, it updates the {@code PlayerVariables.PURGE_LAST_CATEGORY} to {@code CATEGORY}.
	 * @param player The {@code Player} object to update.
	 */
	private void lastCategory(Player player)
	{
		if (player.getPurgeLastCategory() == CATEGORY)
		{
			return;
		}
		
		player.getVariables().remove(PlayerVariables.PURGE_LAST_CATEGORY);
		player.getVariables().set(PlayerVariables.PURGE_LAST_CATEGORY, CATEGORY);
	}
	
	/**
	 * This is the entry point for the {@code SelMahumBasePurge} script.<br>
	 * It initializes a new instance of the class to start execution.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new SelMahumBasePurge();
	}
}
