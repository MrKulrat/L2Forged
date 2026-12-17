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
package org.l2jmobius.gameserver.network.serverpackets.olympiad;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.mechanics.olympiad.AbstractOlympiadGame;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameClassed;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameManager;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameNonClassed;
import org.l2jmobius.gameserver.mechanics.olympiad.OlympiadGameTask;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet is used to send a list of active olympiad matches to the client.<br>
 * It contains information about various {@code OlympiadGame} instances currently running on the server.
 * @author mrTJO
 */
public class ExOlympiadMatchList extends ServerPacket
{
	private final List<OlympiadGameTask> _tasks = new ArrayList<>();
	
	/**
	 * Initializes a new {@code ExOlympiadMatchList} packet.<br>
	 * This constructor populates the list with active olympiad tasks.<br>
	 * It only includes games that have started and are not yet finished.
	 */
	public ExOlympiadMatchList()
	{
		OlympiadGameTask task;
		for (int i = 0; i < OlympiadGameManager.getInstance().getNumberOfStadiums(); i++)
		{
			task = OlympiadGameManager.getInstance().getOlympiadTask(i);
			if (task != null)
			{
				if (!task.isGameStarted() || task.isBattleFinished())
				{
					continue; // initial or finished state not shown
				}
				
				_tasks.add(task);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_GFX_OLYMPIAD.writeId(this, buffer);
		
		buffer.writeInt(0); // Type 0 = Match List, 1 = Match Result
		
		buffer.writeInt(_tasks.size());
		buffer.writeInt(0);
		
		for (OlympiadGameTask task : _tasks)
		{
			final AbstractOlympiadGame game = task.getGame();
			if (game != null)
			{
				buffer.writeInt(game.getStadiumId()); // Stadium Id (Arena 1 = 0)
				
				if (game instanceof OlympiadGameNonClassed)
				{
					buffer.writeInt(1);
				}
				else if (game instanceof OlympiadGameClassed)
				{
					buffer.writeInt(2);
				}
				else
				{
					buffer.writeInt(0);
				}
				
				buffer.writeInt(task.isRunning() ? 2 : 1); // (1 = Standby, 2 = Playing)
				
				final String[] names = game.getPlayerNames();
				buffer.writeString(names[0]); // Player 1 Name
				buffer.writeString(names[1]); // Player 2 Name
			}
		}
	}
}
