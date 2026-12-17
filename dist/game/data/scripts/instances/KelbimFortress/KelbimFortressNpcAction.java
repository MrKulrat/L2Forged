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

import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.BuffInfo;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;

/**
 * Handles specific NPC actions within the {@code KelbimFortress} instance.<br>
 * This class defines behaviors for NPCs interacting with players in this zone.
 * @author Index
 */
public class KelbimFortressNpcAction extends Script
{
	private static final Map<Integer, SimpleEntry<String, String>> ON_ACTION_DIALOGUE = new HashMap<>();
	static
	{
		ON_ACTION_DIALOGUE.put(34377, new SimpleEntry<>("34377-no.htm", "34377.htm"));
		ON_ACTION_DIALOGUE.put(18828, new SimpleEntry<>("18828-no.htm", "18828.htm"));
		ON_ACTION_DIALOGUE.put(18829, new SimpleEntry<>("18829-no.htm", "18829.htm"));
	}
	
	private static final Map<Integer, SimpleEntry<String, String>> ON_KELBIM_STATUS = new HashMap<>();
	static
	{
		ON_KELBIM_STATUS.put(18828, new SimpleEntry<>("18828.htm", "18828-ex.htm"));
		ON_KELBIM_STATUS.put(18829, new SimpleEntry<>("18829.htm", "18829-ex.htm"));
	}
	
	private static final int OVERLOAD_SKILL_ID = 48690;
	private static final Map<Integer, Long> OVERLOAD_FEE_ON_TELEPORT = new HashMap<>(50);
	static
	{
		for (int index = 0; index <= 40; index++)
		{
			// First teleport is free.
			// Next will take fee in 2_500_000 adena up to 10_000_000.
			OVERLOAD_FEE_ON_TELEPORT.put(index, ((index == 0 ? 0 : 2_500_000) + (((10_000_000L - 2_500_000) / 50) * index)));
		}
	}
	
	private static final AtomicInteger DUMMY_ATOMIC_VALUE = new AtomicInteger(-1);
	
	private static final Map<String, Integer> AVAILABLE_OPTIONS_TO_TELEPORT = new HashMap<>(6);
	static
	{
		AVAILABLE_OPTIONS_TO_TELEPORT.put("TELEPORT_ME_TO 0", 0);
		AVAILABLE_OPTIONS_TO_TELEPORT.put("TELEPORT_ME_TO 1", 1);
		AVAILABLE_OPTIONS_TO_TELEPORT.put("TELEPORT_ME_TO 2", 2);
		AVAILABLE_OPTIONS_TO_TELEPORT.put("TELEPORT_ME_TO 3", 3);
		AVAILABLE_OPTIONS_TO_TELEPORT.put("TELEPORT_ME_TO 4", 4);
		AVAILABLE_OPTIONS_TO_TELEPORT.put("TELEPORT_ME_TO 5", 5);
	}
	
	private static final List<Entry<Long, Location>> TELEPORT_LOCATIONS_18828 = new ArrayList<>();
	static
	{
		TELEPORT_LOCATIONS_18828.add(new SimpleEntry<>(100000L, new Location(-44440, 45816, -1574)));
		TELEPORT_LOCATIONS_18828.add(new SimpleEntry<>(200000L, new Location(-52264, 47672, -1578)));
		TELEPORT_LOCATIONS_18828.add(new SimpleEntry<>(500000L, new Location(-55069, 52357, -2164)));
	}
	
	private static final Location[] TELEPORT_LOCATIONS_18829 =
	{
		new Location(-54707, 60038, -269),
		new Location(-55374, 59126, -269),
		new Location(-56814, 59018, -269),
	};
	
	/**
	 * Initializes the {@code KelbimFortressNpcAction} script.<br>
	 * This constructor registers all required dialogue IDs for NPCs.<br>
	 * It populates both first talk and general talk actions.
	 */
	public KelbimFortressNpcAction()
	{
		addFirstTalkId(ON_ACTION_DIALOGUE.keySet());
		addTalkId(ON_KELBIM_STATUS.keySet());
	}
	
	/**
	 * Handles specific events for NPCs within the Kelbim Fortress instance.<br>
	 * This method checks if the player can enter the fortress and processes teleport requests.<br>
	 * It delegates logic to specific handlers based on the NPC ID and event type.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} object involved in the event.
	 * @param player The {@code Player} object interacting with the NPC.
	 * @return A string representing the HTML response or the result of the super method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final Instance world = (player == null) || (npc == null) ? null : player.getInstanceWorld();
		if ((event == null) || (npc == null) || (world == null) || (world.getTemplateId() != KelbimFortressManager.INSTANCE_TEMPLATE_ID))
		{
			return super.onEvent(event, npc, player);
		}
		
		if (!KelbimFortressManager.isAvailableToEnter(player))
		{
			world.ejectPlayer(player);
			return ON_KELBIM_STATUS.get(npc.getId()).getKey();
		}
		
		final AtomicInteger id = AVAILABLE_OPTIONS_TO_TELEPORT.getOrDefault(event, -1) == -1 ? DUMMY_ATOMIC_VALUE : new AtomicInteger(AVAILABLE_OPTIONS_TO_TELEPORT.getOrDefault(event, -1));
		final AtomicBoolean isKelbimTeleport = new AtomicBoolean(false);
		if ((npc.getId() == 18828) && event.startsWith("TELEPORT_ME_TO"))
		{
			final String html = handle18828(world, event, npc, player, id, isKelbimTeleport);
			if (!isKelbimTeleport.get())
			{
				return html;
			}
		}
		
		if (isKelbimTeleport.get() || ((npc.getId() == 18829) && event.startsWith("TELEPORT_ME_TO")))
		{
			return handle18829(world, event, npc, player, id, isKelbimTeleport);
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles the logic for specific NPC action 18828.<br>
	 * It manages player teleportation and status checks based on current progress.
	 * @param world The {@code Instance} where the action occurs.
	 * @param event The name of the triggered {@code String} event.
	 * @param npc The {@code Npc} entity involved in the interaction.
	 * @param player The {@code Player} interacting with the NPC.
	 * @param id An {@code AtomicInteger} tracking the current progress ID.
	 * @param isKelbimTeleport An {@code AtomicBoolean} indicating if a teleport occurred.
	 * @return A {@code String} containing the dialogue key or {@code null}.
	 */
	private String handle18828(Instance world, String event, Npc npc, Player player, AtomicInteger id, AtomicBoolean isKelbimTeleport)
	{
		final int currentId = id.get();
		if ((currentId == -1) || ((currentId >= 3) && (world.getStatus() < KelbimFortressManager.KELBIM_SECOND)))
		{
			world.ejectPlayer(player);
			return ON_KELBIM_STATUS.get(npc.getId()).getKey();
		}
		
		if (currentId >= 3)
		{
			id.set(currentId - 3);
			isKelbimTeleport.set(true);
		}
		else if ((player.getAdena() > TELEPORT_LOCATIONS_18828.get(currentId).getKey()) && player.reduceAdena(ItemProcessType.FEE, TELEPORT_LOCATIONS_18828.get(currentId).getKey(), npc, true))
		{
			player.teleToLocation(TELEPORT_LOCATIONS_18828.get(currentId).getValue(), false, world);
		}
		
		return null;
	}
	
	/**
	 * Handles the logic for NPC action 18829.<br>
	 * It checks if the player is eligible to teleport based on the instance status and ID.<br>
	 * If valid, it deducts adena from the {@code Player} and teleports them to a new location.
	 * @param world The current {@code Instance} where the action occurs.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} interacting with the player.
	 * @param player The {@code Player} performing the action.
	 * @param id An {@code AtomicInteger} representing the specific teleport index.
	 * @param isKelbimTeleport An {@code AtomicBoolean} indicating if this is a Kelbim teleport.
	 * @return A string containing the dialogue key or {@code null}.
	 */
	private String handle18829(Instance world, String event, Npc npc, Player player, AtomicInteger id, AtomicBoolean isKelbimTeleport)
	{
		if ((id.get() == -1) || (world.getStatus() < KelbimFortressManager.KELBIM_SECOND))
		{
			world.ejectPlayer(player);
			return ON_KELBIM_STATUS.get(npc.getId()).getKey();
		}
		
		final BuffInfo overloadBuffEffect = player.getEffectList().getBuffInfoBySkillId(OVERLOAD_SKILL_ID);
		int overloadSkillLevel = overloadBuffEffect == null ? 0 : overloadBuffEffect.getSkill().getLevel();
		if ((player.getAdena() > OVERLOAD_FEE_ON_TELEPORT.get(overloadSkillLevel)) && player.reduceAdena(ItemProcessType.FEE, OVERLOAD_FEE_ON_TELEPORT.get(overloadSkillLevel), npc, true))
		{
			SkillCaster.triggerCast(npc, player, SkillData.getInstance().getSkill(OVERLOAD_SKILL_ID, Math.min(overloadSkillLevel + 1, 50)), null, true);
			player.teleToLocation(TELEPORT_LOCATIONS_18829[id.get()], false, world);
		}
		
		return null;
	}
	
	/**
	 * Determines the dialogue to display when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method checks if the player is allowed to enter the fortress and returns the appropriate dialogue key.<br>
	 * If conditions are not met, it falls back to the default behavior.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the dialogue file or key to be displayed.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance world = (player == null) || (npc == null) ? null : player.getInstanceWorld();
		if ((npc == null) || (world == null) || (world.getTemplateId() != KelbimFortressManager.INSTANCE_TEMPLATE_ID))
		{
			return super.onFirstTalk(npc, player);
		}
		
		return KelbimFortressManager.isAvailableToEnter(player) ? (world.getStatus() >= KelbimFortressManager.KELBIM_SECOND) && ON_KELBIM_STATUS.containsKey(npc.getId()) ? ON_KELBIM_STATUS.get(npc.getId()).getValue() : ON_ACTION_DIALOGUE.get(npc.getId()).getValue() : ON_ACTION_DIALOGUE.get(npc.getId()).getKey();
	}
	
	/**
	 * This is the entry point for the application.<br>
	 * It initializes a new instance of {@code KelbimFortressNpcAction}.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new KelbimFortressNpcAction();
	}
}
