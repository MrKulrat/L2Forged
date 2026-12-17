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
package org.l2jmobius.gameserver.network.serverpackets.huntingzones;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet provides information for the HUD display regarding active matching in a hunting zone.<br>
 * It is used to notify the client about specific zone-related matching status.
 * @author Galagard
 */
public class ExMatchingInZoneNotifyHudInfo extends ServerPacket
{
	private final int _fieldId;
	private final int _state;
	private final int _nowTime;
	private final int _timeLeft;
	
	/**
	 * Creates a new {@code ExMatchingInZoneNotifyHudInfo} object.<br>
	 * This packet provides information about the HUD display for zone matching.
	 * @param fieldId The unique identifier for the zone.
	 * @param state The current status of the match, where {@code 1} means enabled or ready.
	 * @param nowTime The remaining time in seconds.
	 * @param timeLeft The maximum initial time in seconds.
	 */
	public ExMatchingInZoneNotifyHudInfo(int fieldId, int state, int nowTime, int timeLeft)
	{
		_fieldId = fieldId;
		_state = state;
		_nowTime = nowTime;
		_timeLeft = timeLeft;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_MATCHINGINZONE_NOTIFY_HUD_INFO.writeId(this, buffer);
		
		buffer.writeInt(_fieldId); // nFieldID
		buffer.writeInt(_state); // nState (1 = active)
		buffer.writeInt(_nowTime); // nNowTime (timestamp now)
		buffer.writeInt(_timeLeft); // nMaintainTime (diff than now and user end timestamp)
	}
}
