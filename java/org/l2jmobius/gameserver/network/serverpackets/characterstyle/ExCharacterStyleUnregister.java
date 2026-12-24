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
package org.l2jmobius.gameserver.network.serverpackets.characterstyle;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet is used to unregister an extended character style from the client.<br>
 * It informs the {@code GameClient} that a specific style is no longer available.
 * @author Galagard
 */
public class ExCharacterStyleUnregister extends ServerPacket
{
	public static final ExCharacterStyleUnregister STATIC_PACKET_FAIL = new ExCharacterStyleUnregister(0);
	public static final ExCharacterStyleUnregister STATIC_PACKET_SUCCESS = new ExCharacterStyleUnregister(1);
	
	private final int _result;
	
	/**
	 * This method creates a new {@code ExCharacterStyleUnregister} packet.<br>
	 * It sets the internal result value based on the provided input.
	 * @param result The integer code representing the outcome of the operation.
	 */
	public ExCharacterStyleUnregister(int result)
	{
		_result = result;
	}
	
	@Override
	protected void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_CHARACTER_STYLE_UNREGIST.writeId(this, buffer);
		buffer.writeByte(_result); // cResult
	}
}
