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
package org.l2jmobius.gameserver.network.serverpackets.olympiad;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet provides information about an active Olympiad match to the client.<br>
 * It contains details necessary for displaying the current match status.
 * @author Mobius
 */
public class ExOlympiadMatchInfo extends ServerPacket
{
	/** The client reads each team name into a buffer of this many characters. */
	private static final int NAME_FIELD_LENGTH = 24;
	
	private final String _name1;
	private final String _name2;
	private final int _wins1;
	private final int _wins2;
	private final int _round;
	
	/**
	 * Creates a new {@code ExOlympiadMatchInfo} object.<br>
	 * This constructor initializes the match details for an Olympiad event.
	 * @param name1 The name of the first participant.
	 * @param name2 The name of the second participant.
	 * @param wins1 The number of wins for the first participant.
	 * @param wins2 The number of wins for the second participant.
	 * @param round The current round number of the match.
	 */
	public ExOlympiadMatchInfo(String name1, String name2, int wins1, int wins2, int round)
	{
		_name1 = name1;
		_name2 = name2;
		_wins1 = wins1;
		_wins2 = wins2;
		_round = round;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_OLYMPIAD_MATCH_INFO.writeId(this, buffer);
		writeFixedString(_name2, NAME_FIELD_LENGTH, buffer);
		buffer.writeInt(_wins2);
		writeFixedString(_name1, NAME_FIELD_LENGTH, buffer);
		buffer.writeInt(_wins1);
		buffer.writeInt(_round);
		buffer.writeInt(100); // Seconds
	}
}
