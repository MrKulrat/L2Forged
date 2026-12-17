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
package org.l2jmobius.gameserver.network.serverpackets.subjugation;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.holders.player.PlayerPurgeHolder;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends a list of subjugated entities to the client.<br>
 * It is used to update the UI with current subjugation data.
 * @author Berezkin Nikolay
 */
public class ExSubjugationList extends ServerPacket
{
	private final List<Entry<Integer, PlayerPurgeHolder>> _playerHolder;
	
	/**
	 * Creates a new {@code ExSubjugationList} from a map of players.<br>
	 * This constructor filters out any entries where the value is {@code null}.
	 * @param playerHolder A {@code Map} containing {@code Integer} IDs and their corresponding {@code PlayerPurgeHolder} objects.
	 */
	public ExSubjugationList(Map<Integer, PlayerPurgeHolder> playerHolder)
	{
		_playerHolder = playerHolder.entrySet().stream().filter(it -> it.getValue() != null).toList();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_SUBJUGATION_LIST.writeId(this, buffer);
		buffer.writeInt(_playerHolder.size());
		for (Entry<Integer, PlayerPurgeHolder> integerPlayerPurgeHolderEntry : _playerHolder)
		{
			buffer.writeInt(integerPlayerPurgeHolderEntry.getKey());
			final PlayerPurgeHolder value = integerPlayerPurgeHolderEntry.getValue();
			buffer.writeInt(value != null ? value.getPoints() : 0);
			buffer.writeInt(value != null ? value.getKeys() : 0);
			buffer.writeInt(value != null ? value.getRemainingKeys() : 40);
		}
	}
}
