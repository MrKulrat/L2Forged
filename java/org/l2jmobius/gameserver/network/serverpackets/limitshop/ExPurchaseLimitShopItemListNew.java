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

import java.util.Collection;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.holders.LimitShopProductHolder;
import org.l2jmobius.gameserver.data.xml.LimitShopData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.variables.AccountVariables;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends a list of items from the limited shop to the client.<br>
 * It is used to update the user interface with available products.
 * @author Mobius
 */
public class ExPurchaseLimitShopItemListNew extends ServerPacket
{
	private final Player _player;
	private final int _shopType; // 3 Lcoin Store, 4 Special Craft, 100 Clan Shop
	private final int _page;
	private final int _totalPages;
	private final Collection<LimitShopProductHolder> _products;
	
	/**
	 * Creates a new packet to send the list of items from a specific limit shop page.<br>
	 * This constructor initializes all necessary data for the client to display the shop content.
	 * @param player The {@code Player} who is viewing the shop.
	 * @param shopType The unique identifier for the type of shop being accessed.
	 * @param page The current page number requested by the client.
	 * @param totalPages The total number of pages available in this shop.
	 * @param products A {@code Collection} of {@code LimitShopProductHolder} objects to be displayed.
	 */
	public ExPurchaseLimitShopItemListNew(Player player, int shopType, int page, int totalPages, Collection<LimitShopProductHolder> products)
	{
		_player = player;
		_shopType = shopType;
		_page = page;
		_totalPages = totalPages;
		_products = products;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PURCHASE_LIMIT_SHOP_ITEM_LIST_NEW.writeId(this, buffer);
		buffer.writeByte(_shopType);
		buffer.writeByte(_page); // 311
		buffer.writeByte(_totalPages); // 311
		buffer.writeInt(_products.size());
		for (LimitShopProductHolder product : _products)
		{
			final LimitShopProductHolder activeProduct = _shopType == 3 ? LimitShopData.getInstance().getCurrentRelayProduct(_player, product) : product;
			buffer.writeInt(product.getId());
			final int productionId = activeProduct.getProductionId();
			buffer.writeInt(productionId);
			buffer.writeInt(product.getIngredientIds()[0]);
			buffer.writeInt(product.getIngredientIds()[1]);
			buffer.writeInt(product.getIngredientIds()[2]);
			buffer.writeInt(product.getIngredientIds()[3]); // 306
			buffer.writeInt(product.getIngredientIds()[4]); // 306
			buffer.writeLong(product.getIngredientQuantities()[0]);
			buffer.writeLong(product.getIngredientQuantities()[1]);
			buffer.writeLong(product.getIngredientQuantities()[2]);
			buffer.writeLong(product.getIngredientQuantities()[3]); // 306
			buffer.writeLong(product.getIngredientQuantities()[4]); // 306
			buffer.writeShort(product.getIngredientEnchants()[0]);
			buffer.writeShort(product.getIngredientEnchants()[1]);
			buffer.writeShort(product.getIngredientEnchants()[2]);
			buffer.writeShort(product.getIngredientEnchants()[3]); // 306
			buffer.writeShort(product.getIngredientEnchants()[4]); // 306
			
			// Check limits.
			if (activeProduct.getAccountDailyLimit() > 0) // Sale period.
			{
				final int dailyLimit = activeProduct.getAccountDailyLimit();
				final int dailyCount = _player.getAccountVariables().getInt(AccountVariables.LCOIN_SHOP_PRODUCT_DAILY_COUNT + productionId, 0);
				if (dailyCount >= dailyLimit)
				{
					buffer.writeInt(0);
				}
				else
				{
					buffer.writeInt(dailyLimit - dailyCount);
				}
			}
			else if (activeProduct.getAccountWeeklyLimit() > 0)
			{
				final int weeklyLimit = activeProduct.getAccountWeeklyLimit();
				final int weeklyCount = _player.getAccountVariables().getInt(AccountVariables.LCOIN_SHOP_PRODUCT_WEEKLY_COUNT + productionId, 0);
				if (weeklyCount >= weeklyLimit)
				{
					buffer.writeInt(0);
				}
				else
				{
					buffer.writeInt(weeklyLimit - weeklyCount);
				}
			}
			else if (activeProduct.getAccountMonthlyLimit() > 0)
			{
				final int monthlyLimit = activeProduct.getAccountMonthlyLimit();
				final int monthlyCount = _player.getAccountVariables().getInt(AccountVariables.LCOIN_SHOP_PRODUCT_MONTHLY_COUNT + productionId, 0);
				if (monthlyCount >= monthlyLimit)
				{
					buffer.writeInt(0);
				}
				else
				{
					buffer.writeInt(monthlyLimit - monthlyCount);
				}
			}
			else if (activeProduct.getAccountBuyLimit() > 0) // Count limit.
			{
				final int buyLimit = activeProduct.getAccountBuyLimit();
				final int buyCount = _player.getAccountVariables().getInt(AccountVariables.LCOIN_SHOP_PRODUCT_COUNT + productionId, 0);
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
			
			buffer.writeInt(0); // nRemainSec
			buffer.writeInt(0); // nRemainServerItemAmount
			buffer.writeShort(0); // sCircleNum (311)
			
			// Chances (474).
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
		}
	}
}
