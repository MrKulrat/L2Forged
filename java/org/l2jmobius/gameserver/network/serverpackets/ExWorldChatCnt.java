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
package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.config.VipSystemConfig;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to update the world chat count.<br>
 * It helps synchronize the number of active messages in the global chat.
 * @author UnAfraid
 */
public class ExWorldChatCnt extends ServerPacket
{
	private final int _points;
	
	/**
	 * Creates a new {@code ExWorldChatCnt} packet for a specific player.<br>
	 * This method calculates the available world chat points based on the player's level and usage.<br>
	 * It ensures that the point count is never less than {@code 0}.
	 * @param player The {@code Player} object used to retrieve level and chat point data.
	 */
	public ExWorldChatCnt(Player player)
	{
		_points = (player.getLevel() < GeneralConfig.WORLD_CHAT_MIN_LEVEL) || (VipSystemConfig.VIP_SYSTEM_ENABLED && (player.getVipTier() <= 0)) ? 0 : Math.max(player.getWorldChatPoints() - player.getWorldChatUsed(), 0);
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_WORLDCHAT_CNT.writeId(this, buffer);
		buffer.writeInt(_points);
	}
}
