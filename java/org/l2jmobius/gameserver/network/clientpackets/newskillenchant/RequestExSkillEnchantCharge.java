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
package org.l2jmobius.gameserver.network.clientpackets.newskillenchant;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.gameserver.data.holders.EnchantItemExpHolder;
import org.l2jmobius.gameserver.data.holders.EnchantStarHolder;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.SkillEnchantData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillEnchantHolder;
import org.l2jmobius.gameserver.network.PacketLogger;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.newskillenchant.ExSkillEnchantCharge;
import org.l2jmobius.gameserver.network.serverpackets.newskillenchant.ExSkillEnchantInfo;

/**
 * Handles the client request to charge an enchanted skill.<br>
 * This packet processes the requirements for applying a {@code SkillEnchantHolder} to a player's skill.<br>
 * It validates the necessary items and experience before initiating the enchantment process.
 * @author Serenitty
 */
public class RequestExSkillEnchantCharge extends ClientPacket
{
	private int _skillId;
	private int _skillLevel;
	private int _skillSubLevel;
	private final List<ItemHolder> _itemList = new ArrayList<>();
	
	@Override
	protected void readImpl()
	{
		_skillId = readInt();
		_skillLevel = readInt();
		_skillSubLevel = readInt();
		int size = readInt();
		for (int i = 0; i < size; i++)
		{
			final int objectId = readInt();
			final long count = readLong();
			if (count > 0)
			{
				_itemList.add(new ItemHolder(objectId, count));
			}
		}
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player != null)
		{
			final Skill skill = SkillData.getInstance().getSkill(_skillId, _skillLevel, _skillSubLevel);
			if (skill == null)
			{
				return;
			}
			
			final SkillEnchantHolder skillEnchantHolder = SkillEnchantData.getInstance().getSkillEnchant(skill.getId());
			if (skillEnchantHolder == null)
			{
				return;
			}
			
			final EnchantStarHolder starHolder = SkillEnchantData.getInstance().getEnchantStar(skillEnchantHolder.getStarLevel());
			if (starHolder == null)
			{
				return;
			}
			
			long feeAdena = 0;
			long gainedExp = 0;
			final Map<Integer, Item> materials = new HashMap<>();
			final Map<Integer, Long> counts = new HashMap<>();
			for (ItemHolder itemCharge : _itemList)
			{
				final Item item = player.getInventory().getItemByObjectId(itemCharge.getId());
				if (item == null)
				{
					PacketLogger.warning(getClass().getSimpleName() + " Player" + player.getName() + " trying charge skill exp enchant with not exist item by objectId - " + itemCharge.getId());
					continue;
				}
				
				final EnchantItemExpHolder itemExpHolder = SkillEnchantData.getInstance().getEnchantItem(starHolder.getLevel(), item.getId());
				if (itemExpHolder == null)
				{
					PacketLogger.warning(getClass().getSimpleName() + " Player" + player.getName() + " trying charge skill with missed item on XML  itemId-" + item.getId());
					continue;
				}
				
				if (itemExpHolder.getStarLevel() > starHolder.getLevel())
				{
					PacketLogger.warning(getClass().getSimpleName() + " Player" + player.getName() + " trying charge item with not support star level skillstarLevel-" + starHolder.getLevel() + " itemStarLevel-" + itemExpHolder.getStarLevel() + " itemId-" + itemExpHolder.getId());
					continue;
				}
				
				// The same item may be listed more than once, so the counts are added up before a single one is taken.
				final Integer objectId = Integer.valueOf(item.getObjectId());
				if (counts.merge(objectId, itemCharge.getCount(), Long::sum) > item.getCount())
				{
					player.sendPacket(new ExSkillEnchantCharge(skill.getId(), 0));
					return;
				}
				
				materials.put(objectId, item);
				feeAdena += itemCharge.getCount() * starHolder.getFeeAdena();
				gainedExp += itemExpHolder.getExp() * itemCharge.getCount();
			}
			
			if (counts.isEmpty())
			{
				player.sendPacket(new ExSkillEnchantCharge(skill.getId(), 0));
				return;
			}
			
			// The whole fee is paid before a single material is taken, so a refused payment leaves the player untouched.
			if ((player.getAdena() < feeAdena) || !player.reduceAdena(ItemProcessType.FEE, feeAdena, null, true))
			{
				player.sendPacket(SystemMessageId.NOT_ENOUGH_ADENA);
				player.sendPacket(new ExSkillEnchantCharge(skill.getId(), 0));
				return;
			}
			
			for (Entry<Integer, Long> charge : counts.entrySet())
			{
				player.destroyItem(ItemProcessType.FEE, materials.get(charge.getKey()), charge.getValue().longValue(), null, true);
			}
			
			player.setSkillEnchantExp(starHolder.getLevel(), (int) Math.min(starHolder.getExpMax(), player.getSkillEnchantExp(starHolder.getLevel()) + gainedExp));
			player.sendPacket(new ExSkillEnchantCharge(skill.getId(), 0));
			player.sendPacket(new ExSkillEnchantInfo(skill, player));
		}
	}
}
