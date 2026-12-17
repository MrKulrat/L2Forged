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
package org.l2jmobius.gameserver.network.serverpackets;

import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.xml.HennaCombinationData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HennaList;
import org.l2jmobius.gameserver.entity.item.henna.CombinationHenna;
import org.l2jmobius.gameserver.entity.item.henna.Henna;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet sends a list of probabilities for composing {@code Henna} items to the client.<br>
 * It is used to update the UI with the success rates of various {@code CombinationHenna} recipes.
 * @author Mobius, smo2015
 */
public class NewHennaComposeProbList extends ServerPacket
{
	private final Player _player;
	
	/**
	 * Creates a new {@code NewHennaComposeProbList} packet for a specific player.<br>
	 * This constructor initializes the internal state required to send henna composition probabilities.
	 * @param player The {@code Player} object associated with this packet.
	 */
	public NewHennaComposeProbList(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		final HennaList hennas = _player.getHennaList();
		final int allHennaSlots = hennas.getAvailableSlots();
		final int emptyHennaSlots = hennas.getEmptySlots();
		
		ServerPackets.EX_NEW_HENNA_COMPOSE_PROB_LIST.writeId(this, buffer);
		buffer.writeInt(allHennaSlots - emptyHennaSlots);
		for (int slot = 1; slot <= allHennaSlots; slot++)
		{
			final Henna henna = hennas.get(slot);
			if (henna != null)
			{
				final int dyeId = henna.getDyeId();
				final List<CombinationHenna> hennaList = HennaCombinationData.getInstance().getHenna().stream().filter(h -> h.getHenna() == dyeId).toList();
				
				buffer.writeInt(dyeId);
				buffer.writeInt(hennaList.size());
				
				for (CombinationHenna item : hennaList)
				{
					buffer.writeInt(item.getItemTwo());
					buffer.writeInt((int) (item.getChance() * 100));
				}
			}
		}
	}
}
