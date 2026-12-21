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

import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.AdenLabProgress;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends information about the bosses located in the Aden Lab to the client.<br>
 * Protocol 591 wraps {@code PkAdenLabBoss} with a 2-byte total-size prefix (including the short itself).
 * @author SaltyMike
 */
public class ExAdenLabBossInfo extends ServerPacket
{
	private final int _bossId;
	private final int _currentUnlockedSlot;
	private final int _transcendEnchant;
	private final int _normalGameDailyCount;
	private final Map<Byte, Map<Byte, Integer>> _specialSlots = new TreeMap<>(); // <pageIndex, <optionIndex, stageLevel>>
	
	/**
	 * Creates a new {@code ExAdenLabBossInfo} packet for a specific boss.<br>
	 * This constructor initializes the data based on the provided {@code Player}.<br>
	 * It retrieves current progress and special slots from the player's profile.
	 * @param bossId The unique identifier for the boss.
	 * @param player The {@code Player} object containing the lab data.
	 */
	public ExAdenLabBossInfo(byte bossId, Player player)
	{
		_bossId = bossId;
		final AdenLabProgress adenLab = player.getAdenLabProgress();
		_currentUnlockedSlot = adenLab.getUnlockedPage(bossId);
		_transcendEnchant = adenLab.getTranscendLevel(bossId);
		_normalGameDailyCount = 0; // UNK use-case
		copyConfirmedSlots(adenLab, bossId, _specialSlots);
	}
	
	static void copyConfirmedSlots(AdenLabProgress adenLab, byte bossId, Map<Byte, Map<Byte, Integer>> target)
	{
		final Map<Byte, Map<Byte, Integer>> bossConfirmed = adenLab.getConfirmedOptions().get(bossId);
		if (bossConfirmed == null)
		{
			return;
		}
		
		for (Entry<Byte, Map<Byte, Integer>> entry : bossConfirmed.entrySet())
		{
			if ((entry.getValue() != null) && !entry.getValue().isEmpty())
			{
				target.put(entry.getKey(), new TreeMap<>(entry.getValue()));
			}
		}
	}
	
	static int calculateBossInfoSize(Map<Byte, Map<Byte, Integer>> specialSlots)
	{
		int size = 4 + 16; // specialSlots.Length + nBossID + nCurrentSlot + nTranscendEnchant + nNormalGameDailyCount
		for (Map<Byte, Integer> values : specialSlots.values())
		{
			size += 8 + (values.size() * 4); // nSlotID + optionGrades.Length + grades
		}
		return size;
	}
	
	static void writeBossInfo(WriteBuffer buffer, int bossId, int currentUnlockedSlot, int transcendEnchant, int normalGameDailyCount, Map<Byte, Map<Byte, Integer>> specialSlots)
	{
		buffer.writeInt(specialSlots.size());
		for (Entry<Byte, Map<Byte, Integer>> slot : specialSlots.entrySet())
		{
			final Map<Byte, Integer> values = slot.getValue();
			buffer.writeInt(slot.getKey());
			buffer.writeInt(values.size());
			for (Integer value : values.values())
			{
				buffer.writeInt(value);
			}
		}
		buffer.writeInt(bossId);
		buffer.writeInt(currentUnlockedSlot);
		buffer.writeInt(transcendEnchant);
		buffer.writeInt(normalGameDailyCount);
	}
	
	@Override
	protected void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_ADENLAB_BOSS_INFO.writeId(this, buffer);
		buffer.writeShort(2 + calculateBossInfoSize(_specialSlots));
		writeBossInfo(buffer, _bossId, _currentUnlockedSlot, _transcendEnchant, _normalGameDailyCount, _specialSlots);
	}
}
