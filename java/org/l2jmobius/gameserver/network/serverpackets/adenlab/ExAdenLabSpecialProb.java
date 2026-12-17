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
package org.l2jmobius.gameserver.network.serverpackets.adenlab;

import java.util.List;
import java.util.Map;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet handles the special probability data for the Aden Lab.<br>
 * It is used to synchronize specific drop or event rates with the client.
 * @author SaltyMike
 */
public class ExAdenLabSpecialProb extends ServerPacket
{
	private final int _bossId;
	private final int _pageIndex;
	private final Map<Integer, List<Integer>> _pkAdenLabSpecialGradeProb; // <optionIndex, List<chance>>
	
	/**
	 * Creates a new {@code ExAdenLabSpecialProb} packet.<br>
	 * This constructor initializes the boss ID, slot index, and probability map.
	 * @param bossID The unique identifier for the boss.
	 * @param slotID The specific slot index for the page.
	 * @param pkAdenLabSpecialGradeProb A map containing the special grade probabilities.
	 */
	public ExAdenLabSpecialProb(int bossID, int slotID, Map<Integer, List<Integer>> pkAdenLabSpecialGradeProb)
	{
		_bossId = bossID;
		_pageIndex = slotID;
		_pkAdenLabSpecialGradeProb = pkAdenLabSpecialGradeProb;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_ADENLAB_SPECIAL_PROB.writeId(this, buffer);
		buffer.writeInt(_bossId);
		buffer.writeInt(_pageIndex);
		buffer.writeInt(_pkAdenLabSpecialGradeProb.size()); // The key of this map is redundant.
		for (List<Integer> specialGradeProb : _pkAdenLabSpecialGradeProb.values())
		{
			buffer.writeInt(specialGradeProb.size());
			for (int prob : specialGradeProb)
			{
				buffer.writeInt(prob);
			}
		}
	}
}
