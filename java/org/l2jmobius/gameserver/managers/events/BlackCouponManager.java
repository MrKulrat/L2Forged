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
package org.l2jmobius.gameserver.managers.events;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.enums.BlackCouponRestoreCategory;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.holders.ItemRestoreHolder;

/**
 * Manages the logic and data for black coupons in the game.<br>
 * This class handles coupon restoration, categories, and item associations.<br>
 * It provides methods to interact with {@code BlackCouponRestoreCategory} and related items.
 */
public class BlackCouponManager
{
	private static final Logger LOGGER = Logger.getLogger(BlackCouponManager.class.getName());
	
	private ItemHolder _coupon;
	private int _multisellId;
	private final Map<Integer, EnumMap<BlackCouponRestoreCategory, List<ItemRestoreHolder>>> _playerRecords = new HashMap<>();
	private final Map<Integer, Map<BlackCouponRestoreCategory, Integer>> _xmlRestoreList = new HashMap<>();
	private final List<ItemRestoreHolder> _holdersToStore = new ArrayList<>();
	private final List<ItemRestoreHolder> _holdersToDelete = new ArrayList<>();
	private boolean _restoreIdFromXml;
	private boolean _eventPeriod;
	private final long[] _dateRange =
	{
		1651134344000L,
		2524608000000L
	};
	
	/**
	 * Default constructor for the {@code BlackCouponManager} class.<br>
	 * This initializes a new instance of the manager to handle black coupon events.
	 */
	protected BlackCouponManager()
	{
	}
	
	/**
	 * Sets the primary coupon item for this manager.<br>
	 * This method updates the internal {@code _coupon} field.
	 * @param coupon The {@code ItemHolder} to be set as the coupon.
	 */
	public void setCouponItem(ItemHolder coupon)
	{
		_coupon = coupon;
	}
	
	/**
	 * Retrieves the unique identifier for the black coupon.<br>
	 * This value is obtained from the current {@code ItemHolder}.
	 * @return The {@code int} ID of the black coupon.
	 */
	public int getBlackCouponId()
	{
		return _coupon.getId();
	}
	
	/**
	 * Retrieves the current quantity of black coupons.<br>
	 * This method calls {@code getCount()} on the internal {@code ItemHolder}.
	 * @return The total number of black coupons available.
	 */
	public long getBlackCouponCount()
	{
		return _coupon.getCount();
	}
	
	/**
	 * Sets the unique identifier for the multisell item.<br>
	 * This value is used to identify which items are associated with this manager.
	 * @param id The {@code int} ID of the multisell item.
	 */
	public void setMultisellId(int id)
	{
		_multisellId = id;
	}
	
	/**
	 * Retrieves the unique identifier for the multisell item.<br>
	 * This value is used to identify which multisell entry this coupon belongs to.
	 * @return The {@code int} ID of the multisell item.
	 */
	public int getMultisellId()
	{
		return _multisellId;
	}
	
	/**
	 * Sets whether the system should use XML data to determine restore IDs.<br>
	 * This method updates the internal configuration for item restoration.
	 * @param restoreIdByXml Set to {@code true} to use XML, or {@code false} to use default values.
	 */
	public void setRestoreIdFromXml(boolean restoreIdByXml)
	{
		_restoreIdFromXml = restoreIdByXml;
	}
	
	/**
	 * Updates the internal list of XML restore data.<br>
	 * This method adds all entries from the provided map to the existing collection.
	 * @param list The map containing the new restore categories and their associated values.
	 */
	public void setXmlRestoreList(Map<Integer, Map<BlackCouponRestoreCategory, Integer>> list)
	{
		_xmlRestoreList.putAll(list);
	}
	
	/**
	 * Updates the active status of the event.<br>
	 * This method sets whether the event is currently running or not.
	 * @param status The new status to set. Use {@code true} to enable and {@code false} to disable.
	 */
	public void setEventStatus(boolean status)
	{
		_eventPeriod = status;
	}
	
	/**
	 * Checks if the event is currently active.<br>
	 * Returns {@code true} if the event period is enabled.<br>
	 * Returns {@code false} if the event period is disabled.
	 * @return The current status of the event as a {@code boolean}.
	 */
	public boolean getEventStatus()
	{
		return _eventPeriod;
	}
	
	/**
	 * Sets the start and end timestamps for the event.<br>
	 * This defines the period during which the event is active.
	 * @param first The starting timestamp.
	 * @param second The ending timestamp.
	 */
	public void setDateRange(long first, long second)
	{
		_dateRange[0] = first;
		_dateRange[1] = second;
	}
	
	/**
	 * Checks if the provided time falls within the active event range.<br>
	 * It compares the {@code addTime} against the start and end dates.
	 * @param addTime The timestamp to check.
	 * @return {@code true} if the time is within the range, {@code false} otherwise.
	 */
	public boolean isInEventRange(long addTime)
	{
		return (_dateRange[0] < addTime) && (_dateRange[1] > addTime);
	}
	
	/**
	 * Retrieves the restoration category for a specific item.<br>
	 * This method checks if the item is a weapon, armor, accessory, or miscellaneous.<br>
	 * It also considers custom mappings if XML restore mode is enabled.
	 * @param itemId The unique identifier of the item to check.
	 * @return The corresponding {@code BlackCouponRestoreCategory} or {@code null} if not found.
	 */
	public BlackCouponRestoreCategory getCategoryByItemId(int itemId)
	{
		final ItemTemplate item = ItemData.getInstance().getTemplate(itemId);
		if (_restoreIdFromXml)
		{
			if (_xmlRestoreList.containsKey(itemId))
			{
				final Iterator<BlackCouponRestoreCategory> iterator = _xmlRestoreList.get(item.getId()).keySet().iterator();
				return iterator.hasNext() ? iterator.next() : null;
			}
			
			return null;
		}
		
		if (item.isWeapon() || item.isMagicWeapon())
		{
			return BlackCouponRestoreCategory.WEAPON;
		}
		
		if (item.isArmor())
		{
			return BlackCouponRestoreCategory.ARMOR;
		}
		
		final BodyPart bodyPart = item.getBodyPart();
		if ((bodyPart == BodyPart.L_EAR) || (bodyPart == BodyPart.R_EAR) || (bodyPart == BodyPart.LR_EAR) || (bodyPart == BodyPart.L_FINGER) || (bodyPart == BodyPart.R_FINGER) || (bodyPart == BodyPart.LR_FINGER) || (bodyPart == BodyPart.NECK) || (bodyPart == BodyPart.ALLDRESS))
		{
			return BlackCouponRestoreCategory.BOSS_ACCESSORIES;
		}
		
		return BlackCouponRestoreCategory.MISC;
	}
	
	/**
	 * Retrieves the list of items to be restored for a specific player.<br>
	 * It filters the results based on the provided category.
	 * @param ownerId The unique identifier of the player.
	 * @param category The {@code BlackCouponRestoreCategory} to filter by.
	 * @return A {@code List} of {@code ItemRestoreHolder} objects or an empty list if none are found.
	 */
	public List<ItemRestoreHolder> getRestoreItems(int ownerId, BlackCouponRestoreCategory category)
	{
		final EnumMap<BlackCouponRestoreCategory, List<ItemRestoreHolder>> ownerMap = _playerRecords.get(ownerId);
		if (ownerMap == null)
		{
			return Collections.emptyList();
		}
		
		return ownerMap.getOrDefault(category, Collections.emptyList());
	}
	
	/**
	 * Removes all black coupon records for a specific player.<br>
	 * This method deletes pending removals from the database.<br>
	 * It also saves any new records to the database before clearing the cache.<br>
	 * Finally, it removes the player's data from the internal map.
	 * @param ownerId The unique identifier of the player whose records are being removed.
	 */
	public synchronized void removePlayerRecords(int ownerId)
	{
		final List<ItemRestoreHolder> toDelete = _holdersToDelete.stream().filter(holder -> holder.getOwnerId() == ownerId).toList();
		if (!toDelete.isEmpty())
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("DELETE FROM `black_coupon` WHERE owner_id = ? AND item_id = ? AND enchant_level = ? AND add_time = ?"))
			{
				for (ItemRestoreHolder holder : toDelete)
				{
					ps.setInt(1, holder.getOwnerId());
					ps.setInt(2, holder.getDestroyedItemId());
					ps.setShort(3, holder.getEnchantLevel());
					ps.setLong(4, holder.getDestroyDate());
					ps.addBatch();
				}
				
				ps.executeBatch();
			}
			catch (Exception e)
			{
				LOGGER.warning(getClass().getSimpleName() + ": Problem deleting player records before removal. " + e.getMessage());
			}
			
			_holdersToDelete.removeAll(toDelete);
		}
		
		final List<ItemRestoreHolder> toStore = _holdersToStore.stream().filter(holder -> holder.getOwnerId() == ownerId).toList();
		if (!toStore.isEmpty())
		{
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("REPLACE INTO `black_coupon` (`owner_id`, `item_id`, `enchant_level`, `add_time`) values (?, ?, ?, ?)"))
			{
				for (ItemRestoreHolder holder : toStore)
				{
					if (!holder.needToStore())
					{
						continue;
					}
					
					ps.setInt(1, holder.getOwnerId());
					ps.setInt(2, holder.getDestroyedItemId());
					ps.setShort(3, holder.getEnchantLevel());
					ps.setLong(4, holder.getDestroyDate());
					ps.addBatch();
					
					holder.setNeedToStore(false);
				}
				
				ps.executeBatch();
			}
			catch (Exception e)
			{
				LOGGER.warning(getClass().getSimpleName() + ": Problem storing player records before removal. " + e.getMessage());
			}
			
			_holdersToStore.removeAll(toStore);
		}
		
		_playerRecords.remove(ownerId);
	}
	
	/**
	 * Loads the black coupon restoration records for a specific player from the database.<br>
	 * This method populates the internal record map if the event is currently active.<br>
	 * It filters out items that are marked for deletion during the loading process.
	 * @param ownerId The unique identifier of the player whose records need to be restored.
	 */
	public synchronized void restorePlayerRecords(int ownerId)
	{
		if (!_eventPeriod)
		{
			return;
		}
		
		final EnumMap<BlackCouponRestoreCategory, List<ItemRestoreHolder>> formedMap = new EnumMap<>(BlackCouponRestoreCategory.class);
		formedMap.put(BlackCouponRestoreCategory.WEAPON, new ArrayList<>());
		formedMap.put(BlackCouponRestoreCategory.ARMOR, new ArrayList<>());
		formedMap.put(BlackCouponRestoreCategory.BOSS_ACCESSORIES, new ArrayList<>());
		formedMap.put(BlackCouponRestoreCategory.MISC, new ArrayList<>());
		try (Connection conn = DatabaseFactory.getConnection();
			PreparedStatement ps = conn.prepareStatement("SELECT * FROM `black_coupon` WHERE `owner_id` = ?"))
		{
			ps.setInt(1, ownerId);
			
			final ResultSet rs = ps.executeQuery();
			while (rs.next())
			{
				final int item_id = rs.getInt("item_id");
				final BlackCouponRestoreCategory category = getCategoryByItemId(item_id);
				if (category == null)
				{
					continue;
				}
				
				final int owner_id = rs.getInt("owner_id");
				final short enchant_level = rs.getShort("enchant_level");
				final long destroyTime = rs.getLong("add_time");
				final ItemRestoreHolder holder = new ItemRestoreHolder(owner_id, item_id, enchant_level, destroyTime, false);
				final Optional<Integer> any = _xmlRestoreList.get(item_id).values().stream().findAny();
				holder.setRepairItemId(any.orElseGet(holder::getDestroyedItemId));
				
				if (!_holdersToDelete.isEmpty())
				{
					if (_holdersToDelete.stream().anyMatch(h -> (h.getOwnerId() == owner_id) && (h.getDestroyDate() == destroyTime) && (h.getDestroyedItemId() == item_id) && (h.getEnchantLevel() == enchant_level)))
					{
						continue;
					}
				}
				
				formedMap.get(category).add(holder);
			}
			
			ps.closeOnCompletion();
		}
		catch (Exception e)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Problem loading event player records. " + e.getMessage());
		}
		
		_playerRecords.put(ownerId, formedMap);
	}
	
	/**
	 * Creates a new record for an item restoration.<br>
	 * This method adds the item to the storage list and maps it to the correct category.<br>
	 * It handles logic for repair items based on XML configurations.
	 * @param objectId The unique identifier of the owner.
	 * @param itemId The unique identifier of the item.
	 * @param enchantLevel The current enchantment level of the item.
	 */
	public synchronized void createNewRecord(int objectId, int itemId, short enchantLevel)
	{
		final ItemRestoreHolder holder = new ItemRestoreHolder(objectId, itemId, enchantLevel, System.currentTimeMillis(), true);
		_holdersToStore.add(holder);
		
		if (!_eventPeriod)
		{
			return;
		}
		
		final BlackCouponRestoreCategory category = getCategoryByItemId(itemId);
		if (category == null)
		{
			return;
		}
		
		final Optional<Integer> any = _xmlRestoreList.getOrDefault(itemId, Collections.emptyMap()).values().stream().findAny();
		holder.setRepairItemId(any.orElseGet(holder::getDestroyedItemId));
		
		final EnumMap<BlackCouponRestoreCategory, List<ItemRestoreHolder>> playerRecords = _playerRecords.computeIfAbsent(objectId, _ -> new EnumMap<>(BlackCouponRestoreCategory.class));
		playerRecords.computeIfAbsent(category, _ -> new ArrayList<>()).add(holder);
	}
	
	/**
	 * Adds an {@code ItemRestoreHolder} to the deletion queue.<br>
	 * This method removes the holder from the active player records.<br>
	 * It also updates the storage status of the holder if necessary.
	 * @param category The {@code BlackCouponRestoreCategory} associated with the item.
	 * @param holder The {@code ItemRestoreHolder} to be marked for deletion.
	 */
	public synchronized void addToDelete(BlackCouponRestoreCategory category, ItemRestoreHolder holder)
	{
		if (holder.needToStore())
		{
			holder.setNeedToStore(false);
			_holdersToStore.remove(holder);
		}
		
		_holdersToDelete.add(holder);
		_playerRecords.get(holder.getOwnerId()).get(category).remove(holder);
	}
	
	/**
	 * Saves the current state of restore holders to the database.<br>
	 * This method first clears temporary data and then persists the records.
	 */
	public void storeMe()
	{
		deleteRestoreHolders();
		saveRestoreHolders();
	}
	
	/**
	 * Removes the specified items from the database.<br>
	 * This method processes all holders stored in the {@code _holdersToDelete} list.<br>
	 * It uses a batch delete operation to update the {@code black_coupon} table.<br>
	 * The internal deletion list is cleared after the operation completes.
	 */
	private synchronized void deleteRestoreHolders()
	{
		if (_holdersToDelete.isEmpty())
		{
			return;
		}
		
		try (Connection conn = DatabaseFactory.getConnection();
			PreparedStatement ps = conn.prepareStatement("DELETE FROM `black_coupon` WHERE owner_id = ? AND item_id = ? AND enchant_level = ? AND add_time = ?"))
		{
			for (ItemRestoreHolder holder : _holdersToDelete)
			{
				ps.setInt(1, holder.getOwnerId());
				ps.setInt(2, holder.getDestroyedItemId());
				ps.setShort(3, holder.getEnchantLevel());
				ps.setLong(4, holder.getDestroyDate());
				ps.addBatch();
			}
			
			ps.executeBatch();
			ps.closeOnCompletion();
		}
		catch (Exception e)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Problem deleting event player records. " + e.getMessage());
		}
		
		_holdersToDelete.clear();
	}
	
	/**
	 * Saves the pending item restore records to the database.<br>
	 * This method processes all items in the {@code _holdersToStore} list.<br>
	 * It uses a batch update to insert or replace data in the {@code black_coupon} table.<br>
	 * The internal storage list is cleared after the operation completes.
	 */
	private synchronized void saveRestoreHolders()
	{
		if (_holdersToStore.isEmpty())
		{
			return;
		}
		
		try (Connection conn = DatabaseFactory.getConnection();
			PreparedStatement ps = conn.prepareStatement("REPLACE INTO `black_coupon` (`owner_id`, `item_id`, `enchant_level`, `add_time`) values (?, ?, ?, ?)"))
		{
			for (ItemRestoreHolder holder : _holdersToStore)
			{
				if (!holder.needToStore())
				{
					continue;
				}
				
				ps.setInt(1, holder.getOwnerId());
				ps.setInt(2, holder.getDestroyedItemId());
				ps.setShort(3, holder.getEnchantLevel());
				ps.setLong(4, holder.getDestroyDate());
				ps.addBatch();
				
				holder.setNeedToStore(false);
			}
			
			ps.executeBatch();
			ps.closeOnCompletion();
		}
		catch (Exception e)
		{
			LOGGER.warning(getClass().getSimpleName() + ": Problem storing event player records. " + e.getMessage());
		}
		
		_holdersToStore.clear();
	}
	
	/**
	 * Retrieves the singleton instance of {@code BlackCouponManager}.<br>
	 * This provides a global point of access to the manager.
	 * @return The single instance of {@code BlackCouponManager}.
	 */
	public static BlackCouponManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final BlackCouponManager INSTANCE = new BlackCouponManager();
	}
}
