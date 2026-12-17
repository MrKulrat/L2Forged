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
package org.l2jmobius.gameserver.network.serverpackets.orcfortress;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet updates the Head-Up Display (HUD) for the Orc Fortress siege.<br>
 * It provides players with relevant information regarding the current siege status.
 * @author Serenitty
 */
public class OrcFortressSiegeInfoHUD extends ServerPacket
{
	private final int _fortressId;
	private final int _siegeState;
	private final int _nowTime;
	private final int _remainTime;
	
	/**
	 * Creates a new {@code OrcFortressSiegeInfoHUD} packet.<br>
	 * This constructor initializes the HUD with specific siege data.
	 * @param fortressId The unique identifier for the fortress.
	 * @param siegeState The current state of the siege.
	 * @param nowTime The current game time.
	 * @param remainTime The amount of time remaining in the siege.
	 */
	public OrcFortressSiegeInfoHUD(int fortressId, int siegeState, int nowTime, int remainTime)
	{
		_fortressId = fortressId;
		_siegeState = siegeState;
		_nowTime = nowTime;
		_remainTime = remainTime;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_ADEN_FORTRESS_SIEGE_HUD_INFO.writeId(this, buffer);
		buffer.writeInt(_fortressId);
		buffer.writeInt(_siegeState);
		buffer.writeInt(_nowTime);
		buffer.writeInt(_remainTime);
	}
}
