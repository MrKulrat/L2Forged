/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.network.serverpackets.olympiad;

import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadInfo;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet is sent to clients to notify them of the results of an {@code Olympiad} match.<br>
 * It contains information regarding the winners and the final outcome of the competition.
 * @author JIV
 */
public class ExOlympiadMatchResult extends ServerPacket
{
	private final boolean _tie;
	private int _winTeam; // 1,2
	private int _loseTeam = 2;
	private final List<OlympiadInfo> _winnerList;
	private final List<OlympiadInfo> _loserList;
	private final int _round1winner;
	private final int _round2winner;
	private final int _round3winner;
	private final int _currentPoints;
	private final int _diffPoints;
	
	/**
	 * Constructs a new {@code ExOlympiadMatchResult} packet.<br>
	 * This method initializes the results of an olympiad match.<br>
	 * It sets the winning team, losers, and round winners.
	 * @param tie The boolean value indicating if the match ended in a tie.
	 * @param winTeam The ID of the winning team, typically {@code 1} or {@code 2}.
	 * @param winnerList A list containing information about the winners.
	 * @param loserList A list containing information about the losers.
	 * @param round1winner The ID of the winner for round one.
	 * @param round2winner The ID of the winner for round two.
	 * @param round3winner The ID of the winner for round three.
	 * @param currentPoints The total points accumulated during the match.
	 * @param diffPoints The point difference between the teams.
	 */
	public ExOlympiadMatchResult(boolean tie, int winTeam, List<OlympiadInfo> winnerList, List<OlympiadInfo> loserList, int round1winner, int round2winner, int round3winner, int currentPoints, int diffPoints)
	{
		_tie = tie;
		_winTeam = winTeam;
		_winnerList = winnerList;
		_loserList = loserList;
		if (_winTeam == 2)
		{
			_loseTeam = 1;
		}
		else if (_winTeam == 0)
		{
			_winTeam = 1;
		}
		
		_round1winner = round1winner;
		_round2winner = round2winner;
		_round3winner = round3winner;
		_currentPoints = currentPoints;
		_diffPoints = diffPoints;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_GFX_OLYMPIAD.writeId(this, buffer);
		buffer.writeInt(1); // Type 0 = Match List, 1 = Match Result, 2 = New Oly look, 3 = 3v3
		buffer.writeInt(_tie); // 0 - win, 1 - tie
		buffer.writeString(_winnerList.get(0).getName());
		buffer.writeInt(_winTeam);
		buffer.writeInt(_winnerList.size());
		for (OlympiadInfo info : _winnerList)
		{
			buffer.writeString(info.getName());
			buffer.writeString(info.getClanName());
			buffer.writeInt(info.getClanId());
			buffer.writeInt(info.getClassId());
			buffer.writeLong(info.getDamage()); // 493
			buffer.writeInt(_currentPoints);
			buffer.writeInt(_diffPoints);
			buffer.writeInt(0); // Helios
		}
		
		buffer.writeInt(_loseTeam);
		buffer.writeInt(_loserList.size());
		for (OlympiadInfo info : _loserList)
		{
			buffer.writeString(info.getName());
			buffer.writeString(info.getClanName());
			buffer.writeInt(info.getClanId());
			buffer.writeInt(info.getClassId());
			buffer.writeLong(info.getDamage()); // 493
			buffer.writeInt(_currentPoints);
			buffer.writeInt(_diffPoints);
			buffer.writeInt(0); // Helios
		}
		
		buffer.writeByte(_round1winner); // Round 1 outcome
		buffer.writeByte(_round2winner); // Round 2 outcome
		buffer.writeByte(_round3winner); // Round 3 outcome
		buffer.writeInt(15); // Bonus Reward
		buffer.writeInt(0); // Bonus Reward for looser
	}
}
