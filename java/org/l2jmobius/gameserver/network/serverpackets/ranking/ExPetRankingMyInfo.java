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
package org.l2jmobius.gameserver.network.serverpackets.ranking;

import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.xml.PetData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.RankManager;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This packet sends the personal ranking information of a player's pet to the client.<br>
 * It contains specific data regarding the user's own entry in the {@code ExPetRanking} system.
 * @author Berezkin Nikolay
 */
public class ExPetRankingMyInfo extends ServerPacket
{
	private final int _petId;
	private final Player _player;
	private final Entry<Integer, StatSet> _ranking;
	private final Entry<Integer, StatSet> _snapshotRanking;
	private final Map<Integer, StatSet> _rankingList;
	private final Map<Integer, StatSet> _snapshotList;
	
	/**
	 * Creates a new {@code ExPetRankingMyInfo} packet for a specific player and pet.<br>
	 * This constructor retrieves the ranking data for the given {@code petId}.<br>
	 * It fetches both current and snapshot rankings from the {@code RankManager}.
	 * @param player The {@code Player} who will receive this information.
	 * @param petId The unique identifier of the pet to rank.
	 */
	public ExPetRankingMyInfo(Player player, int petId)
	{
		_player = player;
		_petId = petId;
		
		final Map<Integer, StatSet> rankingList = RankManager.getInstance().getPetRankList();
		_ranking = rankingList.entrySet().stream().filter(it -> it.getValue().getInt("controlledItemObjId") == petId).findFirst().orElse(null);
		
		final Map<Integer, StatSet> snapshotList = RankManager.getInstance().getSnapshotPetRankList();
		_snapshotRanking = snapshotList.entrySet().stream().filter(it -> it.getValue().getInt("controlledItemObjId") == petId).findFirst().orElse(null);
		
		_rankingList = rankingList;
		_snapshotList = snapshotList;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PET_RANKING_MY_INFO.writeId(this, buffer);
		buffer.writeInt(_petId);
		buffer.writeShort(1);
		buffer.writeInt(-1);
		buffer.writeInt(0);
		buffer.writeInt(_ranking != null ? _ranking.getKey() : 0); // server rank
		buffer.writeInt(_snapshotRanking != null ? _snapshotRanking.getKey() : 0); // snapshot server rank
		if (_petId > 0)
		{
			int typeRank = 1;
			boolean found = false;
			final int petEvolveIndex = _player.getPetEvolve(_petId).getIndex();
			for (StatSet ss : _rankingList.values())
			{
				if (ss.getInt("petType", -1) == PetData.getInstance().getTypeByIndex(petEvolveIndex))
				{
					if (ss.getInt("controlledItemObjId", -1) == _petId)
					{
						found = true;
						buffer.writeInt(typeRank);
						break;
					}
					
					typeRank++;
				}
			}
			
			if (!found)
			{
				buffer.writeInt(0);
			}
			
			int snapshotTypeRank = 1;
			boolean snapshotFound = false;
			for (StatSet ss : _snapshotList.values())
			{
				if (ss.getInt("petType", -1) == PetData.getInstance().getTypeByIndex(petEvolveIndex))
				{
					if (ss.getInt("controlledItemObjId", -1) == _petId)
					{
						snapshotFound = true;
						buffer.writeInt(snapshotTypeRank);
						break;
					}
					
					snapshotTypeRank++;
				}
			}
			
			if (!snapshotFound)
			{
				buffer.writeInt(0);
			}
		}
		else
		{
			buffer.writeInt(0);
			buffer.writeInt(0);
		}
	}
}
