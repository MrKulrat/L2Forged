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
package org.l2jmobius.gameserver.network.serverpackets.autoplay;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * Sends the current auto-play settings to the client.<br>
 * This packet updates the user interface with the latest configuration data.
 * @author Mobius
 */
public class ExAutoPlaySettingSend extends ServerPacket
{
	private final int _options;
	private final boolean _active;
	private final boolean _pickUp;
	private final int _nextTargetMode;
	private final boolean _shortRange;
	private final int _potionPercent;
	private final boolean _respectfulHunting;
	private final int _petPotionPercent;
	
	/**
	 * This constructor initializes the {@code ExAutoPlaySettingSend} packet.<br>
	 * It sets all configuration values for the auto-play system.
	 * @param options The general options bitmask or ID.
	 * @param active Whether the auto-play feature is currently enabled.
	 * @param pickUp Whether the character should automatically pick up items.
	 * @param nextTargetMode The mode used to select the next target.
	 * @param shortRange Whether to use a short range for targeting.
	 * @param potionPercent The percentage threshold for using potions.
	 * @param respectfulHunting Whether to respect hunting boundaries.
	 * @param petPotionPercent The percentage threshold for using pet potions.
	 */
	public ExAutoPlaySettingSend(int options, boolean active, boolean pickUp, int nextTargetMode, boolean shortRange, int potionPercent, boolean respectfulHunting, int petPotionPercent)
	{
		_options = options;
		_active = active;
		_pickUp = pickUp;
		_nextTargetMode = nextTargetMode;
		_shortRange = shortRange;
		_potionPercent = potionPercent;
		_respectfulHunting = respectfulHunting;
		_petPotionPercent = petPotionPercent;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_AUTOPLAY_SETTING.writeId(this, buffer);
		buffer.writeShort(_options);
		buffer.writeByte(_active);
		buffer.writeByte(_pickUp);
		buffer.writeShort(_nextTargetMode);
		buffer.writeByte(_shortRange);
		buffer.writeInt(_potionPercent);
		buffer.writeInt(_petPotionPercent); // 272
		buffer.writeByte(_respectfulHunting);
		buffer.writeByte(0); // Macro index.
	}
}
