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
package ai.areas.TowerOfInsolence;

import java.util.List;
import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.SpawnData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.npc.ChanceLocation;
import org.l2jmobius.gameserver.entity.actor.instance.Monster;
import org.l2jmobius.gameserver.entity.spawns.NpcSpawnTemplate;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalVisualEffect;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.util.ArrayUtil;

/**
 * Handles the logic for the {@code EnergyOfInsolence} area within the Tower of Insolence.<br>
 * This script manages specific environmental behaviors and NPC interactions for this zone.
 * @author Brutallis
 */
public class EnergyOfInsolence extends Script
{
	private static final int LEVEL_MAX_DIFF = 9;
	private static final int TIME_UNTIL_MOVE = 1800000;
	private static final int ELMOREDEN_LADY = 20977;
	private static final int POWER_ANGEL_AMON = 21081;
	private static final int ENERGY_OF_INSOLENCE_DROP_RATE = 70;
	private static final int ENERGY_OF_INSOLENCE_ITEM_ID = 49685;
	private static final int ENERGY_OF_INSOLENCE_DROP_COUNT = 1;
	private static final int UNIDENTIFIED_STONE_DROP_RATE = 4;
	private static final int UNIDENTIFIED_STONE_ITEM_ID = 49766;
	private static final int[] ENERGY_OF_INSOLENCE_NPC_IDS =
	{
		ELMOREDEN_LADY,
		POWER_ANGEL_AMON
	};
	private static final int[] ENERGY_OF_INSOLENCE_MINIONS =
	{
		20978,
		20979,
		21073,
		21082,
		21083
	};
	private static final int[] UNIDENTIFIED_STONE_NPC_IDS =
	{
		20980,
		20981,
		20982,
		20983,
		20984,
		20985,
		21074,
		21075,
		21076,
		21077,
		21080,
		21980,
		21981
	};
	private static ScheduledFuture<?> _scheduleTaskElmoreden;
	private static ScheduledFuture<?> _scheduleTaskAmon;
	
	/**
	 * Initializes the script with required spawn and kill IDs.<br>
	 * This sets up the necessary identifiers for {@code EnergyOfInsolence}.
	 */
	private EnergyOfInsolence()
	{
		addSpawnId(ENERGY_OF_INSOLENCE_NPC_IDS);
		addKillId(ENERGY_OF_INSOLENCE_NPC_IDS);
		addKillId(UNIDENTIFIED_STONE_NPC_IDS);
		addKillId(ENERGY_OF_INSOLENCE_MINIONS);
	}
	
	/**
	 * Makes the specified {@code Npc} invincible.<br>
	 * This method applies an invincibility visual effect.<br>
	 * It also sets the {@code invul} property to {@code true}.
	 * @param npc The {@code Npc} instance to modify.
	 */
	private void makeInvul(Npc npc)
	{
		npc.getEffectList().startAbnormalVisualEffect(new AbnormalVisualEffect[]
		{
			AbnormalVisualEffect.INVINCIBILITY
		});
		npc.setInvul(true);
	}
	
	/**
	 * Removes the invincibility status from an {@code Npc}.<br>
	 * This method stops the visual effect and sets the {@code invul} property to {@code false}.
	 * @param npc The {@code Npc} instance to modify.
	 */
	private void makeMortal(Npc npc)
	{
		npc.getEffectList().stopAbnormalVisualEffect(new AbnormalVisualEffect[]
		{
			AbnormalVisualEffect.INVINCIBILITY
		});
		npc.setInvul(false);
	}
	
	/**
	 * Configures and triggers a specific dialogue for an {@code Npc}.<br>
	 * The dialogue depends on the NPC ID and whether it is currently spawning.
	 * @param npc The {@code Npc} instance that will speak.
	 * @param spawning A boolean indicating if the NPC is in its spawning state.
	 */
	private void makeTalk(Npc npc, boolean spawning)
	{
		NpcStringId npcStringId = null;
		switch (npc.getId())
		{
			case ELMOREDEN_LADY:
			{
				npcStringId = spawning ? NpcStringId.MY_SERVANTS_CAN_KEEP_ME_SAFE_I_HAVE_NOTHING_TO_FEAR : NpcStringId.CAN_T_DIE_IN_A_PLACE_LIKE_THIS;
				break;
			}
			case POWER_ANGEL_AMON:
			{
				npcStringId = spawning ? NpcStringId.I_WONDER_WHO_IT_IS_THAT_IS_LURKING_ABOUT : NpcStringId.HOW_DARE_YOU_INVADE_OUR_LAND_I_WON_T_LET_IT_PASS;
				break;
			}
		}
		
		npc.broadcastSay(ChatType.NPC_SHOUT, npcStringId);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It checks if the {@code Npc} belongs to specific IDs.<br>
	 * It initializes special behaviors like talking or invulnerability for certain NPCs.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final int npcId = npc.getId();
		if (ArrayUtil.contains(ENERGY_OF_INSOLENCE_NPC_IDS, npcId))
		{
			makeTalk(npc, true);
			switch (npcId)
			{
				case ELMOREDEN_LADY:
				{
					makeInvul(npc);
					_scheduleTaskElmoreden = ThreadPool.schedule(new ScheduleAITask(npc, ELMOREDEN_LADY), TIME_UNTIL_MOVE);
					break;
				}
				case POWER_ANGEL_AMON:
				{
					_scheduleTaskAmon = ThreadPool.schedule(new ScheduleAITask(npc, POWER_ANGEL_AMON), TIME_UNTIL_MOVE);
					break;
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles item drops and special logic for specific NPCs.<br>
	 * It also manages minion behavior for certain monster types.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who killed the NPC.
	 * @param isSummon Whether the NPC was a summoned entity.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final int npcId = npc.getId();
		switch (npcId)
		{
			case 20980:
			case 20981:
			case 20982:
			case 20983:
			case 20984:
			case 20985:
			case 21074:
			case 21075:
			case 21076:
			case 21077:
			case 21080:
			case 21980:
			case 21981:
			{
				if (((killer.getLevel() - npc.getLevel()) <= LEVEL_MAX_DIFF) && (getRandom(100) <= UNIDENTIFIED_STONE_DROP_RATE))
				{
					npc.dropItem(killer, UNIDENTIFIED_STONE_ITEM_ID, ENERGY_OF_INSOLENCE_DROP_COUNT);
				}
				break;
			}
			case ELMOREDEN_LADY:
			case POWER_ANGEL_AMON:
			{
				makeTalk(npc, false);
				if (npcId == ELMOREDEN_LADY)
				{
					_scheduleTaskElmoreden.cancel(true);
					_scheduleTaskElmoreden = ThreadPool.schedule(new ScheduleAITask(null, ELMOREDEN_LADY), TIME_UNTIL_MOVE);
				}
				else
				{
					_scheduleTaskAmon.cancel(true);
					_scheduleTaskAmon = ThreadPool.schedule(new ScheduleAITask(null, POWER_ANGEL_AMON), TIME_UNTIL_MOVE);
				}
				
				if (((killer.getLevel() - npc.getLevel()) <= LEVEL_MAX_DIFF) && (getRandom(100) <= ENERGY_OF_INSOLENCE_DROP_RATE))
				{
					npc.dropItem(killer, ENERGY_OF_INSOLENCE_ITEM_ID, ENERGY_OF_INSOLENCE_DROP_COUNT);
				}
				break;
			}
			case 20978:
			case 20979:
			case 21073:
			case 21082:
			case 21083:
			{
				final Monster leader = npc.asMonster().getLeader();
				if ((leader != null) && (leader.getMinionList().getSpawnedMinions().isEmpty()) && !leader.isDead())
				{
					makeMortal(leader);
				}
				break;
			}
		}
	}
	
	public class ScheduleAITask implements Runnable
	{
		private final Npc _npc;
		private final int _npcId;
		
		public ScheduleAITask(Npc npc, int npcId)
		{
			_npc = npc;
			_npcId = npcId;
		}
		
		@Override
		public void run()
		{
			if (_npc != null)
			{
				_npc.deleteMe();
			}
			
			try
			{
				final Spawn spawn = new Spawn(_npcId);
				final List<NpcSpawnTemplate> spawns = SpawnData.getInstance().getNpcSpawns(npcSpawnTemplate -> npcSpawnTemplate.getId() == _npcId);
				final List<ChanceLocation> locations = spawns.get(0).getLocation();
				final Location location = locations.get(getRandom(locations.size()));
				spawn.setLocation(location);
				spawn.doSpawn();
			}
			catch (Exception e)
			{
			}
		}
	}
	
	/**
	 * This method serves as the entry point for the {@code EnergyOfInsolence} script.<br>
	 * It initializes a new instance of the {@code EnergyOfInsolence} class.
	 * @param args The command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new EnergyOfInsolence();
	}
}
