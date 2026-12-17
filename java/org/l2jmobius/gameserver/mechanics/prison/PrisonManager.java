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
package org.l2jmobius.gameserver.mechanics.prison;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.config.PrisonConfig;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadManager;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Manages the prison mechanics for players within the game world.<br>
 * This class handles player imprisonment, tracking, and related logic.<br>
 * It interacts with {@code PrisonConfig} to apply specific rules.
 * @author Liamxroy
 */
public class PrisonManager
{
	private static final Logger LOGGER = Logger.getLogger(PrisonManager.class.getName());
	
	public static final Map<Integer, Prisoner> PRISONERS = new ConcurrentHashMap<>();
	
	/**
	 * Checks if a {@code Player} meets the requirements to be sent to prison.<br>
	 * This method evaluates reputation and PK kills against configuration limits.<br>
	 * It triggers the prisoner processing logic if conditions are met.
	 * @param player The {@code Player} object to check for prison eligibility.
	 * @param whileOnline A boolean indicating if the process should occur while the player is online.
	 */
	public static void processPK(Player player, boolean whileOnline)
	{
		if (player.getReputation() <= PrisonConfig.REPUTATION_FOR_ZONE_1)
		{
			processPrisoner(player, 1, PrisonConfig.SENTENCE_TIME_ZONE_1, PrisonConfig.ENTRANCE_LOC_ZONE_1, whileOnline);
			
			final SystemMessage msg = new SystemMessage(SystemMessageId.YOUR_REPUTATION_HAS_REACHED_S1_YOU_LL_BE_TELEPORTED_TO_THE_UNDERGROUND_LABYRINTH);
			msg.addInt((int) PrisonConfig.REPUTATION_FOR_ZONE_1);
			player.sendPacket(msg);
		}
		
		if ((player.getPkKills() >= PrisonConfig.PK_FOR_ZONE_2) && (player.getReputation() < 0))
		{
			processPrisoner(player, 2, PrisonConfig.SENTENCE_TIME_ZONE_2, PrisonConfig.ENTRANCE_LOC_ZONE_2, whileOnline);
			
			final SystemMessage msg = new SystemMessage(SystemMessageId.YOUR_REPUTATION_HAS_REACHED_S1_OR_YOUR_PK_COUNTER_IS_S2_OR_LESS_SO_YOU_ARE_TELEPORTED_TO_THE_UNDERGROUND_LABYRINTH);
			msg.addInt(player.getReputation());
			msg.addByte(PrisonConfig.PK_FOR_ZONE_1);
			player.sendPacket(msg);
		}
		else if ((player.getPkKills() >= PrisonConfig.PK_FOR_ZONE_1) && (player.getReputation() < 0))
		{
			processPrisoner(player, 1, PrisonConfig.SENTENCE_TIME_ZONE_1, PrisonConfig.ENTRANCE_LOC_ZONE_1, whileOnline);
			
			final SystemMessage msg = new SystemMessage(SystemMessageId.YOUR_REPUTATION_HAS_REACHED_S1_OR_YOUR_PK_COUNTER_IS_S2_OR_LESS_SO_YOU_ARE_TELEPORTED_TO_THE_UNDERGROUND_LABYRINTH);
			msg.addInt(player.getReputation());
			msg.addByte(PrisonConfig.PK_FOR_ZONE_1);
			player.sendPacket(msg);
		}
	}
	
	/**
	 * Handles the logic for placing a {@code Player} into prison.<br>
	 * It creates a new {@code Prisoner} object and updates the player's status.<br>
	 * If {@code whileOnline} is {@code true}, it teleports the player to the entrance.<br>
	 * Otherwise, it sets the player's location invisibly.
	 * @param player The {@code Player} being imprisoned.
	 * @param zoneId The unique identifier for the prison zone.
	 * @param sentenceTime The duration of the prison sentence in milliseconds.
	 * @param entrance The {@code Location} where the prisoner will be placed.
	 * @param whileOnline Determines if the action happens immediately or via location update.
	 */
	private static void processPrisoner(Player player, int zoneId, long sentenceTime, Location entrance, boolean whileOnline)
	{
		final int objectId = player.getObjectId();
		final Prisoner prisoner = new Prisoner(objectId, zoneId, sentenceTime);
		player.setPrisonerInfo(prisoner);
		PRISONERS.put(objectId, prisoner);
		if (whileOnline)
		{
			if (OlympiadManager.getInstance().isRegistered(player))
			{
				OlympiadManager.getInstance().unRegisterNoble(player);
			}
			
			player.teleToLocation(entrance, 250);
		}
		else
		{
			player.setLocationInvisible(entrance);
		}
	}
	
	/**
	 * Checks if a {@code Player} is currently in prison.<br>
	 * It retrieves prisoner data from the {@code PRISONERS} map or the database.<br>
	 * If no prisoner record exists, it processes the player as a PK.
	 * @param player The {@code Player} to check and load.
	 */
	public static void loadPrisoner(Player player)
	{
		if (player.getReputation() >= 0)
		{
			return;
		}
		
		final int objectId = player.getObjectId();
		if (PRISONERS.containsKey(objectId))
		{
			player.setPrisonerInfo(PRISONERS.get(objectId));
			player.setLocationInvisible(PrisonManager.getEntranceLocById(player.getPrisonerInfo().getZoneId()));
		}
		else if (!loadPrisonerFromDB(player))
		{
			processPK(player, false);
		}
	}
	
	/**
	 * Loads a player's prisoner data from the database.<br>
	 * It updates the {@code Player} object with the correct prison information.<br>
	 * The method returns {@code true} if the data was successfully loaded.<br>
	 * It returns {@code false} if no record was found or an error occurred.
	 * @param player The {@code Player} whose data needs to be loaded.
	 * @return {@code true} if successful, {@code false} otherwise.
	 */
	public static boolean loadPrisonerFromDB(Player player)
	{
		boolean output = false;
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement("SELECT * FROM prisoners WHERE charId=?"))
		{
			final int objectId = player.getObjectId();
			statement.setInt(1, objectId);
			try (ResultSet rs = statement.executeQuery())
			{
				if (rs.next())
				{
					final Prisoner prisoner = new Prisoner(rs.getInt("charId"), rs.getInt("zoneId"), rs.getLong("sentenceTime"), rs.getLong("timeSpent"), rs.getInt("bailAmount"));
					player.setPrisonerInfo(prisoner);
					player.setLocationInvisible(PrisonManager.getEntranceLocById(rs.getInt("zoneId")));
					PRISONERS.put(objectId, prisoner);
					output = true;
				}
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "Error selecting prisoner.", e);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error restoring prisoner.", e);
		}
		
		return output;
	}
	
	/**
	 * Saves the current prisoner data for a {@code Player} to the database.<br>
	 * This method updates the record if the player is already in the {@code PRISONERS} map.<br>
	 * It handles the insertion or update of sentence time, time spent, zone ID, and bail amount.
	 * @param player The {@code Player} object whose data needs to be saved.
	 */
	public static void savePrisonerOnDB(Player player)
	{
		final int objectId = player.getObjectId();
		if (PRISONERS.containsKey(objectId))
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement statement = con.prepareStatement("INSERT INTO prisoners (charId,sentenceTime,timeSpent,zoneId,bailAmount) VALUES (?,?,?,?,?) ON DUPLICATE KEY UPDATE sentenceTime=?,timeSpent=?,zoneId=?, bailAmount=?"))
			{
				statement.setInt(1, objectId);
				statement.setLong(2, player.getPrisonerInfo().getSentenceTime());
				statement.setLong(3, player.getPrisonerInfo().getTimeSpent());
				statement.setInt(4, player.getPrisonerInfo().getZoneId());
				statement.setLong(5, player.getPrisonerInfo().getSentenceTime());
				statement.setLong(6, player.getPrisonerInfo().getTimeSpent());
				statement.setInt(7, player.getPrisonerInfo().getZoneId());
				statement.executeUpdate();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "could not insert or update prisoner:", e);
			}
		}
	}
	
	/**
	 * Saves a {@code Prisoner} object to the internal memory map.<br>
	 * This method uses the provided {@code playerId} as the unique key.<br>
	 * It updates the current state of prisoners in the game session.
	 * @param playerId The unique identifier for the player.
	 * @param prisoner The {@code Prisoner} object to be stored.
	 */
	public static void savePrisonerOnVar(int playerId, Prisoner prisoner)
	{
		PRISONERS.put(playerId, prisoner);
	}
	
	/**
	 * Saves all current prisoner data to the database.<br>
	 * This method clears the existing records in the {@code prisoners} table.<br>
	 * It then inserts updated information for every entry in the {@code PRISONERS} map.
	 */
	public static void savePrisoners()
	{
		if (!PRISONERS.isEmpty())
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement dps = con.prepareStatement("DELETE FROM prisoners");
				PreparedStatement ips = con.prepareStatement("INSERT INTO prisoners (charId,sentenceTime,timeSpent,zoneId) VALUES (?,?,?,?)"))
			{
				dps.executeUpdate();
				for (Entry<Integer, Prisoner> entry : PRISONERS.entrySet())
				{
					final Prisoner prisoner = entry.getValue();
					ips.setInt(1, entry.getKey());
					ips.setLong(2, prisoner.getSentenceTime());
					ips.setLong(3, prisoner.getTimeSpent());
					ips.setLong(4, prisoner.getZoneId());
					ips.addBatch();
				}
				
				ips.executeBatch();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.WARNING, "could not save prisoners:", e);
			}
		}
	}
	
	/**
	 * Loads all prisoner data from the database into memory.<br>
	 * This method populates the {@code PRISONERS} map with records from the {@code prisoners} table.<br>
	 * It handles any database errors by logging a severe error message.
	 */
	public static void restorePrisoners()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement("SELECT * FROM prisoners");
			ResultSet rs = statement.executeQuery())
		{
			while (rs.next())
			{
				Prisoner prisoner = new Prisoner(rs.getInt("charId"), rs.getInt("zoneId"), rs.getLong("sentenceTime"), rs.getLong("timeSpent"), rs.getInt("bailAmount"));
				PRISONERS.put(rs.getInt("charId"), prisoner);
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Error restoring prisoner.", e);
		}
	}
	
	/**
	 * Retrieves the entrance location for a specific prison zone.<br>
	 * This method looks up the coordinates based on the provided {@code zoneId}.<br>
	 * It returns the default location if the ID is not recognized.
	 * @param zoneId The unique identifier of the prison zone.
	 * @return The {@code Location} object for the entrance.
	 */
	public static Location getEntranceLocById(int zoneId)
	{
		switch (zoneId)
		{
			case 1:
			{
				return PrisonConfig.ENTRANCE_LOC_ZONE_1;
			}
			case 2:
			{
				return PrisonConfig.ENTRANCE_LOC_ZONE_2;
			}
			default:
			{
				return PrisonConfig.ENTRANCE_LOC_ZONE_1;
			}
		}
	}
	
	/**
	 * Retrieves the release location for a specific prison zone.<br>
	 * This method looks up coordinates based on the provided {@code zoneId}.<br>
	 * It returns a default location if the ID is not recognized.
	 * @param zoneId The unique identifier of the prison zone.
	 * @return The {@code Location} where prisoners are released.
	 */
	public static Location getReleaseLoc(int zoneId)
	{
		switch (zoneId)
		{
			case 1:
			{
				return PrisonConfig.RELEASE_LOC_ZONE_1;
			}
			case 2:
			{
				return PrisonConfig.RELEASE_LOC_ZONE_2;
			}
			default:
			{
				return PrisonConfig.RELEASE_LOC_ZONE_1;
			}
		}
	}
	
	/**
	 * Retrieves the reputation points awarded for a specific zone.<br>
	 * This value is pulled from the {@code PrisonConfig} based on the provided ID.
	 * @param zoneId The unique identifier of the prison zone.
	 * @return The number of reputation points received.
	 */
	public static int getRepPointsReceived(int zoneId)
	{
		switch (zoneId)
		{
			case 1:
			{
				return PrisonConfig.REP_POINTS_RECEIVED_BY_ZONE_1;
			}
			case 2:
			{
				return PrisonConfig.REP_POINTS_RECEIVED_BY_ZONE_2;
			}
			default:
			{
				return PrisonConfig.REP_POINTS_RECEIVED_BY_ZONE_1;
			}
		}
	}
}
