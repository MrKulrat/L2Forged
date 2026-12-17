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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.Summon;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.entity.clan.ClanMember;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.enums.RevengeType;
import org.l2jmobius.gameserver.network.holders.RevengeHistoryHolder;
import org.l2jmobius.gameserver.network.serverpackets.revenge.ExPvpBookShareRevengeKillerLocation;
import org.l2jmobius.gameserver.network.serverpackets.revenge.ExPvpBookShareRevengeList;
import org.l2jmobius.gameserver.network.serverpackets.revenge.ExPvpBookShareRevengeNewRevengeInfo;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the history of revenge actions within the game world.<br>
 * This class handles tracking, retrieving, and updating {@code RevengeHistoryHolder} data for players.<br>
 * It provides methods to interact with the database and synchronize revenge information across the server.
 * @author Mobius
 */
public class RevengeHistoryManager
{
	private static final Logger LOGGER = Logger.getLogger(RevengeHistoryManager.class.getName());
	
	private static final Map<Integer, List<RevengeHistoryHolder>> REVENGE_HISTORY = new ConcurrentHashMap<>();
	private static final String DELETE_REVENGE_HISTORY = "TRUNCATE TABLE character_revenge_history";
	private static final String INSERT_REVENGE_HISTORY = "INSERT INTO character_revenge_history (charId, type, killer_name, killer_clan, killer_level, killer_race, killer_class, victim_name, victim_clan, victim_level, victim_race, victim_class, shared, show_location_remaining, teleport_remaining, shared_teleport_remaining, kill_time, share_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	private static final SkillHolder HIDE_SKILL = new SkillHolder(922, 1);
	private static final long REVENGE_DURATION = 21600000; // Six hours.
	private static final int[] LOCATION_PRICE =
	{
		0,
		50000,
		100000,
		100000,
		200000
	};
	private static final int[] TELEPORT_PRICE =
	{
		10,
		50,
		100,
		100,
		200
	};
	
	/**
	 * Initializes the {@code RevengeHistoryManager} by loading data from the database.<br>
	 * It populates the internal cache with all existing records from the character revenge history table.<br>
	 * If an error occurs during loading, a warning is logged to the system logger.
	 */
	protected RevengeHistoryManager()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT * FROM character_revenge_history");
			ResultSet rs = ps.executeQuery())
		{
			while (rs.next())
			{
				final int charId = rs.getInt("charId");
				final List<RevengeHistoryHolder> history = REVENGE_HISTORY.containsKey(charId) ? REVENGE_HISTORY.get(charId) : new CopyOnWriteArrayList<>();
				
				final StatSet killer = new StatSet();
				killer.set("name", rs.getString("killer_name"));
				killer.set("clan", rs.getString("killer_clan"));
				killer.set("level", rs.getInt("killer_level"));
				killer.set("race", rs.getInt("killer_race"));
				killer.set("class", rs.getInt("killer_class"));
				
				final StatSet victim = new StatSet();
				victim.set("name", rs.getString("victim_name"));
				victim.set("clan", rs.getString("victim_clan"));
				victim.set("level", rs.getInt("victim_level"));
				victim.set("race", rs.getInt("victim_race"));
				victim.set("class", rs.getInt("victim_class"));
				
				history.add(new RevengeHistoryHolder(killer, victim, RevengeType.values()[rs.getInt("type")], rs.getBoolean("shared"), rs.getInt("show_location_remaining"), rs.getInt("teleport_remaining"), rs.getInt("shared_teleport_remaining"), rs.getLong("kill_time"), rs.getLong("share_time")));
				REVENGE_HISTORY.put(charId, history);
			}
		}
		catch (Exception e)
		{
			LOGGER.warning("Failed loading revenge history! " + e);
		}
	}
	
	/**
	 * Saves the current revenge history to the database.<br>
	 * This method removes expired entries from memory first.<br>
	 * It then clears existing records and inserts updated data into the database.
	 */
	public void storeMe()
	{
		for (Entry<Integer, List<RevengeHistoryHolder>> entry : REVENGE_HISTORY.entrySet())
		{
			final List<RevengeHistoryHolder> history = entry.getValue();
			if (history != null)
			{
				final long currentTime = System.currentTimeMillis();
				final List<RevengeHistoryHolder> removals = new ArrayList<>();
				for (RevengeHistoryHolder holder : history)
				{
					final long killTime = holder.getKillTime();
					final long shareTime = holder.getShareTime();
					if (((killTime != 0) && ((killTime + REVENGE_DURATION) < currentTime)) || //
						((shareTime != 0) && ((shareTime + REVENGE_DURATION) < currentTime)))
					{
						removals.add(holder);
					}
				}
				
				for (RevengeHistoryHolder holder : removals)
				{
					history.remove(holder);
				}
			}
		}
		
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps1 = con.prepareStatement(DELETE_REVENGE_HISTORY);
			PreparedStatement ps2 = con.prepareStatement(INSERT_REVENGE_HISTORY))
		{
			ps1.execute();
			
			for (Entry<Integer, List<RevengeHistoryHolder>> entry : REVENGE_HISTORY.entrySet())
			{
				final List<RevengeHistoryHolder> history = entry.getValue();
				if ((history == null) || history.isEmpty())
				{
					continue;
				}
				
				for (RevengeHistoryHolder holder : history)
				{
					ps2.clearParameters();
					ps2.setInt(1, entry.getKey());
					ps2.setInt(2, holder.getType().ordinal());
					ps2.setString(3, holder.getKillerName());
					ps2.setString(4, holder.getKillerClanName());
					ps2.setInt(5, holder.getKillerLevel());
					ps2.setInt(6, holder.getKillerRaceId());
					ps2.setInt(7, holder.getKillerClassId());
					ps2.setString(8, holder.getVictimName());
					ps2.setString(9, holder.getVictimClanName());
					ps2.setInt(10, holder.getVictimLevel());
					ps2.setInt(11, holder.getVictimRaceId());
					ps2.setInt(12, holder.getVictimClassId());
					ps2.setBoolean(13, holder.wasShared());
					ps2.setInt(14, holder.getShowLocationRemaining());
					ps2.setInt(15, holder.getTeleportRemaining());
					ps2.setInt(16, holder.getSharedTeleportRemaining());
					ps2.setLong(17, holder.getKillTime());
					ps2.setLong(18, holder.getShareTime());
					ps2.addBatch();
				}
			}
			
			ps2.executeBatch();
		}
		catch (Exception e)
		{
			LOGGER.warning(getClass().getSimpleName() + " Error while saving revenge history. " + e);
		}
	}
	
	/**
	 * Records a new kill in the revenge history.<br>
	 * This method updates the {@code REVENGE_HISTORY} for the victim.<br>
	 * It sends notification packets to the victim if the killer is not already listed.
	 * @param victim The {@code Player} who was killed.
	 * @param killer The {@code Player} who performed the kill.
	 */
	public void addNewKill(Player victim, Player killer)
	{
		try
		{
			boolean found = false;
			final int victimObjectId = victim.getObjectId();
			final long currentTime = System.currentTimeMillis();
			final List<RevengeHistoryHolder> removals = new ArrayList<>();
			final List<RevengeHistoryHolder> history = REVENGE_HISTORY.containsKey(victimObjectId) ? REVENGE_HISTORY.get(victimObjectId) : new CopyOnWriteArrayList<>();
			for (RevengeHistoryHolder holder : history)
			{
				if (((holder.getKillTime() != 0) && ((holder.getKillTime() + REVENGE_DURATION) < currentTime)) || //
					((holder.getShareTime() != 0) && ((holder.getShareTime() + REVENGE_DURATION) < currentTime)))
				{
					removals.add(holder);
				}
				else if (holder.getKillerName().equals(killer.getName()))
				{
					found = true;
				}
			}
			
			history.removeAll(removals);
			
			if (!found)
			{
				history.add(new RevengeHistoryHolder(killer, victim, RevengeType.REVENGE));
				REVENGE_HISTORY.put(victimObjectId, history);
				victim.sendPacket(new ExPvpBookShareRevengeNewRevengeInfo(victim.getName(), killer.getName(), RevengeType.REVENGE));
				victim.sendPacket(new ExPvpBookShareRevengeList(victim));
			}
		}
		catch (Exception e)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Failed adding revenge history! " + e);
		}
	}
	
	/**
	 * Finds the current location of a killer from the revenge history.<br>
	 * Checks if the killer is online and in a valid zone.<br>
	 * Deducts adena if the player has remaining location reveals.<br>
	 * Sends the killer's location to the {@code Player}.
	 * @param player The {@code Player} requesting the location.
	 * @param killerName The name of the killer to locate.
	 */
	public void locateKiller(Player player, String killerName)
	{
		final List<RevengeHistoryHolder> history = REVENGE_HISTORY.get(player.getObjectId());
		if (history == null)
		{
			return;
		}
		
		RevengeHistoryHolder revenge = null;
		for (RevengeHistoryHolder holder : history)
		{
			if (holder.getKillerName().equals(killerName))
			{
				revenge = holder;
				break;
			}
		}
		
		if (revenge == null)
		{
			return;
		}
		
		final Player killer = World.getPlayer(killerName);
		if ((killer == null) || !killer.isOnline())
		{
			player.sendPacket(SystemMessageId.THE_ENEMY_IS_OFFLINE_AND_CANNOT_BE_FOUND_RIGHT_NOW);
			return;
		}
		
		if (killer.isInsideZone(ZoneId.PEACE) || killer.isInInstance() || killer.isInTimedHuntingZone() || killer.isInsideZone(ZoneId.SIEGE) //
			|| player.isDead() || player.isInInstance() || player.isInTimedHuntingZone() || player.isInsideZone(ZoneId.SIEGE))
		{
			player.sendPacket(SystemMessageId.THE_CHARACTER_IS_IN_A_LOCATION_WHERE_IT_IS_IMPOSSIBLE_TO_USE_THIS_FUNCTION);
			return;
		}
		
		if (revenge.getShowLocationRemaining() > 0)
		{
			final int remaining = revenge.getShowLocationRemaining();
			final int price = LOCATION_PRICE[Math.min(LOCATION_PRICE.length - remaining, LOCATION_PRICE.length - 1)];
			if (player.reduceAdena(ItemProcessType.FEE, price, player, true))
			{
				revenge.setShowLocationRemaining(remaining - 1);
				player.sendPacket(new ExPvpBookShareRevengeKillerLocation(killer));
				player.sendPacket(new ExPvpBookShareRevengeList(player));
			}
		}
	}
	
	/**
	 * Verifies if the player can teleport to the killer.<br>
	 * Checks if both players are online and alive.<br>
	 * Ensures neither player is in a restricted zone or instance.<br>
	 * Validates that the player is not currently in combat.
	 * @param player The player attempting to use the teleport.
	 * @param killer The target player to teleport to.
	 * @return {@code true} if all conditions are met, {@code false} otherwise.
	 */
	private boolean checkTeleportConditions(Player player, Player killer)
	{
		if ((killer == null) || !killer.isOnline())
		{
			player.sendPacket(SystemMessageId.THE_ENEMY_IS_OFFLINE_AND_CANNOT_BE_FOUND_RIGHT_NOW);
			return false;
		}
		
		if (killer.isTeleporting() || killer.isInsideZone(ZoneId.PEACE) || killer.isInInstance() || killer.isInTimedHuntingZone() || killer.isInsideZone(ZoneId.SIEGE) || killer.isInsideZone(ZoneId.NO_BOOKMARK))
		{
			player.sendPacket(SystemMessageId.THE_CHARACTER_IS_IN_A_LOCATION_WHERE_IT_IS_IMPOSSIBLE_TO_USE_THIS_FUNCTION);
			return false;
		}
		
		if (killer.isDead())
		{
			player.sendPacket(SystemMessageId.THE_CHARACTER_IS_IN_A_LOCATION_WHERE_IT_IS_IMPOSSIBLE_TO_USE_THIS_FUNCTION);
			return false;
		}
		
		if (player.isInInstance() || player.isInTimedHuntingZone() || player.isInsideZone(ZoneId.SIEGE))
		{
			player.sendPacket(SystemMessageId.THE_CHARACTER_IS_IN_A_LOCATION_WHERE_IT_IS_IMPOSSIBLE_TO_USE_THIS_FUNCTION);
			return false;
		}
		
		if (player.isDead())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_USE_TELEPORT_WHILE_YOU_ARE_DEAD);
			return false;
		}
		
		if (player.isInCombat() || player.isDisabled())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_TELEPORT_WHILE_IN_COMBAT);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Teleports a player to the location of their killer.<br>
	 * This method checks if the revenge history exists and if teleport conditions are met.<br>
	 * It also deducts the required fee from the player's inventory before moving them.
	 * @param player The {@code Player} who wants to teleport.
	 * @param killerName The name of the killer to locate.
	 */
	public void teleportToKiller(Player player, String killerName)
	{
		final List<RevengeHistoryHolder> history = REVENGE_HISTORY.get(player.getObjectId());
		if (history == null)
		{
			return;
		}
		
		RevengeHistoryHolder revenge = null;
		for (RevengeHistoryHolder holder : history)
		{
			if (holder.getKillerName().equals(killerName))
			{
				revenge = holder;
				break;
			}
		}
		
		if (revenge == null)
		{
			return;
		}
		
		if (revenge.wasShared())
		{
			return;
		}
		
		final Player killer = World.getPlayer(killerName);
		if (!checkTeleportConditions(player, killer))
		{
			return;
		}
		
		final int teleportRemaining = revenge.getTeleportRemaining();
		if (teleportRemaining > 0)
		{
			final int price = TELEPORT_PRICE[Math.min(TELEPORT_PRICE.length - teleportRemaining, TELEPORT_PRICE.length - 1)];
			if (player.destroyItemByItemId(ItemProcessType.FEE, Inventory.LCOIN_ID, price, player, true))
			{
				revenge.setTeleportRemaining(teleportRemaining - 1);
				HIDE_SKILL.getSkill().applyEffects(player, player);
				for (Summon summon : player.getServitorsAndPets())
				{
					HIDE_SKILL.getSkill().applyEffects(summon, summon);
				}
				
				player.teleToLocation(killer.getLocation());
			}
		}
	}
	
	/**
	 * Teleports a player to the location of a shared killer.<br>
	 * This method checks if the revenge was shared and if teleport charges remain.<br>
	 * It also consumes 100 {@code Inventory.LCOIN_ID} from the player's inventory.
	 * @param player The {@code Player} who wants to teleport.
	 * @param victimName The name of the victim in the revenge history.
	 * @param killerName The name of the killer to teleport to.
	 */
	public void teleportToSharedKiller(Player player, String victimName, String killerName)
	{
		if (player.getName().equals(killerName))
		{
			return;
		}
		
		final List<RevengeHistoryHolder> history = REVENGE_HISTORY.get(player.getObjectId());
		if (history == null)
		{
			return;
		}
		
		RevengeHistoryHolder revenge = null;
		for (RevengeHistoryHolder holder : history)
		{
			if (holder.getVictimName().equals(victimName) && holder.getKillerName().equals(killerName))
			{
				revenge = holder;
				break;
			}
		}
		
		if (revenge == null)
		{
			return;
		}
		
		if (!revenge.wasShared())
		{
			return;
		}
		
		final Player killer = World.getPlayer(killerName);
		if (!checkTeleportConditions(player, killer))
		{
			return;
		}
		
		final int sharedTeleportRemaining = revenge.getSharedTeleportRemaining();
		if ((sharedTeleportRemaining > 0) && player.destroyItemByItemId(ItemProcessType.FEE, Inventory.LCOIN_ID, 100, player, true))
		{
			revenge.setSharedTeleportRemaining(sharedTeleportRemaining - 1);
			HIDE_SKILL.getSkill().applyEffects(player, player);
			for (Summon summon : player.getServitorsAndPets())
			{
				HIDE_SKILL.getSkill().applyEffects(summon, summon);
			}
			
			player.teleToLocation(killer.getLocation());
		}
	}
	
	/**
	 * Sends a request for help to other players regarding a specific killer.<br>
	 * This method checks if the player has an active revenge history with the killer.<br>
	 * It deducts {@code 100000} adena from the player to initiate the shared revenge.<br>
	 * Depending on the type, it notifies either clan members or top ranked players.
	 * @param player The player requesting help.
	 * @param killer The player who killed the requester.
	 * @param type The type of request where {@code 1} is for clan and {@code 2} is for top ranks.
	 */
	public void requestHelp(Player player, Player killer, int type)
	{
		final List<RevengeHistoryHolder> history = REVENGE_HISTORY.get(player.getObjectId());
		if (history == null)
		{
			return;
		}
		
		final String killerName = killer.getName();
		RevengeHistoryHolder revenge = null;
		for (RevengeHistoryHolder holder : history)
		{
			if (holder.getKillerName().equals(killerName))
			{
				revenge = holder;
				break;
			}
		}
		
		if (revenge == null)
		{
			return;
		}
		
		if (revenge.wasShared())
		{
			return;
		}
		
		if (player.reduceAdena(ItemProcessType.FEE, 100000, player, true))
		{
			final long currentTime = System.currentTimeMillis();
			revenge.setShared(true);
			revenge.setType(RevengeType.OWN_HELP_REQUEST);
			revenge.setShareTime(currentTime);
			
			final List<Player> targets = new ArrayList<>();
			if (type == 1)
			{
				final Clan clan = player.getClan();
				if (clan != null)
				{
					for (ClanMember member : clan.getMembers())
					{
						if (member.isOnline())
						{
							targets.add(member.getPlayer());
						}
						else
						{
							saveToRevengeHistory(player, killer, revenge, currentTime, member.getObjectId());
						}
					}
				}
			}
			else if (type == 2)
			{
				for (Integer playerObjectId : RankManager.getInstance().getTop50())
				{
					final Player plr = World.getPlayer(playerObjectId);
					if (plr != null)
					{
						targets.add(plr);
					}
					else
					{
						saveToRevengeHistory(player, killer, revenge, currentTime, playerObjectId);
					}
				}
			}
			
			for (Player target : targets)
			{
				if (target == killer)
				{
					continue;
				}
				
				final int targetObjectId = target.getObjectId();
				saveToRevengeHistory(player, killer, revenge, currentTime, targetObjectId);
				
				target.sendPacket(new ExPvpBookShareRevengeNewRevengeInfo(player.getName(), killerName, RevengeType.HELP_REQUEST));
				target.sendPacket(new ExPvpBookShareRevengeList(target));
			}
		}
		
		player.sendPacket(new ExPvpBookShareRevengeList(player));
	}
	
	/**
	 * Saves a new revenge entry to the history for a specific object.<br>
	 * This method updates the {@code REVENGE_HISTORY} map with a new {@code RevengeHistoryHolder}.<br>
	 * It removes any existing duplicate entries before adding the new record.
	 * @param player The victim of the action.
	 * @param killer The player who performed the action.
	 * @param revenge The current revenge data holder.
	 * @param currentTime The current server time in milliseconds.
	 * @param objectId The unique identifier for the history list.
	 */
	private void saveToRevengeHistory(Player player, Player killer, RevengeHistoryHolder revenge, long currentTime, int objectId)
	{
		final List<RevengeHistoryHolder> targetHistory = REVENGE_HISTORY.containsKey(objectId) ? REVENGE_HISTORY.get(objectId) : new CopyOnWriteArrayList<>();
		for (RevengeHistoryHolder holder : targetHistory)
		{
			if (holder.getVictimName().equals(player.getName()) && holder.getKillerName().equals(killer.getName()) && (holder != revenge))
			{
				targetHistory.remove(holder);
				break;
			}
		}
		
		targetHistory.add(new RevengeHistoryHolder(killer, player, RevengeType.HELP_REQUEST, 1, revenge.getKillTime(), currentTime));
		REVENGE_HISTORY.put(objectId, targetHistory);
	}
	
	/**
	 * Retrieves the revenge history for a specific player.<br>
	 * This method looks up the records associated with the {@code Player} object ID.
	 * @param player The {@code Player} whose history is being requested.
	 * @return A {@code Collection} of {@code RevengeHistoryHolder} objects for the player.
	 */
	public Collection<RevengeHistoryHolder> getHistory(Player player)
	{
		return REVENGE_HISTORY.get(player.getObjectId());
	}
	
	/**
	 * Retrieves the singleton instance of the {@code RevengeHistoryManager}.<br>
	 * This method provides a global access point to the manager.
	 * @return The active {@code RevengeHistoryManager} instance.
	 */
	public static RevengeHistoryManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final RevengeHistoryManager INSTANCE = new RevengeHistoryManager();
	}
}
