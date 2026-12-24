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
package instances.PaganTemple;

import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ScheduledFuture;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.commons.time.SchedulingPattern;
import org.l2jmobius.gameserver.config.custom.InstanceSchedulesConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.instancezone.InstanceTemplate;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.events.holders.instance.OnInstanceStatusChange;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the logic and lifecycle of the {@code PaganTemple} instance.<br>
 * This class handles specific script events and behaviors for this location.
 * @author Index
 */
public class PaganTempleManager extends InstanceScript
{
	public static final int INSTANCE_TEMPLATE_ID = 1021;
	public static final int TIME_HUNTING_ZONE_ID = 28;
	
	public static final int NORMAL = 1;
	public static final int CLOSED = 2;
	public static final int ANDREAS_BOSS = 3;
	public static final int ANDREAS_DEAD = 4;
	
	public static final String VARIABLE_TRIOLS_REVALATION_USES = "TRIOLS_REVALATION";
	public static final String VARIABLE_PLAYERS_FIGHT_LIST = "PLAYERS_FIGHT_LIST";
	public static final String VARIABLE_ANDREAS_BOSS_THINK_TASK = "ANDREAS_BOSS_THINK_TASK";
	public static final String VARIABLE_ANDREAS_BOSS_GUARD_SPAWN_PERCENT = "ANDREAS_BOSS_GUARD_SPAWN_PERCENT";
	
	private static final String VARIABLE_ELITE_MONSTER_SPAWNED_01 = "ELITE_MONSTER_SPAWNED_01";
	private static final String VARIABLE_ELITE_MONSTER_SPAWNED_02 = "ELITE_MONSTER_SPAWNED_02";
	private static final String TASK_SPAWN_ANDREAS = "SPAWN_ANDREAS";
	private static final String TASK_SPAWN_ELITE_01 = "TASK_ELITE_MONSTER_SPAWN_01";
	private static final String TASK_SPAWN_ELITE_02 = "TASK_ELITE_MONSTER_SPAWN_02";
	
	private static final SchedulingPattern PATTERN_ELITE_MONSTER_01 = new SchedulingPattern("0 18 * * 5");
	private static final SchedulingPattern PATTERN_ELITE_MONSTER_02 = new SchedulingPattern("0 22 * * 5");
	private static final SchedulingPattern PATTERN_SPAWN_ANDREAS = new SchedulingPattern("0 22 * * 5");
	
	private static final SchedulingPattern PATTERN_START_OF_ZONE = new SchedulingPattern("0 0 * * 1");
	public static final SchedulingPattern PATTERN_END_OF_ZONE = new SchedulingPattern("0 0 * * 6");
	private static final String TASK_START_ZONE = "ACTIVE_ZONE";
	private static final String TASK_END_ZONE = "DE_ACTIVE_ZONE";
	
	/**
	 * Initializes a new instance of the {@code PaganTempleManager}.<br>
	 * This constructor registers the required event handlers for the temple.<br>
	 * It sets up the logic for instance creation and entry.
	 */
	public PaganTempleManager()
	{
		super(INSTANCE_TEMPLATE_ID);
		addInstanceCreatedId(INSTANCE_TEMPLATE_ID);
		addInstanceEnterId(INSTANCE_TEMPLATE_ID);
		setInstanceStatusChangeId(this::onInstanceStatusChange, INSTANCE_TEMPLATE_ID);
	}
	
	/**
	 * Initializes the Pagan Temple instance data.<br>
	 * This method retrieves the {@code InstanceTemplate} using {@code INSTANCE_TEMPLATE_ID}.<br>
	 * It creates a new {@code Instance} and triggers the {@code onInstanceCreated} logic.
	 */
	@Override
	protected void onLoad()
	{
		super.onLoad();
		final InstanceTemplate paganInstanceTemplate = InstanceManager.getInstance().getInstanceTemplate(INSTANCE_TEMPLATE_ID);
		if (paganInstanceTemplate == null)
		{
			return;
		}
		
		final Instance paganInstance = new Instance(INSTANCE_TEMPLATE_ID, paganInstanceTemplate, null);
		onInstanceCreated(paganInstance, null);
	}
	
	/**
	 * This method is called when a new instance is created.<br>
	 * It checks if the instance is available for entry.<br>
	 * The status of the {@code Instance} is updated to either {@code CLOSED} or {@code NORMAL}.
	 * @param instance The {@code Instance} that was just created.
	 * @param player The {@code Player} who triggered the creation.
	 */
	@Override
	public void onInstanceCreated(Instance instance, Player player)
	{
		super.onInstanceCreated(instance, player);
		
		if (!isAvailableToEnter(null))
		{
			changeStatusOfInstance(instance, CLOSED);
		}
		else
		{
			changeStatusOfInstance(instance, NORMAL);
		}
	}
	
	/**
	 * Handles logic when a {@code Player} enters an {@code Instance}.<br>
	 * It checks if the instance is open and if the player is allowed to enter.<br>
	 * If requirements are not met, the player is ejected from the instance.
	 * @param player The {@code Player} attempting to enter the instance.
	 * @param instance The {@code Instance} being entered.
	 */
	@Override
	public void onInstanceEnter(Player player, Instance instance)
	{
		if ((instance.getStatus() == CLOSED) || !isAvailableToEnter(player))
		{
			instance.ejectPlayer(player);
			return;
		}
		
		super.onInstanceEnter(player, instance);
	}
	
	/**
	 * Handles the spawning and despawning of elite monsters within an instance.<br>
	 * It updates instance parameters based on whether the first or second set of monsters is active.
	 * @param instance The {@code Instance} where the action occurs.
	 * @param isFirst Determines if the logic applies to the first group of monsters.
	 * @param spawn If {@code true}, it spawns elite monsters; otherwise, it despawns them.
	 */
	private void actionForEliteMonsters(Instance instance, boolean isFirst, boolean spawn)
	{
		if ((instance == null) || !isAvailableToEnter(null))
		{
			return;
		}
		
		if (spawn)
		{
			if (isFirst)
			{
				instance.setParameter(VARIABLE_ELITE_MONSTER_SPAWNED_01, true);
				spawnNpcsGroup(instance, "hall_prime_01", false, false);
				spawnNpcsGroup(instance, "left_01_hall_01_prime", false, false);
				spawnNpcsGroup(instance, "left_02_hall_01_prime", false, false);
				spawnNpcsGroup(instance, "right_01_hall_01_prime", false, false);
				spawnNpcsGroup(instance, "right_02_hall_01_prime", false, false);
				deSpawnNpcGroup(instance, "hall_no_prime_01");
				deSpawnNpcGroup(instance, "Left_first_rooms_in_the_first_hall");
				deSpawnNpcGroup(instance, "Right_first_rooms_in_the_first_hall");
			}
			else
			{
				instance.setParameter(VARIABLE_ELITE_MONSTER_SPAWNED_02, true);
				spawnNpcsGroup(instance, "hall_prime_02", false, false);
				spawnNpcsGroup(instance, "left_02_room_02_prime_02", false, false);
				spawnNpcsGroup(instance, "right_02_room_02_prime_02", false, false);
				deSpawnNpcGroup(instance, "hall_no_prime_02");
				deSpawnNpcGroup(instance, "Left_side_of_the_second_room");
				deSpawnNpcGroup(instance, "Right_side_of_the_second_room");
				deSpawnNpcGroup(instance, "Left_second_rooms_in_the_first_hall");
				deSpawnNpcGroup(instance, "Right_second_rooms_in_the_first_hall");
			}
		}
		else
		{
			if (isFirst)
			{
				instance.setParameter(VARIABLE_ELITE_MONSTER_SPAWNED_01, false);
				deSpawnNpcGroup(instance, "hall_prime_01");
				deSpawnNpcGroup(instance, "left_01_hall_01_prime");
				deSpawnNpcGroup(instance, "left_02_hall_01_prime");
				deSpawnNpcGroup(instance, "right_01_hall_01_prime");
				deSpawnNpcGroup(instance, "right_02_hall_01_prime");
				spawnNpcsGroup(instance, "hall_no_prime_01", false, false);
				spawnNpcsGroup(instance, "Left_first_rooms_in_the_first_hall", false, false);
				spawnNpcsGroup(instance, "Right_first_rooms_in_the_first_hall", false, false);
			}
			else
			{
				instance.setParameter(VARIABLE_ELITE_MONSTER_SPAWNED_02, false);
				deSpawnNpcGroup(instance, "hall_prime_02");
				deSpawnNpcGroup(instance, "left_02_room_02_prime_02");
				deSpawnNpcGroup(instance, "right_02_room_02_prime_02");
				spawnNpcsGroup(instance, "hall_no_prime_02", false, false);
				spawnNpcsGroup(instance, "Left_side_of_the_second_room", false, false);
				spawnNpcsGroup(instance, "Right_side_of_the_second_room", false, false);
				spawnNpcsGroup(instance, "Left_second_rooms_in_the_first_hall", false, false);
				spawnNpcsGroup(instance, "Right_second_rooms_in_the_first_hall", false, false);
			}
		}
	}
	
	/**
	 * Handles logic changes when the instance status is updated.<br>
	 * This method manages NPC spawning, door states, and tasks based on the current world status.<br>
	 * It reacts to transitions between {@code NORMAL}, {@code CLOSED}, {@code ANDREAS_BOSS}, and {@code ANDREAS_DEAD} states.
	 * @param event The {@code OnInstanceStatusChange} event containing the updated instance information.
	 */
	public void onInstanceStatusChange(OnInstanceStatusChange event)
	{
		final Instance world = event.getWorld();
		if (world == null)
		{
			return;
		}
		
		switch (world.getStatus())
		{
			case NORMAL:
			{
				if (!isAvailableToEnter(null))
				{
					changeStatusOfInstance(world, CLOSED);
					return;
				}
				
				final int worldId = world.getId();
				openDoor(19160010, worldId);
				openDoor(19160011, worldId);
				spawnNpcsGroup(world, "hall_no_prime_01", false, false);
				spawnNpcsGroup(world, "Left_second_rooms_in_the_first_hall", false, false);
				spawnNpcsGroup(world, "Right_second_rooms_in_the_first_hall", false, false);
				spawnNpcsGroup(world, "hall_no_prime_02", false, false);
				spawnNpcsGroup(world, "Left_first_rooms_in_the_first_hall", false, false);
				spawnNpcsGroup(world, "Right_first_rooms_in_the_first_hall", false, false);
				
				final int dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
				final int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
				if ((dayOfWeek == Calendar.FRIDAY) && (currentHour >= 22))
				{
					changeStatusOfInstance(world, ANDREAS_BOSS);
				}
				else
				{
					createTask(world, TASK_SPAWN_ANDREAS, ThreadPool.schedule(() -> changeStatusOfInstance(world, ANDREAS_BOSS), PATTERN_SPAWN_ANDREAS.nextFromNow()));
				}
				
				if ((dayOfWeek == Calendar.FRIDAY) && (currentHour >= 18))
				{
					actionForEliteMonsters(world, true, true);
				}
				else
				{
					actionForEliteMonsters(world, true, false);
					createTask(world, TASK_SPAWN_ELITE_01, ThreadPool.schedule(() -> actionForEliteMonsters(world, true, true), PATTERN_ELITE_MONSTER_01.nextFromNow()));
				}
				
				if ((dayOfWeek == Calendar.FRIDAY) && (currentHour >= 22))
				{
					actionForEliteMonsters(world, false, true);
				}
				else
				{
					actionForEliteMonsters(world, false, false);
					createTask(world, TASK_SPAWN_ELITE_02, ThreadPool.schedule(() -> actionForEliteMonsters(world, false, true), PATTERN_ELITE_MONSTER_02.nextFromNow()));
				}
				
				if (!InstanceSchedulesConfig.INSTANCES_ALWAYS_AVAILABLE && (InstanceSchedulesConfig.getInstanceRule(INSTANCE_TEMPLATE_ID) == null) && (InstanceSchedulesConfig.getTimedZoneRule(TIME_HUNTING_ZONE_ID) == null))
				{
					createTask(world, TASK_END_ZONE, ThreadPool.schedule(() -> changeStatusOfInstance(world, CLOSED), PATTERN_END_OF_ZONE.nextFromNow()));
				}
				else
				{
					createTask(world, TASK_END_ZONE, ThreadPool.scheduleAtFixedRate(() ->
					{
						if (!isAvailableToEnter(null))
						{
							changeStatusOfInstance(world, CLOSED);
						}
					}, 60_000L, 60_000L));
				}
				break;
			}
			case CLOSED:
			{
				for (Player player : world.getPlayers())
				{
					world.ejectPlayer(player);
				}
				
				final int worldId = world.getId();
				closeDoor(19160010, worldId);
				closeDoor(19160011, worldId);
				deSpawnNpcGroup(world, "ESCORT");
				deSpawnNpcGroup(world, "BLOODY_ADREAS");
				deSpawnNpcGroup(world, "NORMAL_ADREAS");
				deSpawnNpcGroup(world, "AKOLYTH_GUARD_01");
				deSpawnNpcGroup(world, "AKOLYTH_GUARD_CENTER_LEFT");
				deSpawnNpcGroup(world, "AKOLYTH_GUARD_CENTER_RIGHT");
				deSpawnNpcGroup(world, "AKOLYTH_GUARD_FAR_LEFT");
				deSpawnNpcGroup(world, "AKOLYTH_GUARD_FAR_RIGHT");
				
				deSpawnNpcGroup(world, "hall_prime_02");
				deSpawnNpcGroup(world, "left_02_room_02_prime_02");
				deSpawnNpcGroup(world, "right_02_room_02_prime_02");
				deSpawnNpcGroup(world, "hall_no_prime_01");
				deSpawnNpcGroup(world, "Left_first_rooms_in_the_first_hall");
				deSpawnNpcGroup(world, "Right_first_rooms_in_the_first_hall");
				deSpawnNpcGroup(world, "hall_no_prime_02");
				deSpawnNpcGroup(world, "Left_side_of_the_second_room");
				deSpawnNpcGroup(world, "Right_side_of_the_second_room");
				deSpawnNpcGroup(world, "Left_second_rooms_in_the_first_hall");
				deSpawnNpcGroup(world, "Right_second_rooms_in_the_first_hall");
				deSpawnNpcGroup(world, "hall_prime_01");
				deSpawnNpcGroup(world, "left_01_hall_01_prime");
				deSpawnNpcGroup(world, "left_02_hall_01_prime");
				deSpawnNpcGroup(world, "right_01_hall_01_prime");
				deSpawnNpcGroup(world, "right_02_hall_01_prime");
				
				world.setParameter(VARIABLE_ELITE_MONSTER_SPAWNED_01, false);
				world.setParameter(VARIABLE_ELITE_MONSTER_SPAWNED_02, false);
				world.setParameter(VARIABLE_TRIOLS_REVALATION_USES, 0);
				world.getParameters().remove(VARIABLE_PLAYERS_FIGHT_LIST);
				
				// DO NOT STOP TASK_END_ZONE BECAUSE IT WILL BREAK THIS RUNNING.
				stopTask(world, TASK_END_ZONE, true, false);
				stopTask(world, VARIABLE_ANDREAS_BOSS_THINK_TASK, true, true);
				stopTask(world, TASK_SPAWN_ELITE_01, true, true);
				stopTask(world, TASK_SPAWN_ELITE_02, true, true);
				if (!InstanceSchedulesConfig.INSTANCES_ALWAYS_AVAILABLE && (InstanceSchedulesConfig.getInstanceRule(INSTANCE_TEMPLATE_ID) == null) && (InstanceSchedulesConfig.getTimedZoneRule(TIME_HUNTING_ZONE_ID) == null))
				{
					createTask(world, TASK_START_ZONE, ThreadPool.schedule(() -> changeStatusOfInstance(world, NORMAL), PATTERN_START_OF_ZONE.nextFromNow()));
				}
				else
				{
					createTask(world, TASK_START_ZONE, ThreadPool.scheduleAtFixedRate(() ->
					{
						if (isAvailableToEnter(null))
						{
							changeStatusOfInstance(world, NORMAL);
						}
					}, 60_000L, 60_000L));
				}
				break;
			}
			case ANDREAS_BOSS:
			{
				spawnNpcGroup(world, "ESCORT", false, false);
				spawnNpcGroup(world, (getRandomBoolean() ? "BLOODY_ADREAS" : "NORMAL_ADREAS"), false, true);
				break;
			}
			case ANDREAS_DEAD:
			{
				break;
			}
		}
	}
	
	/**
	 * Updates the current status of a specific instance.<br>
	 * This method checks if the {@code world} is valid and different from the target {@code status}.<br>
	 * It then updates the {@code INSTANCE_STATUS} parameter and triggers an {@code OnInstanceStatusChange} event.
	 * @param world The {@code Instance} object to modify.
	 * @param status The new integer status value to apply.
	 */
	private void changeStatusOfInstance(Instance world, int status)
	{
		if (world == null)
		{
			return;
		}
		
		if (world.getStatus() == status)
		{
			return;
		}
		
		world.setParameter("INSTANCE_STATUS", status);
		onInstanceStatusChange(new OnInstanceStatusChange(world, status));
	}
	
	/**
	 * Registers a scheduled task for a specific instance.<br>
	 * This method stops any existing task with the same name before saving the new one.<br>
	 * The task is stored in the instance parameters.
	 * @param world The {@code Instance} where the task will be registered.
	 * @param name The unique identifier for the task.
	 * @param task The {@code ScheduledFuture} object to be stored.
	 */
	private void createTask(Instance world, String name, ScheduledFuture<?> task)
	{
		if ((world == null) || (name == null) || (task == null))
		{
			return;
		}
		
		stopTask(world, name, true, false);
		world.getParameters().set(name, task);
	}
	
	/**
	 * Stops a scheduled task associated with an instance.<br>
	 * It cancels the task if it is currently running and optionally removes it from the parameters.
	 * @param world The {@code Instance} where the task is located.
	 * @param name The unique name of the task in the parameters.
	 * @param removeFromParams Set to {@code true} to remove the task from the instance parameters.
	 * @param stopIfRunning Set to {@code true} to cancel the task even if it is already running.
	 */
	private void stopTask(Instance world, String name, boolean removeFromParams, boolean stopIfRunning)
	{
		final StatSet params = world.getParameters();
		if (params.contains(name))
		{
			final ScheduledFuture<?> scheduledFuture = params.getObject(name, ScheduledFuture.class, null);
			if (scheduledFuture != null)
			{
				scheduledFuture.cancel(stopIfRunning);
			}
			
			if (removeFromParams)
			{
				params.remove(name);
			}
		}
	}
	
	/**
	 * Spawns a group of {@code Npc} entities into the specified world.<br>
	 * This method handles logic for checking existing NPCs and managing respawn states.
	 * @param world The {@code Instance} where the NPCs will be spawned.
	 * @param groupSpawnName The unique name identifying the NPC group to spawn.
	 * @param canDuplicate Determines if new NPCs should be created even if others are alive.
	 * @param stopRespawn If {@code true}, it disables respawning for all newly spawned NPCs.
	 * @return A {@code List} of the spawned {@code Npc} objects.
	 */
	public static List<Npc> spawnNpcsGroup(Instance world, String groupSpawnName, boolean canDuplicate, boolean stopRespawn)
	{
		if ((world == null) || (groupSpawnName == null))
		{
			return Collections.emptyList();
		}
		
		List<Npc> spawnedNpcs;
		if (!canDuplicate)
		{
			spawnedNpcs = world.getNpcsOfGroup(groupSpawnName);
			boolean isAllDead = true;
			for (Npc npc : spawnedNpcs)
			{
				if (npc.isDead() || npc.isDecayed())
				{
					continue;
				}
				
				isAllDead = false;
				break;
			}
			
			if (isAllDead)
			{
				deSpawnNpcGroup(world, groupSpawnName);
				spawnedNpcs = Collections.emptyList();
			}
			
			spawnedNpcs = spawnedNpcs.isEmpty() ? world.spawnGroup(groupSpawnName) : spawnedNpcs;
		}
		else
		{
			spawnedNpcs = world.spawnGroup(groupSpawnName);
		}
		
		if (stopRespawn)
		{
			for (Npc npc : spawnedNpcs)
			{
				Spawn spawn = npc == null ? null : npc.getSpawn();
				if (spawn != null)
				{
					spawn.stopRespawn();
				}
			}
		}
		
		return spawnedNpcs;
	}
	
	/**
	 * Spawns a group of {@code Npc} entities into the specified world.<br>
	 * This method handles the creation logic based on the provided spawn name and rules.
	 * @param world The {@code Instance} where the NPCs will be spawned.
	 * @param groupSpawnName The unique identifier for the NPC group to spawn.
	 * @param canDuplicate Determines if the group can be duplicated during spawning.
	 * @param stopRespawn Sets whether to disable respawning for this group.
	 * @return The first {@code Npc} from the spawned group, or {@code null} if no NPCs were created.
	 */
	public static Npc spawnNpcGroup(Instance world, String groupSpawnName, boolean canDuplicate, boolean stopRespawn)
	{
		final List<Npc> npcs = spawnNpcsGroup(world, groupSpawnName, canDuplicate, stopRespawn);
		return npcs.isEmpty() ? null : npcs.get(0);
	}
	
	/**
	 * Removes a specific group of NPCs from the world.<br>
	 * This method calls {@code despawnGroup} on the provided {@code Instance}.<br>
	 * It returns immediately if either parameter is {@code null}.
	 * @param world The {@code Instance} where the NPCs are located.
	 * @param groupSpawnName The unique name of the NPC group to remove.
	 */
	public static void deSpawnNpcGroup(Instance world, String groupSpawnName)
	{
		if ((world == null) || (groupSpawnName == null))
		{
			return;
		}
		
		world.despawnGroup(groupSpawnName);
	}
	
	/**
	 * Checks if a {@code Player} is allowed to enter the instance.<br>
	 * This method currently returns {@code true} for all players.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player can enter, {@code false} otherwise.
	 */
	public static boolean isAvailableToEnter(Player player)
	{
		return InstanceSchedulesConfig.isInstanceOpenNow(INSTANCE_TEMPLATE_ID) && InstanceSchedulesConfig.isTimedZoneOpenNow(TIME_HUNTING_ZONE_ID, true);
	}
	
	/**
	 * This method serves as the entry point for the {@code PaganTempleManager} class.<br>
	 * It initializes a new instance of the manager to start the script logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new PaganTempleManager();
	}
}
