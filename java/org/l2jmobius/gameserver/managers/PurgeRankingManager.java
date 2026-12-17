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
package org.l2jmobius.gameserver.managers;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.AbstractMap.SimpleEntry;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.data.sql.PlayerInfoTable;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.PlayerPurgeHolder;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.Mail;
import org.l2jmobius.gameserver.network.enums.MailType;
import org.l2jmobius.gameserver.network.holders.MailMessage;
import org.l2jmobius.gameserver.network.serverpackets.subjugation.ExSubjugationSidebar;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the ranking system for player purges.<br>
 * This class handles the calculation and retrieval of purge statistics from the database.<br>
 * It provides data used to display rankings in the game interface.
 * @author Berezkin Nikolay
 */
public class PurgeRankingManager
{
	protected static final Logger LOGGER = Logger.getLogger(PurgeRankingManager.class.getName());
	
	private static final Map<Integer, Map<Integer, StatSet>> _ranking = new HashMap<>();
	private static final String RESTORE_SUBJUGATION = "SELECT *, `points` + `keys` * 1000000 as `total` FROM `character_purge` WHERE `category`=? ORDER BY `total` DESC";
	private static final String DELETE_SUBJUGATION = "DELETE FROM character_purge WHERE charId=? and category=?";
	
	/**
	 * Initializes the {@code PurgeRankingManager}.<br>
	 * It updates the rankings from the database immediately.<br>
	 * It also schedules a recurring task to refresh the data every 5 minutes.
	 */
	public PurgeRankingManager()
	{
		updateRankingFromDB();
		
		int nextDate = Calendar.getInstance().get(Calendar.MINUTE);
		while ((nextDate % 5) != 0)
		{
			nextDate = nextDate + 1;
		}
		
		ThreadPool.scheduleAtFixedRate(this::updateRankingFromDB, (nextDate - Calendar.getInstance().get(Calendar.MINUTE)) > 0 ? (long) (nextDate - Calendar.getInstance().get(Calendar.MINUTE)) * 60 * 1000 : (long) ((nextDate + 60) - Calendar.getInstance().get(Calendar.MINUTE)) * 60 * 1000, 300000);
	}
	
	/**
	 * This method updates the purge rankings from the database.<br>
	 * It handles weekly reward distribution for top players.<br>
	 * It clears and restores the internal ranking data.
	 */
	private void updateRankingFromDB()
	{
		// Weekly rewards.
		final long lastPurgeRewards = GlobalVariablesManager.getInstance().getLong(GlobalVariablesManager.PURGE_REWARD_TIME, 0);
		if ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) && ((System.currentTimeMillis() - lastPurgeRewards) > (604800000 /* 1 week */ - 600000 /* task delay x2 */)))
		{
			GlobalVariablesManager.getInstance().set(GlobalVariablesManager.PURGE_REWARD_TIME, System.currentTimeMillis());
			for (int category = 1; category <= 9; category++)
			{
				final Map<String, Integer> top5 = getTop5(category);
				if (top5 != null)
				{
					int counter = 0;
					for (Entry<String, Integer> purgeData : top5.entrySet())
					{
						final int charId = PlayerInfoTable.getInstance().getIdByName(purgeData.getKey());
						final MailMessage msg = new MailMessage(charId, GeneralConfig.SUBJUGATION_TOPIC_HEADER, GeneralConfig.SUBJUGATION_TOPIC_BODY, MailType.PURGE_REWARD);
						final Mail attachment = msg.createAttachments();
						int reward;
						switch (category)
						{
							case 1:
							{
								reward = 95460;
								break;
							}
							case 2:
							{
								reward = 95461;
								break;
							}
							case 3:
							{
								reward = 95462;
								break;
							}
							case 4:
							{
								reward = 95463;
								break;
							}
							case 5:
							{
								reward = 95464;
								break;
							}
							case 6:
							{
								reward = 95465;
								break;
							}
							case 7:
							{
								reward = 96724;
								break;
							}
							case 8:
							{
								reward = 97225;
								break;
							}
							case 9:
							{
								reward = 95466;
								break;
							}
							default:
							{
								throw new IllegalStateException("Unexpected value: " + category);
							}
						}
						
						attachment.addItem(ItemProcessType.REWARD, reward, 5 - counter, null, null);
						MailManager.getInstance().sendMessage(msg);
						
						try (Connection con = DatabaseFactory.getConnection())
						{
							try (PreparedStatement st = con.prepareStatement(DELETE_SUBJUGATION))
							{
								st.setInt(1, charId);
								st.setInt(2, category);
								st.execute();
							}
							catch (Exception e)
							{
								LOGGER.log(Level.SEVERE, "Failed to delete character subjugation info " + charId, e);
							}
						}
						catch (Exception e)
						{
							LOGGER.log(Level.SEVERE, "Failed to delete character subjugation info " + charId, e);
						}
						
						final Player onlinePlayer = World.getPlayer(charId);
						if (onlinePlayer != null)
						{
							onlinePlayer.getPurgePoints().clear();
							onlinePlayer.sendPacket(new ExSubjugationSidebar(null, new PlayerPurgeHolder(0, 0, 0)));
						}
						
						counter++;
					}
				}
			}
		}
		
		// Clear ranking.
		_ranking.clear();
		
		// Restore ranking.
		for (int category = 1; category <= 9; category++)
		{
			restoreByCategories(category);
		}
	}
	
	/**
	 * Restores the ranking data for a specific category from the database.<br>
	 * This method populates the internal ranking map using the {@code RESTORE_SUBJUGATION} query.<br>
	 * It handles potential database errors by logging a severe error message.
	 * @param category The unique identifier for the ranking category to restore.
	 */
	private void restoreByCategories(int category)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement(RESTORE_SUBJUGATION))
		{
			statement.setInt(1, category);
			try (ResultSet rset = statement.executeQuery())
			{
				int rank = 1;
				Map<Integer, StatSet> rankingInCategory = new HashMap<>();
				while (rset.next())
				{
					final StatSet set = new StatSet();
					set.set("charId", rset.getInt("charId"));
					set.set("points", rset.getInt("total"));
					rankingInCategory.put(rank, set);
					rank++;
				}
				
				_ranking.put(category, rankingInCategory);
			}
			// LOGGER.info(getClass().getSimpleName() + ": Loaded " + _ranking.get(category).size() + " records for category " + category + ".");
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not restore subjugation ranking data", e);
		}
	}
	
	/**
	 * Retrieves the top 5 players for a specific category.<br>
	 * The results are sorted by points in descending order.
	 * @param category The unique identifier for the ranking category.
	 * @return A {@code Map<String, Integer>} containing player names and their corresponding scores.
	 */
	public Map<String, Integer> getTop5(int category)
	{
		Map<String, Integer> top5 = new HashMap<>();
		for (int i = 1; i <= 5; i++)
		{
			try
			{
				if (_ranking.get(category) == null)
				{
					continue;
				}
				
				final StatSet ss = _ranking.get(category).get(i);
				if (ss == null)
				{
					continue;
				}
				
				final String charName = PlayerInfoTable.getInstance().getNameById(ss.getInt("charId"));
				final int points = ss.getInt("points");
				top5.put(charName, points);
			}
			catch (IndexOutOfBoundsException ignored)
			{
			}
		}
		
		return top5.entrySet().stream().sorted(Entry.<String, Integer> comparingByValue().reversed()).collect(Collectors.toMap(Entry::getKey, Entry::getValue, (_, e2) -> e2, LinkedHashMap::new));
	}
	
	/**
	 * Retrieves the rating and points for a specific player in a given category.<br>
	 * If the player or category is not found, it returns a {@code SimpleEntry} with values of 0.
	 * @param category The unique identifier for the ranking category.
	 * @param charId The unique identifier for the character.
	 * @return A {@code SimpleEntry} containing the rank and points.
	 */
	public SimpleEntry<Integer, Integer> getPlayerRating(int category, int charId)
	{
		if (_ranking.get(category) == null)
		{
			return new SimpleEntry<>(0, 0);
		}
		
		final Optional<Entry<Integer, StatSet>> player = _ranking.get(category).entrySet().stream().filter(it -> it.getValue().getInt("charId") == charId).findFirst();
		if (player.isPresent())
		{
			final Entry<Integer, StatSet> entry = player.get();
			if (entry.getValue() == null)
			{
				return new SimpleEntry<>(0, 0);
			}
			
			return new SimpleEntry<>(entry.getKey(), entry.getValue().getInt("points"));
		}
		
		return new SimpleEntry<>(0, 0);
	}
	
	/**
	 * Provides the global instance of the {@code PurgeRankingManager}.<br>
	 * This method follows the singleton pattern.
	 * @return The single instance of {@code PurgeRankingManager}.
	 */
	public static PurgeRankingManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final PurgeRankingManager INSTANCE = new PurgeRankingManager();
	}
}
