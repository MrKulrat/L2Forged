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

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.managers.CastleManorManager;
import org.l2jmobius.gameserver.mechanics.siege.manor.Seed;
import org.l2jmobius.gameserver.mechanics.siege.manor.SeedProduction;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet is used to send seed setting information to the client.<br>
 * It provides details regarding {@code SeedProduction} for a specific {@code Seed}.
 * @author l3x
 */
public class ExShowSeedSetting extends ServerPacket
{
	private final int _manorId;
	private final Set<Seed> _seeds;
	private final Map<Integer, SeedProduction> _current = new HashMap<>();
	private final Map<Integer, SeedProduction> _next = new HashMap<>();
	
	/**
	 * Creates a new {@code ExShowSeedSetting} packet for a specific manor.<br>
	 * This constructor retrieves the current and next seed production data.<br>
	 * It uses the provided {@code manorId} to fetch information from {@code CastleManorManager}.
	 * @param manorId The unique identifier of the manor.
	 */
	public ExShowSeedSetting(int manorId)
	{
		final CastleManorManager manor = CastleManorManager.getInstance();
		_manorId = manorId;
		_seeds = manor.getSeedsForCastle(_manorId);
		for (Seed s : _seeds)
		{
			// Current period
			SeedProduction sp = manor.getSeedProduct(manorId, s.getSeedId(), false);
			if (sp != null)
			{
				_current.put(s.getSeedId(), sp);
			}
			
			// Next period
			sp = manor.getSeedProduct(manorId, s.getSeedId(), true);
			if (sp != null)
			{
				_next.put(s.getSeedId(), sp);
			}
		}
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_SHOW_SEED_SETTING.writeId(this, buffer);
		buffer.writeInt(_manorId); // manor id
		buffer.writeInt(_seeds.size()); // size
		for (Seed s : _seeds)
		{
			final int seedId = s.getSeedId();
			buffer.writeInt(seedId); // seed id
			buffer.writeInt(s.getLevel()); // level
			buffer.writeByte(1);
			buffer.writeInt(s.getReward(1)); // reward 1 id
			buffer.writeByte(1);
			buffer.writeInt(s.getReward(2)); // reward 2 id
			buffer.writeInt(s.getSeedLimit()); // next sale limit
			buffer.writeInt(s.getSeedReferencePrice()); // price for castle to produce 1
			buffer.writeInt(s.getSeedMinPrice()); // min seed price
			buffer.writeInt(s.getSeedMaxPrice()); // max seed price
			
			// Current period
			if (_current.containsKey(seedId))
			{
				final SeedProduction sp = _current.get(seedId);
				buffer.writeLong(sp.getStartAmount()); // sales
				buffer.writeLong(sp.getPrice()); // price
			}
			else
			{
				buffer.writeLong(0);
				buffer.writeLong(0);
			}
			
			// Next period
			if (_next.containsKey(seedId))
			{
				final SeedProduction sp = _next.get(seedId);
				buffer.writeLong(sp.getStartAmount()); // sales
				buffer.writeLong(sp.getPrice()); // price
			}
			else
			{
				buffer.writeLong(0);
				buffer.writeLong(0);
			}
		}
		
		_current.clear();
		_next.clear();
	}
}
