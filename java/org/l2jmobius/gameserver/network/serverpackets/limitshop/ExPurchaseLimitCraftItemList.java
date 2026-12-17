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
package org.l2jmobius.gameserver.network.serverpackets.limitshop;

import java.util.Calendar;
import java.util.Collection;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.holders.LimitShopProductHolder;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.variables.AccountVariables;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet is sent to the client to provide a list of items that can be crafted via the limit shop.<br>
 * It contains the necessary data for the client to display these specific craftable products.
 * @author Galagard
 */
public class ExPurchaseLimitCraftItemList extends ServerPacket
{
	private final Player _player;
	private final int _page;
	private final int _totalPages;
	private final Collection<LimitShopProductHolder> _products;
	
	/**
	 * Creates a packet to display the limited craft items. <br>
	 * This is used for paginated shop views.
	 * @param player The {@code Player} receiving the packet.
	 * @param page The current page number being displayed.
	 * @param totalPages The total number of pages available.
	 * @param products The collection of {@code LimitShopProductHolder} items to display.
	 */
	public ExPurchaseLimitCraftItemList(Player player, int page, int totalPages, Collection<LimitShopProductHolder> products)
	{
		_player = player;
		_page = page;
		_totalPages = totalPages;
		_products = products;
	}
	
	/**
	 * Calculates the number of seconds remaining until a product limit resets.<br>
	 * It checks if the limit is daily, weekly, or monthly and determines the next reset time.<br>
	 * If the limit is permanent or does not exist, it returns 0.
	 * @param product The {@code LimitShopProductHolder} to check for limits.
	 * @return The number of seconds remaining until the next reset.
	 */
	private int getRemainingSeconds(LimitShopProductHolder product)
	{
		// Permanent limits never reset.
		if (product.getAccountBuyLimit() > 0)
		{
			return 0;
		}
		
		final Calendar now = Calendar.getInstance();
		final Calendar nextReset = Calendar.getInstance();
		
		// Daily limit - resets at midnight.
		if (product.getAccountDailyLimit() > 0)
		{
			nextReset.add(Calendar.DAY_OF_MONTH, 1);
			nextReset.set(Calendar.HOUR_OF_DAY, 0);
			nextReset.set(Calendar.MINUTE, 0);
			nextReset.set(Calendar.SECOND, 0);
			nextReset.set(Calendar.MILLISECOND, 0);
		}
		// Weekly limit - resets on Wednesday at 06:30.
		else if (product.getAccountWeeklyLimit() > 0)
		{
			nextReset.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
			nextReset.set(Calendar.HOUR_OF_DAY, 6);
			nextReset.set(Calendar.MINUTE, 30);
			nextReset.set(Calendar.SECOND, 0);
			nextReset.set(Calendar.MILLISECOND, 0);
			
			// If it's already past Wednesday 06:30 this week, go to next Wednesday.
			if (nextReset.getTimeInMillis() <= now.getTimeInMillis())
			{
				nextReset.add(Calendar.WEEK_OF_YEAR, 1);
			}
		}
		// Monthly limit - resets on 1st of next month at midnight.
		else if (product.getAccountMonthlyLimit() > 0)
		{
			nextReset.add(Calendar.MONTH, 1);
			nextReset.set(Calendar.DAY_OF_MONTH, 1);
			nextReset.set(Calendar.HOUR_OF_DAY, 0);
			nextReset.set(Calendar.MINUTE, 0);
			nextReset.set(Calendar.SECOND, 0);
			nextReset.set(Calendar.MILLISECOND, 0);
		}
		else
		{
			return 0; // No limit.
		}
		
		// Calculate difference in seconds.
		final long diffMillis = nextReset.getTimeInMillis() - now.getTimeInMillis();
		return (int) (diffMillis / 1000);
	}
	
	/**
	 * Determines the start time or flag for a product's purchase limit.<br>
	 * Returns {@code 0} if the limit is permanent.<br>
	 * Returns {@code 1} if the limit is daily.<br>
	 * Returns a Unix timestamp for weekly or monthly limits.
	 * @param product The {@code LimitShopProductHolder} to check.
	 * @return The start time as an {@code int} or a status flag.
	 */
	private int getStartTime(LimitShopProductHolder product)
	{
		// Permanent limits have no period.
		if (product.getAccountBuyLimit() > 0)
		{
			return 0;
		}
		
		// Daily: return flag 1 for countdown display.
		if (product.getAccountDailyLimit() > 0)
		{
			return 1;
		}
		
		// Weekly and Monthly: return period start timestamp.
		final Calendar periodStart = Calendar.getInstance();
		
		if (product.getAccountWeeklyLimit() > 0)
		{
			periodStart.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
			periodStart.set(Calendar.HOUR_OF_DAY, 6);
			periodStart.set(Calendar.MINUTE, 30);
			periodStart.set(Calendar.SECOND, 0);
			periodStart.set(Calendar.MILLISECOND, 0);
			
			// If result is in the future (e.g., today is Monday/Tuesday), go back one week.
			final Calendar now = Calendar.getInstance();
			if (periodStart.getTimeInMillis() > now.getTimeInMillis())
			{
				periodStart.add(Calendar.WEEK_OF_YEAR, -1);
			}
		}
		else if (product.getAccountMonthlyLimit() > 0)
		{
			periodStart.set(Calendar.DAY_OF_MONTH, 1);
			periodStart.set(Calendar.HOUR_OF_DAY, 0);
			periodStart.set(Calendar.MINUTE, 0);
			periodStart.set(Calendar.SECOND, 0);
			periodStart.set(Calendar.MILLISECOND, 0);
		}
		
		// Return Unix timestamp (seconds since epoch).
		return (int) (periodStart.getTimeInMillis() / 1000);
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PURCHASE_LIMIT_CRAFT_ITEM_LIST.writeId(this, buffer);
		buffer.writeByte(_page);
		buffer.writeByte(_totalPages);
		buffer.writeInt(_products.size());
		for (LimitShopProductHolder product : _products)
		{
			final int productId = product.getId();
			buffer.writeInt(productId); // nSlotNum
			buffer.writeInt(product.getProductionId()); // nItemClassID
			
			// Check limits.
			if (product.getAccountDailyLimit() > 0) // Sale period.
			{
				final int dailyLimit = product.getAccountDailyLimit();
				int dailyCount = _player.getAccountVariables().getInt(AccountVariables.LCOIN_SHOP_PRODUCT_DAILY_COUNT + productId, 0);
				if (dailyCount >= dailyLimit)
				{
					buffer.writeInt(0);
				}
				else
				{
					buffer.writeInt(dailyLimit - dailyCount);
				}
			}
			else if (product.getAccountWeeklyLimit() > 0)
			{
				final int weeklyLimit = product.getAccountWeeklyLimit();
				int weeklyCount = _player.getAccountVariables().getInt(AccountVariables.LCOIN_SHOP_PRODUCT_WEEKLY_COUNT + productId, 0);
				if (weeklyCount >= weeklyLimit)
				{
					buffer.writeInt(0);
				}
				else
				{
					buffer.writeInt(weeklyLimit - weeklyCount);
				}
			}
			else if (product.getAccountMonthlyLimit() > 0)
			{
				final int monthlyLimit = product.getAccountMonthlyLimit();
				int monthlyCount = _player.getAccountVariables().getInt(AccountVariables.LCOIN_SHOP_PRODUCT_MONTHLY_COUNT + productId, 0);
				if (monthlyCount >= monthlyLimit)
				{
					buffer.writeInt(0);
				}
				else
				{
					buffer.writeInt(monthlyLimit - monthlyCount);
				}
			}
			else if (product.getAccountBuyLimit() > 0) // Count limit.
			{
				final int buyLimit = product.getAccountBuyLimit();
				int buyCount = _player.getAccountVariables().getInt(AccountVariables.LCOIN_SHOP_PRODUCT_COUNT + productId, 0);
				if (buyCount >= buyLimit)
				{
					buffer.writeInt(0);
				}
				else
				{
					buffer.writeInt(buyLimit - buyCount);
				}
			}
			else // No account limits.
			{
				buffer.writeInt(1);
			}
			
			buffer.writeInt(getRemainingSeconds(product)); // nRemainSec
			buffer.writeInt(0); // nRemainServerItemAmount
			
			// probList
			final float chance1 = product.getChance();
			final float chance2value = product.getChance2();
			final float chance3value = product.getChance3();
			final float chance4value = product.getChance4();
			final float chance2 = chance2value == 100f ? 100f - chance1 : chance2value;
			final float sum2 = chance1 + chance2;
			final float chance3 = chance3value == 100f ? 100f - sum2 : chance3value;
			final float sum3 = sum2 + chance3;
			final float chance4 = chance4value == 100f ? 100f - sum3 : chance4value;
			final float chance5 = chance4value != 100f ? 100f - (sum3 + chance4) : 0f;
			buffer.writeInt((int) (chance1 * 100000));
			buffer.writeInt((int) (chance2 * 100000));
			buffer.writeInt((int) (chance3 * 100000));
			buffer.writeInt((int) (chance4 * 100000));
			buffer.writeInt((int) (chance5 * 100000));
			
			buffer.writeInt(getStartTime(product)); // nStartTime
			if (client.getProtocolVersion() >= 591)
			{
				buffer.writeInt(0); // nCeilingType
				buffer.writeInt(0); // nFailCount
				buffer.writeInt(0); // nSureCount
				buffer.writeInt(0); // nBoostRatio
				buffer.writeInt(0); // EffectList[0]
				buffer.writeInt(0); // EffectList[1]
				buffer.writeInt(0); // EffectList[2]
			}
		}
	}
}