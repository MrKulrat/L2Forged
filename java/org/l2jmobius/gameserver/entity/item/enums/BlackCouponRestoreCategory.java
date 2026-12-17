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
package org.l2jmobius.gameserver.entity.item.enums;

/**
 * Defines the categories for items that can be restored via black coupons.<br>
 * This enum is used to identify which types of items are eligible for restoration.
 */
public enum BlackCouponRestoreCategory
{
	WEAPON(5, 98022),
	ARMOR(6, 98022),
	BOSS_ACCESSORIES(7, 98022),
	MISC(8, 98022);
	
	final int _id;
	final int _couponId;
	
	/**
	 * Creates a new instance of {@code BlackCouponRestoreCategory}.<br>
	 * This constructor initializes the category with its unique identifiers.
	 * @param id The unique identifier for the category.
	 * @param couponId The associated coupon identifier.
	 */
	private BlackCouponRestoreCategory(int id, int couponId)
	{
		_id = id;
		_couponId = couponId;
	}
	
	/**
	 * Retrieves the unique category identifier.<br>
	 * This value corresponds to the {@code _id} field of the {@code BlackCouponRestoreCategory}.
	 * @return The integer ID of the category.
	 */
	public int getCategoryID()
	{
		return _id;
	}
	
	/**
	 * Retrieves the unique identifier for the coupon.<br>
	 * This value is used to identify specific types of coupons in the system.
	 * @return The {@code int} value representing the coupon ID.
	 */
	public int getCouponId()
	{
		return _couponId;
	}
	
	/**
	 * Retrieves a {@code BlackCouponRestoreCategory} based on its unique ID.<br>
	 * This method searches through all available categories.<br>
	 * It returns the matching category if found.
	 * @param id The unique identifier of the category to find.
	 * @return The corresponding {@code BlackCouponRestoreCategory} or {@code null} if no match exists.
	 */
	public static BlackCouponRestoreCategory getCategoryById(int id)
	{
		for (BlackCouponRestoreCategory category : values())
		{
			if (category.getCategoryID() == id)
			{
				return category;
			}
		}
		
		return null;
	}
}
