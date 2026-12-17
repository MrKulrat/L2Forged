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

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalVisualEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.enums.ChatType;

/**
 * Defines the AI behavior and logic for the {@code ResidenceOfKingPetram} area.<br>
 * This script handles specific interactions and NPC behaviors within this location.
 */
public class ResidenceOfKingPetram extends Script
{
	// NPCs
	private static final int PETRAM = 29108;
	private static final int PETRAM_PIECE = 29116;
	private static final int PETRAM_FRAGMENT = 29117;
	
	// Skills
	private static final SkillHolder EARTH_ENERGY = new SkillHolder(50066, 1);
	private static final SkillHolder EARTH_FURY = new SkillHolder(50059, 1);
	private static final SkillHolder TEST = new SkillHolder(5712, 1);
	
	/**
	 * Initializes the {@code ResidenceOfKingPetram} script.<br>
	 * This constructor registers specific IDs for attacks and kills.<br>
	 * It sets up the behavior for {@code PETRAM}, {@code PETRAM_PIECE}, and {@code PETRAM_FRAGMENT}.
	 */
	public ResidenceOfKingPetram()
	{
		addKillId(PETRAM_PIECE, PETRAM_FRAGMENT);
		addAttackId(PETRAM);
	}
	
	/**
	 * Handles specific script events for the residence area.<br>
	 * This method processes logic for spawning minions, supporting NPCs, and removing invulnerability.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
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
				if (world != null)
				{
					final Npc petram = world.getNpc(PETRAM);
					petram.doCast(EARTH_ENERGY.getSkill());
					
					petram.setInvul(true);
					petram.getEffectList().startAbnormalVisualEffect(AbnormalVisualEffect.EARTH_KING_BARRIER2_AVE);
					petram.updateAbnormalVisualEffects();
					petram.broadcastSay(ChatType.NPC_SHOUT, "HaHa, fighters lets kill them. Now Im invul!!!");
					
					final int stage = getHigherStage(world);
					for (int minionIndex = 0; minionIndex < StageData.getMinionsStageData(stage).length; minionIndex++)
					{
						final MinionData minionData = StageData.getMinionsStageData(stage)[minionIndex];
						final Location minionLocation = minionData.getMinionLocation();
						world.setParameter("minion" + minionIndex, addSpawn(npc, minionData.getMinionId(), minionLocation.getX(), minionLocation.getY(), minionLocation.getZ(), minionLocation.getHeading(), false, -1, true, npc.getInstanceId()));
					}
					
					startQuestTimer("SUPPORT_PETRAM", 200, npc, null);
				}
				break;
			}
			case "SUPPORT_PETRAM":
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					final Npc petram = world.getNpc(PETRAM);
					if ((petram != null) && !petram.isDead())
					{
						final int stage = getHigherStage(world);
						for (int minionIndex = 0; minionIndex < StageData.getMinionsStageData(stage).length; minionIndex++)
						{
							world.getParameters().getObject("minion" + minionIndex, Npc.class).setTarget(petram);
							world.getParameters().getObject("minion" + minionIndex, Npc.class).doCast(TEST.getSkill());
						}
						
						startQuestTimer("SUPPORT_PETRAM", 10100, npc, null);
					}
				}
				break;
			}
			case "REMOVE_INVUL":
			{
				if (npc != null)
				{
					final Instance world = npc.getInstanceWorld();
					if (world != null)
					{
						final Npc petram = world.getNpc(PETRAM);
						if (petram != null)
						{
							petram.doCast(EARTH_FURY.getSkill());
							petram.setInvul(false);
							petram.getEffectList().stopAbnormalVisualEffect(AbnormalVisualEffect.EARTH_KING_BARRIER2_AVE);
							petram.updateAbnormalVisualEffects();
							petram.broadcastSay(ChatType.NPC_SHOUT, "Nooooo... Nooooo...");
						}
						
						for (int i = 0; i < 12; i++)
						{
							final Npc minion = world.getParameters().getObject("minion" + i, Npc.class);
							if (minion != null)
							{
								minion.deleteMe();
							}
						}
					}
				}
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * Determines the highest active stage for the current instance.<br>
	 * It checks all possible stages in descending order.<br>
	 * Returns the index of the first true stage found.
	 * @param world The {@code Instance} object containing the current parameters.
	 * @return The integer value representing the highest active stage.
	 */
	private int getHigherStage(Instance world)
	{
		for (int stage = StageData.getMinionsStageData().size() - 1; stage >= 0; stage--)
		{
			if (world.getParameters().getBoolean("stage" + stage, false))
			{
				return stage;
			}
		}
		
		return 0;
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method checks if the {@code Npc} health triggers a new stage.<br>
	 * It updates world parameters and starts timers to spawn minions.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Indicates if the attack comes from a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final Instance world = npc.getInstanceWorld();
		synchronized (this)
		{
			for (int stage = 0; stage < StageData.getMinionsStageData().size(); stage++)
			{
				if ((npc.getCurrentHpPercent() < StageData.getHpPercents()[stage]) && !world.getParameters().getBoolean("stage" + stage, false))
				{
					world.setParameter("stage" + stage, true);
					startQuestTimer("SPAWN_MINION", 100, npc, null);
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It checks the current stage and the number of remaining minions.<br>
	 * If specific conditions are met, it starts a quest timer to remove invulnerability.
	 * @param npc The {@code Npc} that was killed.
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
		
		final int stage = getHigherStage(world);
		int aliveMinionsCount = 0;
		for (int minionIndex = 0; minionIndex < StageData.getMinionsStageData(stage).length; minionIndex++)
		{
			final Npc minion = world.getParameters().getObject("minion" + minionIndex, Npc.class);
			if ((minion != null) && !minion.isDead())
			{
				aliveMinionsCount++;
			}
		}
		
		boolean breakInvul = false;
		switch (stage)
		{
			case 0:
			{
				if (aliveMinionsCount == 0)
				{
					breakInvul = true;
				}
				break;
			}
			case 1:
			{
				if (aliveMinionsCount <= 4)
				{
					breakInvul = true;
				}
				break;
			}
			case 2:
			{
				if (aliveMinionsCount <= 6)
				{
					breakInvul = true;
				}
				break;
			}
		}
		
		if (breakInvul)
		{
			startQuestTimer("REMOVE_INVUL", 500, world.getNpc(PETRAM), null);
		}
	}
	
	private static class StageData
	{
		private static final int[] _hpPercents =
		{
			75,
			50,
			10
		};
		private static final Map<Integer, MinionData[]> _minionsStageData = new HashMap<>();
		static
		{
			// Stage 1
			_minionsStageData.put(0, new MinionData[]
			{
				new MinionData(PETRAM_FRAGMENT, new Location(221543, 191530, -15486, 1131)),
				new MinionData(PETRAM_FRAGMENT, new Location(222069, 192019, -15486, 49364)),
				new MinionData(PETRAM_FRAGMENT, new Location(222595, 191479, -15486, 34013)),
				new MinionData(PETRAM_FRAGMENT, new Location(222077, 191017, -15486, 16383))
			});
			
			// Stage 2
			_minionsStageData.put(1, new MinionData[]
			{
				new MinionData(PETRAM_FRAGMENT, new Location(221069, 191544, -15486, 2280)),
				new MinionData(PETRAM_FRAGMENT, new Location(221366, 192223, -15486, 56731)),
				new MinionData(PETRAM_FRAGMENT, new Location(222067, 192508, -15486, 50632)),
				new MinionData(PETRAM_FRAGMENT, new Location(222765, 192216, -15486, 39607)),
				new MinionData(PETRAM_FRAGMENT, new Location(223057, 191472, -15486, 33154)),
				new MinionData(PETRAM_FRAGMENT, new Location(222773, 190814, -15486, 25376)),
				new MinionData(PETRAM_FRAGMENT, new Location(222063, 190516, -15486, 16383)),
				new MinionData(PETRAM_FRAGMENT, new Location(221342, 190800, -15486, 10837))
			});
			// Stage 3
			_minionsStageData.put(2, new MinionData[]
			{
				new MinionData(PETRAM_PIECE, new Location(221543, 191530, -15486, 1131)),
				new MinionData(PETRAM_PIECE, new Location(222069, 192019, -15486, 49364)),
				new MinionData(PETRAM_PIECE, new Location(222595, 191479, -15486, 34013)),
				new MinionData(PETRAM_PIECE, new Location(222077, 191017, -15486, 16383)),
				new MinionData(PETRAM_PIECE, new Location(221069, 191544, -15486, 2280)),
				new MinionData(PETRAM_PIECE, new Location(221366, 192223, -15486, 56731)),
				new MinionData(PETRAM_PIECE, new Location(222067, 192508, -15486, 50632)),
				new MinionData(PETRAM_PIECE, new Location(222765, 192216, -15486, 39607)),
				new MinionData(PETRAM_PIECE, new Location(223057, 191472, -15486, 33154)),
				new MinionData(PETRAM_PIECE, new Location(222773, 190814, -15486, 25376)),
				new MinionData(PETRAM_PIECE, new Location(222063, 190516, -15486, 16383)),
				new MinionData(PETRAM_PIECE, new Location(221342, 190800, -15486, 10837))
			});
		}
		
		public static int[] getHpPercents()
		{
			return _hpPercents;
		}
		
		public static Map<Integer, MinionData[]> getMinionsStageData()
		{
			return _minionsStageData;
		}
		
		public static MinionData[] getMinionsStageData(int stage)
		{
			return _minionsStageData.get(stage);
		}
	}
	
	private static class MinionData
	{
		final int _minionId;
		final Location _minionLocation;
		
		private MinionData(int minionId, Location minionLocation)
		{
			_minionId = minionId;
			_minionLocation = minionLocation;
		}
		
		public int getMinionId()
		{
			return _minionId;
		}
		
		public Location getMinionLocation()
		{
			return _minionLocation;
		}
	}
	
	/**
	 * This method serves as the entry point for the application.<br>
	 * It initializes a new instance of {@code ResidenceOfKingPetram}.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new ResidenceOfKingPetram();
	}
}
