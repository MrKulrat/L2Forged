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
package org.l2jmobius.gameserver.network.serverpackets;

import java.util.Collection;
import java.util.Iterator;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.RecipeBook;
import org.l2jmobius.gameserver.entity.item.recipe.ManufactureItem;
import org.l2jmobius.gameserver.entity.item.recipe.RecipeList;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is used to manage the list of recipes available in a shop.<br>
 * It synchronizes the {@code RecipeList} between the server and the client.
 */
public class RecipeShopManageList extends ServerPacket
{
	private final Player _seller;
	private final boolean _isDwarven;
	private Collection<RecipeList> _recipes;
	
	/**
	 * Creates a new {@code RecipeShopManageList} packet.<br>
	 * This method initializes the recipe list based on the seller's type.<br>
	 * It filters out items that do not match the requested shop category.
	 * @param seller The {@code Player} who owns the shop.
	 * @param isDwarven A boolean indicating if the shop is a Dwarven shop.
	 */
	public RecipeShopManageList(Player seller, boolean isDwarven)
	{
		_seller = seller;
		_isDwarven = isDwarven;
		final RecipeBook recipeBook = _seller.getRecipeBook();
		if (_isDwarven && _seller.hasDwarvenCraft())
		{
			_recipes = recipeBook.getDwarven();
		}
		else
		{
			_recipes = recipeBook.getCommon();
		}
		
		if (recipeBook.hasShop())
		{
			final Iterator<ManufactureItem> it = recipeBook.getShopItems().values().iterator();
			ManufactureItem item;
			while (it.hasNext())
			{
				item = it.next();
				if ((item.isDwarven() != _isDwarven) || !recipeBook.has(item.getRecipeId()))
				{
					it.remove();
				}
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.RECIPE_SHOP_MANAGE_LIST.writeId(this, buffer);
		buffer.writeInt(_seller.getObjectId());
		buffer.writeInt((int) _seller.getAdena());
		buffer.writeInt(!_isDwarven);
		if (_recipes == null)
		{
			buffer.writeInt(0);
		}
		else
		{
			buffer.writeInt(_recipes.size()); // number of items in recipe book
			int count = 1;
			for (RecipeList recipe : _recipes)
			{
				buffer.writeInt(recipe.getId());
				buffer.writeInt(count++);
			}
		}
		
		final RecipeBook recipeBook = _seller.getRecipeBook();
		if (!recipeBook.hasShop())
		{
			buffer.writeInt(0);
		}
		else
		{
			buffer.writeInt(recipeBook.getShopItems().size());
			for (ManufactureItem item : recipeBook.getShopItems().values())
			{
				buffer.writeInt(item.getRecipeId());
				buffer.writeInt(0);
				buffer.writeLong(item.getCost());
			}
		}
	}
}
