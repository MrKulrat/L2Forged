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
package org.l2jmobius.gameserver.network.clientpackets.relics;

import java.util.ArrayList;
import java.util.Collection;

import org.l2jmobius.gameserver.config.RelicSystemConfig;
import org.l2jmobius.gameserver.data.xml.RelicData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.RelicGrade;
import org.l2jmobius.gameserver.entity.actor.holders.player.PlayerRelicData;
import org.l2jmobius.gameserver.entity.actor.holders.player.RelicList;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.relics.ExRelicsAnnounce;
import org.l2jmobius.gameserver.network.serverpackets.relics.ExRelicsCollectionUpdate;
import org.l2jmobius.gameserver.network.serverpackets.relics.ExRelicsCombination;
import org.l2jmobius.gameserver.network.serverpackets.relics.ExRelicsExchangeList;
import org.l2jmobius.gameserver.network.serverpackets.relics.ExRelicsList;
import org.l2jmobius.gameserver.network.serverpackets.relics.ExRelicsPointInfo;
import org.l2jmobius.gameserver.network.serverpackets.relics.ExRelicsUpdateList;

/**
 * Handles the confirmation signal sent by the client for relic combinations.<br>
 * This packet is unidirectional and does not require a {@code ServerPacket} response.
 * @author Galagard
 */
public class RequestRelicsConfirmCombination extends ClientPacket
{
	private int _grade;
	private final int maxPoints = 165;
	
	@Override
	protected void readImpl()
	{
		_grade = readInt(); // nGrade
	}
	
	@Override
	protected void runImpl()
	{
		final int pointsPerAttempt = maxPoints / RelicSystemConfig.RELIC_GUARANTEED_COMPOUND_LIMIT;
		
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		final String pityKey = "RELIC_EXCHANGE_REMAIN_" + _grade;
		final int currentPity = player.getVariables().getInt(pityKey, 0);
		
		// Validate if player has enough points for a guaranteed attempt.
		if (currentPity < pointsPerAttempt)
		{
			return;
		}
		
		final RelicList relicList = player.getRelicList();
		final Collection<PlayerRelicData> storedRelics = relicList.getRelics();
		final int availableAttempts = currentPity / pointsPerAttempt;
		final ArrayList<Integer> successIds = new ArrayList<>();
		
		for (int i = 0; i < availableAttempts; i++)
		{
			final int obtainedRelicId = RelicData.getInstance().getGuaranteedRelicByCompound(RelicGrade.values()[_grade]);
			successIds.add(obtainedRelicId);
			
			PlayerRelicData existingRelic = null;
			for (PlayerRelicData relic : storedRelics)
			{
				if (relic.getRelicId() == obtainedRelicId)
				{
					existingRelic = relic;
					break;
				}
			}
			
			if (existingRelic != null)
			{
				final int count = existingRelic.getRelicCount() + 1;
				existingRelic.setRelicCount(count);
				player.sendPacket(new ExRelicsUpdateList(1, existingRelic.getRelicId(), 0, count));
				if (!relicList.isRegistered(existingRelic.getRelicId(), existingRelic.getRelicLevel()))
				{
					player.sendPacket(new ExRelicsCollectionUpdate(player, existingRelic.getRelicId(), existingRelic.getRelicLevel()));
				}
			}
			else
			{
				final PlayerRelicData newRelic = new PlayerRelicData(obtainedRelicId, 0, 0, 0, 0);
				newRelic.setRelicIndex(0);
				storedRelics.add(newRelic);
				player.sendPacket(new ExRelicsUpdateList(1, newRelic.getRelicId(), 0, 0));
				if (!relicList.isRegistered(newRelic.getRelicId(), newRelic.getRelicLevel()))
				{
					player.sendPacket(new ExRelicsCollectionUpdate(player, newRelic.getRelicId(), newRelic.getRelicLevel()));
				}
			}
			
			player.sendPacket(new ExRelicsAnnounce(player, obtainedRelicId));
		}
		
		// Send combination result with all guaranteed relics.
		player.sendPacket(new ExRelicsCombination(player, successIds, new ArrayList<>()));
		
		// Subtract all used points.
		player.getVariables().set(pityKey, currentPity - (availableAttempts * pointsPerAttempt));
		player.getVariables().storeMe();
		
		player.sendPacket(new ExRelicsPointInfo(player));
		player.sendPacket(new ExRelicsList(player));
		player.sendPacket(new ExRelicsExchangeList(player));
		relicList.store();
	}
}
