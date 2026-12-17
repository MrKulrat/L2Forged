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
package ai.areas.DwellingOfSpiritsResidence;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * Defines the AI behavior and logic for the {@code ResidenceOfKingProcella} area.<br>
 * This script handles specific interactions and NPC behaviors within this instance zone.
 * @author RobikBobik, Mobius
 */
public class ResidenceOfKingProcella extends Script
{
	// NPCs
	private static final int PROCELLA = 29107;
	private static final int PROCELLA_GUARDIAN_1 = 29112;
	private static final int PROCELLA_GUARDIAN_2 = 29113;
	private static final int PROCELLA_GUARDIAN_3 = 29114;
	private static final int PROCELLA_STORM = 29115;
	
	// Skills
	private static final SkillHolder HURRICANE_SUMMON = new SkillHolder(50042, 1);
	private static final int HURRICANE_BOLT = 50043;
	private static final SkillHolder HURRICANE_BOLT_LV_1 = new SkillHolder(50043, 1);
	
	// Misc
	private static final int STORM_MAX_COUNT = 16;
	
	/**
	 * Initializes the {@code ResidenceOfKingProcella} script.<br>
	 * This constructor registers specific NPC IDs for spawning and killing.<br>
	 * It sets up the required entities for the area.
	 */
	public ResidenceOfKingProcella()
	{
		addKillId(PROCELLA, PROCELLA_GUARDIAN_1, PROCELLA_GUARDIAN_2, PROCELLA_GUARDIAN_3);
		addSpawnId(PROCELLA);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes quest timers and sets the initial storm count.<br>
	 * The logic only executes if the world instance is not {@code null}.
	 * @param npc The {@code Npc} that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			startQuestTimer("SPAWN_MINION", 300000 + getRandom(-15000, 15000), npc, null);
			startQuestTimer("SPAWN_STORM", 5000, npc, null);
			world.setParameter("stormCount", 0);
		}
	}
	
	/**
	 * Handles specific script events for the Residence of King Procella.<br>
	 * This method manages minion spawning, storm mechanics, and NPC behavior logic.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance associated with the action.
	 * @return Always returns {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "SPAWN_MINION":
			{
				final Instance world = npc.getInstanceWorld();
				if ((world != null) && (npc.getId() == PROCELLA))
				{
					final int npcId = npc.getInstanceId();
					world.setParameter("minion1", addSpawn(PROCELLA_GUARDIAN_1, 212663, 179421, -15486, 31011, true, 0, true, npcId));
					world.setParameter("minion2", addSpawn(PROCELLA_GUARDIAN_2, 213258, 179822, -15486, 12001, true, 0, true, npcId));
					world.setParameter("minion3", addSpawn(PROCELLA_GUARDIAN_3, 212558, 179974, -15486, 12311, true, 0, true, npcId));
					startQuestTimer("HIDE_PROCELLA", 1000, world.getNpc(PROCELLA), null);
				}
				break;
			}
			case "SPAWN_STORM":
			{
				final Instance world = npc.getInstanceWorld();
				if ((world != null) && (world.getParameters().getInt("stormCount", 0) < STORM_MAX_COUNT))
				{
					final Npc procellaNpc = world.getNpc(PROCELLA);
					procellaNpc.doCast(HURRICANE_SUMMON.getSkill());
					final Npc procellaStorm = addSpawn(PROCELLA_STORM, procellaNpc.getX() + getRandom(-500, 500), procellaNpc.getY() + getRandom(-500, 500), procellaNpc.getZ(), 31011, true, 0, true, npc.getInstanceId());
					procellaStorm.setRandomWalking(true);
					world.getParameters().increaseInt("stormCount", 1);
					startQuestTimer("SPAWN_STORM", 60000, procellaNpc, null);
					startQuestTimer("CHECK_CHAR_INSIDE_RADIUS_NPC", 100, procellaStorm, player);
				}
				break;
			}
			case "HIDE_PROCELLA":
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					final Npc procellaNpc = world.getNpc(PROCELLA);
					if (procellaNpc.isInvisible())
					{
						procellaNpc.setInvisible(false);
					}
					else
					{
						procellaNpc.setInvisible(true);
						startQuestTimer("SPAWN_MINION", 300000 + getRandom(-15000, 15000), procellaNpc, player);
					}
				}
				break;
			}
			case "CHECK_CHAR_INSIDE_RADIUS_NPC":
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					final Player plr = world.getPlayers().stream().findAny().orElse(null);
					if ((plr != null) && (plr.isInsideRadius3D(npc, 100)))
					{
						npc.abortAttack();
						npc.abortCast();
						npc.setTarget(plr);
						
						if (plr.getKnownSkill(HURRICANE_BOLT) != null)
						{
							if (plr.getAffectedSkillLevel(HURRICANE_BOLT) == 1)
							{
								npc.abortCast();
								startQuestTimer("CHECK_CHAR_INSIDE_RADIUS_NPC", 100, npc, player);
							}
							else
							{
								if (SkillCaster.checkUseConditions(npc, HURRICANE_BOLT_LV_1.getSkill()))
								{
									npc.doCast(HURRICANE_BOLT_LV_1.getSkill());
								}
							}
						}
						
						startQuestTimer("CHECK_CHAR_INSIDE_RADIUS_NPC", 100, npc, player);
					}
					else
					{
						startQuestTimer("CHECK_CHAR_INSIDE_RADIUS_NPC", 100, npc, player);
					}
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method manages quest timers and spawn conditions based on the specific NPC.
	 * @param npc The {@code Npc} that was defeated.
	 * @param player The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the killed entity was a summoned unit.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world == null)
		{
			return;
		}
		
		if (npc.getId() == PROCELLA)
		{
			cancelQuestTimer("SPAWN_MINION", npc, player);
			cancelQuestTimer("SPAWN_STORM", npc, player);
			cancelQuestTimer("CHECK_CHAR_INSIDE_RADIUS_NPC", npc, player);
		}
		else if ((world.getParameters().getObject("minion1", Npc.class).isDead()) && (world.getParameters().getObject("minion2", Npc.class).isDead()) && (world.getParameters().getObject("minion3", Npc.class).isDead()))
		{
			startQuestTimer("HIDE_PROCELLA", 1000, world.getNpc(PROCELLA), null);
		}
	}
	
	/**
	 * This is the entry point for the {@code ResidenceOfKingProcella} class.<br>
	 * It initializes a new instance of the script to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new ResidenceOfKingProcella();
	}
}
