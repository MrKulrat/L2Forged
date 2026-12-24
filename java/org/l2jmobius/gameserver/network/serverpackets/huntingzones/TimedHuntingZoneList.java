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
package org.l2jmobius.gameserver.network.serverpackets.huntingzones;

import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.config.custom.InstanceSchedulesConfig;
import org.l2jmobius.gameserver.data.holders.TimedHuntingZoneHolder;
import org.l2jmobius.gameserver.data.xml.TimedHuntingZoneData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends a list of active timed hunting zones to the client.<br>
 * It allows players to see which areas currently have active time-limited events.
 * @author Mobius
 */
public class TimedHuntingZoneList extends ServerPacket
{
	private final Player _player;
	private final boolean _isInTimedHuntingZone;
	final List<TimedHuntingZoneHolder> _timedHuntingZoneList;
	
	/**
	 * Creates a new {@code TimedHuntingZoneList} packet for a specific player.<br>
	 * This constructor initializes the player data and checks if they are currently in a timed hunting zone.
	 * @param player The {@code Player} object to associate with this packet.
	 */
	public TimedHuntingZoneList(Player player)
	{
		_player = player;
		_isInTimedHuntingZone = player.isInsideZone(ZoneId.TIMED_HUNTING);
		final boolean serverEvenWeek = GlobalVariablesManager.getInstance().getBoolean(GlobalVariablesManager.IS_EVEN_WEEK, true);
		_timedHuntingZoneList = TimedHuntingZoneData.getInstance().getAllHuntingZones().stream().parallel().filter(t -> !InstanceSchedulesConfig.shouldHideSwapWeekZone(t.getZoneId(), t.isSwapWeek(), t.isEvenWeek(), serverEvenWeek) && t.isVisible()).toList();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		final long currentTime = System.currentTimeMillis();
		
		ServerPackets.EX_TIME_RESTRICT_FIELD_LIST.writeId(this, buffer);
		buffer.writeInt(_timedHuntingZoneList.size()); // zone count
		for (TimedHuntingZoneHolder holder : _timedHuntingZoneList)
		{
			if ((holder.getEntryItemId() > 0) && (holder.getEntryFee() > 0))
			{
				buffer.writeInt(1); // required item count
				buffer.writeInt(holder.getEntryItemId());
				buffer.writeLong(holder.getEntryFee());
			}
			else
			{
				buffer.writeInt(0);
			}
			
			buffer.writeInt(!holder.isWeekly()); // reset cycle
			
			final int zoneId = holder.getZoneId();
			buffer.writeInt(zoneId);
			buffer.writeInt(holder.getMinLevel());
			buffer.writeInt(holder.getMaxLevel());
			buffer.writeInt(holder.getInitialTime() / 1000); // remain time base
			
			int remainingTime = _player.getTimedHuntingZoneRemainingTime(zoneId);
			final long initialEntry = _player.getTimedHuntingZoneInitialEntry(zoneId);
			final boolean dailyResetPassed = !holder.isWeekly() && (initialEntry < InstanceSchedulesConfig.getLastDailyResetMillis());
			if ((remainingTime == 0) && (dailyResetPassed || ((initialEntry + holder.getResetDelay()) < currentTime)))
			{
				remainingTime = holder.getInitialTime();
			}
			else if (dailyResetPassed)
			{
				remainingTime = holder.getInitialTime();
			}
			buffer.writeInt(remainingTime / 1000); // remain time
			
			buffer.writeInt(holder.getMaximumAddedTime() / 1000);
			buffer.writeInt(_player.getVariables().getInt(PlayerVariables.HUNTING_ZONE_REMAIN_REFILL + zoneId, holder.getRemainRefillTime()));
			buffer.writeInt(holder.getRefillTimeMax());
			
			boolean isFieldActivated = !_isInTimedHuntingZone && holder.isOpenNow();
			if ((zoneId == 18) && !InstanceSchedulesConfig.INSTANCES_ALWAYS_AVAILABLE && !GlobalVariablesManager.getInstance().getBoolean("AvailableFrostLord", false))
			{
				isFieldActivated = false;
			}
			if (holder.isMatchingZone() && !holder.isMatchingZoneOpen())
			{
				isFieldActivated = false;
			}
			
			buffer.writeByte(isFieldActivated);
			buffer.writeByte(0); // bUserBound
			buffer.writeByte(0); // bCanReEnter
			buffer.writeByte(holder.zonePremiumUserOnly()); // bIsInZonePCCafeUserOnly
			buffer.writeByte(_player.hasPremiumStatus()); // bIsPCCafeUser
			buffer.writeByte(holder.useWorldPrefix()); // bWorldInZone
			buffer.writeByte(0); // bCanUseEntranceTicket
			buffer.writeInt(0); // nEntranceCount
			buffer.writeByte(0); // 563 - bReserved
		}
	}
}
