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
package org.l2jmobius.gameserver.network.serverpackets.newhenna;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.data.xml.HennaPatternPotentialData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HennaList;
import org.l2jmobius.gameserver.entity.item.henna.Henna;
import org.l2jmobius.gameserver.entity.item.henna.HennaPoten;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends a list of {@code Henna} items to the client.<br>
 * It is used to display available henna patterns and their potentials.
 * @author Index, Serenitty
 */
public class NewHennaList extends ServerPacket
{
	private final HennaPoten[] _hennaId;
	private final int _dailyStep;
	private final int _dailyCount;
	private final int _availableSlots;
	private final int _resetCount;
	private final int _sendType;
	private List<ItemHolder> _resetData = new ArrayList<>();
	
	/**
	 * Creates a new {@code NewHennaList} packet for a specific player.<br>
	 * This constructor initializes the packet with the player's current henna data.<br>
	 * It sets values like daily steps, counts, and available slots.
	 * @param player The {@code Player} object providing the henna data.
	 * @param sendType The type of message being sent to the client.
	 */
	public NewHennaList(Player player, int sendType)
	{
		final HennaList hennas = player.getHennaList();
		_dailyStep = hennas.getDyePotentialDailyStep();
		_dailyCount = hennas.getDyePotentialDailyCount();
		_hennaId = hennas.getPotenList();
		_availableSlots = hennas.getAvailableSlots();
		_resetCount = hennas.getDyePotentialDailyEnchantReset();
		_resetData = HennaPatternPotentialData.getInstance().getEnchantReset();
		_sendType = sendType;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_NEW_HENNA_LIST.writeId(this, buffer);
		buffer.writeByte(_sendType); // SendType
		buffer.writeShort(_dailyStep);
		buffer.writeShort(_dailyCount);
		buffer.writeShort(_resetCount + 1); // ResetCount
		buffer.writeShort(-1); // maxim resets, -1 unlimited resets
		
		// Reset Items.
		final int resetDataSize = _resetData.size();
		buffer.writeInt(resetDataSize);
		for (int i = 0; i < resetDataSize; i++)
		{
			final ItemHolder resetInfo = _resetData.get(i);
			buffer.writeInt(resetInfo.getId());
			buffer.writeLong(resetInfo.getCount());
		}
		
		// hennaInfoList
		final int hennaIdLength = _hennaId.length;
		buffer.writeInt(hennaIdLength);
		for (int i = 1; i <= hennaIdLength; i++)
		{
			final HennaPoten hennaPoten = _hennaId[i - 1];
			final Henna henna = _hennaId[i - 1].getHenna();
			buffer.writeInt(henna != null ? henna.getDyeId() : 0);
			buffer.writeInt(hennaPoten.getPotenId());
			buffer.writeByte(i != _availableSlots);
			buffer.writeShort(hennaPoten.getEnchantLevel());
			buffer.writeInt(hennaPoten.getEnchantExp());
			buffer.writeShort(hennaPoten.getActiveStep());
			buffer.writeShort(_dailyStep);
			buffer.writeShort(_dailyCount);
			buffer.writeShort(hennaPoten.getUnlockSlot());
		}
	}
}
