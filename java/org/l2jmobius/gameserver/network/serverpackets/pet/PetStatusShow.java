/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.network.serverpackets.pet;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Summon;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet updates the client on the current status of a {@code Summon}.<br>
 * It is used to synchronize pet information between the server and the player.
 * @author Yme
 */
public class PetStatusShow extends ServerPacket
{
	private final int _summonType;
	private final int _summonObjectId;
	
	/**
	 * Creates a new {@code PetStatusShow} packet.<br>
	 * This method extracts the necessary data from a {@code Summon} object.<br>
	 * It sets the internal type and ID for the pet status display.
	 * @param summon The {@code Summon} entity to extract data from.
	 */
	public PetStatusShow(Summon summon)
	{
		_summonType = summon.getSummonType();
		_summonObjectId = summon.getObjectId();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.PET_STATUS_SHOW.writeId(this, buffer);
		buffer.writeInt(_summonType);
		buffer.writeInt(_summonObjectId);
	}
}
