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
package org.l2jmobius.gameserver.network.serverpackets.relics;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.config.RelicSystemConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.RelicGrade;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet provides information about the relic points of a player.<br>
 * It is used to synchronize the current point status with the client.
 * @author Galagard
 */
public class ExRelicsPointInfo extends ServerPacket
{
	private final Player _player;
	
	/**
	 * Creates a new {@code ExRelicsPointInfo} packet for a specific player.<br>
	 * This constructor retrieves the current relic combination points from the {@code Player}.<br>
	 * It fetches values for both grade 3 and grade 4 points.
	 * @param player The {@code Player} object used to fetch the required variables.
	 */
	public ExRelicsPointInfo(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_RELICS_POINT_INFO.writeId(this, buffer);
		buffer.writeInt(RelicGrade.values().length); // array size
		
		final int maxAttempts = RelicSystemConfig.RELIC_GUARANTEED_COMPOUND_LIMIT;
		final int pointsPerAttempt = 165 / maxAttempts;
		
		for (RelicGrade grade : RelicGrade.values())
		{
			final String pityKey = "RELIC_EXCHANGE_REMAIN_" + grade.ordinal();
			final int currentCount = _player.getVariables().getInt(pityKey, 0);
			
			buffer.writeInt(grade.ordinal()); // nGrade
			buffer.writeInt(currentCount); // nCurrentCount
			buffer.writeInt(pointsPerAttempt); // nOneTimeCount
			buffer.writeInt(maxAttempts); // nMaxCount
		}
	}
}