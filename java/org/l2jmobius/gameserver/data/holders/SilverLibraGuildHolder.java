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
package org.l2jmobius.gameserver.data.holders;

import java.util.List;

/**
 * Unified holder representing a player's active shop group and its internal slots, as well as containing the structural template for XML rewards.
 * @author Galagard
 */
public class SilverLibraGuildHolder
{
	private final int _groupIndex;
	private final int _endTime; // Unix timestamp for group expiration (nExpired)
	private boolean _shopChecked;
	private final int _discountAdded;
	private final List<SilverLibraSlot> _slots;
	
	/**
	 * Constructor for a player's dynamic shop group/page instance.
	 * @param groupIndex the index of the shop group
	 * @param endTime the expiration timestamp
	 * @param shopChecked the checked/viewed state flag
	 * @param discountAdded the group global dynamic discount
	 * @param slots the 3 generated slots containing individual items
	 */
	public SilverLibraGuildHolder(int groupIndex, int endTime, boolean shopChecked, int discountAdded, List<SilverLibraSlot> slots)
	{
		_groupIndex = groupIndex;
		_endTime = endTime;
		_shopChecked = shopChecked;
		_discountAdded = discountAdded;
		_slots = slots;
	}
	
	/** @return the page/group index */
	public int getGroupIndex()
	{
		return _groupIndex;
	}
	
	/** @return the Unix expiration timestamp */
	public int getEndTime()
	{
		return _endTime;
	}
	
	/** @return {@code true} if the page was viewed */
	public boolean isShopChecked()
	{
		return _shopChecked;
	}
	
	/**
	 * Updates the viewed state of the page.
	 * @param shopChecked the new viewed state
	 */
	public void setShopChecked(boolean shopChecked)
	{
		_shopChecked = shopChecked;
	}
	
	/** @return the page-wide discount */
	public int getDiscountAdded()
	{
		return _discountAdded;
	}
	
	/** @return the generated item slots */
	public List<SilverLibraSlot> getSlots()
	{
		return _slots;
	}
	
	/**
	 * Static inner class representing an active and rolled individual slot inside a player's shop window.
	 */
	/** Represents one generated scroll/reward slot on a page. */
	public static class SilverLibraSlot
	{
		private final int _slotIndex;
		private int _state; // 0: PREPARED (Scroll), 1: OPENED (Revealed), 2: CLOSED (Sold Out)
		private final int _sellItemId;
		private final int _sellAmount;
		private final int _discount;
		private final int _discountFixed;
		private final int _priceItemId;
		private final long _totalPrice;
		
		/**
		 * Creates a generated shop slot.
		 * @param slotIndex the slot index
		 * @param state the slot state
		 * @param sellItemId the reward item identifier
		 * @param sellAmount the reward amount
		 * @param discount the dynamic discount
		 * @param discountFixed the fixed discount
		 * @param priceItemId the currency item identifier
		 * @param totalPrice the final price
		 */
		public SilverLibraSlot(int slotIndex, int state, int sellItemId, int sellAmount, int discount, int discountFixed, int priceItemId, long totalPrice)
		{
			_slotIndex = slotIndex;
			_state = state;
			_sellItemId = sellItemId;
			_sellAmount = sellAmount;
			_discount = discount;
			_discountFixed = discountFixed;
			_priceItemId = priceItemId;
			_totalPrice = totalPrice;
		}
		
		/** @return the slot index */
		public int getSlotIndex()
		{
			return _slotIndex;
		}
		
		/** @return the current slot state */
		public int getState()
		{
			return _state;
		}
		
		/** @param state the new slot state */
		public void setState(int state)
		{
			_state = state;
		}
		
		/** @return the reward item identifier */
		public int getSellItemId()
		{
			return _sellItemId;
		}
		
		/** @return the reward amount */
		public int getSellAmount()
		{
			return _sellAmount;
		}
		
		/** @return the dynamic discount */
		public int getDiscount()
		{
			return _discount;
		}
		
		/** @return the fixed discount */
		public int getDiscountFixed()
		{
			return _discountFixed;
		}
		
		/** @return the currency item identifier */
		public int getPriceItemId()
		{
			return _priceItemId;
		}
		
		/** @return the final price */
		public long getTotalPrice()
		{
			return _totalPrice;
		}
	}
	
	/**
	 * Static inner class representing a raw template item pool loaded from XML configuration.
	 */
	/** Represents one reward product loaded from XML. */
	public static class SilverLibraRewardProduct
	{
		private final int _itemId;
		private final int _minAmount;
		private final int _maxAmount;
		private final double _chance;
		private final int _discount;
		private final int _discountFixed;
		private final int _priceItemId;
		private final long _basePrice;
		
		/**
		 * Creates an XML reward product template.
		 * @param itemId the reward item identifier
		 * @param minAmount the minimum reward amount
		 * @param maxAmount the maximum reward amount
		 * @param chance the selection weight
		 * @param discount the dynamic discount
		 * @param discountFixed the fixed discount
		 * @param priceItemId the currency item identifier
		 * @param basePrice the configured base price
		 */
		public SilverLibraRewardProduct(int itemId, int minAmount, int maxAmount, double chance, int discount, int discountFixed, int priceItemId, long basePrice)
		{
			_itemId = itemId;
			_minAmount = minAmount;
			_maxAmount = maxAmount;
			_chance = chance;
			_discount = discount;
			_discountFixed = discountFixed;
			_priceItemId = priceItemId;
			_basePrice = basePrice;
		}
		
		/** @return the reward item identifier */
		public int getItemId()
		{
			return _itemId;
		}
		
		/** @return the minimum reward amount */
		public int getMinAmount()
		{
			return _minAmount;
		}
		
		/** @return the maximum reward amount */
		public int getMaxAmount()
		{
			return _maxAmount;
		}
		
		/** @return the selection weight */
		public double getChance()
		{
			return _chance;
		}
		
		/** @return the dynamic discount */
		public int getDiscount()
		{
			return _discount;
		}
		
		/** @return the fixed discount */
		public int getDiscountFixed()
		{
			return _discountFixed;
		}
		
		/** @return the currency item identifier */
		public int getPriceItemId()
		{
			return _priceItemId;
		}
		
		/** @return the configured base price */
		public long getBasePrice()
		{
			return _basePrice;
		}
	}
}
