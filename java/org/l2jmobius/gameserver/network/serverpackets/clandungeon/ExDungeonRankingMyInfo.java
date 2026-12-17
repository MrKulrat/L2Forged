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
package org.l2jmobius.gameserver.network.serverpackets.clandungeon;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.events.ClanDungeonRankingManager;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends the personal ranking information of a player to their client.<br>
 * It is used by {@code ClanDungeonRankingManager} to display individual progress in the clan dungeon rankings.
 * @author Serenitty
 */
public class ExDungeonRankingMyInfo extends ServerPacket
{
	private final Player _player;
	private final int _playerRank;
	private final int _playerPoints;
	private final int _RankingID;
	
	/**
	 * Creates a new {@code ExDungeonRankingMyInfo} packet for a specific player.<br>
	 * This constructor retrieves the player's rank and points from the ranking manager.<br>
	 * It sets the rank to -1 if the player has no points.
	 * @param player The {@code Player} object whose information is being sent.
	 * @param RankId The unique identifier for the dungeon ranking.
	 */
	public ExDungeonRankingMyInfo(Player player, int RankId)
	{
		final ClanDungeonRankingManager _manager = ClanDungeonRankingManager.getInstance();
		_player = player;
		_RankingID = RankId;
		_playerPoints = _manager.getPlayerPoints(_player);
		
		if (_playerPoints > 0)
		{
			_playerRank = _manager.getPlayerRank(_player);
		}
		else
		{
			_playerRank = -1;
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_INZONE_RANKING_MY_INFO.writeId(this, buffer);
		
		// Rank Data
		buffer.writeInt(_RankingID); // nRankingID
		buffer.writeLong(_playerPoints); // nScore
		
		if (_playerRank > 0)
		{
			buffer.writeInt(_playerRank); // nRank
			buffer.writeInt(_playerRank); // nPrevRank
		}
		else
		{
			buffer.writeInt(0);
			buffer.writeInt(0);
		}
		
		if (client.getProtocolVersion() >= 591)
		{
			buffer.writeByte(0); // cRewardState
		}
	}
}
