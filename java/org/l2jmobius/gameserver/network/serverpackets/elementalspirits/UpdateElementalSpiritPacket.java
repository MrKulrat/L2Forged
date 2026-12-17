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
package org.l2jmobius.gameserver.network.serverpackets.elementalspirits;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.ElementalSpiritType;
import org.l2jmobius.gameserver.entity.actor.holders.player.ElementalSpirit;

/**
 * This packet is used to update the state of an {@code ElementalSpirit} for a player.<br>
 * It handles synchronization between the server and the client regarding spirit data.
 * @author JoeAlisson
 */
public abstract class UpdateElementalSpiritPacket extends AbstractElementalSpiritPacket
{
	private final Player _player;
	private final byte _type;
	private final boolean _update;
	
	/**
	 * Updates the elemental spirit information for a specific player.<br>
	 * This packet handles changes to the spirit state or visibility.
	 * @param player The {@code Player} receiving the update.
	 * @param type The {@code byte} identifier for the spirit type.
	 * @param update A {@code boolean} indicating whether the update should be applied.
	 */
	UpdateElementalSpiritPacket(Player player, byte type, boolean update)
	{
		_player = player;
		_type = type;
		_update = update;
	}
	
	/**
	 * Writes the update data to the provided {@code WriteBuffer}.<br>
	 * This method handles the serialization of the update status and type.<br>
	 * It also writes specific spirit information if an update is required.
	 * @param buffer The {@code WriteBuffer} used to store the packet data.
	 */
	protected void writeUpdate(WriteBuffer buffer)
	{
		buffer.writeByte(_update);
		buffer.writeByte(_type);
		if (_update)
		{
			final ElementalSpirit spirit = _player.getElementalSpirit(ElementalSpiritType.of(_type));
			if (spirit == null)
			{
				return;
			}
			
			buffer.writeByte(_type);
			writeSpiritInfo(buffer, spirit);
		}
	}
}
