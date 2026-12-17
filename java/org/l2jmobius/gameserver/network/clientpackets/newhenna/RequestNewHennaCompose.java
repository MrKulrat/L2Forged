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
package org.l2jmobius.gameserver.network.clientpackets.newhenna;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.xml.HennaCombinationData;
import org.l2jmobius.gameserver.data.xml.HennaData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HennaList;
import org.l2jmobius.gameserver.entity.item.combination.CombinationItemType;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.henna.CombinationHenna;
import org.l2jmobius.gameserver.entity.item.henna.CombinationHennaReward;
import org.l2jmobius.gameserver.entity.item.henna.Henna;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.newhenna.NewHennaList;
import org.l2jmobius.gameserver.network.serverpackets.newhenna.NewHennaPotenCompose;

/**
 * Handles the client request to compose a new {@code Henna} item.<br>
 * This packet triggers the combination logic for specific henna types.
 * @author Index, Serenitty
 */
public class RequestNewHennaCompose extends ClientPacket
{
	private int _slotOneIndex;
	private int _slotOneItemId;
	private int _slotTwoItemId;
	
	@Override
	protected void readImpl()
	{
		_slotOneIndex = readInt();
		_slotOneItemId = readInt();
		_slotTwoItemId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final Inventory inventory = player.getInventory();
		final HennaList hennas = player.getHennaList();
		if ((hennas.get(_slotOneIndex) == null) || ((_slotOneItemId != -1) && (inventory.getItemByObjectId(_slotOneItemId) == null)) || ((_slotTwoItemId != -1) && (inventory.getItemByObjectId(_slotTwoItemId) == null)))
		{
			return;
		}
		
		final Henna henna = hennas.get(_slotOneIndex);
		final int dyeId = henna.getDyeId();
		final CombinationHenna combinationHennas = getCombination(dyeId, inventory);
		if (combinationHennas == null)
		{
			player.sendPacket(new NewHennaPotenCompose(dyeId, -1, false));
			return;
		}
		
		// Validate both outcomes up front so a misconfigured recipe fails before anything is consumed.
		final CombinationHennaReward successReward = combinationHennas.getReward(CombinationItemType.ON_SUCCESS);
		final CombinationHennaReward failureReward = combinationHennas.getReward(CombinationItemType.ON_FAILURE);
		if ((successReward == null) || (failureReward == null) || (HennaData.getInstance().getHenna(successReward.getHennaId()) == null) || (HennaData.getInstance().getHenna(failureReward.getHennaId()) == null))
		{
			PacketLogger.info(getClass().getSimpleName() + ": " + player + " attempted to compose henna with incomplete reward data!" + System.lineSeparator() + "Henna DyeId: " + dyeId);
			player.sendPacket(new NewHennaPotenCompose(dyeId, -1, false));
			return;
		}
		
		final long commission = combinationHennas.getCommission();
		if (commission > player.getAdena())
		{
			player.sendPacket(new NewHennaPotenCompose(dyeId, -1, false));
			return;
		}
		
		final ItemHolder one = new ItemHolder(combinationHennas.getItemOne(), combinationHennas.getCountOne());
		final ItemHolder two = new ItemHolder(combinationHennas.getItemTwo(), combinationHennas.getCountTwo());
		final boolean consumeItemOne = one.getId() > 0;
		final boolean consumeItemTwo = two.getId() > 0;
		if ((_slotOneItemId != -1) && (_slotTwoItemId != -1) && !isValidCombinationItem(inventory.getItemByObjectId(_slotOneItemId).getId(), one.getId(), two.getId()) && !isValidCombinationItem(inventory.getItemByObjectId(_slotTwoItemId).getId(), one.getId(), two.getId()))
		{
			PacketLogger.info(getClass().getSimpleName() + ": " + player + " has modified client or combination data is outdated!" + System.lineSeparator() + "Henna DyeId: " + dyeId + " ItemOne: " + combinationHennas.getItemOne() + " ItemTwo: " + combinationHennas.getItemTwo());
			player.sendPacket(new NewHennaPotenCompose(dyeId, -1, false));
			return;
		}
		
		if ((consumeItemOne && ((inventory.getItemByItemId(one.getId()) == null) || (inventory.getItemByItemId(one.getId()).getCount() < one.getCount()))) || (consumeItemTwo && ((inventory.getItemByItemId(two.getId()) == null) || (inventory.getItemByItemId(two.getId()).getCount() < two.getCount()))))
		{
			player.sendPacket(new NewHennaPotenCompose(dyeId, -1, false));
			return;
		}
		
		if (((commission > 0) && !player.destroyItemByItemId(ItemProcessType.FEE, Inventory.ADENA_ID, commission, player, true)) || (consumeItemOne && !player.destroyItemByItemId(ItemProcessType.FEE, one.getId(), one.getCount(), player, true)) || (consumeItemTwo && !player.destroyItemByItemId(ItemProcessType.FEE, two.getId(), two.getCount(), player, true)))
		{
			player.sendPacket(new NewHennaPotenCompose(dyeId, -1, false));
			return;
		}
		
		if (Rnd.get(0, 100) <= combinationHennas.getChance())
		{
			hennas.remove(_slotOneIndex, false);
			hennas.add(_slotOneIndex, HennaData.getInstance().getHenna(successReward.getHennaId()));
			if ((successReward.getId() > 0) && (successReward.getCount() > 0))
			{
				player.addItem(ItemProcessType.REWARD, successReward.getId(), successReward.getCount(), null, false);
			}
			player.sendPacket(new NewHennaPotenCompose(successReward.getHennaId(), successReward.getId() > 0 ? successReward.getId() : -1, true));
		}
		else
		{
			if (dyeId != failureReward.getHennaId())
			{
				hennas.remove(_slotOneIndex, false);
				hennas.add(_slotOneIndex, HennaData.getInstance().getHenna(failureReward.getHennaId()));
			}
			
			if ((failureReward.getId() > 0) && (failureReward.getCount() > 0))
			{
				player.addItem(ItemProcessType.REWARD, failureReward.getId(), failureReward.getCount(), null, false);
			}
			player.sendPacket(new NewHennaPotenCompose(failureReward.getHennaId(), failureReward.getId() > 0 ? failureReward.getId() : -1, false));
		}
		
		player.sendPacket(new NewHennaList(player, 1));
	}
	
	/**
	 * Checks if a specific item is valid for a combination.<br>
	 * It verifies that the {@code itemId} is greater than {@code 0}.<br>
	 * It also ensures the {@code itemId} matches either {@code itemOneId} or {@code itemTwoId}.
	 * @param itemId The ID of the item to check.
	 * @param itemOneId The ID of the first required item.
	 * @param itemTwoId The ID of the second required item.
	 * @return {@code true} if the combination is valid, otherwise {@code false}.
	 */
	private boolean isValidCombinationItem(int itemId, int itemOneId, int itemTwoId)
	{
		return (itemId > 0) && ((itemId == itemOneId) || (itemId == itemTwoId));
	}
	
	/**
	 * Retrieves a {@code CombinationHenna} based on the provided ID and inventory.<br>
	 * It searches for a match that satisfies the client items first.<br>
	 * If no exact match is found, it returns a valid fallback combination.
	 * @param hennaId The unique identifier of the henna to find.
	 * @param inventory The {@code Inventory} used to check for required items.
	 * @return The matching {@code CombinationHenna} or {@code null} if none exist.
	 */
	private CombinationHenna getCombination(int hennaId, Inventory inventory)
	{
		CombinationHenna fallback = null;
		for (CombinationHenna combination : HennaCombinationData.getInstance().getHenna())
		{
			if (combination.getHenna() != hennaId)
			{
				continue;
			}
			
			if (matchesClientItems(combination, inventory))
			{
				return combination;
			}
			
			if ((fallback == null) && hasRequiredItems(combination, inventory))
			{
				fallback = combination;
			}
		}
		
		return fallback;
	}
	
	/**
	 * Checks if the items selected by the client match a specific {@code CombinationHenna}.<br>
	 * It verifies that the IDs provided in the packet correspond to valid components.<br>
	 * The method also ensures that at least one item was selected and all requirements are met.
	 * @param combination The {@code CombinationHenna} data to compare against.
	 * @param inventory The {@code Inventory} containing the player's items.
	 * @return {@code true} if the client items match the combination requirements, {@code false} otherwise.
	 */
	private boolean matchesClientItems(CombinationHenna combination, Inventory inventory)
	{
		boolean hasClientItem = false;
		if (_slotOneItemId != -1)
		{
			hasClientItem = true;
			if (!isValidCombinationItem(inventory.getItemByObjectId(_slotOneItemId).getId(), combination.getItemOne(), combination.getItemTwo()))
			{
				return false;
			}
		}
		
		if (_slotTwoItemId != -1)
		{
			hasClientItem = true;
			if (!isValidCombinationItem(inventory.getItemByObjectId(_slotTwoItemId).getId(), combination.getItemOne(), combination.getItemTwo()))
			{
				return false;
			}
		}
		
		return hasClientItem && hasRequiredItems(combination, inventory);
	}
	
	/**
	 * Checks if the player has all necessary items for a specific henna recipe.<br>
	 * It verifies both required item types and their minimum quantities.
	 * @param combination The {@code CombinationHenna} data containing requirements.
	 * @param inventory The {@code Inventory} to check for items.
	 * @return {@code true} if all items are present, otherwise {@code false}.
	 */
	private boolean hasRequiredItems(CombinationHenna combination, Inventory inventory)
	{
		return hasItem(inventory, combination.getItemOne(), combination.getCountOne()) && hasItem(inventory, combination.getItemTwo(), combination.getCountTwo());
	}
	
	/**
	 * Checks if the {@code Inventory} contains a specific item.<br>
	 * It verifies if the item exists and has at least the required amount.<br>
	 * If the {@code itemId} is less than or equal to 0, it returns {@code true}.
	 * @param inventory The {@code Inventory} to search in.
	 * @param itemId The unique ID of the item to find.
	 * @param count The minimum quantity required.
	 * @return {@code true} if the item exists with enough quantity or if the ID is invalid; {@code false} otherwise.
	 */
	private boolean hasItem(Inventory inventory, int itemId, long count)
	{
		return (itemId <= 0) || ((inventory.getItemByItemId(itemId) != null) && (inventory.getItemByItemId(itemId).getCount() >= count));
	}
}
