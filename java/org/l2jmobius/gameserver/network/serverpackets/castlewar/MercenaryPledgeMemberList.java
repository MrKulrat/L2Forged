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
package org.l2jmobius.gameserver.network.serverpackets.castlewar;

import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.siege.MercenaryPledgeHolder;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends a list of players who have pledged to a mercenary group.<br>
 * It is used to update the client on which members are currently active in the pledge.
 */
public class MercenaryPledgeMemberList extends ServerPacket
{
	private final int _castleId;
	private final int _clanId;
	private final Map<Integer, MercenaryPledgeHolder> _mercenaries;
	
	/**
	 * Creates a new {@code MercenaryPledgeMemberList} packet.<br>
	 * This constructor initializes the list of mercenaries for a specific clan and castle.
	 * @param castleId The unique identifier for the castle.
	 * @param clanId The unique identifier for the clan.
	 */
	public MercenaryPledgeMemberList(int castleId, int clanId)
	{
		_castleId = castleId;
		_clanId = clanId;
		_mercenaries = ClanTable.getInstance().getClan(_clanId).getMapMercenary();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PLEDGE_MERCENARY_MEMBER_LIST.writeId(this, buffer);
		buffer.writeInt(_castleId);
		buffer.writeInt(_clanId);
		buffer.writeInt(_mercenaries.size());
		for (Entry<Integer, MercenaryPledgeHolder> entry : _mercenaries.entrySet())
		{
			final Player player = World.getPlayer(entry.getKey());
			final MercenaryPledgeHolder mercenary = entry.getValue();
			buffer.writeInt(entry.getKey() == mercenary.getPlayerId());
			if (player == null)
			{
				buffer.writeInt(0);
			}
			else
			{
				buffer.writeInt(player.isOnline());
			}
			
			buffer.writeSizedString(mercenary.getName());
			buffer.writeInt(mercenary.getClassId());
		}
	}
}
