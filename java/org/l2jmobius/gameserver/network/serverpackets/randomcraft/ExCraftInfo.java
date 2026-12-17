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
package org.l2jmobius.gameserver.network.serverpackets.randomcraft;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.itemcontainer.PlayerRandomCraft;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends information about a {@code PlayerRandomCraft} to the client.<br>
 * It is used to update the UI with specific crafting details.
 * @author Mode
 */
public class ExCraftInfo extends ServerPacket
{
	private final PlayerRandomCraft _randomCraft;
	
	/**
	 * Creates a new {@code ExCraftInfo} packet for a specific player.<br>
	 * This constructor retrieves the {@code PlayerRandomCraft} data from the provided {@code Player}.
	 * @param player The {@code Player} object used to fetch the craft information.
	 */
	public ExCraftInfo(Player player)
	{
		_randomCraft = player.getRandomCraft();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_CRAFT_INFO.writeId(this, buffer);
		buffer.writeInt(_randomCraft.getFullCraftPoints()); // Full points owned
		buffer.writeInt(_randomCraft.getCraftPoints()); // Craft Points (10k = 1%)
		buffer.writeByte(_randomCraft.isSayhaRoll()); // Will get sayha?
	}
}
