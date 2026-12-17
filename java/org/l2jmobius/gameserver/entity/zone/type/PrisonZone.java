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
package org.l2jmobius.gameserver.entity.zone.type;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.entity.zone.ZoneType;
import org.l2jmobius.gameserver.mechanics.prison.PrisonManager;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;

/**
 * Represents a zone type that does not contain any prisons.<br>
 * This class is used to define areas where the {@code PrisonManager} should not apply prison mechanics.
 * @author Liamxroy
 */
public class PrisonZone extends ZoneType
{
	private static List<SkillHolder> effectsList = new ArrayList<>();
	private static Location entranceLoc;
	
	/**
	 * Creates a new instance of a {@code PrisonZone}.<br>
	 * This constructor initializes the zone with a specific identifier.
	 * @param id The unique identification number for this zone.
	 */
	public PrisonZone(int id)
	{
		super(id);
	}
	
	/**
	 * Sets a specific configuration parameter for the {@code PrisonZone}.<br>
	 * This method handles special keys like {@code skillIdLvl} and {@code defaultSpawnLoc}.<br>
	 * If the key is unknown, it calls the superclass method.
	 * @param name The name of the parameter to set.
	 * @param value The string value associated with the parameter.
	 */
	@Override
	public void setParameter(String name, String value)
	{
		switch (name)
		{
			case "skillIdLvl":
			{
				effectsList = new ArrayList<>();
				if (!value.isEmpty())
				{
					for (String skill : value.split(";"))
					{
						effectsList.add(new SkillHolder(Integer.parseInt(skill.split(",")[0]), Integer.parseInt(skill.split(",")[1])));
					}
				}
				break;
			}
			case "defaultSpawnLoc":
			{
				entranceLoc = null;
				if (!value.isEmpty())
				{
					entranceLoc = new Location(Integer.parseInt(value.split(",")[0]), Integer.parseInt(value.split(",")[1]), Integer.parseInt(value.split(",")[2]));
				}
				break;
			}
			default:
			{
				super.setParameter(name, value);
				break;
			}
		}
	}
	
	/**
	 * This method is called when a {@code Creature} enters the zone.<br>
	 * It updates zone flags for players and handles prisoner logic.<br>
	 * If the player is not a prisoner, they are teleported to a release location.
	 * @param creature The {@code Creature} entering the zone.
	 */
	@Override
	protected void onEnter(Creature creature)
	{
		if (creature.isPlayer())
		{
			creature.setInsideZone(ZoneId.PRISON, true);
			creature.setInsideZone(ZoneId.NO_BOOKMARK, true);
			creature.setInsideZone(ZoneId.NO_SUMMON_FRIEND, true);
			
			final Player player = creature.asPlayer();
			if (player.isPrisoner())
			{
				player.getPrisonerInfo().startSentenceTimer(player);
				applyEffects(player);
				
				World.broadcastToAllOnlinePlayersOnScreen(player.getName() + ", Underground Labyrinth is available.");
				World.broadcastToAllOnlinePlayers(new PlaySound("systemmsg_eu.17"));
			}
			else
			{
				player.teleToLocation(PrisonManager.getReleaseLoc(1));
			}
		}
	}
	
	/**
	 * This method is called when a {@code Creature} leaves the zone.<br>
	 * It resets specific zone flags for players.<br>
	 * It also handles prisoner status and teleports them if necessary.
	 * @param creature The {@code Creature} that is leaving the zone.
	 */
	@Override
	protected void onExit(Creature creature)
	{
		if (creature.isPlayer())
		{
			creature.setInsideZone(ZoneId.PRISON, false);
			creature.setInsideZone(ZoneId.NO_BOOKMARK, false);
			creature.setInsideZone(ZoneId.NO_SUMMON_FRIEND, false);
			
			final Player player = creature.asPlayer();
			if (player.isPrisoner())
			{
				player.getPrisonerInfo().stopSentenceTimer();
				if (player.isOnline())
				{
					if (entranceLoc != null)
					{
						player.teleToLocation(entranceLoc);
					}
					else
					{
						player.teleToLocation(-77371, -46372, -11499); // Underground Labyrinth
					}
				}
			}
			
			stopEffects(player);
		}
	}
	
	/**
	 * Applies all active skills from the {@code effectsList} to the specified player.<br>
	 * This method checks if any effects exist before iterating through them.<br>
	 * Each skill is activated on the target {@code Player}.
	 * @param player The {@code Player} who will receive the effects.
	 */
	private void applyEffects(Player player)
	{
		if (!effectsList.isEmpty())
		{
			for (SkillHolder skillH : effectsList)
			{
				skillH.getSkill().activateSkill(player, player);
			}
		}
	}
	
	/**
	 * Removes all active skills from a player.<br>
	 * This method iterates through the {@code effectsList}.<br>
	 * It calls {@code stopSkillEffects} for each skill found.
	 * @param player The {@code Player} whose effects need to be stopped.
	 */
	private void stopEffects(Player player)
	{
		if (!effectsList.isEmpty())
		{
			for (SkillHolder skillH : effectsList)
			{
				player.stopSkillEffects(null, skillH.getSkillId());
			}
		}
	}
}
