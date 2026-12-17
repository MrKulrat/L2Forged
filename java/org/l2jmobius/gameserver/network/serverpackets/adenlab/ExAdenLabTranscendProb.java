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

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends the transcendence probabilities for the Exceed Aden Lab to the client.<br>
 * It allows the game client to display the correct success rates for various upgrades.
 * @author SaltyMike
 */
public class ExAdenLabTranscendProb extends ServerPacket
{
	private final int _bossId;
	private final List<Integer> _probs;
	
	/**
	 * Creates a new {@code ExAdenLabTranscendProb} packet.<br>
	 * This packet carries transcendence probabilities for a specific boss.
	 * @param bossId The unique identifier of the boss.
	 * @param probabilities A list of integers representing the success chances.
	 */
	public ExAdenLabTranscendProb(int bossId, List<Integer> probabilities)
	{
		_bossId = bossId;
		_probs = probabilities;
	}
	
	@Override
	protected void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_ADENLAB_TRANSCEND_PROB.writeId(this, buffer);
		buffer.writeInt(_bossId);
		buffer.writeInt(_probs.size());
		for (int probability : _probs)
		{
			buffer.writeInt(probability);
		}
	}
}
