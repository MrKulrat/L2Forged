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

import java.util.Set;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.managers.CursedWeaponsManager;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is sent to the client to provide a list of cursed weapons.<br>
 * It allows the game client to update its internal data regarding available cursed items.
 * @author -Wooden-
 */
public class ExCursedWeaponList extends ServerPacket
{
	private final Set<Integer> _ids;
	
	/**
	 * Creates a new instance of {@code ExCursedWeaponList}.<br>
	 * This constructor populates the list with IDs from {@code CursedWeaponsManager}.
	 */
	public ExCursedWeaponList()
	{
		_ids = CursedWeaponsManager.getInstance().getCursedWeaponsIds();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_CURSED_WEAPON_LIST.writeId(this, buffer);
		buffer.writeInt(_ids.size());
		_ids.forEach(buffer::writeInt);
	}
}
