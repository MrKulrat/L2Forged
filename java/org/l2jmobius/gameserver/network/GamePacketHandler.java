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
package org.l2jmobius.gameserver.network;

import java.util.logging.Logger;

import org.l2jmobius.commons.network.buffer.ReadBuffer;
import org.l2jmobius.commons.network.packet.PacketHandler;
import org.l2jmobius.commons.network.packet.ReadablePacket;
import org.l2jmobius.gameserver.config.DevelopmentConfig;
import org.l2jmobius.gameserver.network.clientpackets.RequestBookMarkSlotInfo;
import org.l2jmobius.gameserver.network.clientpackets.RequestChangeBookMarkSlot;
import org.l2jmobius.gameserver.network.clientpackets.RequestDeleteBookMarkSlot;
import org.l2jmobius.gameserver.network.clientpackets.RequestModifyBookMarkSlot;
import org.l2jmobius.gameserver.network.clientpackets.RequestSaveBookMarkSlot;
import org.l2jmobius.gameserver.network.clientpackets.RequestTeleportBookMark;

/**
 * This class handles the processing of incoming network packets from game clients.<br>
 * It routes {@code ReadablePacket} objects to their corresponding logic based on the packet type.
 * @author Mobius
 */
public class GamePacketHandler implements PacketHandler<GameClient>
{
	private static final Logger LOGGER = Logger.getLogger(GamePacketHandler.class.getName());
	
	/**
	 * Processes an incoming network packet from a client.<br>
	 * This method reads the packet ID and determines which {@code ReadablePacket} to create.<br>
	 * It validates the packet against the current connection state of the {@code GameClient}.
	 * @param buffer The {@code ReadBuffer} containing the raw data received from the network.
	 * @param client The {@code GameClient} instance associated with this connection.
	 * @return A new {@code ReadablePacket} instance or {@code null} if the packet is invalid.
	 */
	@Override
	public ReadablePacket<GameClient> handle(ReadBuffer buffer, GameClient client)
	{
		// Read packet id.
		final int packetId;
		try
		{
			packetId = Byte.toUnsignedInt(buffer.readByte());
		}
		catch (Exception e)
		{
			LOGGER.warning("GamePacketHandler: Problem receiving packet id from " + client);
			// Usually a port scanner or bot that sent fewer than 3 bytes, no need to log the full stack trace.
			// LOGGER.warning(TraceUtil.getStackTrace(e));
			client.closeNow();
			return null;
		}
		
		// Ex client packet.
		if (packetId == 0xD0)
		{
			// Check if packet id is within valid range.
			final int exPacketId = Short.toUnsignedInt(buffer.readShort());
			if ((exPacketId < 0) || (exPacketId >= ExClientPackets.PACKET_ARRAY.length))
			{
				if (DevelopmentConfig.DEBUG_UNKNOWN_PACKETS)
				{
					LOGGER.warning("GamePacketHandler: Out-of-range ExClientPacket 0xD0:0x" + Integer.toHexString(exPacketId).toUpperCase() + " (state=" + client.getConnectionState() + ", remaining=" + buffer.remaining() + ") from " + client);
				}
				return null;
			}
			
			// Find packet enum.
			final ExClientPackets packetEnum = ExClientPackets.PACKET_ARRAY[exPacketId];
			if (packetEnum == null)
			{
				if (DevelopmentConfig.DEBUG_UNKNOWN_PACKETS)
				{
					LOGGER.warning("GamePacketHandler: Unmapped ExClientPacket 0xD0:0x" + Integer.toHexString(exPacketId).toUpperCase() + " (state=" + client.getConnectionState() + ", remaining=" + buffer.remaining() + ") from " + client);
				}
				return null;
			}
			
			// Check connection state.
if (!packetEnum.getConnectionStates().contains(client.getConnectionState()))
			{
				if (DevelopmentConfig.DEBUG_UNKNOWN_PACKETS)
				{
					if (client.getConnectionState() != ConnectionState.ENTERING)
					{
						// LOGGER.warning("GamePacketHandler: Unexpected ExClientPacket " + packetEnum.name() + " (0xD0:0x" + Integer.toHexString(exPacketId).toUpperCase() + ") in state " + client.getConnectionState() + " (allowed=" + packetEnum.getConnectionStates() + ") from " + client);
					}
				}
				return null;
			}
			
			// Ex bookmark packet.
			if (exPacketId == 0x4E)
			{
				final int subId = buffer.readInt();
				switch (subId)
				{
					case 0:
					{
						return new RequestBookMarkSlotInfo();
					}
					case 1:
					{
						return new RequestSaveBookMarkSlot();
					}
					case 2:
					{
						return new RequestModifyBookMarkSlot();
					}
					case 3:
					{
						return new RequestDeleteBookMarkSlot();
					}
					case 4:
					{
						return new RequestTeleportBookMark();
					}
					case 5:
					{
						return new RequestChangeBookMarkSlot();
					}
				}
				
				if (DevelopmentConfig.DEBUG_UNKNOWN_PACKETS)
				{
					LOGGER.warning("GamePacketHandler: Unknown ExBookmark subId=" + subId + " (0xD0:0x4E) from " + client);
				}
				return null;
			}
			
			// Create new ClientPacket.
			return packetEnum.newPacket();
		}
		
		// Check if packet id is within valid range.
		if ((packetId < 0) || (packetId >= ClientPackets.PACKET_ARRAY.length))
		{
			if (DevelopmentConfig.DEBUG_UNKNOWN_PACKETS)
			{
				LOGGER.warning("GamePacketHandler: Out-of-range ClientPacket 0x" + Integer.toHexString(packetId).toUpperCase() + " (state=" + client.getConnectionState() + ", remaining=" + buffer.remaining() + ") from " + client);
			}
			return null;
		}
		
		// Find packet enum.
		final ClientPackets packetEnum = ClientPackets.PACKET_ARRAY[packetId];
		if (packetEnum == null)
		{
			if (DevelopmentConfig.DEBUG_UNKNOWN_PACKETS)
			{
				LOGGER.warning("GamePacketHandler: Unmapped ClientPacket 0x" + Integer.toHexString(packetId).toUpperCase() + " (state=" + client.getConnectionState() + ", remaining=" + buffer.remaining() + ") from " + client);
			}
			return null;
}
		
		// Check connection state.
		if (!packetEnum.getConnectionStates().contains(client.getConnectionState()))
		{
			if (DevelopmentConfig.DEBUG_UNKNOWN_PACKETS && client.getConnectionState() != ConnectionState.ENTERING)
			{
				LOGGER.warning("GamePacketHandler: Unexpected ClientPacket " + packetEnum.name() + " (0x" + Integer.toHexString(packetId).toUpperCase() + ") in state " + client.getConnectionState() + " (allowed=" + packetEnum.getConnectionStates() + ") from " + client);
			}
			return null;
		}
		
		// Create new ClientPacket.
		return packetEnum.newPacket();
	}
}
