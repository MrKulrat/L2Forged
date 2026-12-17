/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package handlers.dailymissions;

import org.l2jmobius.gameserver.data.sql.ClanTable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.DailyMissionStatus;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionDataHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionPlayerEntry;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.handler.AbstractDailyMissionHandler;
import org.l2jmobius.gameserver.mechanics.events.Containers;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.sieges.OnCastleSiegeStart;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.siege.SiegeClan;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the logic for daily missions related to castle sieges.<br>
 * It manages mission progress and rewards based on {@code SiegeClan} activities.<br>
 * This class extends {@code AbstractDailyMissionHandler} to process specific siege events.
 * @author UnAfraid
 */
public class SiegeDailyMissionHandler extends AbstractDailyMissionHandler
{
	private final int _minLevel;
	private final int _maxLevel;
	
	/**
	 * Initializes the handler with specific mission data.<br>
	 * It sets the minimum and maximum level requirements from the {@code DailyMissionDataHolder}.
	 * @param holder The data container for this daily mission.
	 */
	public SiegeDailyMissionHandler(DailyMissionDataHolder holder)
	{
		super(holder);
		final StatSet params = holder.getParams();
		_minLevel = params.getInt("minLevel", 0);
		_maxLevel = params.getInt("maxLevel", Integer.MAX_VALUE);
	}
	
	/**
	 * Initializes the handler for siege daily missions.<br>
	 * This method registers a listener for the {@code ON_CASTLE_SIEGE_START} event.<br>
	 * It ensures that the system can respond when a castle siege begins.
	 */
	@Override
	public void init()
	{
		Containers.Global().addListener(new ConsumerEventListener(this, EventType.ON_CASTLE_SIEGE_START, (OnCastleSiegeStart event) -> onSiegeStart(event), this));
	}
	
	/**
	 * Checks if the siege daily mission is available for a specific player.<br>
	 * It verifies that the player has an active entry with the {@code AVAILABLE} status.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the mission is available, otherwise {@code false}.
	 */
	@Override
	public boolean isAvailable(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		if (entry != null)
		{
			switch (entry.getStatus())
			{
				case AVAILABLE:
				{
					return true;
				}
			}
		}
		
		return false;
	}
	
	/**
	 * This method is triggered when a castle siege begins.<br>
	 * It identifies all clans participating in the siege.<br>
	 * It then processes each clan to update daily missions.
	 * @param event The {@code OnCastleSiegeStart} event containing siege data.
	 */
	private void onSiegeStart(OnCastleSiegeStart event)
	{
		event.getSiege().getAttackerClans().forEach(this::processSiegeClan);
		event.getSiege().getDefenderClans().forEach(this::processSiegeClan);
	}
	
	/**
	 * Processes the {@code SiegeClan} to update daily missions for its members.<br>
	 * It checks if each online member is within the required level range.<br>
	 * Valid members will have their mission status set to {@code AVAILABLE}.
	 * @param siegeClan The {@code SiegeClan} object containing the clan ID.
	 */
	private void processSiegeClan(SiegeClan siegeClan)
	{
		final Clan clan = ClanTable.getInstance().getClan(siegeClan.getClanId());
		if (clan != null)
		{
			clan.getOnlineMembers(0).forEach(player ->
			{
				final int playerLevel = player.getLevel();
				if ((playerLevel < _minLevel) || (playerLevel > _maxLevel))
				{
					return;
				}
				
				final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), true);
				entry.setStatus(DailyMissionStatus.AVAILABLE);
				storePlayerEntry(entry);
			});
		}
	}
}
