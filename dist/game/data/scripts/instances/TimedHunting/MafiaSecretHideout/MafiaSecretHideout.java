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
package instances.TimedHunting.MafiaSecretHideout;

import java.util.concurrent.ScheduledFuture;
import java.util.logging.Logger;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.instancezone.InstanceTemplate;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.managers.events.MatchingTimedHuntingZoneTaskManager;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDeath;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureSkillFinishCast;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureSkillUse;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerItemAdd;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerItemDestroy;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerItemDrop;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerItemTransfer;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.events.listeners.FunctionEventListener;
import org.l2jmobius.gameserver.mechanics.events.returns.TerminateReturn;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.ExSendUIEvent;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;
import org.l2jmobius.gameserver.network.serverpackets.huntingzones.ExMatchingInZoneTeamBattlePvPveItemInfo;
import org.l2jmobius.gameserver.network.serverpackets.huntingzones.TimedHuntingZoneExit;

/**
 * This class manages the logic for the Mafia's Secret Hideout solo shared instance.<br>
 * It handles timing checkpoints, gate openings, boss spawning, and specific casting restrictions.<br>
 * It also manages Agent Delta reporting dialogues within the zone.
 * @author Galgard
 */
public class MafiaSecretHideout extends InstanceScript
{
	private static final Logger LOGGER = Logger.getLogger(MafiaSecretHideout.class.getName());
	
	// NPCs
	private static final int LORENCI_ID = 19496;
	private static final int LUCIANO_ID = 19497;
	private static final int AGENT_DELTA_ID = 34626;
	private static final int MONIK_ID = 19491;
	private static final int EMILY_ID = 19495;
	private static final int MARIK_ID = 19493;
	
	// Skills
	private static final int MONEY_LAUNDERING_SKILL_ID = 1048100;
	
	// Items
	private static final int BLOODSTAINED_COIN_ID = 104139;
	private static final int MYSTERIOUS_COIN_ID = 104140;
	
	// Dices
	private static final int NOVICE_DICE_ID = 34604;
	private static final int ADEPT_DICE_ID = 34605;
	private static final int EXPERT_DICE_ID = 34625;
	
	// Dice costs
	private static final int NOVICE_DICE_COST = 1;
	private static final int ADEPT_DICE_COST = 10;
	private static final int EXPERT_DICE_COST = 25;
	
	// Timers (ms)
	private static final int INVASION_DELAY = 30_000;
	private static final int ANTEROOM_GATES_DELAY = 60_000;
	private static final int MONIK_SPAWN_DELAY = 180_000;
	private static final int LORENCI_SPAWN_DELAY = 420_000;
	private static final int LUCIANO_SPAWN_DELAY = 900_000;
	
	// Common NPC IDs (normal mobs)
	private static final int[] NORMAL_MOB_IDS =
	{
		19488,
		19486,
		19492,
		19494,
		19490,
		19487,
		19495,
		19491
	};
	
	// Door IDs
	private static final int[] ANTEROOM_DOOR_IDS =
	{
		25130120,
		25130122,
		25130124,
		25130126,
		25130128,
		25130130,
		25130220,
		25130222,
		25130224,
		25130226,
		25130228,
		25130230,
		25130320,
		25130322,
		25130324,
		25130326,
		25130328,
		25130330,
		25130420,
		25130422,
		25130424,
		25130426,
		25130428,
		25130430
	};
	
	private static final int[] MANOR_DOOR_1_IDS =
	{
		25130110,
		25130112
	};
	private static final int[] MANOR_DOOR_2_IDS =
	{
		25130210,
		25130212
	};
	private static final int[] MANOR_DOOR_3_IDS =
	{
		25130310,
		25130312
	};
	private static final int[] MANOR_DOOR_4_IDS =
	{
		25130410,
		25130412
	};
	
	// Plaza centers (already final, kept as is)
	private static final int[] PLAZA_1_WEST =
	{
		176639,
		-147620,
		-15328
	};
	private static final int[] PLAZA_2_NORTH =
	{
		180374,
		-151303,
		-15328
	};
	private static final int[] PLAZA_3_EAST =
	{
		184102,
		-147600,
		-15328
	};
	private static final int[] PLAZA_4_SOUTH =
	{
		180392,
		-143893,
		-15328
	};
	
	private static final int[][] PLAZA_CENTERS =
	{
		PLAZA_1_WEST,
		PLAZA_2_NORTH,
		PLAZA_3_EAST,
		PLAZA_4_SOUTH
	};
	
	// Exchange rate
	private static final double EXCHANGE_PERCENTAGE = 0.75;
	
	// Debug flag
	private static boolean DEBUG_INSTANCE = false;
	
	private static final int INSTANCE_TEMPLATE_ID = 2039;
	private static final int TIME_HUNTING_ZONE_ID = 119;
	
	/**
	 * Initializes a new instance of the {@code MafiaSecretHideout} class.<br>
	 * This constructor registers all necessary IDs for spawns, attacks, and kills.<br>
	 * It also sets up interaction listeners for NPCs and initializes the task manager.
	 */
	public MafiaSecretHideout()
	{
		super(INSTANCE_TEMPLATE_ID);
		addInstanceCreatedId(INSTANCE_TEMPLATE_ID);
		addInstanceEnterId(INSTANCE_TEMPLATE_ID);
		addInstanceLeaveId(INSTANCE_TEMPLATE_ID);
		
		addSpawnId(LORENCI_ID, LUCIANO_ID, MONIK_ID);
		addAttackId(LORENCI_ID, LUCIANO_ID, MONIK_ID);
		addKillId(LORENCI_ID, LUCIANO_ID);
		
		for (int mobId : NORMAL_MOB_IDS)
		{
			addKillId(mobId);
		}
		
		addKillId(MARIK_ID); // Register Marik Raid Boss Kill Event
		addTalkId(AGENT_DELTA_ID);
		addFirstTalkId(NOVICE_DICE_ID, ADEPT_DICE_ID, EXPERT_DICE_ID);
		addTalkId(NOVICE_DICE_ID, ADEPT_DICE_ID, EXPERT_DICE_ID);
		
		// Initialize the task manager lazy load.
		MatchingTimedHuntingZoneTaskManager.getInstance();
	}
	
	/**
	 * Initializes the instance data when the server starts.<br>
	 * This method retrieves the {@code InstanceTemplate} using the {@code INSTANCE_TEMPLATE_ID}.<br>
	 * It creates a new {@code Instance} and calls {@code onInstanceCreated} if the template exists.
	 */
	@Override
	protected void onLoad()
	{
		super.onLoad();
		final InstanceTemplate MafiaSecretHideoutInstanceTemplate = InstanceManager.getInstance().getInstanceTemplate(INSTANCE_TEMPLATE_ID);
		if (MafiaSecretHideoutInstanceTemplate == null)
		{
			return;
		}
		
		final Instance MafiaSecretHideoutInstance = new Instance(INSTANCE_TEMPLATE_ID, MafiaSecretHideoutInstanceTemplate, null);
		onInstanceCreated(MafiaSecretHideoutInstance, null);
	}
	
	/**
	 * Initializes the instance and schedules all timed events.<br>
	 * This method sets up monster spawns, door openings, and boss appearances.<br>
	 * It also registers necessary event listeners for players entering the zone.
	 * @param instance The {@code Instance} being created.
	 * @param player The {@code Player} who triggered the creation.
	 */
	@Override
	public void onInstanceCreated(Instance instance, Player player)
	{
		super.onInstanceCreated(instance, player);
		
		// 30 seconds: The invasion begins.
		ThreadPool.schedule(() ->
		{
			if (InstanceManager.getInstance().getInstance(instance.getId()) != null)
			{
				instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.THE_INVASION_TO_THE_MAFIA_S_SECRET_HIDEOUT_IS_ABOUT_TO_BEGIN_STAY_CAUTIOUS, ExShowScreenMessage.TOP_CENTER, 10000, true));
				for (int i = 1; i <= 4; i++)
				{
					instance.spawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Plaza_" + i);
					instance.spawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Plaza_" + i + "_Anteroom_1");
					instance.spawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Plaza_" + i + "_Anteroom_2");
					instance.spawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Plaza_" + i + "_Anteroom_3");
				}
			}
		}, INVASION_DELAY);
		
		// Spawn Monik Raid Boss (1 copy per Plaza, no respawn).
		ThreadPool.schedule(() ->
		{
			if (InstanceManager.getInstance().getInstance(instance.getId()) != null)
			{
				instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.NOVICE_S_DICE_S_MANAGER_ELITE_MAFIOSO_HAS_APPEARED_IN_THE_SQUARE, ExShowScreenMessage.TOP_CENTER, 10000, true));
				instance.spawnGroup("MafiaSecretRaidBossMonik");
			}
		}, MONIK_SPAWN_DELAY);
		
		// 1 minute: Anteroom gates open.
		ThreadPool.schedule(() ->
		{
			if (InstanceManager.getInstance().getInstance(instance.getId()) != null)
			{
				for (int doorId : ANTEROOM_DOOR_IDS)
				{
					instance.openCloseDoor(doorId, true);
				}
				instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.THE_GATE_TO_THE_SQUARE_IS_OPEN, ExShowScreenMessage.TOP_CENTER, 10000, true));
			}
		}, ANTEROOM_GATES_DELAY);
		
		// 7 minutes: Deputy Lorenci spawns.
		ThreadPool.schedule(() ->
		{
			if (InstanceManager.getInstance().getInstance(instance.getId()) != null)
			{
				instance.spawnGroup("MafiaSecretDeputyLorenci");
				instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.DEPUTY_LORENCI_HAS_APPEARED_AT_THE_MANOR_S_ENTRANCE, ExShowScreenMessage.TOP_CENTER, 7000));
			}
		}, LORENCI_SPAWN_DELAY);
		
		// 15 minutes: Mafia Leader Luciano spawns.
		ThreadPool.schedule(() ->
		{
			if (InstanceManager.getInstance().getInstance(instance.getId()) != null)
			{
				addSpawn(LUCIANO_ID, 180386, -147612, -15328, 0, false, 0, true, instance.getId());
				final Npc expertDice = addSpawn(EXPERT_DICE_ID, 180420, -147620, -15328, 0, false, 0, true, instance.getId());
				configureDice(expertDice, 1);
				
				instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.MAFIA_LEADER_LUCIANO_HAS_APPEARED_IN_THE_MANOR_S_CENTER, ExShowScreenMessage.TOP_CENTER, 9000));
				
				// Command all plaza and anteroom mafiosos to march inside the manor and guard Luciano in a spread formation, delayed by 30 seconds after Luciano spawns.
				ThreadPool.schedule(() ->
				{
					if (InstanceManager.getInstance().getInstance(instance.getId()) != null)
					{
						instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.ALL_MAFIOSOS_HAVE_GATHERED_IN_THE_MANOR_TO_GUARD_THE_BIG_BOSS_LUCIANO, ExShowScreenMessage.TOP_CENTER, 9000));
						for (Npc instNpc : instance.getNpcs())
						{
							if ((instNpc != null) && !instNpc.isDead() && instNpc.isMonster())
							{
								final int npcId = instNpc.getId();
								// Skip boss, delta, dices, Commandant Marik, Observer Emily
								if ((npcId == LUCIANO_ID) || (npcId == LORENCI_ID) || (npcId == AGENT_DELTA_ID) || (npcId == EXPERT_DICE_ID) || (npcId == NOVICE_DICE_ID) || (npcId == ADEPT_DICE_ID) || (npcId == MARIK_ID) || (npcId == EMILY_ID))
								{
									continue;
								}
								
								// Skip Anteroom mobs so the center doesn't get overcrowded
								String groupName = (instNpc.getSpawn() != null) && (instNpc.getSpawn().getNpcSpawnTemplate() != null) && (instNpc.getSpawn().getNpcSpawnTemplate().getSpawnTemplate() != null) ? instNpc.getSpawn().getNpcSpawnTemplate().getSpawnTemplate().getName() : "";
								if ((groupName != null) && groupName.contains("Anteroom"))
								{
									continue;
								}
								
								// Spread them out in a defensive radius (from -350 to 350 offset) around Luciano's central spot
								final int rx = 180386 + getRandom(-350, 350);
								final int ry = -147612 + getRandom(-350, 350);
								final Location spreadLoc = new Location(rx, ry, -15328);
								
								if (instNpc.getSpawn() != null)
								{
									instNpc.getSpawn().setXYZ(rx, ry, -15328);
								}
								instNpc.setRunning();
								instNpc.getAI().setIntentionMoveTo(spreadLoc);
							}
						}
					}
				}, INVASION_DELAY);
			}
		}, LUCIANO_SPAWN_DELAY);
		
		// Proximity task: every 1 second, check players near dices and casting states.
		final ScheduledFuture<?> task = ThreadPool.scheduleAtFixedRate(() ->
		{
			final Instance inst = InstanceManager.getInstance().getInstance(instance.getId());
			if (inst == null)
			{
				return;
			}
			
			for (Player activeChar : inst.getPlayers())
			{
				if ((activeChar == null) || !activeChar.isOnline())
				{
					continue;
				}
				
				// Failsafe: Ensure players entering have their listeners registered and coins HUD synced.
				if (!activeChar.getVariables().getBoolean("MAFIA_LISTENERS_REGISTERED", false))
				{
					activeChar.getVariables().set("MAFIA_LISTENERS_REGISTERED", true);
					
					// Remove any existing duplicate listeners owned by this script first to avoid multiple triggers.
					activeChar.removeListenerIf(EventType.ON_CREATURE_DEATH, listener -> listener.getOwner() == this);
					activeChar.removeListenerIf(EventType.ON_CREATURE_SKILL_USE, listener -> listener.getOwner() == this);
					activeChar.removeListenerIf(EventType.ON_CREATURE_SKILL_FINISH_CAST, listener -> listener.getOwner() == this);
					activeChar.removeListenerIf(EventType.ON_PLAYER_ITEM_ADD, listener -> listener.getOwner() == this);
					activeChar.removeListenerIf(EventType.ON_PLAYER_ITEM_DESTROY, listener -> listener.getOwner() == this);
					activeChar.removeListenerIf(EventType.ON_PLAYER_ITEM_TRANSFER, listener -> listener.getOwner() == this);
					activeChar.removeListenerIf(EventType.ON_PLAYER_ITEM_DROP, listener -> listener.getOwner() == this);
					
					activeChar.addListener(new ConsumerEventListener(activeChar, EventType.ON_CREATURE_DEATH, (OnCreatureDeath event) -> onPlayerDeath(event, inst), this));
					activeChar.addListener(new FunctionEventListener(activeChar, EventType.ON_CREATURE_SKILL_USE, (OnCreatureSkillUse event) -> onPlayerSkillUse(event, inst), this));
					activeChar.addListener(new ConsumerEventListener(activeChar, EventType.ON_CREATURE_SKILL_FINISH_CAST, (OnCreatureSkillFinishCast event) -> onPlayerSkillFinishCast(event, inst), this));
					activeChar.addListener(new ConsumerEventListener(activeChar, EventType.ON_PLAYER_ITEM_ADD, (OnPlayerItemAdd ev) ->
					{
						if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
						{
							MafiaSecretLootManager.updatePlayerCoins(activeChar);
						}
					}, this));
					activeChar.addListener(new ConsumerEventListener(activeChar, EventType.ON_PLAYER_ITEM_DESTROY, (OnPlayerItemDestroy ev) ->
					{
						if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
						{
							MafiaSecretLootManager.updatePlayerCoins(activeChar);
						}
					}, this));
					activeChar.addListener(new ConsumerEventListener(activeChar, EventType.ON_PLAYER_ITEM_TRANSFER, (OnPlayerItemTransfer ev) ->
					{
						if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
						{
							MafiaSecretLootManager.updatePlayerCoins(activeChar);
						}
					}, this));
					activeChar.addListener(new ConsumerEventListener(activeChar, EventType.ON_PLAYER_ITEM_DROP, (OnPlayerItemDrop ev) ->
					{
						if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
						{
							MafiaSecretLootManager.updatePlayerCoins(activeChar);
						}
					}, this));
					
					final long count = activeChar.getInventory().getInventoryItemCount(BLOODSTAINED_COIN_ID, -1);
					activeChar.getVariables().set("BLOODSTAINED_COUNT", count);
					if (count > 0)
					{
						activeChar.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(activeChar, BLOODSTAINED_COIN_ID, count), true);
					}
					else
					{
						activeChar.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(activeChar, -1, -1), true);
					}
					
					// Grant laundering skill.
					if (activeChar.getKnownSkill(MONEY_LAUNDERING_SKILL_ID) == null)
					{
						activeChar.addSkill(SkillData.getInstance().getSkill(MONEY_LAUNDERING_SKILL_ID, 1), false);
					}
					
					if (DEBUG_INSTANCE)
					{
						LOGGER.info("DEBUG MafiaSecretHideout: Failsafe dynamically registered skill listeners for player " + activeChar.getName());
					}
				}
				
				Npc nearestDice = null;
				double minDistance = 200.0; // 200 range
				
				for (Npc npc : inst.getNpcs())
				{
					if ((npc != null) && ((npc.getId() == NOVICE_DICE_ID) || (npc.getId() == ADEPT_DICE_ID) || (npc.getId() == EXPERT_DICE_ID)))
					{
						final double dist = activeChar.calculateDistance3D(npc);
						if (dist < minDistance)
						{
							minDistance = dist;
							nearestDice = npc;
						}
					}
				}
				
				if (nearestDice != null)
				{
					// Player is near a dice!
					if (activeChar.getTarget() != nearestDice)
					{
						activeChar.setTarget(nearestDice);
					}
				}
			}
			
			// Detect interrupted or cancelled casts on Dices in State 2.
			for (Npc npc : inst.getNpcs())
			{
				if ((npc != null) && ((npc.getId() == NOVICE_DICE_ID) || (npc.getId() == ADEPT_DICE_ID) || (npc.getId() == EXPERT_DICE_ID)))
				{
					if (npc.getDisplayEffect() == 2)
					{
						boolean beingCastedOn = false;
						for (Player activeChar : inst.getPlayers())
						{
							if ((activeChar != null) && activeChar.isOnline())
							{
								for (SkillCaster caster : activeChar.getSkillCasters())
								{
									if ((caster != null) && (caster.getSkill() != null) && (caster.getSkill().getId() == MONEY_LAUNDERING_SKILL_ID))
									{
										if (caster.getTarget() == npc)
										{
											beingCastedOn = true;
											break;
										}
									}
								}
							}
							if (beingCastedOn)
							{
								break;
							}
						}
						
						if (!beingCastedOn)
						{
							npc.setDisplayEffect(1);
							npc.broadcastInfo();
						}
					}
				}
			}
		}, 1000, 1000);
		
		instance.getParameters().set("PROXIMITY_TASK", task);
	}
	
	/**
	 * Handles logic when a {@code Player} enters the {@code Instance}.<br>
	 * This method removes the player from parties and commands.<br>
	 * It initializes variables, cleans up old listeners, and registers new event listeners.<br>
	 * It also synchronizes the coin HUD and grants the laundering skill if missing.
	 * @param player The {@code Player} entering the instance.
	 * @param instance The {@code Instance} being entered.
	 */
	@Override
	public void onInstanceEnter(Player player, Instance instance)
	{
		super.onInstanceEnter(player, instance);
		
		if (player.isInParty() || player.isInCommandChannel())
		{
			player.leaveParty();
		}
		
		if (player.isGM())
		{
			player.sendMessage("SYS: You have entered as GM/Admin in Mafia Secret Hideout.");
		}
		
		player.getVariables().set("LAST_HUNTING_ZONE_ID", TIME_HUNTING_ZONE_ID);
		
		// Register variable flag to skip redundant failsafe registrations.
		player.getVariables().set("MAFIA_LISTENERS_REGISTERED", true);
		
		// Remove any existing duplicate listeners owned by this script first to avoid multiple triggers.
		player.removeListenerIf(EventType.ON_CREATURE_DEATH, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_CREATURE_SKILL_USE, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_CREATURE_SKILL_FINISH_CAST, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_PLAYER_ITEM_ADD, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_PLAYER_ITEM_DESTROY, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_PLAYER_ITEM_TRANSFER, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_PLAYER_ITEM_DROP, listener -> listener.getOwner() == this);
		
		// Synchronize coins HUD at entry (hide HUD if count is 0).
		final long count = player.getInventory().getInventoryItemCount(BLOODSTAINED_COIN_ID, -1);
		player.getVariables().set("BLOODSTAINED_COUNT", count);
		if (count > 0)
		{
			player.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(player, BLOODSTAINED_COIN_ID, count), true);
		}
		else
		{
			player.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(player, -1, -1), true);
		}
		
		player.addListener(new ConsumerEventListener(player, EventType.ON_CREATURE_DEATH, (OnCreatureDeath event) -> onPlayerDeath(event, instance), this));
		player.addListener(new FunctionEventListener(player, EventType.ON_CREATURE_SKILL_USE, (OnCreatureSkillUse event) -> onPlayerSkillUse(event, instance), this));
		player.addListener(new ConsumerEventListener(player, EventType.ON_CREATURE_SKILL_FINISH_CAST, (OnCreatureSkillFinishCast event) -> onPlayerSkillFinishCast(event, instance), this));
		player.addListener(new ConsumerEventListener(player, EventType.ON_PLAYER_ITEM_ADD, (OnPlayerItemAdd ev) ->
		{
			if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
			{
				MafiaSecretLootManager.updatePlayerCoins(player);
			}
		}, this));
		player.addListener(new ConsumerEventListener(player, EventType.ON_PLAYER_ITEM_DESTROY, (OnPlayerItemDestroy ev) ->
		{
			if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
			{
				MafiaSecretLootManager.updatePlayerCoins(player);
			}
		}, this));
		player.addListener(new ConsumerEventListener(player, EventType.ON_PLAYER_ITEM_TRANSFER, (OnPlayerItemTransfer ev) ->
		{
			if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
			{
				MafiaSecretLootManager.updatePlayerCoins(player);
			}
		}, this));
		player.addListener(new ConsumerEventListener(player, EventType.ON_PLAYER_ITEM_DROP, (OnPlayerItemDrop ev) ->
		{
			if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
			{
				MafiaSecretLootManager.updatePlayerCoins(player);
			}
		}, this));
		
		// Grant laundering skill.
		if (player.getKnownSkill(MONEY_LAUNDERING_SKILL_ID) == null)
		{
			player.addSkill(SkillData.getInstance().getSkill(MONEY_LAUNDERING_SKILL_ID, 1), false);
		}
		
		if (DEBUG_INSTANCE == true)
		{
			LOGGER.info("[DEBUG] - MafiaSecretHideout: Registered skill listeners for player " + player.getName() + " on instance enter");
		}
	}
	
	/**
	 * This method is called when a {@code Player} leaves an {@code Instance}.<br>
	 * It cleans up the player's variables and removes specific event listeners.<br>
	 * It also handles skill removal, PvP flag updates, and UI notifications.<br>
	 * Finally, it cancels any active proximity tasks if no players remain in the instance.
	 * @param player The {@code Player} who is leaving the instance.
	 * @param instance The {@code Instance} that the player is exiting from.
	 */
	@Override
	public void onInstanceLeave(Player player, Instance instance)
	{
		super.onInstanceLeave(player, instance);
		
		player.getVariables().remove("MAFIA_LISTENERS_REGISTERED");
		
		player.removeListenerIf(EventType.ON_CREATURE_DEATH, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_CREATURE_SKILL_USE, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_CREATURE_SKILL_FINISH_CAST, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_PLAYER_ITEM_ADD, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_PLAYER_ITEM_DESTROY, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_PLAYER_ITEM_TRANSFER, listener -> listener.getOwner() == this);
		player.removeListenerIf(EventType.ON_PLAYER_ITEM_DROP, listener -> listener.getOwner() == this);
		
		// Remove laundering skill.
		if (player.getKnownSkill(MONEY_LAUNDERING_SKILL_ID) != null)
		{
			player.removeSkill(SkillData.getInstance().getSkill(MONEY_LAUNDERING_SKILL_ID, 1), false);
		}
		
		player.updatePvPFlag(0);
		player.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(player, -1, -1), true);
		player.sendPacket(new TimedHuntingZoneExit(TIME_HUNTING_ZONE_ID));
		
		// Hide the screen countdown clock timer UI upon leaving the instance.
		player.sendPacket(new ExSendUIEvent(player));
		
		// Cancel proximity task if all players left.
		if (instance.getPlayers().isEmpty())
		{
			final ScheduledFuture<?> task = instance.getParameters().getObject("PROXIMITY_TASK", ScheduledFuture.class);
			if (task != null)
			{
				task.cancel(false);
			}
		}
	}
	
	/**
	 * Handles the logic when a player uses a skill within the instance.<br>
	 * Specifically checks for the Money Laundering skill and validates requirements.<br>
	 * It verifies the target is a valid dice type and checks the player's coin count.<br>
	 * If successful, it initiates the casting state and updates player flags.
	 * @param event The {@code OnCreatureSkillUse} event containing skill details.
	 * @param instance The current {@code Instance} where the action occurs.
	 * @return A {@code TerminateReturn} object to cancel the action, or {@code null} to continue.
	 */
	private TerminateReturn onPlayerSkillUse(OnCreatureSkillUse event, Instance instance)
	{
		if ((event.getCaster() == null) || !event.getCaster().isPlayer())
		{
			return null;
		}
		
		final Player player = event.getCaster().asPlayer();
		if (event.getSkill().getId() == MONEY_LAUNDERING_SKILL_ID)
		{
			final WorldObject target = player.getTarget();
			if ((target == null) || !target.isNpc())
			{
				player.sendMessage("You must target a Novice, Adept, or Expert Dice to use Money Laundering.");
				return new TerminateReturn(true, true, true);
			}
			
			final Npc dice = target.asNpc();
			int cost = 0;
			switch (dice.getId())
			{
				case NOVICE_DICE_ID:
				{
					cost = NOVICE_DICE_COST;
					break;
				}
				case ADEPT_DICE_ID:
				{
					cost = ADEPT_DICE_COST;
					break;
				}
				case EXPERT_DICE_ID:
				{
					cost = EXPERT_DICE_COST;
					break;
				}
				default:
				{
					player.sendMessage("You must target a Novice, Adept, or Expert Dice to launder money.");
					return new TerminateReturn(true, true, true);
				}
			}
			
			final long count = player.getInventory().getInventoryItemCount(BLOODSTAINED_COIN_ID, -1);
			if (count < cost)
			{
				player.sendMessage("You do not have enough Bloodstained Coins to launder here. Required: " + cost);
				return new TerminateReturn(true, true, true);
			}
			
			// Start casting: set dice display effect to 2 (spins fast).
			dice.setDisplayEffect(2);
			dice.broadcastInfo();
			
			// Safety task: return dice to state 1 after 16 seconds if cast is cancelled/interrupted.
			ThreadPool.schedule(() ->
			{
				if (dice.isSpawned() && (dice.getDisplayEffect() == 2))
				{
					dice.setDisplayEffect(1);
					dice.broadcastInfo();
				}
			}, 16000);
			
			// Flag player purple immediately.
			player.updatePvPFlag(1);
			player.setPvpFlagLasts(System.currentTimeMillis() + INVASION_DELAY);
			
			// Mark casting state.
			player.getVariables().set("MAFIA_LAUNDERING_CAST_END_TIME", System.currentTimeMillis() + 15000);
			player.sendMessage("You have started laundering money! Be extremely careful, you are flagged!");
		}
		return null;
	}
	
	/**
	 * Handles logic when a player finishes casting a skill.<br>
	 * This method checks if the cast was for the money laundering skill.<br>
	 * It clears the player's PvP flag and updates specific dice objects.
	 * @param event The {@code OnCreatureSkillFinishCast} event containing skill details.
	 * @param instance The {@code Instance} where the action occurred.
	 */
	private void onPlayerSkillFinishCast(OnCreatureSkillFinishCast event, Instance instance)
	{
		if ((event.getCaster() == null) || !event.getCaster().isPlayer())
		{
			return;
		}
		
		final Player player = event.getCaster().asPlayer();
		
		if (event.getSkill().getId() == MONEY_LAUNDERING_SKILL_ID)
		{
			// The skill acts as an offensive cast, which causes the player to flag (purple name).
			// We clear the flag immediately after the cast finishes.
			player.updatePvPFlag(0);
			
			final WorldObject target = event.getTarget();
			if ((target != null) && target.isNpc())
			{
				final Npc dice = target.asNpc();
				final int diceId = dice.getId();
				if ((diceId == NOVICE_DICE_ID) || (diceId == ADEPT_DICE_ID) || (diceId == EXPERT_DICE_ID))
				{
					// Set state to 3: fell and open!
					dice.setDisplayEffect(3);
					dice.broadcastInfo();
					
					// Delete the dice after 3 seconds of open animation.
					ThreadPool.schedule(() ->
					{
						if (dice.isSpawned())
						{
							dice.deleteMe();
						}
					}, 2500);
				}
			}
		}
	}
	
	/**
	 * Handles logic when a player dies within the instance.<br>
	 * It checks if the player was laundering coins or died in PvP.<br>
	 * If laundering, all coins are dropped on the ground.<br>
	 * If killed by another player, 25% of the coins are transferred to the killer.
	 * @param event The {@code OnCreatureDeath} event containing death details.
	 * @param instance The current {@code Instance} where the death occurred.
	 */
	private void onPlayerDeath(OnCreatureDeath event, Instance instance)
	{
		if ((event.getTarget() == null) || !event.getTarget().isPlayer())
		{
			return;
		}
		
		final Player deadPlayer = event.getTarget().asPlayer();
		final Creature attacker = event.getAttacker();
		final Player killer = attacker != null ? (attacker.isPlayer() ? attacker.asPlayer() : (attacker.isSummon() ? attacker.asSummon().getOwner() : null)) : null;
		
		final long endTime = deadPlayer.getVariables().getLong("MAFIA_LAUNDERING_CAST_END_TIME", 0);
		final boolean isLaundering = System.currentTimeMillis() < endTime;
		
		deadPlayer.getVariables().remove("MAFIA_LAUNDERING_CAST_END_TIME");
		
		final Item bloodCoins = deadPlayer.getInventory().getItemByItemId(BLOODSTAINED_COIN_ID);
		if ((bloodCoins == null) || (bloodCoins.getCount() <= 0))
		{
			return;
		}
		
		final long totalCoins = bloodCoins.getCount();
		
		if (isLaundering)
		{
			// High-risk death: Drop 100% coins on ground.
			final Item droppedItem = deadPlayer.getInventory().dropItem(ItemProcessType.DROP, bloodCoins.getObjectId(), totalCoins, deadPlayer, null);
			if (droppedItem != null)
			{
				droppedItem.dropMe(deadPlayer, deadPlayer.getX(), deadPlayer.getY(), deadPlayer.getZ());
				
				// Sync variable and HUD.
				deadPlayer.getVariables().set("BLOODSTAINED_COUNT", 0);
				deadPlayer.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(deadPlayer, -1, -1), true);
				
				deadPlayer.sendMessage("You died while laundering! All your " + totalCoins + " Bloodstained Coins dropped on the ground!");
				if (killer != null)
				{
					killer.sendMessage(deadPlayer.getName() + " died while laundering and dropped all " + totalCoins + " Bloodstained Coins on the ground!");
				}
			}
		}
		else if ((killer != null) && (killer != deadPlayer))
		{
			// Normal PvP death: transfer 25% directly.
			final long toSteal = Math.max(1, totalCoins / 4);
			if (deadPlayer.destroyItemByItemId(ItemProcessType.DROP, BLOODSTAINED_COIN_ID, toSteal, deadPlayer, true))
			{
				killer.addItem(ItemProcessType.REWARD, BLOODSTAINED_COIN_ID, toSteal, killer, true);
				
				final long deadRemaining = deadPlayer.getInventory().getInventoryItemCount(BLOODSTAINED_COIN_ID, -1);
				final long killerTotal = killer.getInventory().getInventoryItemCount(BLOODSTAINED_COIN_ID, -1);
				
				deadPlayer.getVariables().set("BLOODSTAINED_COUNT", deadRemaining);
				killer.getVariables().set("BLOODSTAINED_COUNT", killerTotal);
				
				if (deadRemaining > 0)
				{
					deadPlayer.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(deadPlayer, BLOODSTAINED_COIN_ID, deadRemaining), true);
				}
				else
				{
					deadPlayer.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(deadPlayer, -1, -1), true);
				}
				killer.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(killer, BLOODSTAINED_COIN_ID, killerTotal), true);
				
				killer.sendMessage("You stole " + toSteal + " Bloodstained Coins from " + deadPlayer.getName() + "!");
				deadPlayer.sendMessage("Your killer " + killer.getName() + " stole " + toSteal + " Bloodstained Coins from you!");
			}
		}
	}
	
	/**
	 * Handles the logic that occurs when an {@code Npc} is killed.<br>
	 * This method triggers specific events based on which NPC was defeated.<br>
	 * It manages loot distribution, spawning new mobs, and updating instance states.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates whether the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (killer == null)
		{
			return;
		}
		
		final Instance instance = npc.getInstanceWorld();
		if ((instance == null) || (InstanceManager.getInstance().getInstance(instance.getId()) == null))
		{
			return;
		}
		
		final int npcId = npc.getId();
		switch (npcId)
		{
			case MONIK_ID: // Monik - Elite Mafioso / Raid Boss
			{
				int plazaNum = 1;
				double minDistance = Double.MAX_VALUE;
				
				for (int i = 0; i < 4; i++)
				{
					final double dist = npc.calculateDistance3D(PLAZA_CENTERS[i][0], PLAZA_CENTERS[i][1], PLAZA_CENTERS[i][2]);
					if (dist < minDistance)
					{
						minDistance = dist;
						plazaNum = i + 1;
					}
				}
				
				// Spawn mapped Novice Dices, Marik and Ops Members for the corresponding plaza.
				for (int i = 1; i <= 4; i++)
				{
					for (Npc spawnedNpc : instance.spawnGroup("MafiaSecretNoviceDices_Plaza_" + plazaNum + "_Altar_" + i))
					{
						if ((spawnedNpc != null) && (spawnedNpc.getId() == NOVICE_DICE_ID))
						{
							configureDice(spawnedNpc, 1);
						}
					}
				}
				
				instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.ELITE_MAFIOSO_IS_DEFEATED_THE_NOVICE_S_DICE_HAS_APPEARED_IN_THE_SQUARE, ExShowScreenMessage.TOP_CENTER, 7000));
				break;
			}
			case LORENCI_ID:
			{
				MafiaSecretLootManager.onLorenciDeath(npc, killer);
				
				// Open Manor Doors closest to Lorenci.
				int[] closestGroup = null;
				double minDistance = Double.MAX_VALUE;
				
				final int[][] doorGroups =
				{
					MANOR_DOOR_1_IDS,
					MANOR_DOOR_2_IDS,
					MANOR_DOOR_3_IDS,
					MANOR_DOOR_4_IDS
				};
				for (int[] group : doorGroups)
				{
					final Door door = instance.getDoor(group[0]);
					if (door != null)
					{
						final double dist = npc.calculateDistance3D(door);
						if (dist < minDistance)
						{
							minDistance = dist;
							closestGroup = group;
						}
					}
				}
				
				if (closestGroup != null)
				{
					for (int doorId : closestGroup)
					{
						instance.openCloseDoor(doorId, true);
					}
				}
				
				// Spawn Adept's Dices, Manor Mobs, and Emily Raid Boss if not already spawned inside this instance.
				if (instance.getParameters().getInt("MANOR_SPAWNED", 0) == 0)
				{
					instance.getParameters().set("MANOR_SPAWNED", 1);
					for (int i = 1; i <= 4; i++)
					{
						instance.spawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Casino_Area_" + i);
					}
					instance.spawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Casino_Center_Area");
					for (Npc adeptDice : instance.spawnGroup("MafiaSecretAdeptDices_Manor"))
					{
						configureDice(adeptDice, 1);
					}
					for (int i = 1; i <= 4; i++)
					{
						instance.spawnGroup("MafiaSecretRaidBossEmily_MafiaSecretHideout_Casino_Area_" + i);
					}
					instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.A_LOT_OF_MAFIOSOS_HAVE_APPEARED_INSIDE_THE_MANOR, ExShowScreenMessage.TOP_CENTER, 7000));
				}
				break;
			}
			case LUCIANO_ID:
			{
				// Distribute rewards and coupons via Loot Manager.
				MafiaSecretLootManager.onLucianoDeath(npc, killer);
				
				// Despawn all main spawn groups to stop any active respawn tasks.
				for (int i = 1; i <= 4; i++)
				{
					instance.despawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Plaza_" + i);
					instance.despawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Plaza_" + i + "_Anteroom_1");
					instance.despawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Plaza_" + i + "_Anteroom_2");
					instance.despawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Plaza_" + i + "_Anteroom_3");
					instance.despawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Casino_Area_" + i);
				}
				instance.despawnGroup("MafiaSecretMonsters_MafiaSecretHideout_Casino_Center_Area");
				for (int i = 1; i <= 4; i++)
				{
					for (int j = 1; j <= 4; j++)
					{
						instance.despawnGroup("MafiaSecretNoviceDices_Plaza_" + i + "_Altar_" + j);
					}
				}
				instance.despawnGroup("MafiaSecretAdeptDices_Manor");
				
				// Erase all remaining monsters/NPCs in the instance and stop their respawns.
				for (Npc instanceNpc : instance.getNpcs())
				{
					if ((instanceNpc != null) && (instanceNpc != npc))
					{
						final Spawn spawn = instanceNpc.getSpawn();
						if (spawn != null)
						{
							spawn.stopRespawn();
						}
						instanceNpc.deleteMe();
					}
				}
				
				// Spawn Agent Delta.
				addSpawn(AGENT_DELTA_ID, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading(), false, 0, true, instance.getId());
				instance.broadcastPacket(new ExShowScreenMessage(NpcStringId.THE_MAFIA_S_SECRET_HIDEOUT_IS_ABOUT_TO_CLOSE_FIND_BLACK_TRACKER_AGENT_DELTA_AND_COME_BACK, ExShowScreenMessage.TOP_CENTER, 9000));
				
				// Set 3-minute grace exit period and show the 3-minute countdown clock.
				instance.setDuration(3);
				for (Player activeChar : instance.getPlayers())
				{
					if (activeChar != null)
					{
						activeChar.sendPacket(new ExSendUIEvent(activeChar, false, false, 180, 0, NpcStringId.TIME_LEFT));
					}
				}
				break;
			}
			default:
			{
				// Handle normal mobs killed inside the instance.
				for (int normalId : NORMAL_MOB_IDS)
				{
					if (npcId == normalId)
					{
						MafiaSecretLootManager.onNormalMobKill(npc, killer);
						break;
					}
				}
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} speaks to an {@code Npc} for the first time.<br>
	 * This method returns {@code null} if the {@code Npc} is one of the dice types.<br>
	 * Otherwise, it calls the superclass implementation.
	 * @param npc The {@code Npc} being spoken to.
	 * @param player The {@code Player} who initiated the talk.
	 * @return The dialogue string or {@code null}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		if ((npcId == NOVICE_DICE_ID) || (npcId == ADEPT_DICE_ID) || (npcId == EXPERT_DICE_ID))
		{
			return null;
		}
		
		return super.onFirstTalk(npc, player);
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks specific NPC IDs to determine if special dialogue should be shown.<br>
	 * If the NPC is not a dice or a specific agent, it uses the default behavior.
	 * @param npc The {@code Npc} that was interacted with.
	 * @param player The {@code Player} who initiated the talk.
	 * @return A {@code String} representing the dialogue result or {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final int npcId = npc.getId();
		if ((npcId == NOVICE_DICE_ID) || (npcId == ADEPT_DICE_ID) || (npcId == EXPERT_DICE_ID))
		{
			return null;
		}
		
		if (npcId == AGENT_DELTA_ID)
		{
			final NpcHtmlMessage html = new NpcHtmlMessage(npc.getObjectId());
			html.setFile(player, "data/html/default/34626.htm");
			player.sendPacket(html);
			return null;
		}
		
		return super.onTalk(npc, player);
	}
	
	/**
	 * Handles specific custom events for the instance.<br>
	 * Processes coin exchanges and player movement.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the NPC.
	 * @return A {@code String} result or {@code null}.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equalsIgnoreCase("talk_op"))
		{
			// Exchanging Bloodstained Coins for Mysterious Golden Coins.
			final long count = player.getInventory().getInventoryItemCount(BLOODSTAINED_COIN_ID, -1);
			if (count > 0)
			{
				final long reward = (long) (count * EXCHANGE_PERCENTAGE);
				final int percentage = (int) (EXCHANGE_PERCENTAGE * 100);
				if (player.destroyItemByItemId(ItemProcessType.FEE, BLOODSTAINED_COIN_ID, count, player, true))
				{
					if (reward > 0)
					{
						player.addItem(ItemProcessType.REWARD, MYSTERIOUS_COIN_ID, reward, player, true);
					}
					
					// Update overhead HUD and sync variables.
					player.getVariables().set("BLOODSTAINED_COUNT", 0);
					player.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(player, -1, -1), true);
					player.sendMessage("You exchanged " + count + " Bloodstained Coins for " + reward + " Mysterious Golden Coins. (" + percentage + "%)");
				}
			}
			
			final NpcHtmlMessage html = new NpcHtmlMessage(npc.getObjectId());
			html.setFile(player, "data/html/default/34626-1.htm");
			player.sendPacket(html);
			
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return null;
		}
		else if (event.equalsIgnoreCase("go_outside"))
		{
			final Instance worldInstance = npc.getInstanceWorld();
			if (worldInstance != null)
			{
				worldInstance.ejectPlayer(player);
				worldInstance.removePlayer(player);
			}
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles logic when a player logs into the game.<br>
	 * It sends HUD information and registers event listeners if the player is in the correct instance.<br>
	 * This method also synchronizes coin counts and grants specific skills to the player.
	 * @param event The {@code OnPlayerLogin} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		if (player == null)
		{
			return;
		}
		
		// Send matching zone HUD button if it is open.
		MatchingTimedHuntingZoneTaskManager.getInstance().sendHudInfo(player);
		
		if (player.isInInstance() && (player.getInstanceWorld().getTemplateId() == INSTANCE_TEMPLATE_ID))
		{
			final Instance instance = player.getInstanceWorld();
			// Re-register listeners.
			player.removeListenerIf(EventType.ON_CREATURE_DEATH, listener -> listener.getOwner() == this);
			player.removeListenerIf(EventType.ON_CREATURE_SKILL_USE, listener -> listener.getOwner() == this);
			player.removeListenerIf(EventType.ON_CREATURE_SKILL_FINISH_CAST, listener -> listener.getOwner() == this);
			player.removeListenerIf(EventType.ON_PLAYER_ITEM_ADD, listener -> listener.getOwner() == this);
			player.removeListenerIf(EventType.ON_PLAYER_ITEM_DESTROY, listener -> listener.getOwner() == this);
			player.removeListenerIf(EventType.ON_PLAYER_ITEM_TRANSFER, listener -> listener.getOwner() == this);
			player.removeListenerIf(EventType.ON_PLAYER_ITEM_DROP, listener -> listener.getOwner() == this);
			
			player.addListener(new ConsumerEventListener(player, EventType.ON_CREATURE_DEATH, (OnCreatureDeath ev) -> onPlayerDeath(ev, instance), this));
			player.addListener(new FunctionEventListener(player, EventType.ON_CREATURE_SKILL_USE, (OnCreatureSkillUse ev) -> onPlayerSkillUse(ev, instance), this));
			player.addListener(new ConsumerEventListener(player, EventType.ON_CREATURE_SKILL_FINISH_CAST, (OnCreatureSkillFinishCast ev) -> onPlayerSkillFinishCast(ev, instance), this));
			player.addListener(new ConsumerEventListener(player, EventType.ON_PLAYER_ITEM_ADD, (OnPlayerItemAdd ev) ->
			{
				if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
				{
					MafiaSecretLootManager.updatePlayerCoins(player);
				}
			}, this));
			player.addListener(new ConsumerEventListener(player, EventType.ON_PLAYER_ITEM_DESTROY, (OnPlayerItemDestroy ev) ->
			{
				if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
				{
					MafiaSecretLootManager.updatePlayerCoins(player);
				}
			}, this));
			player.addListener(new ConsumerEventListener(player, EventType.ON_PLAYER_ITEM_TRANSFER, (OnPlayerItemTransfer ev) ->
			{
				if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
				{
					MafiaSecretLootManager.updatePlayerCoins(player);
				}
			}, this));
			player.addListener(new ConsumerEventListener(player, EventType.ON_PLAYER_ITEM_DROP, (OnPlayerItemDrop ev) ->
			{
				if (ev.getItem().getId() == BLOODSTAINED_COIN_ID)
				{
					MafiaSecretLootManager.updatePlayerCoins(player);
				}
			}, this));
			
			// Sync visual coins HUD
			final long count = player.getInventory().getInventoryItemCount(BLOODSTAINED_COIN_ID, -1);
			player.getVariables().set("BLOODSTAINED_COUNT", count);
			if (count > 0)
			{
				player.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(player, BLOODSTAINED_COIN_ID, count), true);
			}
			else
			{
				player.broadcastPacket(new ExMatchingInZoneTeamBattlePvPveItemInfo(player, -1, -1), true);
			}
			
			// Grant laundering skill
			if (player.getKnownSkill(MONEY_LAUNDERING_SKILL_ID) == null)
			{
				player.addSkill(SkillData.getInstance().getSkill(MONEY_LAUNDERING_SKILL_ID, 1), false);
			}
		}
	}
	
	/**
	 * Configures the visual and behavioral properties of a dice {@code Npc}.<br>
	 * This method makes the {@code Npc} invulnerable and non-interactable.<br>
	 * It also applies the specified display effect to the object.
	 * @param dice The {@code Npc} instance to configure.
	 * @param displayEffect The integer ID of the effect to show on the {@code Npc}.
	 */
	private void configureDice(Npc dice, int displayEffect)
	{
		if (dice != null)
		{
			dice.setInvul(true);
			dice.disableCoreAI(true);
			dice.setRandomWalking(false);
			dice.setDisplayEffect(displayEffect);
			dice.setTargetable(false);
			dice.setTalkable(false);
			dice.broadcastInfo();
		}
	}
	
	/**
	 * Checks if a {@code Player} can enter the instance.<br>
	 * This method currently returns {@code true} for all players.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player is allowed to enter, otherwise {@code false}.
	 */
	public static boolean isAvailableToEnter(Player player)
	{
		return true;
	}
	
	/**
	 * This method serves as the entry point for the application.<br>
	 * It initializes a new instance of {@code MafiaSecretHideout}.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new MafiaSecretHideout();
	}
}
