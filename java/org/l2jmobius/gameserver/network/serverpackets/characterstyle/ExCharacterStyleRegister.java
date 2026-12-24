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
 * This packet handles the registration of a character's style.<br>
 * It is used to synchronize custom appearance data between the server and the client.
 * @author Brado
 */
public class ExCharacterStyleRegister extends ServerPacket
{
	public static final ExCharacterStyleRegister STATIC_PACKET_FAIL = new ExCharacterStyleRegister(0, 0, 0, 0, 0);
	
	private final int _result;
	private final int _styleInfo;
	private final int _commissionId;
	private final long _commissionAmount;
	private final int _enchantLevel;
	
	/**
	 * Private constructor for the {@code ExCharacterStyleRegister} packet.<br>
	 * It initializes the internal state of the packet.<br>
	 * This method is not intended to be called directly.
	 * @param result The result code of the operation.
	 * @param styleInfo The information regarding the character style.
	 * @param commissionId The extraction commission item ID.
	 * @param commissionAmount The extraction commission amount.
	 * @param enchantLevel The initial enchant level of the registered style.
	 */
	private ExCharacterStyleRegister(int result, int styleInfo, int commissionId, long commissionAmount, int enchantLevel)
	{
		_result = result;
		_styleInfo = styleInfo;
		_commissionId = commissionId;
		_commissionAmount = commissionAmount;
		_enchantLevel = enchantLevel;
	}
	
	/**
	 * Creates a successful character style registration packet.<br>
	 * This method sets the result status to {@code 1}.
	 * @param styleInfo The unique identifier for the character style.
	 * @return A new {@code ExCharacterStyleRegister} object with success status.
	 */
	public static ExCharacterStyleRegister success(int styleInfo)
	{
		return new ExCharacterStyleRegister(1, styleInfo, 0, 0, 0);
	}
	
	/**
	 * Creates a successful character style registration packet including extraction commission and enchant level.
	 * @param styleInfo The unique identifier for the character style.
	 * @param commissionId The extraction commission item ID.
	 * @param commissionAmount The extraction commission amount.
	 * @param enchantLevel The enchant level carried over from the registered item.
	 * @return A new {@code ExCharacterStyleRegister} object with success status.
	 */
	public static ExCharacterStyleRegister success(int styleInfo, int commissionId, long commissionAmount, int enchantLevel)
	{
		return new ExCharacterStyleRegister(1, styleInfo, commissionId, commissionAmount, enchantLevel);
	}
	
	@Override
	protected void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_CHARACTER_STYLE_REGIST.writeId(this, buffer);
		
		buffer.writeByte(_result); // cResult
		if (client.getProtocolVersion() >= 591)
		{
			buffer.writeShort(22); // StyleInfo block size: short(2) + int(4) + int(4) + long(8) + int(4)
			buffer.writeInt(_styleInfo);
			buffer.writeInt(_commissionId);
			buffer.writeLong(_commissionAmount);
			buffer.writeInt(_enchantLevel);
		}
		else
		{
			buffer.writeShort(18);
			buffer.writeInt(_styleInfo);
			buffer.writeInt(_commissionId);
			buffer.writeLong(_commissionAmount);
		}
	}
}