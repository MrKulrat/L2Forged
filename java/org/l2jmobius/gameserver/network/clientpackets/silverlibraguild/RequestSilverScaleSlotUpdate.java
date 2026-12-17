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
package org.l2jmobius.gameserver.network.clientpackets.silverlibraguild;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.events.SilverLibraGuildManager;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;

/**
 * Handles a client request to reveal or purchase a Silver Libra slot.
 * @author Galagard
 */
public class RequestSilverScaleSlotUpdate extends ClientPacket
{
	private int _shopIndex;
	private int _slotIndex;
	private int _requestType; // 0: Open/Reveal, 1: Buy
	
	/** Reads the requested page, slot, and action. */
	@Override
	public void readImpl()
	{
		_shopIndex = readByte();
		_slotIndex = readByte();
		_requestType = readByte();
	}
	
	/** Processes the slot interaction request. */
	@Override
	public void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		SilverLibraGuildManager.getInstance().handleSlotAction(player, _shopIndex, _slotIndex, _requestType);
	}
}
