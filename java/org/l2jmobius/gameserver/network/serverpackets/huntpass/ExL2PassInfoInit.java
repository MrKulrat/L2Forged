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
import org.l2jmobius.gameserver.config.HuntPassConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.HuntPass;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * Protocol 591 L2Pass initialization packet (`S_EX_L2PASS_INFO_INIT`).<br>
 * Unlocks the L2Pass SideBar icon when current real time is within season begin/end bounds and updates the reward-acquirable alarm badge.
 * @author Mobius
 */
public class ExL2PassInfoInit extends ServerPacket
{
	private final int _seasonId;
	private final int _seasonBegin;
	private final int _seasonEnd;
	private final int _burningBegin;
	private final int _burningEnd;
	private final boolean _rewardAcquirable;
	
	public ExL2PassInfoInit(Player player)
	{
		final HuntPass huntPass = player.getHuntPass();
		huntPass.huntPassDayEnd();
		_seasonId = HuntPassConfig.HUNT_PASS_SEASON_ID;
		_seasonBegin = huntPass.getSeasonBegin();
		_seasonEnd = huntPass.getSeasonEnd();
		final int[] burningWindow = HuntPassConfig.getBurningWindowSeconds();
		_burningBegin = burningWindow[0];
		_burningEnd = burningWindow[1];
		_rewardAcquirable = huntPass.hasAcquirableReward();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_L2PASS_INFO_INIT.writeId(this, buffer);
		buffer.writeInt(_seasonId);
		buffer.writeInt(_seasonBegin);
		buffer.writeInt(_seasonEnd);
		buffer.writeInt(_burningBegin);
		buffer.writeInt(_burningEnd);
		buffer.writeByte(_rewardAcquirable);
	}
}
