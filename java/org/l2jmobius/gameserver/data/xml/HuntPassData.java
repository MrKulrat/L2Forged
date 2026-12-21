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
package org.l2jmobius.gameserver.data.xml;

import java.io.File;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.w3c.dom.Document;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.config.HuntPassConfig;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and storage of data for the {@code HuntPass} system from XML files.<br>
 * It provides a structured way to access configuration values defined in the game's data folders.
 * @author Serenitty
 */
public class HuntPassData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(HuntPassData.class.getName());
	
	public static class HuntPassRewardEntry extends ItemHolder
	{
		private final int _passType; // 0 = Normal, 1 = Plus, 2 = Premium
		
		public HuntPassRewardEntry(int id, long count, int passType)
		{
			super(id, count);
			_passType = passType;
		}
		
		public int getPassType()
		{
			return _passType;
		}
	}
	
	private final List<ItemHolder> _rewards = new ArrayList<>();
	private final List<ItemHolder> _premiumRewards = new ArrayList<>();
	private final List<HuntPassRewardEntry> _passSteps = new ArrayList<>();
	private int _rewardCount = 0;
	private int _premiumRewardCount = 0;
	private boolean _schemaVerified = false;
	
	/**
	 * Constructs a new {@code HuntPassData} object.<br>
	 * This constructor automatically calls the {@code load()} method.<br>
	 * It initializes the data required for hunt passes.
	 */
	protected HuntPassData()
	{
		load();
	}
	
	/**
	 * Loads the hunt pass data from the configuration files.<br>
	 * This method checks if {@code HuntPassConfig.ENABLE_HUNT_PASS} is true.<br>
	 * It populates the reward lists and logs the results to the console.
	 */
	@Override
	public void load()
	{
		if (HuntPassConfig.ENABLE_HUNT_PASS)
		{
			ensureSchema();
			_rewards.clear();
			_premiumRewards.clear();
			_passSteps.clear();
			parseDatapackFile("data/HuntPass.xml");
			_rewardCount = _rewards.size();
			_premiumRewardCount = _premiumRewards.size();
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + _passSteps.size() + " HuntPass rewards.");
		}
		else
		{
			LOGGER.info(getClass().getSimpleName() + ": Disabled.");
		}
	}
	
	/**
	 * Ensures dedicated {@code is_plus}, {@code weekly_points}, and {@code loop_reward_count} columns exist in {@code huntpass}.
	 */
	private void ensureSchema()
	{
		if (_schemaVerified)
		{
			return;
		}
		
		try (Connection con = DatabaseFactory.getConnection())
		{
			final DatabaseMetaData meta = con.getMetaData();
			boolean tableExists = false;
			try (ResultSet tables = meta.getTables(null, null, "huntpass", null))
			{
				tableExists = tables.next();
			}
			
			if (!tableExists)
			{
				_schemaVerified = true;
				return;
			}
			
			final boolean hasIsPlus = hasColumn(meta, "is_plus");
			final boolean hasWeeklyPoints = hasColumn(meta, "weekly_points");
			final boolean hasLoopRewardCount = hasColumn(meta, "loop_reward_count");
			
			try (Statement st = con.createStatement())
			{
				if (!hasIsPlus)
				{
					st.executeUpdate("ALTER TABLE huntpass ADD COLUMN is_plus BOOLEAN NOT NULL DEFAULT FALSE AFTER reward_step");
					st.executeUpdate("UPDATE huntpass SET is_plus = (premium_reward_step > 0)");
					LOGGER.info("HuntPassData: Added column 'is_plus' to huntpass table.");
				}
				if (!hasWeeklyPoints)
				{
					st.executeUpdate("ALTER TABLE huntpass ADD COLUMN weekly_points INT NOT NULL DEFAULT 0 AFTER premium_reward_step");
					try (PreparedStatement ps = con.prepareStatement("UPDATE huntpass SET weekly_points = (current_step * ?) + points"))
					{
						ps.setInt(1, HuntPassConfig.HUNT_PASS_POINTS_FOR_STEP);
						ps.executeUpdate();
					}
					LOGGER.info("HuntPassData: Added column 'weekly_points' to huntpass table.");
				}
				if (!hasLoopRewardCount)
				{
					st.executeUpdate("ALTER TABLE huntpass ADD COLUMN loop_reward_count INT NOT NULL DEFAULT 0 AFTER weekly_points");
					LOGGER.info("HuntPassData: Added column 'loop_reward_count' to huntpass table.");
				}
			}
			_schemaVerified = true;
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "HuntPassData: Failed to verify huntpass schema columns.", e);
		}
	}
	
	private boolean hasColumn(DatabaseMetaData meta, String columnName) throws Exception
	{
		try (ResultSet rs = meta.getColumns(null, null, "huntpass", columnName))
		{
			return rs.next();
		}
	}
	
	/**
	 * Parses the provided {@code Document} to populate reward lists.<br>
	 * This method reads item data from the XML file structure.<br>
	 * It validates each item against the global {@code ItemData} registry.
	 * @param document The {@code Document} object containing the parsed XML content.
	 * @param file The {@code File} source used for logging and identification.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		// Traverse "list" elements and process each "item" node.
		forEach(document, "list", listNode -> forEach(listNode, "item", rewardNode ->
		{
			// Parse attributes of the "item" element into a StatSet.
			final StatSet set = new StatSet(parseAttributes(rewardNode));
			final int itemId = set.getInt("id");
			final int itemCount = set.getInt("count");
			final int passType = set.getInt("passType", 0);
			final int premiumItemId = set.getInt("premiumId", itemId);
			final int premiumItemCount = set.getInt("premiumCount", itemCount);
			
			// Check if item exists, log if not found, and add to rewards lists if found.
			if (ItemData.getInstance().getTemplate(itemId) == null)
			{
				LOGGER.info(getClass().getSimpleName() + ": Item with id " + itemId + " does not exist.");
			}
			else
			{
				_passSteps.add(new HuntPassRewardEntry(itemId, itemCount, passType));
				_rewards.add(new ItemHolder(itemId, itemCount));
				_premiumRewards.add(new ItemHolder(premiumItemId, premiumItemCount));
			}
		}));
	}
	
	/**
	 * Retrieves the ordered 591 per-step reward entries (each entry has its own PassType 0/1/2).
	 * @return a {@code List} of {@code HuntPassRewardEntry} objects.
	 */
	public List<HuntPassRewardEntry> getPassSteps()
	{
		return _passSteps;
	}
	
	/**
	 * Returns the number of configured pass steps (clamped at 31 for 32-bit bitmask protocol safety when needed).
	 * @return step count.
	 */
	public int getPassStepsCount()
	{
		return _passSteps.size();
	}
	
	/**
	 * Retrieves the list of standard rewards.<br>
	 * This method returns all items associated with the hunt pass.
	 * @return a {@code List} of {@code ItemHolder} objects.
	 */
	public List<ItemHolder> getRewards()
	{
		return _rewards;
	}
	
	/**
	 * Retrieves the total number of rewards.<br>
	 * This count represents all standard rewards associated with this {@code HuntPassData}.
	 * @return The integer count of rewards.
	 */
	public int getRewardsCount()
	{
		return _rewardCount;
	}
	
	/**
	 * Retrieves the list of premium rewards.<br>
	 * This method returns all items associated with the premium tier.
	 * @return a {@code List} of {@code ItemHolder} objects.
	 */
	public List<ItemHolder> getPremiumRewards()
	{
		return _premiumRewards;
	}
	
	/**
	 * Returns the total number of premium rewards.<br>
	 * This count is retrieved from the internal {@code _premiumRewardCount} variable.
	 * @return The number of premium rewards available.
	 */
	public int getPremiumRewardsCount()
	{
		return _premiumRewardCount;
	}
	
	/**
	 * Retrieves the global instance of {@code HuntPassData}.<br>
	 * This method ensures that only one instance of the data is used throughout the application.
	 * @return The singleton instance of {@code HuntPassData}.
	 */
	public static HuntPassData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final HuntPassData INSTANCE = new HuntPassData();
	}
}
