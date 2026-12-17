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

import java.util.Calendar;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.MountType;
import org.l2jmobius.gameserver.entity.actor.instance.GrandBoss;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.zone.type.NoRestartZone;
import org.l2jmobius.gameserver.geoengine.GeoEngine;
import org.l2jmobius.gameserver.managers.GlobalVariablesManager;
import org.l2jmobius.gameserver.managers.GrandBossManager;
import org.l2jmobius.gameserver.managers.ZoneManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.Earthquake;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.PlaySound;
import org.l2jmobius.gameserver.util.LocationUtil;
import org.l2jmobius.gameserver.util.MathUtil;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class manages the AI behavior for the boss {@code Antharas}.<br>
 * It handles state transitions, cinematic sequences, and minion management.<br>
 * The script also controls advanced skill rotations and scripted movement phases.
 * @URL https://l2central.info/essence/articles/835.html?lang=en
 */
public class Antharas extends Script
{
	protected static final int[][] STAGES_NPCS =
	{
		// Stage 1
		{
			29151, // Antharas
			29148, // Tarask Dragon
		},
		// Stage 2
		{
			29152, // Antharas
			29149, // Tarask Dragon
		},
		// Stage 3
		{
			29153, // Antharas
			29150, // Tarask Dragon
		},
	};
	
	// NPCs
	private static final int ANTHARAS_CLIENT_ID = 29068;
	private static final int ANTHARAS_EGG_ID = 18654;
	private static final int ANTHARAS_EGG_COUNT = 8;
	
	// Skill
	private static final SkillHolder ANTH_JUMP = new SkillHolder(4106, 1); // Antharas Stun
	private static final SkillHolder ANTH_TAIL = new SkillHolder(4107, 1); // Antharas Stun
	private static final SkillHolder ANTH_FEAR = new SkillHolder(4108, 1); // Antharas Terror
	private static final SkillHolder ANTH_DEBUFF = new SkillHolder(4109, 1); // Curse of Antharas
	private static final SkillHolder ANTH_MOUTH = new SkillHolder(4110, 2); // Breath Attack
	private static final SkillHolder ANTH_BREATH = new SkillHolder(4111, 1); // Antharas Fossilization
	private static final SkillHolder ANTH_NORM_ATTACK = new SkillHolder(4112, 1); // Ordinary Attack
	private static final SkillHolder ANTH_NORM_ATTACK_EX = new SkillHolder(4113, 1); // Animal doing ordinary attack
	private static final SkillHolder ANTH_REGEN_1 = new SkillHolder(4125, 1); // Antharas Regeneration
	private static final SkillHolder ANTH_REGEN_2 = new SkillHolder(4239, 1); // Antharas Regeneration
	private static final SkillHolder ANTH_REGEN_3 = new SkillHolder(4240, 1); // Antharas Regeneration
	private static final SkillHolder ANTH_REGEN_4 = new SkillHolder(4241, 1); // Antharas Regeneration
	private static final SkillHolder ANTH_ANTI_STRIDER = new SkillHolder(4258, 1); // Hinder Strider
	private static final SkillHolder ANTH_FEAR_SHORT = new SkillHolder(5092, 1); // Antharas Terror
	private static final SkillHolder ANTH_METEOR = new SkillHolder(5093, 1); // Antharas Meteor
	// Zone
	private static final NoRestartZone ZONE = ZoneManager.getInstance().getZoneById(70050, NoRestartZone.class); // Antharas Nest zone
	// Status
	private static final int ALIVE = 0;
	private static final int DEAD = 1;
	private static final String ANTHARAS_STAGE = "ANTHARAS_STAGE";
	private static final String ANTHARAS_PREVIOUS_STAGE = "ANTHARAS_PREVIOUS_STAGE";
	
	// Herphah
	private static final int HERPHAH = 34241;
	private static final Location OUTSIDE_HERPHAH_LOC = new Location(125675, 116869, -3888);
	private static final Location GIRAN_LOC = new Location(83386, 148014, -3400);
	private static final Location ANTHARAS_LOC = new Location(125787, 126452, -3952, 48000);
	private static final int RESPAWN_DAY = Calendar.SUNDAY;
	private static final int RESPAWN_HOUR = 20;
	private static final int RESPAWN_MINUTE = 0;
	private static final long FIGHT_DURATION = 3600000; // 1 hour
	
	// Runtime
	private static final Set<Integer> UNCLAIMED_REWARDS = ConcurrentHashMap.newKeySet();
	private static GrandBoss _antharas = null;
	private static Player _attacker1 = null;
	private static Player _attacker2 = null;
	private static Player _attacker3 = null;
	private static int _attackerHate1 = 0;
	private static int _attackerHate2 = 0;
	private static int _attackerHate3 = 0;
	private static Npc[] _eggs = new Npc[ANTHARAS_EGG_COUNT];
	private static AtomicInteger _claimedRewardsCount = new AtomicInteger();
	private static int _rewardsStage = -1;
	
	/**
	 * Initializes the {@code Antharas} boss logic.<br>
	 * Registers all necessary NPC IDs and event handlers.<br>
	 * Sets up the initial state of the boss based on its current status.
	 */
	private Antharas()
	{
		for (int[] stagesNpcs : STAGES_NPCS)
		{
			addSpawnId(stagesNpcs[0], stagesNpcs[1]);
			addSpellFinishedId(stagesNpcs[0]);
			addAttackId(stagesNpcs[0]);
			addKillId(stagesNpcs[0]);
		}
		
		addKillId(ANTHARAS_EGG_ID);
		addFirstTalkId(HERPHAH);
		addTalkId(HERPHAH);
		addSpawnId(HERPHAH);
		
		final StatSet info = GrandBossManager.getInstance().getStatSet(ANTHARAS_CLIENT_ID);
		final long respawnTime = info.getLong("respawn_time");
		
		switch (getStatus())
		{
			case ALIVE:
			{
				if (calcMillisToAntharasEnd() <= 0)
				{
					setStatus(DEAD);
					scheduleNextRespawn();
				}
				else
				{
					final int antharasStage = getAntharasStage();
					_antharas = (GrandBoss) addSpawn(STAGES_NPCS[antharasStage - 1][0], ANTHARAS_LOC, false, 0);
					if (getAntharasPreviousSpawnStage() == antharasStage)
					{
						_antharas.setCurrentHpMp(info.getDouble("currentHP"), info.getDouble("currentMP"));
					}
					else
					{
						_antharas.setCurrentHpMp(_antharas.getMaxHp(), _antharas.getMaxMp());
					}
					
					addBoss(ANTHARAS_CLIENT_ID, _antharas);
					setAntharasPreviousSpawnStage(antharasStage);
					notifyEvent("SPAWN_MINION", _antharas, null);
					startQuestTimer("SYNCHRONIZE_EGG_POSITION", 300, _antharas, null);
					startQuestTimer("DESPAWN_ANTHARAS", calcMillisToAntharasEnd(), _antharas, null);
				}
				break;
			}
			case DEAD:
			{
				final long remain = respawnTime - System.currentTimeMillis();
				if (remain > 0)
				{
					startQuestTimer("CLEAR_STATUS", remain, null, null);
				}
				else
				{
					if (calcMillisToAntharasEnd() <= 0)
					{
						setStatus(DEAD);
						scheduleNextRespawn();
					}
					else
					{
						setStatus(ALIVE);
						final int antharasStage = getAntharasStage();
						_antharas = (GrandBoss) addSpawn(STAGES_NPCS[antharasStage - 1][0], ANTHARAS_LOC, false, 0);
						addBoss(ANTHARAS_CLIENT_ID, _antharas);
						setAntharasPreviousSpawnStage(antharasStage);
						notifyEvent("SPAWN_MINION", _antharas, null);
						startQuestTimer("SYNCHRONIZE_EGG_POSITION", 300, _antharas, null);
						startQuestTimer("DESPAWN_ANTHARAS", calcMillisToAntharasEnd(), _antharas, null);
					}
				}
				break;
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code Antharas} class.<br>
	 * It initializes a new instance of the boss entity.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new Antharas();
	}
	
	/**
	 * Handles various game events for the Antharas boss encounter.<br>
	 * This method processes logic such as entering/exiting the nest, camera sequences, and combat mechanics.<br>
	 * It manages player teleportation, quest timers, and NPC behaviors based on the provided event type.
	 * @param event The name of the event to be processed.
	 * @param npc The {@code Npc} instance associated with the boss or encounter.
	 * @param player The {@code Player} who triggered the event.
	 * @return A {@code String} representing the HTML text for UI display, or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ((npc == null) || isAntharasId(npc.getId()))
		{
			switch (event)
			{
				case "SET_REGEN":
				{
					if (npc != null)
					{
						if (npc.getCurrentHp() < (npc.getMaxHp() * 0.25))
						{
							if (!npc.isAffectedBySkill(ANTH_REGEN_4.getSkillId()))
							{
								npc.getAI().setIntentionCast(ANTH_REGEN_4.getSkill(), npc);
							}
						}
						else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.5))
						{
							if (!npc.isAffectedBySkill(ANTH_REGEN_3.getSkillId()))
							{
								npc.getAI().setIntentionCast(ANTH_REGEN_3.getSkill(), npc);
							}
						}
						else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.75))
						{
							if (!npc.isAffectedBySkill(ANTH_REGEN_2.getSkillId()))
							{
								npc.getAI().setIntentionCast(ANTH_REGEN_2.getSkill(), npc);
							}
						}
						else if (!npc.isAffectedBySkill(ANTH_REGEN_1.getSkillId()))
						{
							npc.getAI().setIntentionCast(ANTH_REGEN_1.getSkill(), npc);
						}
						
						startQuestTimer("SET_REGEN", 60000, npc, null);
					}
					break;
				}
				case "SPAWN_MINION":
				{
					if ((_antharas == null) || _antharas.isDead())
					{
						break;
					}
					
					_antharas.setInvul(true);
					for (int i = 1; i <= ANTHARAS_EGG_COUNT; i++)
					{
						if ((_eggs[i - 1] == null) || _eggs[i - 1].isDead())
						{
							Location eggLoc = calcEggPosition(i);
							if (eggLoc == null)
							{
								eggLoc = _antharas.getLocation();
							}
							
							final Npc egg = addSpawn(ANTHARAS_EGG_ID, eggLoc, false, calcMillisToAntharasEnd());
							egg.disableCoreAI(true);
							egg.setImmobilized(true);
							_eggs[i - 1] = egg;
						}
					}
					
					startQuestTimer("SPAWN_MINION", 900000, npc, null);
					break;
				}
				case "SYNCHRONIZE_EGG_POSITION":
				{
					// _antharas.teleToLocation(loc.getX(), loc.getY(), loc.getZ() + 250);
					for (int i = 1; i <= ANTHARAS_EGG_COUNT; i++)
					{
						final Npc egg = _eggs[i - 1];
						if ((egg != null) && !egg.isDead())
						{
							Location newLoc = calcEggPosition(i);
							if (newLoc == null)
							{
								continue;
							}
							
							if ((LocationUtil.calculateDistance(newLoc, egg, true, false) > 100) && !egg.isMoving())
							{
								egg.stopMove(null);
								newLoc = GeoEngine.getInstance().getValidLocation(egg.getX(), egg.getY(), egg.getZ(), newLoc.getX(), newLoc.getY(), newLoc.getZ(), _antharas.getInstanceWorld());
								if ((newLoc != null) && GeoEngine.getInstance().canSeeTarget(egg, _antharas))
								{
									egg.getAI().setIntentionMoveTo(newLoc);
								}
								else
								{
									egg.teleToLocation(_antharas);
								}
							}
						}
					}
					
					startQuestTimer("SYNCHRONIZE_EGG_POSITION", 300, _antharas, null);
					break;
				}
				case "CLEAR_STATUS":
				{
					_antharas = (GrandBoss) addSpawn(STAGES_NPCS[getAntharasStage() - 1][0], ANTHARAS_LOC, false, 0);
					addBoss(ANTHARAS_CLIENT_ID, _antharas);
					World.broadcastToAllOnlinePlayers(new Earthquake(ANTHARAS_LOC.getX(), ANTHARAS_LOC.getY(), ANTHARAS_LOC.getZ(), 20, 10));
					setStatus(ALIVE);
					setAntharasPreviousSpawnStage(getAntharasStage());
					notifyEvent("SPAWN_MINION", _antharas, null);
					startQuestTimer("SYNCHRONIZE_EGG_POSITION", 300, _antharas, null);
					startQuestTimer("DESPAWN_ANTHARAS", calcMillisToAntharasEnd(), _antharas, null);
					break;
				}
				case "DESPAWN_ANTHARAS":
				{
					if ((_antharas != null) && !_antharas.isDead())
					{
						notifyEvent("DESPAWN_MINIONS", null, null);
						cancelQuestTimer("CLEAR_STATUS", null, null);
						cancelQuestTimer("SET_REGEN", npc, null);
						cancelQuestTimer("SPAWN_MINION", npc, null);
						cancelQuestTimer("SYNCHRONIZE_EGG_POSITION", npc, null);
						cancelQuestTimer("DESPAWN_ANTHARAS", npc, null);
						setAntharasStage(1);
						_antharas.deleteMe();
						_antharas = null;
						setStatus(DEAD);
						LOGGER.info(getClass().getSimpleName() + " Despawned, because not killed in time.");
						scheduleNextRespawn();
					}
					break;
				}
				case "RESPAWN_ANTHARAS":
				{
					if (getStatus() == DEAD)
					{
						setRespawn(0);
						cancelQuestTimer("CLEAR_STATUS", null, null);
						notifyEvent("CLEAR_STATUS", null, null);
						player.sendMessage(getClass().getSimpleName() + ": Antharas has been respawned.");
					}
					else
					{
						player.sendMessage(getClass().getSimpleName() + ": You cannot respawn Antharas while he is alive!");
					}
					break;
				}
				case "DESPAWN_MINIONS":
				{
					if (getStatus() == ALIVE)
					{
						for (Creature creature : ZONE.getCharactersInside())
						{
							if ((creature != null) && creature.isNpc() && (isAntharasMinionId(creature.getId())))
							{
								creature.deleteMe();
							}
						}
						
						if (player != null) // Player cannot be null unless this event is called from GM command.
						{
							player.sendMessage(getClass().getSimpleName() + ": All minions have been deleted!");
						}
					}
					else if (player != null) // Player cannot be null unless this event is called from GM command.
					{
						player.sendMessage(getClass().getSimpleName() + ": You can't despawn minions right now!");
					}
					break;
				}
				case "ABORT_FIGHT":
				{
					if (getStatus() == ALIVE)
					{
						setStatus(ALIVE);
						cancelQuestTimer("SPAWN_MINION", _antharas, null);
						for (Creature creature : ZONE.getCharactersInside())
						{
							if (creature != null)
							{
								if (creature.isNpc())
								{
									if (isAntharasId(creature.getId()))
									{
										creature.teleToLocation(ANTHARAS_LOC);
									}
									else
									{
										creature.deleteMe();
									}
								}
								else if (creature.isPlayer() && !creature.isGM())
								{
									creature.teleToLocation(79800 + getRandom(600), 151200 + getRandom(1100), -3534);
								}
							}
						}
						
						player.sendMessage(getClass().getSimpleName() + ": Fight has been aborted!");
					}
					else
					{
						player.sendMessage(getClass().getSimpleName() + ": You can't abort fight right now!");
					}
					break;
				}
				case "MANAGE_SKILL":
				{
					manageSkills(npc);
					break;
				}
			}
		}
		else if (npc.getId() == HERPHAH)
		{
			switch (event)
			{
				case "TELEPORT_INSIDE_LIST":
				{
					if (player.getLevel() < 85)
					{
						return npc.getId() + "-WEAK.html";
					}
					else if ((_antharas == null) || _antharas.isDead())
					{
						return npc.getId() + "-NO_ANTHARAS.html";
					}
					
					return npc.getId() + "-TELEPORTS.html";
				}
				case "TELEPORT_GIRAN":
				{
					if (npc.calculateDistance2D(player) < 500)
					{
						player.teleToLocation(GIRAN_LOC, true);
					}
					break;
				}
				case "TELEPORT_12":
				{
					player.teleToLocation(125912, 121272, -3957, player.getHeading(), true);
					break;
				}
				case "TELEPORT_2":
				{
					player.teleToLocation(128392, 122680, -3957, player.getHeading(), true);
					break;
				}
				case "TELEPORT_5":
				{
					player.teleToLocation(127016, 125560, -3957, player.getHeading(), true);
					break;
				}
				case "TELEPORT_7":
				{
					player.teleToLocation(124312, 125656, -3956, player.getHeading(), true);
					break;
				}
				case "TELEPORT_10":
				{
					player.teleToLocation(123416, 122440, -3956, player.getHeading(), true);
					break;
				}
				case "34241.html":
				{
					return event;
				}
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles the logic for when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method determines which dialogue file should be displayed.
	 * @param npc The {@code Npc} being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A string representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (npc.calculateDistance2D(OUTSIDE_HERPHAH_LOC) > 200)
		{
			final int objectId = player.getObjectId();
			if (UNCLAIMED_REWARDS.contains(objectId) && (_claimedRewardsCount.getAndIncrement() < 200))
			{
				UNCLAIMED_REWARDS.remove(objectId);
				player.addItem(ItemProcessType.REWARD, 96350, _rewardsStage == 1 ? 1 : _rewardsStage == 2 ? 5 : 10, player, true);
			}
			
			return null;
		}
		
		return npc.getId() + ".html";
	}
	
	/**
	 * Handles the logic when an {@code Npc} is attacked by a {@code Player}.<br>
	 * This method updates AI parameters based on health and checks for specific conditions.<br>
	 * It also handles special interactions for different NPC types like bombers.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of {@code int} damage dealt.
	 * @param isSummon Whether the attacker is a summon.
	 * @param skill The {@code Skill} used for the attack, or {@code null}.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		if (isAntharasId(npc.getId()))
		{
			final Player player = attacker.asPlayer();
			if (player == null)
			{
				return;
			}
			
			if ((player.getMountType() == MountType.STRIDER) && !attacker.isAffectedBySkill(ANTH_ANTI_STRIDER.getSkillId()) && SkillCaster.checkUseConditions(npc, ANTH_ANTI_STRIDER.getSkill()))
			{
				addSkillCastDesire(npc, attacker, ANTH_ANTI_STRIDER.getSkill(), 100);
			}
			
			if (skill == null)
			{
				refreshAiParams(player, damage * 1000);
			}
			else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.25))
			{
				refreshAiParams(player, (damage / 3) * 100);
			}
			else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.5))
			{
				refreshAiParams(player, damage * 20);
			}
			else if (npc.getCurrentHp() < (npc.getMaxHp() * 0.75))
			{
				refreshAiParams(player, damage * 10);
			}
			else
			{
				refreshAiParams(player, (damage / 3) * 20);
			}
			
			manageSkills(npc);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles the death logic for Antharas and his minions.<br>
	 * If Antharas dies, it triggers respawn timers and visual effects.<br>
	 * If a minion dies inside the nest zone, it updates the minion count.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Player killerPlayer = killer.asPlayer();
		if (killerPlayer != null)
		{
			final int npcId = npc.getId();
			if (isAntharasId(npcId))
			{
				final int currentStage = getAntharasStage();
				_antharas = null;
				notifyEvent("DESPAWN_MINIONS", null, null);
				// ZONE.broadcastPacket(new SpecialCamera(npc, 1200, 20, -10, 0, 10000, 13000, 0, 0, 0, 0, 0));
				World.broadcastToAllOnlinePlayers(new ExShowScreenMessage(NpcStringId.THE_EVIL_EARTH_DRAGON_ANTHARAS_HAS_BEEN_DEFEATED_BY_BRAVE_HEROES, 2, 15000, true));
				ZONE.broadcastPacket(new PlaySound("BS01_D"));
				scheduleNextRespawn();
				cancelQuestTimer("SET_REGEN", npc, null);
				cancelQuestTimer("SPAWN_MINION", npc, null);
				cancelQuestTimer("SYNCHRONIZE_EGG_POSITION", npc, null);
				cancelQuestTimer("DESPAWN_ANTHARAS", npc, null);
				setStatus(DEAD);
				// LOGGER.info(getClass().getSimpleName() + ": Stage " + currentStage + " rewards.");
				addSpawn(HERPHAH, npc, false, 20 * 60 * 1000);
				UNCLAIMED_REWARDS.clear();
				_claimedRewardsCount.set(0);
				_rewardsStage = currentStage;
				if (killerPlayer.isInCommandChannel())
				{
					UNCLAIMED_REWARDS.addAll(killerPlayer.getCommandChannel().getMembers().stream().map(Player::getObjectId).toList());
				}
				else if (killerPlayer.isInParty())
				{
					UNCLAIMED_REWARDS.addAll(killerPlayer.getParty().getMembers().stream().map(Player::getObjectId).toList());
				}
				else
				{
					UNCLAIMED_REWARDS.add(killerPlayer.getObjectId());
				}
				
				setAntharasStage(currentStage + 1);
			}
			else if (npcId == ANTHARAS_EGG_ID)
			{
				if ((_antharas != null) && !_antharas.isDead())
				{
					addAttackPlayerDesire(addSpawn(STAGES_NPCS[getAntharasStage() - 1][1], _antharas, false, calcMillisToAntharasEnd()), killer, 999);
				}
				
				boolean eggsAlive = false;
				for (Npc egg : _eggs)
				{
					if ((egg != null) && !egg.isDead())
					{
						eggsAlive = true;
						break;
					}
				}
				
				if (!eggsAlive && (_antharas != null) && !_antharas.isDead())
				{
					_antharas.setInvul(false);
				}
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the boss behavior if the NPC matches the main boss ID.<br>
	 * If it is a different NPC, it spawns bombers and deletes the original entity.
	 * @param npc The {@code Npc} instance that has just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final int npcId = npc.getId();
		if (isAntharasId(npcId))
		{
			npc.asAttackable().setCanReturnToSpawnPoint(false);
			npc.setRandomWalking(false);
			cancelQuestTimer("SET_REGEN", npc, null);
			startQuestTimer("SET_REGEN", 60000, npc, null);
		}
		else if (isAntharasMinionId(npcId))
		{
			npc.asAttackable().setCanReturnToSpawnPoint(false);
			npc.setRandomWalking(false);
		}
		else if (npcId == HERPHAH)
		{
			npc.setRandomAnimation(false);
		}
	}
	
	/**
	 * Handles logic that occurs after a spell is completed.<br>
	 * This method checks if the finished skill was a fear effect.<br>
	 * It starts specific quest timers based on the skill used.
	 * @param npc The {@code Npc} that cast the skill.
	 * @param player The {@code Player} who was targeted by the skill.
	 * @param skill The {@code Skill} object representing the finished spell.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		startQuestTimer("MANAGE_SKILL", 1000, npc, null);
	}
	
	/**
	 * Removes the boss from the game world.<br>
	 * This method deletes the {@code _antharasBoss} instance if it exists.<br>
	 * It then calls the superclass {@code unload} method.
	 * @param removeFromList Determines whether to remove this object from the internal list.
	 */
	@Override
	public void unload(boolean removeFromList)
	{
		if (_antharas != null)
		{
			_antharas.deleteMe();
			_antharas = null;
		}
		
		super.unload(removeFromList);
	}
	
	/**
	 * Retrieves the current status of the boss.<br>
	 * This method queries the {@code GrandBossManager} for the specific NPC ID.
	 * @return The integer status value of the boss.
	 */
	private int getStatus()
	{
		return GrandBossManager.getInstance().getStatus(ANTHARAS_CLIENT_ID);
	}
	
	/**
	 * Updates the current status of the boss in the {@code GrandBossManager}.<br>
	 * This method synchronizes the internal state with the global manager.
	 * @param status The new status value to apply.
	 */
	private void setStatus(int status)
	{
		GrandBossManager.getInstance().setStatus(ANTHARAS_CLIENT_ID, status);
	}
	
	/**
	 * Registers a new boss into the global manager.<br>
	 * This method uses {@code GrandBossManager} to track the entity.
	 * @param bossId The unique identifier for the boss.
	 * @param grandboss The {@code GrandBoss} instance to be added.
	 */
	private void addBoss(int bossId, GrandBoss grandboss)
	{
		GrandBossManager.getInstance().addBoss(bossId, grandboss);
	}
	
	/**
	 * Sets the time when the boss will reappear.<br>
	 * This updates the {@code respawn_time} in the {@code GrandBossManager}.
	 * @param respawnTime The amount of time to wait before the next spawn.
	 */
	private void setRespawn(long respawnTime)
	{
		GrandBossManager.getInstance().getStatSet(ANTHARAS_CLIENT_ID).set("respawn_time", System.currentTimeMillis() + respawnTime);
	}
	
	/**
	 * Updates the hate levels for the primary, secondary, and tertiary attackers.<br>
	 * This method determines which player should be targeted based on the damage dealt.<br>
	 * It assigns a new hate value if the current damage exceeds the existing threshold.
	 * @param attacker The {@code Player} who performed the attack.
	 * @param damage The amount of damage dealt by the attack.
	 */
	private void refreshAiParams(Player attacker, int damage)
	{
		if ((_attacker1 != null) && (attacker == _attacker1))
		{
			if (_attackerHate1 < (damage + 1000))
			{
				_attackerHate1 = damage + getRandom(3000);
			}
		}
		else if ((_attacker2 != null) && (attacker == _attacker2))
		{
			if (_attackerHate2 < (damage + 1000))
			{
				_attackerHate2 = damage + getRandom(3000);
			}
		}
		else if ((_attacker3 != null) && (attacker == _attacker3))
		{
			if (_attackerHate3 < (damage + 1000))
			{
				_attackerHate3 = damage + getRandom(3000);
			}
		}
		else
		{
			final int i1 = MathUtil.min(_attackerHate1, _attackerHate2, _attackerHate3);
			if (_attackerHate1 == i1)
			{
				_attackerHate1 = damage + getRandom(3000);
				_attacker1 = attacker;
			}
			else if (_attackerHate2 == i1)
			{
				_attackerHate2 = damage + getRandom(3000);
				_attacker2 = attacker;
			}
			else if (_attackerHate3 == i1)
			{
				_attackerHate3 = damage + getRandom(3000);
				_attacker3 = attacker;
			}
		}
	}
	
	/**
	 * This method handles the logic for selecting and casting skills based on the NPC's health and target threat.<br>
	 * It identifies the most threatening attacker and chooses a skill from various options depending on current conditions.<br>
	 * The method updates the AI intention or adds a cast desire for the chosen {@code Skill}.
	 * @param npc The {@code Npc} instance whose skills are being managed.
	 */
	private void manageSkills(Npc npc)
	{
		if (npc.isCastingNow() || npc.isCoreAIDisabled() || !npc.isInCombat())
		{
			return;
		}
		
		int i1 = 0;
		int i2 = 0;
		Player c2 = null;
		if ((_attacker1 == null) || (npc.calculateDistance3D(_attacker1) > 9000) || _attacker1.isDead())
		{
			_attackerHate1 = 0;
		}
		
		if ((_attacker2 == null) || (npc.calculateDistance3D(_attacker2) > 9000) || _attacker2.isDead())
		{
			_attackerHate2 = 0;
		}
		
		if ((_attacker3 == null) || (npc.calculateDistance3D(_attacker3) > 9000) || _attacker3.isDead())
		{
			_attackerHate3 = 0;
		}
		
		if (_attackerHate1 > _attackerHate2)
		{
			i1 = 2;
			i2 = _attackerHate1;
			c2 = _attacker1;
		}
		else if (_attackerHate2 > 0)
		{
			i1 = 3;
			i2 = _attackerHate2;
			c2 = _attacker2;
		}
		
		if (_attackerHate3 > i2)
		{
			i1 = 4;
			i2 = _attackerHate3;
			c2 = _attacker3;
		}
		
		if (i2 > 0)
		{
			if (getRandom(100) < 70)
			{
				switch (i1)
				{
					case 2:
					{
						_attackerHate1 = 500;
						break;
					}
					case 3:
					{
						_attackerHate2 = 500;
						break;
					}
					case 4:
					{
						_attackerHate3 = 500;
						break;
					}
				}
			}
			
			final double distance = npc.calculateDistance3D(c2);
			final double direction = npc.calculateDirectionTo(c2);
			SkillHolder skillToCast = null;
			boolean castOnTarget = false;
			final long maxHp = npc.getMaxHp();
			if (npc.getCurrentHp() < (maxHp * 0.25))
			{
				if (getRandom(100) < 30)
				{
					castOnTarget = true;
					skillToCast = ANTH_MOUTH;
				}
				else if ((getRandom(100) < 80) && (((distance < 1423) && (direction < 188) && (direction > 172)) || ((distance < 802) && (direction < 194) && (direction > 166))))
				{
					skillToCast = ANTH_TAIL;
				}
				else if ((getRandom(100) < 40) && (((distance < 850) && (direction < 210) && (direction > 150)) || ((distance < 425) && (direction < 270) && (direction > 90))))
				{
					skillToCast = ANTH_DEBUFF;
				}
				else if ((getRandom(100) < 10) && (distance < 1100))
				{
					skillToCast = ANTH_JUMP;
				}
				else if (getRandom(100) < 10)
				{
					castOnTarget = true;
					skillToCast = ANTH_METEOR;
				}
				else if (getRandom(100) < 6)
				{
					castOnTarget = true;
					skillToCast = ANTH_BREATH;
				}
				else if (getRandomBoolean())
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK_EX;
				}
				else if (getRandom(100) < 5)
				{
					castOnTarget = true;
					skillToCast = getRandomBoolean() ? ANTH_FEAR : ANTH_FEAR_SHORT;
				}
				else
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK;
				}
			}
			else if (npc.getCurrentHp() < (maxHp * 0.5))
			{
				if ((getRandom(100) < 80) && (((distance < 1423) && (direction < 188) && (direction > 172)) || ((distance < 802) && (direction < 194) && (direction > 166))))
				{
					skillToCast = ANTH_TAIL;
				}
				else if ((getRandom(100) < 40) && (((distance < 850) && (direction < 210) && (direction > 150)) || ((distance < 425) && (direction < 270) && (direction > 90))))
				{
					skillToCast = ANTH_DEBUFF;
				}
				else if ((getRandom(100) < 10) && (distance < 1100))
				{
					skillToCast = ANTH_JUMP;
				}
				else if (getRandom(100) < 7)
				{
					castOnTarget = true;
					skillToCast = ANTH_METEOR;
				}
				else if (getRandom(100) < 6)
				{
					castOnTarget = true;
					skillToCast = ANTH_BREATH;
				}
				else if (getRandomBoolean())
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK_EX;
				}
				else if (getRandom(100) < 5)
				{
					castOnTarget = true;
					skillToCast = getRandomBoolean() ? ANTH_FEAR : ANTH_FEAR_SHORT;
				}
				else
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK;
				}
			}
			else if (npc.getCurrentHp() < (maxHp * 0.75))
			{
				if ((getRandom(100) < 80) && (((distance < 1423) && (direction < 188) && (direction > 172)) || ((distance < 802) && (direction < 194) && (direction > 166))))
				{
					skillToCast = ANTH_TAIL;
				}
				else if ((getRandom(100) < 10) && (distance < 1100))
				{
					skillToCast = ANTH_JUMP;
				}
				else if (getRandom(100) < 5)
				{
					castOnTarget = true;
					skillToCast = ANTH_METEOR;
				}
				else if (getRandom(100) < 6)
				{
					castOnTarget = true;
					skillToCast = ANTH_BREATH;
				}
				else if (getRandomBoolean())
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK_EX;
				}
				else if (getRandom(100) < 5)
				{
					castOnTarget = true;
					skillToCast = getRandomBoolean() ? ANTH_FEAR : ANTH_FEAR_SHORT;
				}
				else
				{
					castOnTarget = true;
					skillToCast = ANTH_NORM_ATTACK;
				}
			}
			else if ((getRandom(100) < 80) && (((distance < 1423) && (direction < 188) && (direction > 172)) || ((distance < 802) && (direction < 194) && (direction > 166))))
			{
				skillToCast = ANTH_TAIL;
			}
			else if (getRandom(100) < 3)
			{
				castOnTarget = true;
				skillToCast = ANTH_METEOR;
			}
			else if (getRandom(100) < 6)
			{
				castOnTarget = true;
				skillToCast = ANTH_BREATH;
			}
			else if (getRandomBoolean())
			{
				castOnTarget = true;
				skillToCast = ANTH_NORM_ATTACK_EX;
			}
			else if (getRandom(100) < 5)
			{
				castOnTarget = true;
				skillToCast = getRandomBoolean() ? ANTH_FEAR : ANTH_FEAR_SHORT;
			}
			else
			{
				castOnTarget = true;
				skillToCast = ANTH_NORM_ATTACK;
			}
			
			if ((skillToCast != null) && SkillCaster.checkUseConditions(npc, skillToCast.getSkill()))
			{
				if (castOnTarget)
				{
					addSkillCastDesire(npc, c2, skillToCast.getSkill(), 100);
				}
				else
				{
					npc.getAI().setIntentionCast(skillToCast.getSkill(), npc);
				}
			}
		}
	}
	
	/**
	 * Checks if the given {@code npcId} belongs to an Antharas boss.<br>
	 * It compares the ID against all known stages in {@code STAGES_NPCS}.
	 * @param npcId The unique identifier of the NPC to check.
	 * @return {@code true} if the ID matches a boss, otherwise {@code false}.
	 */
	private boolean isAntharasId(int npcId)
	{
		for (int[] stagesNpcs : STAGES_NPCS)
		{
			if (stagesNpcs[0] == npcId)
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Checks if the given NPC belongs to Antharas's minions.<br>
	 * It iterates through all defined stages to find a matching ID.
	 * @param npcId The unique identifier of the NPC to check.
	 * @return {@code true} if the NPC is a minion, otherwise {@code false}.
	 */
	private boolean isAntharasMinionId(int npcId)
	{
		for (int[] stagesNpcs : STAGES_NPCS)
		{
			if (stagesNpcs[1] == npcId)
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Retrieves the current stage of the Antharas boss.<br>
	 * It fetches the value from the {@code GlobalVariablesManager}.<br>
	 * If no value is set, it defaults to {@code 1}.
	 * @return The current integer stage of the boss.
	 */
	private int getAntharasStage()
	{
		return GlobalVariablesManager.getInstance().getInt(ANTHARAS_STAGE, 1);
	}
	
	/**
	 * Updates the current stage of the Antharas boss.<br>
	 * This method ensures the stage value does not exceed {@code 3}.
	 * @param newStage The new stage number to set.
	 */
	private void setAntharasStage(int newStage)
	{
		GlobalVariablesManager.getInstance().set(ANTHARAS_STAGE, Math.min(newStage, 3));
	}
	
	/**
	 * Retrieves the stage number from the previous spawn of Antharas.<br>
	 * It fetches this value from the {@code GlobalVariablesManager}.<br>
	 * If no value is found, it returns {@code 0}.
	 * @return The integer representing the previous spawn stage.
	 */
	private int getAntharasPreviousSpawnStage()
	{
		return GlobalVariablesManager.getInstance().getInt(ANTHARAS_PREVIOUS_STAGE, 0);
	}
	
	/**
	 * Updates the previous spawn stage for {@code Antharas}.<br>
	 * This value is stored in the global variables.<br>
	 * The value is capped at a maximum of {@code 3}.
	 * @param newStage The new stage to be saved as the previous spawn stage.
	 */
	private void setAntharasPreviousSpawnStage(int newStage)
	{
		GlobalVariablesManager.getInstance().set(ANTHARAS_PREVIOUS_STAGE, Math.min(newStage, 3));
	}
	
	/**
	 * Calculates the remaining time until the Antharas boss event ends.<br>
	 * It determines the end time based on the scheduled respawn hour and minute.<br>
	 * The result is the difference between that end time and the current system time.
	 * @return The number of milliseconds remaining until the boss fight concludes.
	 */
	private long calcMillisToAntharasEnd()
	{
		final Calendar calendar = Calendar.getInstance();
		
		// if (calendar.get(Calendar.DAY_OF_WEEK) != RESPAWN_DAY)
		// {
		// return 0;
		// }
		
		calendar.set(Calendar.HOUR_OF_DAY, RESPAWN_HOUR);
		calendar.set(Calendar.MINUTE, RESPAWN_MINUTE);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		
		// if (calendar.getTimeInMillis() > System.currentTimeMillis())
		// {
		// return 0;
		// }
		
		calendar.setTimeInMillis(calendar.getTimeInMillis() + FIGHT_DURATION);
		return Math.max(0, calendar.getTimeInMillis() - System.currentTimeMillis());
	}
	
	/**
	 * Calculates the spawn location for a specific egg.<br>
	 * This method determines coordinates based on the boss position and an angle.<br>
	 * It returns {@code null} if the boss is dead or missing.
	 * @param eggNum The index of the egg to calculate.
	 * @return A new {@code Location} object or {@code null}.
	 */
	private Location calcEggPosition(int eggNum)
	{
		if ((_antharas == null) || _antharas.isDead())
		{
			return null;
		}
		
		final double radians = Math.toRadians(45 * (eggNum + 1));
		final int posX = (int) (_antharas.getX() + (1100 * Math.cos(radians)));
		final int posY = (int) (_antharas.getY() + (1100 * Math.sin(radians)));
		final int posZ = _antharas.getZ() + (NpcData.getInstance().getTemplate(ANTHARAS_EGG_ID).getCollisionHeight() * 2);
		return new Location(posX, posY, posZ);
	}
	
	/**
	 * Calculates and schedules the next respawn time for the boss.<br>
	 * It checks for the next occurrence of the scheduled day and time.<br>
	 * If no future date is found, it defaults to the current time.<br>
	 * The calculated delay is used to update the spawn timer.
	 */
	public void scheduleNextRespawn()
	{
		long respawnTime = -1;
		final Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.HOUR_OF_DAY, RESPAWN_HOUR);
		calendar.set(Calendar.MINUTE, RESPAWN_MINUTE);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		for (int i = 0; i < 7; i++)
		{
			if ((calendar.get(Calendar.DAY_OF_WEEK) == RESPAWN_DAY) && (calendar.getTimeInMillis() > System.currentTimeMillis()))
			{
				respawnTime = calendar.getTimeInMillis();
				break;
			}
			
			calendar.add(Calendar.DAY_OF_WEEK, 1);
		}
		
		if (respawnTime < 0)
		{
			respawnTime = calendar.getTimeInMillis();
		}
		
		final long respawnDelay = respawnTime - System.currentTimeMillis();
		setRespawn(respawnDelay);
		startQuestTimer("CLEAR_STATUS", respawnDelay, null, null);
		// LOGGER.info(getClass().getSimpleName() + ": Scheduled Antharas respawn time to " + Util.formatDate(new Date(respawnTime), "dd.MM.yyyy HH:mm"));
	}
}
