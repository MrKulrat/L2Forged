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
package instances.KelbimFortress;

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
 * Manages the logic and lifecycle for the {@code KelbimFortress} instance.<br>
 * This class handles specific script events and behaviors unique to this fortress.
 * @author Index
 */
public class KelbimFortressManager extends InstanceScript
{
	public static final int INSTANCE_TEMPLATE_ID = 1020;
	public static final int TIME_HUNTING_ZONE_ID = 27;
	
	public static final int NORMAL = 1;
	public static final int CLOSED = 2;
	public static final int KELBIM_FIRST = 3;
	public static final int KELBIM_SECOND = 4;
	public static final int KELBIM_DEAD = 5;
	
	public static final String TASK_KELBIM_CHECK_STATUS = "KELBIM_CHECK_STATUS";
	public static final String VARIABLE_KELBIM_GUARD_STATUS = "KELBIM_GUARD_STATUS";
	public static final String VARIABLE_KELBIM_SECOND_MOVIE = "KELBIM_SECOND_MOVIE";
	
	private static final String VARIABLE_ELITE_MONSTER_SPAWNED = "ELITE_MONSTER_SPAWNED";
	
	private static final SchedulingPattern PATTERN_START_OF_ZONE = new SchedulingPattern("0 0 * * 1");
	private static final SchedulingPattern PATTERN_END_OF_ZONE = new SchedulingPattern("0 0 * * 6");
	private static final String TASK_START_ZONE = "ACTIVE_ZONE";
	private static final String TASK_END_ZONE = "DE_ACTIVE_ZONE";
	
	private static final SchedulingPattern PATTERN_SPAWN_ELITE_MONSTER = new SchedulingPattern("0 18 * * 5");
	private static final SchedulingPattern PATTERN_SPAWN_KELBIM_BOSS = new SchedulingPattern("0 22 * * 5");
	private static final String TASK_SPAWN_ELITE = "SPAWN_ELITE";
	private static final String TASK_SPAWN_KELBIM = "SPAWN_KELBIM";
	
	/**
	 * Initializes a new instance of the {@code KelbimFortressManager}.<br>
	 * This constructor registers the required event handlers for the fortress.<br>
	 * It sets up the IDs for instance creation and entry events.
	 */
	public KelbimFortressManager()
	{
		super(INSTANCE_TEMPLATE_ID);
		addInstanceCreatedId(INSTANCE_TEMPLATE_ID);
		addInstanceEnterId(INSTANCE_TEMPLATE_ID);
		setInstanceStatusChangeId(this::onInstanceStatusChange, INSTANCE_TEMPLATE_ID);
	}
	
	/**
	 * Initializes the instance when the server starts.<br>
	 * It retrieves the template for {@code INSTANCE_TEMPLATE_ID}.<br>
	 * If found, it creates a new {@code Instance} and registers it with {@code InstanceManager}.
	 */
	@Override
	protected void onLoad()
	{
		final InstanceTemplate kelbimInstanceTemplate = InstanceManager.getInstance().getInstanceTemplate(INSTANCE_TEMPLATE_ID);
		if (kelbimInstanceTemplate == null)
		{
			return;
		}
		
		final Instance kelbimInstance = new Instance(INSTANCE_TEMPLATE_ID, kelbimInstanceTemplate, null);
		onInstanceCreated(kelbimInstance, null);
		InstanceManager.getInstance().register(kelbimInstance);
	}
	
	/**
	 * This method is called when a new {@code Instance} is created.<br>
	 * It checks if the instance is available for entry and sets its status accordingly.<br>
	 * It also closes specific doors within the instance.
	 * @param instance The {@code Instance} that was just created.
	 * @param player The {@code Player} who triggered the creation of this instance.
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
		
		final int instanceId = instance.getId();
		closeDoor(18190002, instanceId);
		closeDoor(18190004, instanceId);
		closeDoor(18190006, instanceId);
		closeDoor(18190008, instanceId);
		closeDoor(18190010, instanceId);
		closeDoor(18190012, instanceId);
	}
	
	/**
	 * This method is called when a {@code Player} enters an {@code Instance}.<br>
	 * It handles the initial logic for entering the specific fortress.
	 * @param player The {@code Player} who entered the instance.
	 * @param instance The {@code Instance} that was entered.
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
	 * Handles the spawning logic for elite monsters within an instance.<br>
	 * It updates the {@code VARIABLE_ELITE_MONSTER_SPAWNED} parameter based on the {@code spawn} flag.<br>
	 * This method manages the switching between standard and elite monster groups.
	 * @param instance The {@code Instance} where the action occurs.
	 * @param spawn A boolean indicating whether to trigger the elite monster spawn logic.
	 */
	private void actionForEliteMonsters(Instance instance, boolean spawn)
	{
		if ((instance == null) || !isAvailableToEnter(null))
		{
			return;
		}
		
		if (spawn)
		{
			instance.setParameter(VARIABLE_ELITE_MONSTER_SPAWNED, true);
			deSpawnNpcGroup(instance, "hottime_mobs");
			
			// TODO: ELITE MONSTERS HERE
			// instance.spawnGroup("");
		}
		else
		{
			instance.setParameter(VARIABLE_ELITE_MONSTER_SPAWNED, false);
			spawnNpcGroup(instance, "hottime_mobs", false, false);
			
			// TODO: ELITE MONSTERS HERE
			// instance.spawnGroup("");
		}
	}
	
	/**
	 * Handles logic changes when the instance status is updated.<br>
	 * This method updates doors, NPCs, and tasks based on the new {@code Instance} status.<br>
	 * It manages transitions between states like {@code NORMAL}, {@code CLOSED}, and boss phases.
	 * @param event The {@code OnInstanceStatusChange} event containing the updated world information.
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
				openDoor(18190002, worldId);
				openDoor(18190004, worldId);
				spawnNpcGroup(world, "PortSpot_01", false, false);
				spawnNpcGroup(world, "PortSpot_02", false, false);
				spawnNpcGroup(world, "2_Floor", false, false);
				spawnNpcGroup(world, "2_Floor_elite", false, false);
				spawnNpcGroup(world, "3_Floor_elite", false, false);
				
				final int dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
				final int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
				if ((dayOfWeek == Calendar.FRIDAY) && (currentHour >= 22))
				{
					changeStatusOfInstance(world, KELBIM_FIRST);
				}
				else
				{
					createTask(world, TASK_SPAWN_KELBIM, ThreadPool.schedule(() -> changeStatusOfInstance(world, KELBIM_FIRST), PATTERN_SPAWN_KELBIM_BOSS.nextFromNow()));
				}
				
				if ((dayOfWeek == Calendar.FRIDAY) && (currentHour >= 18))
				{
					actionForEliteMonsters(world, true);
				}
				else
				{
					createTask(world, TASK_SPAWN_ELITE, ThreadPool.schedule(() -> actionForEliteMonsters(world, true), PATTERN_SPAWN_ELITE_MONSTER.nextFromNow()));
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
				
				actionForEliteMonsters(world, false);
				deSpawnNpcGroup(world, "PortSpot_01");
				deSpawnNpcGroup(world, "PortSpot_02");
				deSpawnNpcGroup(world, "2_Floor");
				deSpawnNpcGroup(world, "2_Floor_elite");
				deSpawnNpcGroup(world, "3_Floor_elite");
				KelbimFortressManager.deSpawnNpcGroup(world, "KELBIM_01");
				KelbimFortressManager.deSpawnNpcGroup(world, "KELBIM_02");
				for (int index = 1; index <= 7; index++)
				{
					KelbimFortressManager.deSpawnNpcGroup(world, "KELBIM_01_GUARD_0" + index);
					KelbimFortressManager.deSpawnNpcGroup(world, "KELBIM_02_GUARD_0" + index);
				}
				
				world.getParameters().remove(KelbimFortressManager.VARIABLE_KELBIM_GUARD_STATUS);
				
				// DO NOT STOP TASK_END_ZONE BECAUSE IT WILL BREAK THIS RUNNING.
				stopTask(world, TASK_END_ZONE, true, false);
				stopTask(world, TASK_KELBIM_CHECK_STATUS, true, true);
				stopTask(world, TASK_SPAWN_ELITE, true, true);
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
			case KELBIM_FIRST:
			case KELBIM_SECOND:
			{
				stopTask(world, TASK_KELBIM_CHECK_STATUS, true, true);
				final int worldId = world.getId();
				openDoor(18190002, worldId);
				openDoor(18190004, worldId);
				break;
			}
			case KELBIM_DEAD:
			{
				stopTask(world, TASK_KELBIM_CHECK_STATUS, true, true);
				final int worldId = world.getId();
				closeDoor(18190002, worldId);
				closeDoor(18190004, worldId);
				closeDoor(18190006, worldId);
				closeDoor(18190008, worldId);
				closeDoor(18190010, worldId);
				closeDoor(18190012, worldId);
				break;
			}
		}
	}
	
	/**
	 * Updates the current status of a specific instance.<br>
	 * This method sets the {@code INSTANCE_STATUS} parameter and triggers an event.<br>
	 * It returns early if the provided world is {@code null} or already has the target status.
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
	 * It stops any existing task with the same name before saving the new one.
	 * @param world The {@code Instance} where the task will be registered.
	 * @param name The unique identifier for the task.
	 * @param task The {@code ScheduledFuture<?>} to be stored in the instance parameters.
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
	 * This method cancels the task and optionally removes it from the parameters list.
	 * @param world The {@code Instance} where the task is located.
	 * @param name The unique name of the task to stop.
	 * @param removeFromParams Set to {@code true} to remove the task from the instance parameters.
	 * @param stopIfRunning Set to {@code true} to cancel the task even if it is currently executing.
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
	 * @param canDuplicate Determines if new NPCs should be created even if some already exist.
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
	 * Spawns a group of NPCs into the specified world.<br>
	 * This method handles the spawning logic based on a group name.<br>
	 * It returns the first NPC from the spawned group or {@code null}.
	 * @param world The {@code Instance} where the NPCs will be spawned.
	 * @param groupSpawnName The unique name of the spawn group to trigger.
	 * @param canDuplicate Determines if the group can be duplicated.
	 * @param stopRespawn Determines if respawning should be disabled for this group.
	 * @return The first {@code Npc} from the spawned group, or {@code null} if none were created.
	 */
	public static Npc spawnNpcGroup(Instance world, String groupSpawnName, boolean canDuplicate, boolean stopRespawn)
	{
		final List<Npc> npcs = spawnNpcsGroup(world, groupSpawnName, canDuplicate, stopRespawn);
		return npcs.isEmpty() ? null : npcs.get(0);
	}
	
	/**
	 * Removes a specific group of NPCs from the world.<br>
	 * This method calls {@code Instance#despawnGroup}.<br>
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
	 * This is the main entry point for the {@code KelbimFortressManager} class.<br>
	 * It initializes a new instance of the manager to start the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new KelbimFortressManager();
	}
}
