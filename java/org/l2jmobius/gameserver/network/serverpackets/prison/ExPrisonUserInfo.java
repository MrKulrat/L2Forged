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
package org.l2jmobius.gameserver.network.serverpackets.prison;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends information about a player's prison status to the client.<br>
 * It is used to synchronize data when a player enters or leaves an {@code ExPrison}.
 * @author Liamxroy
 */
public class ExPrisonUserInfo extends ServerPacket
{
	private final int _prisonType;
	private final int _itemAmount;
	private final int _remainTime;
	
	/**
	 * Creates a new {@code ExPrisonUserInfo} packet.<br>
	 * This object stores information about a player's prison status.<br>
	 * It includes the type, item count, and time remaining.
	 * @param prisonType The unique identifier for the prison type.
	 * @param itemAmount The total number of items available in the prison.
	 * @param remainTime The amount of time left before the prison expires.
	 */
	public ExPrisonUserInfo(int prisonType, int itemAmount, int remainTime)
	{
		_prisonType = prisonType; // Prison Type 1 = adagio1, 2 = adagio2, 3 = adagio3
		_itemAmount = itemAmount; // Item Amount (total 108 for adagio2 ) (total 54 for adagio3)
		_remainTime = remainTime;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PRISON_USER_INFO.writeId(this, buffer);
		buffer.writeByte(_prisonType);
		buffer.writeInt(_itemAmount);
		buffer.writeInt(_remainTime);
	}
}
