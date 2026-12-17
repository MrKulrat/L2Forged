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
package instances.QueenAntLair;

import java.util.List;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExSendUIEvent;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * Manages the logic and events for the {@code QueenAntLair} instance.<br>
 * This class handles script execution for players entering this specific zone.
 * @author Serenitty
 * @URL https://l2central.info/essence/events_and_promos/832.html
 */
public class QueenAntLair extends InstanceScript
{
	// NPCs
	private static final int QUEEN = 18020;
	private static final int ESCORT = 18023;
	private static final int NURSE = 18022;
	private static final int JIO = 34185;
	
	// Skills
	private static final SkillHolder RAIN_OF_STONES_LV_1 = new SkillHolder(48254, 1); // When player in Radius target boss attack.
	private static final SkillHolder HEAL = new SkillHolder(4020, 1);
	
	// Misc
	private static final int TEMPLATE_ID = 217;
	
	/**
	 * Initializes the {@code QueenAntLair} instance script.<br>
	 * Sets the template ID to {@code 217}.<br>
	 * Registers specific NPCs for kill and attack events.
	 */
	public QueenAntLair()
	{
		super(TEMPLATE_ID);
		addKillId(QUEEN, ESCORT, NURSE);
		addAttackId(QUEEN);
	}
	
	/**
	 * Handles specific events for the Queen Ant Lair instance.<br>
	 * It manages player entry requirements, minion spawning, and boss mechanics.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} triggering the event.
	 * @param player The {@code Player} involved in the event.
	 * @return Always returns {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "ENTER":
			{
				if (player.isInParty())
				{
					final Party party = player.getParty();
					final boolean isInCC = party.isInCommandChannel();
					final List<Player> members = (isInCC) ? party.getCommandChannel().getMembers() : party.getMembers();
					for (Player member : members)
					{
						if (!member.isInsideRadius3D(npc, 1000))
						{
							player.sendMessage("Player " + member.getName() + " must go closer to Jio.");
							break;
						}
						
						enterInstance(member, npc, TEMPLATE_ID);
					}
				}
				else if (player.isGM())
				{
					enterInstance(player, npc, TEMPLATE_ID);
					player.sendMessage("SYS: You have entered as GM/Admin to Queen Ant's Lair.");
				}
				else
				{
					if (!player.isInsideRadius3D(npc, 1000))
					{
						player.sendMessage("You must go closer to Jio.");
						break;
					}
					
					enterInstance(player, npc, TEMPLATE_ID);
				}
				break;
			}
			case "SPAWN_MINION":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return null;
				}
				
				if (!world.getParameters().getBoolean("spawnedMinions", false))
				{
					world.getParameters().set("spawnedMinions", true);
					
					final int stage = world.getParameters().getInt("stage", 0);
					world.getParameters().set("stage", stage + 1); // +1= -10% BOSS HP
					
					final Npc queen = world.getNpc(QUEEN);
					final int queenX = queen.getX();
					final int queenY = queen.getY();
					final int queenZ = queen.getZ();
					final int npcId = npc.getInstanceId();
					
					addSpawn(ESCORT, queenX + getRandom(-400, 350), queenY + getRandom(-400, 350), queenZ, 31011, true, 0, true, npcId);
					addSpawn(ESCORT, queenX + getRandom(-400, 350), queenY + getRandom(-400, 350), queenZ, 31011, true, 0, true, npcId);
					addSpawn(ESCORT, queenX + getRandom(-400, 350), queenY + getRandom(-400, 350), queenZ, 31011, true, 0, true, npcId);
					world.setParameter("minion1", addSpawn(NURSE, queenX + getRandom(-400, 350), queenY + getRandom(-400, 350), queenZ, 31011, true, 0, true, npcId));
					world.setParameter("minion2", addSpawn(NURSE, queenX + getRandom(-400, 350), queenY + getRandom(-400, 350), queenZ, 31011, true, 0, true, npcId));
					world.setParameter("minion3", addSpawn(NURSE, queenX + getRandom(-400, 350), queenY + getRandom(-400, 350), queenZ, 31011, true, 0, true, npcId));
					world.setParameter("minion4", addSpawn(NURSE, queenX + getRandom(-400, 350), queenY + getRandom(-400, 350), queenZ, 31011, true, 0, true, npcId));
					world.setParameter("minion5", addSpawn(NURSE, queenX + getRandom(-400, 350), queenY + getRandom(-400, 350), queenZ, 31011, true, 0, true, npcId));
					world.setParameter("minion6", addSpawn(NURSE, queenX + getRandom(-400, 350), queenY + getRandom(-400, 350), queenZ, 31011, true, 0, true, npcId));
					startQuestTimer("SUPPORT_QUEEN", 5000, npc, null);
				}
				break;
			}
			case "SUPPORT_QUEEN":
			{
				final Instance world = npc.getInstanceWorld();
				if (world == null)
				{
					return null;
				}
				
				final Npc nurse1 = world.getParameters().getObject("minion1", Npc.class);
				final Npc nurse2 = world.getParameters().getObject("minion2", Npc.class);
				final Npc nurse3 = world.getParameters().getObject("minion3", Npc.class);
				final Npc nurse4 = world.getParameters().getObject("minion4", Npc.class);
				final Npc nurse5 = world.getParameters().getObject("minion5", Npc.class);
				final Npc nurse6 = world.getParameters().getObject("minion6", Npc.class);
				final Npc queen = world.getNpc(QUEEN);
				final Skill skill = HEAL.getSkill();
				
				if (!nurse1.isDead())
				{
					nurse1.setTarget(queen);
					nurse1.doCast(skill);
				}
				
				if (!nurse2.isDead())
				{
					nurse2.setTarget(queen);
					nurse2.doCast(skill);
				}
				
				if (!nurse3.isDead())
				{
					nurse3.setTarget(queen);
					nurse3.doCast(skill);
				}
				
				if (!nurse4.isDead())
				{
					nurse4.setTarget(queen);
					nurse4.doCast(skill);
				}
				
				if (!nurse5.isDead())
				{
					nurse5.setTarget(queen);
					nurse5.doCast(skill);
				}
				
				if (!nurse6.isDead())
				{
					nurse6.setTarget(queen);
					nurse6.doCast(skill);
				}
				
				startQuestTimer("SUPPORT_QUEEN", 5000, npc, null);
				break;
			}
			case "RAINOF_STONES":
			{
				final Skill rainSkill = RAIN_OF_STONES_LV_1.getSkill();
				if (SkillCaster.checkUseConditions(npc, rainSkill))
				{
					npc.doCast(rainSkill);
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Handles logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks the health of the {@code QUEEN} to trigger specific quest timers.<br>
	 * It manages minion spawning and skill effects based on current HP thresholds.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack comes from a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final Instance world = npc.getInstanceWorld();
		if (world == null)
		{
			return;
		}
		
		if (npc.getId() == QUEEN)
		{
			final double currentHp = npc.getCurrentHp();
			final long maxHp = npc.getMaxHp();
			if ((currentHp < (maxHp * 0.90)) && (currentHp > (maxHp * 0.81)))
			{
				startQuestTimer("RAINOF_STONES", 10000, npc, null);
				
				if (world.getParameters().getInt("stage", 0) == 0)
				{
					startQuestTimer("SPAWN_MINION", 1000, npc, null);
				}
			}
			else if ((currentHp < (maxHp * 0.80)) && (currentHp > (maxHp * 0.71)))
			{
				world.getParameters().set("spawnedMinions", false);
				startQuestTimer("RAINOF_STONES", 8000, npc, null);
				
				if (world.getParameters().getInt("stage", 0) == 1)
				{
					startQuestTimer("SPAWN_MINION", 1000, npc, null);
				}
			}
			else if ((currentHp < (maxHp * 0.70)) && (currentHp > (maxHp * 0.61)))
			{
				world.getParameters().set("spawnedMinions", false);
				startQuestTimer("RAINOF_STONES", 8000, npc, null);
				
				if (world.getParameters().getInt("stage", 0) == 2)
				{
					startQuestTimer("SPAWN_MINION", 1000, npc, null);
				}
			}
			else if ((currentHp < (maxHp * 0.60)) && (currentHp > (maxHp * 0.51)))
			{
				world.getParameters().set("spawnedMinions", false);
				startQuestTimer("RAINOF_STONES", 8000, npc, null);
				
				if (world.getParameters().getInt("stage", 0) == 3)
				{
					startQuestTimer("SPAWN_MINION", 1000, npc, null);
				}
			}
			else if ((currentHp < (maxHp * 0.50)) && (currentHp > (maxHp * 0.41)))
			{
				world.getParameters().set("spawnedMinions", false);
				startQuestTimer("RAINOF_STONES", 7000, npc, null);
				
				if (world.getParameters().getInt("stage", 0) == 4)
				{
					startQuestTimer("SPAWN_MINION", 1000, npc, null);
				}
			}
			else if ((currentHp < (maxHp * 0.40)) && (currentHp > (maxHp * 0.31)))
			{
				world.getParameters().set("spawnedMinions", false);
				startQuestTimer("RAINOF_STONES", 6000, npc, null);
				
				if (world.getParameters().getInt("stage", 0) == 5)
				{
					startQuestTimer("SPAWN_MINION", 1000, npc, null);
				}
			}
			else if ((currentHp < (maxHp * 0.20)) && (currentHp > (maxHp * 0.09)))
			{
				world.getParameters().set("spawnedMinions", false);
				startQuestTimer("RAINOF_STONES", 4000, npc, null);
				
				if (world.getParameters().getInt("stage", 0) == 6)
				{
					startQuestTimer("RAINOF_STONES", 2000, npc, null);
				}
			}
		}
	}
	
	/**
	 * Handles the logic when an {@code Npc} is killed by a {@code Player}.<br>
	 * This method checks if the defeated entity is the queen.<br>
	 * If it is, it cleans up the instance and rewards the player.
	 * @param npc The {@code Npc} that was just killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world == null)
		{
			return;
		}
		
		if (npc.getId() == QUEEN)
		{
			for (Npc spawn : world.getNpcs())
			{
				spawn.deleteMe();
			}
			
			cancelQuestTimer("SPAWN_MINION", npc, player);
			cancelQuestTimer("SUPPORT_QUEEN", npc, player);
			
			addSpawn(JIO, -22130, 182482, -5720, 49151, false, 0, true, player.getInstanceId());
			world.broadcastPacket(new ExShowScreenMessage(NpcStringId.YOU_HAVE_SUCCEEDED_IN_DEFEATING_QUEEN_ANT_RECEIVE_YOUR_REWARD_FROM_JIO, 2, 9000));
			
			for (Player gamer : world.getPlayers())
			{
				gamer.sendPacket(new ExSendUIEvent(gamer, false, false, 0, 0, NpcStringId.TIME_LEFT));
			}
			
			world.finishInstance();
		}
	}
	
	/**
	 * This is the entry point for the {@code QueenAntLair} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new QueenAntLair();
	}
}
