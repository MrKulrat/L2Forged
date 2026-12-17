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
package events.SilverLibraGuild;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.events.SilverLibraGuildManager;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogout;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.serverpackets.silverlibraguild.ExSilverScaleShopInfo;

/**
 * Registers the Silver Libra Guild event and its player listeners.
 * @author Galagard
 */
public class SilverLibraGuild extends LongTimeEvent
{
	private final SilverLibraGuildManager _manager = SilverLibraGuildManager.getInstance();
	
	/** Creates and registers the Silver Libra Guild event. */
	public SilverLibraGuild()
	{
		addVariableToClear(PlayerVariables.SILVER_LIBRA_GUILD_SHOPS);
		addVariableToClear(PlayerVariables.SILVER_LIBRA_GUILD_SHOP_COUNT);
		addVariableToClear(PlayerVariables.SILVER_LIBRA_GUILD_DAILY_DATE);
		_manager.setEventPeriod(getStartDate(), getEndDate());
	}
	
	/**
	 * Sends the persisted shop state when an eligible player logs in.
	 * @param event the player login event
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		if (!isEventPeriod())
		{
			return;
		}
		
		final Player player = event.getPlayer();
		if (_manager.isEligible(player))
		{
			_manager.refreshDailyMissionShops(player);
			player.sendPacket(new ExSilverScaleShopInfo(_manager.getSeasonStart(), _manager.getSeasonEnd(), _manager.getPlayerGroups(player)));
		}
	}
	
	/**
	 * Removes the player's in-memory shop cache on logout.
	 * @param event the player logout event
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGOUT)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogout(OnPlayerLogout event)
	{
		_manager.removePlayer(event.getPlayer());
	}
	
	/** Stops the event and clears its in-memory player state. */
	@Override
	protected void stopEvent()
	{
		_manager.clearPlayerShops();
		super.stopEvent();
	}
	
	/**
	 * Entry point used by the event script loader.
	 * @param args the script loader arguments
	 */
	public static void main(String[] args)
	{
		new SilverLibraGuild();
	}
}
