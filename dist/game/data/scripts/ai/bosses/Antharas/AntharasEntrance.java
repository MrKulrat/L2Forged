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
package ai.bosses.Antharas;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.serverpackets.OnEventTrigger;

/**
 * Handles the logic for players entering the {@code Antharas} boss area.<br>
 * This script manages the transition and initialization when a player triggers the entrance.
 * @author Mobius
 */
public class AntharasEntrance extends Script
{
	// Zone
	private static final ZoneType ANTHARAS_ENTRANCE_ZONE = ZoneManager.getInstance().getZoneByName("giran_2321_001");
	
	// Other
	private static final int ANTHARAS_ENTRANCE_EMITTER_ID = 23210002;
	
	/**
	 * Private constructor for the {@code AntharasEntrance} class.<br>
	 * It initializes the script by registering the zone ID.
	 */
	private AntharasEntrance()
	{
		addEnterZoneId(ANTHARAS_ENTRANCE_ZONE.getId());
	}
	
	/**
	 * This method is called when a {@code Creature} enters a specific zone.<br>
	 * It checks if the creature is a player.<br>
	 * If it is a player, it sends an event trigger packet for the entrance emitter.
	 * @param creature The {@code Creature} that entered the zone.
	 * @param zone The {@code ZoneType} of the area entered.
	 */
	@Override
	public void onEnterZone(Creature creature, ZoneType zone)
	{
		if (creature.isPlayer())
		{
			creature.sendPacket(new OnEventTrigger(ANTHARAS_ENTRANCE_EMITTER_ID, true));
		}
	}
	
	/**
	 * This is the main entry point for the {@code AntharasEntrance} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new AntharasEntrance();
	}
}
