/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.managers;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.CursedWeapon;
import org.l2jmobius.gameserver.entity.actor.instance.Defender;
import org.l2jmobius.gameserver.entity.actor.instance.FeedableBeast;
import org.l2jmobius.gameserver.entity.actor.instance.FortCommander;
import org.l2jmobius.gameserver.entity.actor.instance.GrandBoss;
import org.l2jmobius.gameserver.entity.actor.instance.Guard;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;

/**
 * Manages the logic and data for cursed weapons within the game world.<br>
 * This class handles loading configurations and tracking active {@code CursedWeapon} instances.
 * @author Micht
 */
public class CursedWeaponsManager implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(CursedWeaponsManager.class.getName());
	
	private final Map<Integer, CursedWeapon> _cursedWeapons = new HashMap<>();
	
	/**
	 * Initializes the {@code CursedWeaponsManager}.<br>
	 * This constructor calls the {@code load()} method to prepare the manager.
	 */
	protected CursedWeaponsManager()
	{
		load();
	}
	
	/**
	 * Loads the cursed weapons data from the configuration files.<br>
	 * This method checks if cursed weapons are enabled in {@code GeneralConfig}.<br>
	 * It parses the XML file and initializes the internal weapon list.
	 */
	@Override
	public void load()
	{
		if (!GeneralConfig.ALLOW_CURSED_WEAPONS)
		{
			return;
		}
		
		parseDatapackFile("data/CursedWeapons.xml");
		restore();
		controlPlayers();
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _cursedWeapons.size() + " cursed weapons.");
	}
	
	/**
	 * Parses the provided {@code Document} to load cursed weapons.<br>
	 * It reads item data from the XML structure and stores them in a map.
	 * @param document The {@code Document} object containing the weapon data.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("item".equalsIgnoreCase(d.getNodeName()))
					{
						NamedNodeMap attrs = d.getAttributes();
						final int id = Integer.parseInt(attrs.getNamedItem("id").getNodeValue());
						final int skillId = Integer.parseInt(attrs.getNamedItem("skillId").getNodeValue());
						final String name = attrs.getNamedItem("name").getNodeValue();
						final CursedWeapon cw = new CursedWeapon(id, skillId, name);
						int val;
						for (Node cd = d.getFirstChild(); cd != null; cd = cd.getNextSibling())
						{
							if ("dropRate".equalsIgnoreCase(cd.getNodeName()))
							{
								attrs = cd.getAttributes();
								val = Integer.parseInt(attrs.getNamedItem("val").getNodeValue());
								cw.setDropRate(val);
							}
							else if ("duration".equalsIgnoreCase(cd.getNodeName()))
							{
								attrs = cd.getAttributes();
								val = Integer.parseInt(attrs.getNamedItem("val").getNodeValue());
								cw.setDuration(val);
							}
							else if ("durationLost".equalsIgnoreCase(cd.getNodeName()))
							{
								attrs = cd.getAttributes();
								val = Integer.parseInt(attrs.getNamedItem("val").getNodeValue());
								cw.setDurationLost(val);
							}
							else if ("disapearChance".equalsIgnoreCase(cd.getNodeName()))
							{
								attrs = cd.getAttributes();
								val = Integer.parseInt(attrs.getNamedItem("val").getNodeValue());
								cw.setDisapearChance(val);
							}
							else if ("stageKills".equalsIgnoreCase(cd.getNodeName()))
							{
								attrs = cd.getAttributes();
								val = Integer.parseInt(attrs.getNamedItem("val").getNodeValue());
								cw.setStageKills(val);
							}
						}
						
						// Store cursed weapon
						_cursedWeapons.put(id, cw);
					}
				}
			}
		}
	}
	
	/**
	 * Restores cursed weapon data from the database.<br>
	 * It updates existing objects in the {@code _cursedWeapons} map.<br>
	 * This method handles connection management and error logging.
	 */
	private void restore()
	{
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT itemId, charId, playerReputation, playerPkKills, nbKills, endTime FROM cursed_weapons"))
		{
			// Restore data for each cursed weapon from the database.
			CursedWeapon cw;
			while (rs.next())
			{
				cw = _cursedWeapons.get(rs.getInt("itemId"));
				cw.setPlayerId(rs.getInt("charId"));
				cw.setPlayerReputation(rs.getInt("playerReputation"));
				cw.setPlayerPkKills(rs.getInt("playerPkKills"));
				cw.setNbKills(rs.getInt("nbKills"));
				cw.setEndTime(rs.getLong("endTime"));
				cw.reActivate();
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Could not restore CursedWeapons data: ", e);
		}
	}
	
	/**
	 * Checks for cursed weapons held by players that should not have them.<br>
	 * It removes the item from the player's inventory if a mismatch is found.<br>
	 * The method also restores the player's original reputation and PK count.<br>
	 * Finally, it cleans up the corrupted data from the database.
	 */
	private void controlPlayers()
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT owner_id FROM items WHERE item_id=?"))
		{
			for (CursedWeapon cw : _cursedWeapons.values())
			{
				if (cw.isActivated())
				{
					continue; // Skip activated cursed weapons.
				}
				
				// Verify if the cursed weapon is held by a player.
				final int itemId = cw.getItemId();
				ps.setInt(1, itemId);
				try (ResultSet rset = ps.executeQuery())
				{
					if (rset.next())
					{
						final int playerId = rset.getInt("owner_id");
						LOGGER.info("PROBLEM : Player " + playerId + " owns the cursed weapon " + itemId + " but he shouldn't.");
						
						// Delete the item from the player's inventory.
						try (PreparedStatement delete = con.prepareStatement("DELETE FROM items WHERE owner_id=? AND item_id=?"))
						{
							delete.setInt(1, playerId);
							delete.setInt(2, itemId);
							if (delete.executeUpdate() != 1)
							{
								LOGGER.warning("Error while deleting cursed weapon " + itemId + " from userId " + playerId);
							}
						}
						
						// Restore the player's old karma and PK count.
						try (PreparedStatement update = con.prepareStatement("UPDATE characters SET reputation=?, pkkills=? WHERE charId=?"))
						{
							update.setInt(1, cw.getPlayerReputation());
							update.setInt(2, cw.getPlayerPkKills());
							update.setInt(3, playerId);
							if (update.executeUpdate() != 1)
							{
								LOGGER.warning("Error while updating karma & pkkills for userId " + cw.getPlayerId());
							}
						}
						
						// Clean up the cursed weapons table.
						removeFromDb(itemId);
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not check CursedWeapons data: ", e);
		}
	}
	
	/**
	 * Checks if a cursed weapon should drop from an entity.<br>
	 * This method ignores specific types like {@code Defender} or {@code GrandBoss}.<br>
	 * It iterates through all active cursed weapons to see if any conditions are met.
	 * @param attackable The entity being attacked.
	 * @param player The player who performed the action.
	 */
	public synchronized void checkDrop(Attackable attackable, Player player)
	{
		if ((attackable instanceof Defender) || (attackable instanceof Guard) || (attackable instanceof GrandBoss) || (attackable instanceof FeedableBeast) || (attackable instanceof FortCommander))
		{
			return;
		}
		
		for (CursedWeapon cw : _cursedWeapons.values())
		{
			if (cw.isActive())
			{
				continue;
			}
			
			if (cw.checkDrop(attackable, player))
			{
				break;
			}
		}
	}
	
	/**
	 * Activates a cursed weapon for a specific player.<br>
	 * This method handles logic for equipping the item.<br>
	 * If the player already has a cursed weapon, it updates the old one and expires the new one.<br>
	 * Otherwise, it binds the new cursed weapon to the {@code Player}.
	 * @param player The {@code Player} who is interacting with the item.
	 * @param item The {@code Item} being activated.
	 */
	public void activate(Player player, Item item)
	{
		final CursedWeapon cw = _cursedWeapons.get(item.getId());
		
		if (player.isCursedWeaponEquipped()) // Cannot own two cursed swords.
		{
			final CursedWeapon cw2 = _cursedWeapons.get(player.getCursedWeaponEquippedId());
			
			// Temporary fix to adjust the bonus level for the existing cursed weapon.
			// Update the kill count based on the stage kills.
			cw2.setNbKills(cw2.getStageKills() - 1);
			cw2.increaseKills();
			
			// Erase the newly obtained cursed weapon.
			cw.setPlayer(player); // Necessary to identify the inventory location.
			cw.endOfLife(); // Expire the weapon and clean up.
		}
		else
		{
			cw.activate(player, item); // Activate the cursed weapon for the player.
		}
	}
	
	/**
	 * Causes a cursed weapon to drop for the specified killer.<br>
	 * This method retrieves the {@code CursedWeapon} by its ID and triggers the drop logic.
	 * @param itemId The unique identifier of the item to drop.
	 * @param killer The {@code Creature} that killed the target and will receive the drop.
	 */
	public void drop(int itemId, Creature killer)
	{
		final CursedWeapon cw = _cursedWeapons.get(itemId);
		cw.dropIt(killer);
	}
	
	/**
	 * Increases the kill count for a specific cursed weapon.<br>
	 * This method retrieves the {@code CursedWeapon} associated with the provided ID.<br>
	 * It then calls the internal increase logic on that object.
	 * @param itemId The unique identifier of the item to update.
	 */
	public void increaseKills(int itemId)
	{
		final CursedWeapon cw = _cursedWeapons.get(itemId);
		cw.increaseKills();
	}
	
	/**
	 * Retrieves the current level of a cursed weapon.<br>
	 * This method looks up the weapon by its unique ID.
	 * @param itemId The unique identifier of the cursed weapon.
	 * @return The integer level of the requested cursed weapon.
	 */
	public int getLevel(int itemId)
	{
		final CursedWeapon cw = _cursedWeapons.get(itemId);
		return cw.getLevel();
	}
	
	/**
	 * Sends a system message to all online players.<br>
	 * This method uses {@code World.broadcastToAllOnlinePlayers} to deliver the content.
	 * @param sm The {@code SystemMessage} object containing the text to display.
	 */
	public static void announce(SystemMessage sm)
	{
		World.broadcastToAllOnlinePlayers(sm);
	}
	
	/**
	 * Validates and updates the status of cursed weapons for a specific player.<br>
	 * This method checks if the {@code Player} owns an active {@code CursedWeapon}.<br>
	 * If active, it refreshes the weapon data and sends a usage time message to the player.
	 * @param player The {@code Player} object to check.
	 */
	public void checkPlayer(Player player)
	{
		if (player == null)
		{
			return;
		}
		
		for (CursedWeapon cw : _cursedWeapons.values())
		{
			if (cw.isActivated() && (player.getObjectId() == cw.getPlayerId()))
			{
				cw.setPlayer(player);
				cw.setItem(player.getInventory().getItemByItemId(cw.getItemId()));
				cw.giveSkill();
				player.setCursedWeaponEquippedId(cw.getItemId());
				
				final SystemMessage sm = new SystemMessage(SystemMessageId.S1_HAS_S2_MIN_OF_USAGE_TIME_REMAINING);
				sm.addString(cw.getName());
				// sm.addItemName(cw.getItemId());
				sm.addInt((int) ((cw.getEndTime() - System.currentTimeMillis()) / 60000));
				player.sendPacket(sm);
			}
		}
	}
	
	/**
	 * Checks if a player owns an active cursed weapon.<br>
	 * It searches through all managed weapons to find a match for the given ID.
	 * @param ownerId The unique identifier of the player to check.
	 * @return The {@code int} item ID of the owned weapon, or -1 if none is found.
	 */
	public int checkOwnsWeaponId(int ownerId)
	{
		for (CursedWeapon cw : _cursedWeapons.values())
		{
			if (cw.isActivated() && (ownerId == cw.getPlayerId()))
			{
				return cw.getItemId();
			}
		}
		
		return -1;
	}
	
	/**
	 * Removes a specific item from the database.<br>
	 * This method deletes the entry associated with the provided {@code itemId}.<br>
	 * It handles any {@code SQLException} by logging an error message.
	 * @param itemId The unique identifier of the item to remove.
	 */
	public static void removeFromDb(int itemId)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM cursed_weapons WHERE itemId = ?"))
		{
			ps.setInt(1, itemId);
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Failed to remove data: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Saves all current cursed weapon data to the database.<br>
	 * This method iterates through every {@code CursedWeapon} in the manager.<br>
	 * It calls the {@code saveData()} method on each individual weapon.
	 */
	public void saveData()
	{
		for (CursedWeapon cw : _cursedWeapons.values())
		{
			cw.saveData();
		}
	}
	
	/**
	 * Checks if a specific item is currently cursed.<br>
	 * This method looks up the {@code itemId} in the internal map.
	 * @param itemId The unique identifier of the item to check.
	 * @return {@code true} if the item is cursed, otherwise {@code false}.
	 */
	public boolean isCursed(int itemId)
	{
		return _cursedWeapons.containsKey(itemId);
	}
	
	/**
	 * Retrieves all cursed weapons currently managed by this system.
	 * @return A {@code Collection} of {@code CursedWeapon} objects.
	 */
	public Collection<CursedWeapon> getCursedWeapons()
	{
		return _cursedWeapons.values();
	}
	
	/**
	 * Retrieves the unique identifiers for all cursed weapons.<br>
	 * This method returns a set of {@code Integer} values from the internal map.
	 * @return A {@code Set} containing the IDs of all registered cursed weapons.
	 */
	public Set<Integer> getCursedWeaponsIds()
	{
		return _cursedWeapons.keySet();
	}
	
	/**
	 * Retrieves a {@code CursedWeapon} based on the provided item ID.<br>
	 * This method looks up the weapon in the internal map.<br>
	 * It returns {@code null} if no cursed weapon is found for that ID.
	 * @param itemId The unique identifier of the item to look up.
	 * @return The corresponding {@code CursedWeapon} object or {@code null}.
	 */
	public CursedWeapon getCursedWeapon(int itemId)
	{
		return _cursedWeapons.get(itemId);
	}
	
	/**
	 * Grants the passive skill to a specific cursed weapon.<br>
	 * This method retrieves the {@code CursedWeapon} by its ID and applies the skill.<br>
	 * Any errors during the process are caught and ignored.
	 * @param itemId The unique identifier of the item to receive the passive skill.
	 */
	public void givePassive(int itemId)
	{
		try
		{
			_cursedWeapons.get(itemId).giveSkill();
		}
		catch (Exception e)
		{
		}
	}
	
	/**
	 * Retrieves the singleton instance of the {@code CursedWeaponsManager}.<br>
	 * Use this method to access the manager from anywhere in the code.
	 * @return The active {@code CursedWeaponsManager} instance.
	 */
	public static CursedWeaponsManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final CursedWeaponsManager INSTANCE = new CursedWeaponsManager();
	}
}
