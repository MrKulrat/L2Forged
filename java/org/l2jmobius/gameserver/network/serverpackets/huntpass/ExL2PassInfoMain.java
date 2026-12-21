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
package org.l2jmobius.gameserver.network.serverpackets.huntpass;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HuntPass;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * Protocol 591 L2Pass main window state packet (`S_EX_L2PASS_INFO_MAIN`).
 * @author Mobius
 */
public class ExL2PassInfoMain extends ServerPacket
{
	private final boolean _isPlus;
	private final boolean _isPremium;
	private final int _weeklyPoint;
	private final int _curLevelIndex;
	private final int _curLevelPoint;
	private final int _rewardStatus;
	
	public ExL2PassInfoMain(Player player)
	{
		final HuntPass huntPass = player.getHuntPass();
		_isPlus = huntPass.isPlus();
		_isPremium = huntPass.isPremium();
		_weeklyPoint = huntPass.getWeeklyPoints();
		_curLevelIndex = huntPass.getDisplayStep();
		_curLevelPoint = huntPass.getScaledStepPoints();
		_rewardStatus = huntPass.getRewardStatusMask();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_L2PASS_INFO_MAIN.writeId(this, buffer);
		buffer.writeByte(_isPlus);
		buffer.writeByte(_isPremium);
		buffer.writeInt(_weeklyPoint);
		buffer.writeInt(_curLevelIndex);
		buffer.writeInt(_curLevelPoint);
		buffer.writeInt(_rewardStatus);
	}
}
