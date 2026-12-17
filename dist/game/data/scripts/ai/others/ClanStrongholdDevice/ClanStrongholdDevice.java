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
package ai.others.ClanStrongholdDevice;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.clan.Clan;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.ExChangeNpcState;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.NpcSay;

/**
 * Handles the logic for the {@code ClanStrongholdDevice} interactive object.<br>
 * This script manages player interactions and responses related to clan stronghold mechanics.
 * @author Index
 */
public class ClanStrongholdDevice extends Script
{
	// NPCs
	private static final int CLAN_STRONGHOLD_DEVICE = 34156;
	private static final int[] NEARBY_MONSTER_IDS =
	{
		22200, // Porta
		22201, // Excuro
		22202, // Mordeo
		22203, // Ricenseo
		22204, // Krator
		22205, // Catherok
		22206, // Premo
		22207, // Validus
		22208, // Dicor
		22209, // Perum
		22210, // Torfe
		22211, // Death Lord
	};
	
	// Skill
	private static final SkillHolder CLAN_STRONGHOLD_EFFECT = new SkillHolder(48078, 1);
	
	// Misc
	private static final Map<Integer, Integer> CURRENT_CLAN_ID = new ConcurrentHashMap<>(); // Clan id key - NPC object id value (can be taken from npc.getScriptValue)
	private static final Map<Integer, Long> LAST_ATTACK = new ConcurrentHashMap<>(); // NPC object id key - Time value
	private static final Map<Integer, Location> DEVICE_LOCATION = new ConcurrentHashMap<>();
	
	/**
	 * Private constructor for the {@code ClanStrongholdDevice} class.<br>
	 * This constructor initializes the script by registering various event IDs.<br>
	 * It links specific actions like spawning, talking, and attacking to the device.
	 */
	private ClanStrongholdDevice()
	{
		addCreatureSeeId(CLAN_STRONGHOLD_DEVICE);
		addFirstTalkId(CLAN_STRONGHOLD_DEVICE);
		addAttackId(CLAN_STRONGHOLD_DEVICE);
		addSpawnId(CLAN_STRONGHOLD_DEVICE);
		addTalkId(CLAN_STRONGHOLD_DEVICE);
		addKillId(CLAN_STRONGHOLD_DEVICE);
		addKillId(NEARBY_MONSTER_IDS);
	}
	
	/**
	 * Handles specific events for the Clan Stronghold Device.<br>
	 * This method processes logic for capturing and backing out of a stronghold.<br>
	 * It updates NPC states based on the {@code Player} clan information.
	 * @param event The name of the event to trigger, such as "capture" or "back".
	 * @param npc The {@code Npc} instance involved in the interaction.
	 * @param player The {@code Player} who triggered the event.
	 * @return A string representing the HTML file to display to the player.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if ((npc.getTemplate().getId() != CLAN_STRONGHOLD_DEVICE) || (player == null) || (event == null))
		{
			return super.onEvent(event, npc, player);
		}
		
		if (event.equals("capture"))
		{
			if (npc.isAlikeDead())
			{
				return super.onEvent(event, npc, player);
			}
			
			if (CURRENT_CLAN_ID.containsKey(npc.getScriptValue()))
			{
				return "34156-02.htm";
			}
			
			final Clan clan = player.getClan();
			if (clan == null)
			{
				return "34156-03.htm";
			}
			
			final int clanId = player.getClanId();
			CURRENT_CLAN_ID.put(clanId, npc.getObjectId());
			npc.setScriptValue(clanId);
			npc.setTitle(clan.getName());
			npc.setClanId(clanId);
			npc.setDisplayEffect(2);
			npc.setInvul(false);
			npc.broadcastInfo();
			return "34156-01.htm";
		}
		else if (event.equals("back"))
		{
			if (npc.isAlikeDead())
			{
				return super.onEvent(event, npc, player);
			}
			
			return npc.getId() + (CURRENT_CLAN_ID.containsKey(npc.getScriptValue()) ? "-02" : "") + ".htm";
		}
		
		return super.onEvent(event, npc, player);
	}
	
	/**
	 * Handles the logic when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * It checks if the {@code Npc} is alive before returning a specific HTML file path.<br>
	 * The returned string determines which dialogue screen to display.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue HTML file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		if (npc.isAlikeDead())
		{
			return super.onFirstTalk(npc, player);
		}
		
		return npc.getId() + (CURRENT_CLAN_ID.containsKey(npc.getScriptValue()) ? "-01" : "") + ".htm";
	}
	
	/**
	 * This method is called when an {@code Npc} sees a {@code Creature}.<br>
	 * It checks if the {@code Npc} is a {@code ClanStrongholdDevice}.<br>
	 * If it matches, it sends a state packet to the {@code Creature}.
	 * @param npc The {@code Npc} that sees the creature.
	 * @param creature The {@code Creature} that was seen.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		if (npc.getTemplate().getId() == CLAN_STRONGHOLD_DEVICE)
		{
			creature.sendPacket(new ExChangeNpcState(npc.getObjectId(), CURRENT_CLAN_ID.containsKey(npc.getScriptValue()) ? 1 : 2));
		}
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes the state of the Clan Stronghold Device.<br>
	 * It sets specific properties like invulnerability and immobilization.<br>
	 * It also broadcasts a message to all players.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		if (npc.getTemplate().getId() != CLAN_STRONGHOLD_DEVICE)
		{
			return;
		}
		
		npc.disableCoreAI(true);
		npc.setAutoAttackable(false);
		npc.setImmobilized(true);
		npc.setDisplayEffect(1);
		npc.setUndying(false);
		npc.setScriptValue(0);
		npc.setInvul(true);
		npc.setClanId(0);
		npc.setTitle("");
		npc.broadcastInfo();
		npc.broadcastPacket(new ExShowScreenMessage(NpcStringId.THE_CLAN_STRONGHOLD_DEVICE_CAN_BE_CAPTURED, 2, 5000, true));
		DEVICE_LOCATION.put(npc.getObjectId(), npc.getLocation());
	}
	
	/**
	 * Handles the logic when a player attacks an {@code Npc}.<br>
	 * It triggers a specific dialogue if the attack occurs after a cooldown.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} who performed the attack.
	 * @param damage The amount of damage dealt to the {@code Npc}.
	 * @param isSummon Indicates if the attack was performed by a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		if (CURRENT_CLAN_ID.containsKey(npc.getScriptValue()) && (LAST_ATTACK.getOrDefault(npc.getObjectId(), 0L) < (System.currentTimeMillis() - 5000)))
		{
			npc.broadcastPacket(new NpcSay(npc, ChatType.NPC_GENERAL, NpcStringId.AT_TACK_SIG_NAL_DE_TEC_TED_S1).addStringParameter(attacker.getName()));
			LAST_ATTACK.put(npc.getObjectId(), System.currentTimeMillis());
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It triggers a special skill effect for the killer and their clan mates.<br>
	 * The effect only activates if the killer belongs to the correct clan.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who performed the kill.
	 * @param isSummon Indicates whether the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.getTemplate().getId() == CLAN_STRONGHOLD_DEVICE)
		{
			npc.setClanId(0);
			CURRENT_CLAN_ID.remove(npc.getScriptValue());
			final int objectId = npc.getObjectId();
			LAST_ATTACK.remove(objectId);
			DEVICE_LOCATION.remove(objectId);
			return;
		}
		
		if (!CURRENT_CLAN_ID.containsKey(killer.getClanId()))
		{
			return;
		}
		
		CLAN_STRONGHOLD_EFFECT.getSkill().activateSkill(npc, killer);
		World.forEachVisibleObject(killer, Player.class, clanMate ->
		{
			final int clanId = killer.getClanId();
			if (clanMate.getClanId() != clanId)
			{
				return;
			}
			
			final Location deviceLocation = DEVICE_LOCATION.get(CURRENT_CLAN_ID.get(clanId));
			if ((clanMate.calculateDistance2D(deviceLocation) < 900) && (Math.abs(clanMate.getZ() - deviceLocation.getZ()) < 200))
			{
				clanMate.doCast(CLAN_STRONGHOLD_EFFECT.getSkill());
			}
		});
	}
	
	/**
	 * This is the main entry point for the {@code ClanStrongholdDevice} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new ClanStrongholdDevice();
	}
}
