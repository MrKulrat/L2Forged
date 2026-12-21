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
package org.l2jmobius.gameserver.network.clientpackets.huntpass;

import org.l2jmobius.gameserver.config.HuntPassConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.huntpass.ExL2PassInfoMain;

/**
 * Protocol 591 L2Pass main window info request (`C_EX_L2PASS_INFO_MAIN`, 0xD0:0x2F0).
 * @author Mobius
 */
public class RequestExL2PassInfoMain extends ClientPacket
{
	@Override
	protected void readImpl()
	{
		readByte(); // cDummy
	}
	
	@Override
	protected void runImpl()
	{
		if (!HuntPassConfig.ENABLE_HUNT_PASS)
		{
			return;
		}
		
		final Player player = getPlayer();
		if ((player == null) || (player.getHuntPass() == null))
		{
			return;
		}
		
		player.sendPacket(new ExL2PassInfoMain(player));
	}
}
