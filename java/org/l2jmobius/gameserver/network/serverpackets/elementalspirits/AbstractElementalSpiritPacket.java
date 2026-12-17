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
import org.l2jmobius.gameserver.entity.actor.holders.player.ElementalSpirit;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This class serves as a base packet for all communications related to {@code ElementalSpirit} entities.<br>
 * It provides common functionality for handling data between the server and the client regarding these spirits.
 * @author JoeAlisson
 */
abstract class AbstractElementalSpiritPacket extends ServerPacket
{
	/**
	 * Writes the data of an {@code ElementalSpirit} into a {@code WriteBuffer}.<br>
	 * This method handles serializing all relevant spirit statistics.
	 * @param buffer The {@code WriteBuffer} to write the data into.
	 * @param spirit The {@code ElementalSpirit} object containing the information to save.
	 */
	void writeSpiritInfo(WriteBuffer buffer, ElementalSpirit spirit)
	{
		buffer.writeByte(spirit.getStage());
		buffer.writeInt(spirit.getNpcId());
		buffer.writeLong(spirit.getExperience());
		final long experienceToNextLevel = spirit.getExperienceToNextLevel();
		buffer.writeLong(experienceToNextLevel);
		buffer.writeLong(experienceToNextLevel);
		buffer.writeInt(spirit.getLevel());
		buffer.writeInt(spirit.getMaxLevel());
		buffer.writeInt(spirit.getAvailableCharacteristicsPoints());
		buffer.writeInt(spirit.getAttackPoints());
		buffer.writeInt(spirit.getDefensePoints());
		buffer.writeInt(spirit.getCriticalRatePoints());
		buffer.writeInt(spirit.getCriticalDamagePoints());
		final int maxCharacteristics = spirit.getMaxCharacteristics();
		buffer.writeInt(maxCharacteristics);
		buffer.writeInt(maxCharacteristics);
		buffer.writeInt(maxCharacteristics);
		buffer.writeInt(maxCharacteristics);
		buffer.writeByte(1); // unk
		for (int j = 0; j < 1; j++)
		{
			buffer.writeShort(2);
			buffer.writeLong(100);
		}
	}
}
