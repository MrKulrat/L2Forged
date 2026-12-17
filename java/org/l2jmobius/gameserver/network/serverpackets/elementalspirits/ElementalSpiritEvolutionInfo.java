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

import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.ElementalSpiritType;
import org.l2jmobius.gameserver.entity.actor.holders.player.ElementalSpirit;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet provides information regarding the evolution of an {@code ElementalSpirit}.<br>
 * It is sent to the client to update the UI or state when a spirit evolves.
 * @author JoeAlisson
 */
public class ElementalSpiritEvolutionInfo extends ServerPacket
{
	private final Player _player;
	private final byte _type;
	
	/**
	 * Creates a new {@code ElementalSpiritEvolutionInfo} packet.<br>
	 * This packet provides information about an elemental spirit evolution.
	 * @param player The {@code Player} who triggered the evolution.
	 * @param type The specific type of the evolution as a {@code byte}.
	 */
	public ElementalSpiritEvolutionInfo(Player player, byte type)
	{
		_player = player;
		_type = type;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_ELEMENTAL_SPIRIT_EVOLUTION_INFO.writeId(this, buffer);
		final ElementalSpirit spirit = _player.getElementalSpirit(ElementalSpiritType.of(_type));
		if (spirit == null)
		{
			buffer.writeByte(0);
			buffer.writeInt(0);
			return;
		}
		
		buffer.writeByte(_type);
		buffer.writeInt(spirit.getNpcId());
		buffer.writeInt(1); // unk
		buffer.writeInt(spirit.getStage());
		buffer.writeDouble(100); // chance ??
		final List<ItemHolder> items = spirit.getItemsToEvolve();
		buffer.writeInt(items.size());
		for (ItemHolder item : items)
		{
			buffer.writeInt(item.getId());
			buffer.writeLong(item.getCount());
		}
	}
}
