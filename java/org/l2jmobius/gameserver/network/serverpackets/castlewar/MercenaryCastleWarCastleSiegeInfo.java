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

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.managers.CastleManager;
import org.l2jmobius.gameserver.mechanics.siege.Castle;
import org.l2jmobius.gameserver.mechanics.siege.Siege;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends information about a {@code Castle} siege to mercenary players.<br>
 * It provides the necessary data for clients to display current siege status.
 * @author Mobius
 */
public class MercenaryCastleWarCastleSiegeInfo extends ServerPacket
{
	private final int _castleId;
	private final Castle _castle;
	
	/**
	 * Creates a new {@code MercenaryCastleWarCastleSiegeInfo} packet.<br>
	 * This constructor initializes the siege information for a specific castle.<br>
	 * It retrieves the {@code Castle} object using the provided ID.
	 * @param castleId The unique identifier of the castle to load.
	 */
	public MercenaryCastleWarCastleSiegeInfo(int castleId)
	{
		_castleId = castleId;
		_castle = CastleManager.getInstance().getCastleById(castleId);
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_MERCENARY_CASTLEWAR_CASTLE_SIEGE_INFO.writeId(this, buffer);
		
		buffer.writeInt(_castleId);
		if (_castle == null)
		{
			buffer.writeInt(0);
			buffer.writeInt(0);
			buffer.writeSizedString("-");
			buffer.writeSizedString("-");
			buffer.writeInt(0);
			buffer.writeInt(0);
			buffer.writeInt(0);
		}
		else
		{
			buffer.writeInt(0); // seconds?
			buffer.writeInt(0); // crest?
			final Clan clan = _castle.getOwner();
			String clanName;
			if (clan != null)
			{
				clanName = clan.getName();
			}
			else
			{
				clanName = "-";
			}
			buffer.writeSizedString(clanName);
			buffer.writeSizedString(clan != null ? clan.getLeaderName() : "-");
			
			buffer.writeInt(0); // crest?
			final Siege siege = _castle.getSiege();
			buffer.writeInt(siege.getAttackerClans().size());
			buffer.writeInt(siege.getDefenderClans().size() + siege.getDefenderWaitingClans().size());
		}
	}
}
