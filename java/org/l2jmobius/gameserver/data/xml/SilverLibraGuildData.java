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
package org.l2jmobius.gameserver.data.xml;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.holders.SilverLibraGuildHolder;
import org.l2jmobius.gameserver.data.holders.SilverLibraGuildHolder.SilverLibraRewardProduct;

/**
 * Parses the Silver Libra Guild event configuration.
 * @author Galagard
 */
public class SilverLibraGuildData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(SilverLibraGuildData.class.getName());
	
	private final Map<Integer, List<SilverLibraGuildHolder.SilverLibraRewardProduct>> _itemPools = new ConcurrentHashMap<>();
	private final Map<Integer, Integer> _groupExpirations = new ConcurrentHashMap<>(); // group_id -> hours
	private final Map<Integer, Integer> _groupDiscounts = new ConcurrentHashMap<>(); // group_id -> discountAdded
	private int _dailyMissionCount = 3;
	private int _dailyMissionRewardGroupId = 1;
	private int _maxShopsPerDay = 4;
	private int _minimumLevel = 89;
	
	/** Creates the configuration holder and loads the event XML files. */
	protected SilverLibraGuildData()
	{
		load();
	}
	
	/** Loads all Silver Libra Guild XML files. */
	@Override
	public void load()
	{
		_itemPools.clear();
		_groupExpirations.clear();
		_groupDiscounts.clear();
		_dailyMissionCount = 3;
		_dailyMissionRewardGroupId = 1;
		_maxShopsPerDay = 4;
		_minimumLevel = 89;
		parseDatapackFile("data/SilverLibraGuild.xml");
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + _itemPools.size() + " shop item groups.");
	}
	
	/** Parses a Silver Libra Guild XML document. */
	@Override
	public void parseDocument(Document doc, File file)
	{
		for (Node n = doc.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					if ("settings".equalsIgnoreCase(d.getNodeName()))
					{
						final NamedNodeMap attrs = d.getAttributes();
						if (attrs.getNamedItem("dailyMissionCount") != null)
						{
							_dailyMissionCount = Integer.parseInt(attrs.getNamedItem("dailyMissionCount").getNodeValue());
						}
						
						if (attrs.getNamedItem("dailyMissionRewardGroupId") != null)
						{
							_dailyMissionRewardGroupId = Integer.parseInt(attrs.getNamedItem("dailyMissionRewardGroupId").getNodeValue());
						}
						
						if (attrs.getNamedItem("maxShopsPerDay") != null)
						{
							_maxShopsPerDay = Integer.parseInt(attrs.getNamedItem("maxShopsPerDay").getNodeValue());
						}
						if (attrs.getNamedItem("minimumLevel") != null)
						{
							_minimumLevel = Integer.parseInt(attrs.getNamedItem("minimumLevel").getNodeValue());
						}
					}
					else if ("group".equalsIgnoreCase(d.getNodeName()))
					{
						final NamedNodeMap attrs = d.getAttributes();
						final int groupId = Integer.parseInt(attrs.getNamedItem("id").getNodeValue());
						final int expireHours = Integer.parseInt(attrs.getNamedItem("expireTimeInHours").getNodeValue());
						
						_groupExpirations.put(groupId, expireHours);
						
						int groupDiscount = 0;
						if (attrs.getNamedItem("discountAdded") != null)
						{
							groupDiscount = Integer.parseInt(attrs.getNamedItem("discountAdded").getNodeValue());
						}
						_groupDiscounts.put(groupId, groupDiscount);
						
						final List<SilverLibraRewardProduct> pool = new ArrayList<>();
						for (Node c = d.getFirstChild(); c != null; c = c.getNextSibling())
						{
							if ("item".equalsIgnoreCase(c.getNodeName()))
							{
								final NamedNodeMap itemAttrs = c.getAttributes();
								final int itemId = Integer.parseInt(itemAttrs.getNamedItem("id").getNodeValue());
								final int minAmount = Integer.parseInt(itemAttrs.getNamedItem("minAmount").getNodeValue());
								final int maxAmount = Integer.parseInt(itemAttrs.getNamedItem("maxAmount").getNodeValue());
								final double chance = Double.parseDouble(itemAttrs.getNamedItem("chance").getNodeValue());
								final int discount = Integer.parseInt(itemAttrs.getNamedItem("discount").getNodeValue());
								final int discountFixed = Integer.parseInt(itemAttrs.getNamedItem("discountFixed").getNodeValue());
								final int priceItemId = Integer.parseInt(itemAttrs.getNamedItem("priceItemId").getNodeValue());
								final long basePrice = Long.parseLong(itemAttrs.getNamedItem("basePrice").getNodeValue());
								
								pool.add(new SilverLibraRewardProduct(itemId, minAmount, maxAmount, chance, discount, discountFixed, priceItemId, basePrice));
							}
						}
						_itemPools.put(groupId, pool);
					}
				}
			}
		}
	}
	
	/**
	 * Returns the reward pool for a group.
	 * @param groupId the group identifier
	 * @return the configured reward pool
	 */
	public List<SilverLibraRewardProduct> getGroupPool(int groupId)
	{
		return _itemPools.getOrDefault(groupId, List.of());
	}
	
	/**
	 * Returns the expiration period for a group.
	 * @param groupId the group identifier
	 * @return the expiration period in hours
	 */
	public int getGroupExpirationInHours(int groupId)
	{
		return _groupExpirations.getOrDefault(groupId, 12); // Defaults to 12 hours as stated in official announcement
	}
	
	/**
	 * Returns the page-wide discount for a group.
	 * @param groupId the group identifier
	 * @return the configured discount percentage
	 */
	public int getGroupDiscount(int groupId)
	{
		return _groupDiscounts.getOrDefault(groupId, 0);
	}
	
	/** @return the number of daily mission rewards required per page */
	public int getDailyMissionCount()
	{
		return _dailyMissionCount;
	}
	
	/** @return the first reward group used by daily mission pages */
	public int getDailyMissionRewardGroupId()
	{
		return _dailyMissionRewardGroupId;
	}
	
	/** @return the maximum number of pages unlocked per day */
	public int getMaxShopsPerDay()
	{
		return _maxShopsPerDay;
	}
	
	/** @return the minimum character level required by the event */
	public int getMinimumLevel()
	{
		return _minimumLevel;
	}
	
	/** @return the singleton data instance */
	public static SilverLibraGuildData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final SilverLibraGuildData INSTANCE = new SilverLibraGuildData();
	}
}
