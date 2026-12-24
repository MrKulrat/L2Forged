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
package org.l2jmobius.gameserver.network.clientpackets.huntingzones;

import org.l2jmobius.gameserver.config.custom.InstanceSchedulesConfig;
import org.l2jmobius.gameserver.data.holders.TimedHuntingZoneHolder;
import org.l2jmobius.gameserver.data.xml.TimedHuntingZoneData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadManager;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.huntingzones.TimedHuntingZoneEnter;

/**
 * Handles the client-side packet for entering a timed hunting zone.<br>
 * This packet is sent to the player when they successfully enter a {@code TimedHuntingZone}.<br>
 * It ensures the client UI and state are updated correctly upon entry.
 * @author Mobius
 */
public class ExTimedHuntingZoneEnter extends ClientPacket
{
	private int _zoneId;
	
	@Override
	protected void readImpl()
	{
		_zoneId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (!player.isInsideZone(ZoneId.PEACE))
		{
			player.sendMessage("Can only enter to a peace zone.");
			return;
		}
		
		if (player.isInCombat())
		{
			player.sendMessage("You can only enter in time-limited hunting zones while not in combat.");
			return;
		}
		
		if (player.getReputation() < 0)
		{
			player.sendMessage("You can only enter in time-limited hunting zones when you have positive reputation.");
			return;
		}
		
		if (player.isMounted())
		{
			player.sendMessage("Cannot use time-limited hunting zones while mounted.");
			return;
		}
		
		if (player.isInDuel())
		{
			player.sendMessage("Cannot use time-limited hunting zones during a duel.");
			return;
		}
		
		if (player.isInOlympiadMode() || OlympiadManager.getInstance().isRegistered(player))
		{
			player.sendMessage("Cannot use time-limited hunting zones while waiting for the Olympiad.");
			return;
		}
		
		if (player.isRegisteredOnEvent())
		{
			player.sendMessage("Cannot use time-limited hunting zones while registered on an event.");
			return;
		}
		
		if (player.isInInstance() /* || player.isInTimedHuntingZone() */)
		{
			player.sendMessage("Cannot use time-limited hunting zones while in an instance.");
			return;
		}
		
		if (player.isPrisoner())
		{
			player.sendPacket(SystemMessageId.YOU_CANNOT_USE_THIS_FUNCTION_IN_THE_UNDERGROUND_LABYRINTH);
			return;
		}
		
		final TimedHuntingZoneHolder holder = TimedHuntingZoneData.getInstance().getHuntingZone(_zoneId);
		if (holder == null)
		{
			return;
		}
		
		if (!holder.isOpenNow())
		{
			player.sendMessage("This hunting zone is not currently available.");
			return;
		}
		
		final int playerLevel = player.getLevel();
		if ((playerLevel < holder.getMinLevel()) || (playerLevel > holder.getMaxLevel()))
		{
			player.sendMessage("Your level does not correspond the zone equivalent.");
			return;
		}
		
		// TODO: Move shared instance cooldown to XML.
		final long currentTime = System.currentTimeMillis();
		final int instanceId = holder.getInstanceId();
		if ((instanceId > 0) && !InstanceSchedulesConfig.isInstanceOpenNow(instanceId))
		{
			player.sendMessage("This instance is not currently available.");
			return;
		}
		
		if ((instanceId > 0) && holder.isSoloInstance())
		{
			if (instanceId == 228) // Cooldown for Training Zone instance.
			{
				if (InstanceManager.getInstance().getInstanceTime(player, instanceId) > currentTime)
				{
					player.sendMessage("The training zone has not reset yet.");
					return;
				}
			}
			else // Shared cooldown for all Transcendent instances.
			{
				for (int instId : new int[]
				{
					208,
					209,
					210,
					211,
					212,
					213,
					215,
					229
				})
				{
					if (InstanceManager.getInstance().getInstanceTime(player, instId) > currentTime)
					{
						player.sendMessage("The transcendent instance has not reset yet.");
						return;
					}
				}
			}
		}
		
		long remainingTime = player.getTimedHuntingZoneRemainingTime(_zoneId);
		final long lastEntryTime = player.getVariables().getLong(PlayerVariables.HUNTING_ZONE_ENTRY + _zoneId, 0);
		final boolean dailyResetPassed = !holder.isWeekly() && (lastEntryTime < InstanceSchedulesConfig.getLastDailyResetMillis());
		if (dailyResetPassed || ((lastEntryTime + holder.getResetDelay()) < currentTime))
		{
			if ((remainingTime == 0) || dailyResetPassed)
			{
				remainingTime = holder.getInitialTime();
			}
			
			player.getVariables().set(PlayerVariables.HUNTING_ZONE_ENTRY + _zoneId, currentTime);
		}
		
		final long endTime = currentTime + remainingTime;
		
		if (endTime > currentTime)
		{
			final int entryItemId = holder.getEntryItemId();
			final int entryFee = holder.getEntryFee();
			if (entryFee > 0)
			{
				if (entryItemId == Inventory.ADENA_ID)
				{
					if (player.getAdena() >= entryFee)
					{
						player.reduceAdena(ItemProcessType.FEE, entryFee, player, true);
					}
					else
					{
						player.sendMessage("Not enough adena.");
						return;
					}
				}
				else if (!player.destroyItemByItemId(ItemProcessType.FEE, entryItemId, entryFee, player, true))
				{
					player.sendPacket(SystemMessageId.YOU_DO_NOT_HAVE_ENOUGH_REQUIRED_ITEMS);
					return;
				}
			}
			
			player.getVariables().set(PlayerVariables.LAST_HUNTING_ZONE_ID, _zoneId);
			player.getVariables().set(PlayerVariables.HUNTING_ZONE_TIME + _zoneId, endTime - currentTime);
			
			if (instanceId == 0)
			{
				player.teleToLocation(holder.getEnterLocation());
				
				// Send time icon.
				player.sendPacket(new TimedHuntingZoneEnter(player, _zoneId));
			}
			else // Instanced zones.
			{
				ScriptManager.getInstance().getScript("TimedHunting").notifyEvent("ENTER " + _zoneId, null, player);
				player.sendPacket(new TimedHuntingZoneEnter(player, _zoneId));
			}
		}
		else
		{
			player.sendMessage("You don't have enough time available to enter the hunting zone.");
		}
	}
}
