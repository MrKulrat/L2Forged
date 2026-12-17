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
package ai.others.BerserkerMonsters;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.templates.NpcTemplate;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * Berserker monsters roar with Increase Rage Might when a monster of their clan dies nearby.<br>
 * Each roar raises the skill level by one, up to the roar count of the monster.
 * @author Mobius
 */
public class BerserkerMonsters extends Script
{
	// Skill
	private static final int RAGE_MIGHT = 4317;
	
	// Misc
	private static final int CLAN_HELP_RANGE = 300;
	
	// Monster id and how many times it roars.
	private static final Map<Integer, Integer> BERSERKERS = new HashMap<>();
	static
	{
		BERSERKERS.put(20086, 3); // Ant Guard
		BERSERKERS.put(20248, 2); // Turak Bugbear
		BERSERKERS.put(20267, 1); // Breka Orc
		BERSERKERS.put(20601, 3); // Tamlin Orc
		BERSERKERS.put(21208, 3); // Defender Initiate
		BERSERKERS.put(21212, 4); // Watchman Initiate
		BERSERKERS.put(21216, 3); // Prefect Initiate
		BERSERKERS.put(21220, 4); // Mausoleum Archon
		BERSERKERS.put(21224, 3); // Mausoleum Guardian
		BERSERKERS.put(21228, 2); // Mausoleum Guardsman
		BERSERKERS.put(21232, 3); // Barrow Defender
		BERSERKERS.put(21236, 4); // Barrow Watchman
		BERSERKERS.put(21240, 3); // Barrow Prefect
		BERSERKERS.put(21244, 4); // Crypt Archon
		BERSERKERS.put(21248, 3); // Crypt Guardian
		BERSERKERS.put(21252, 2); // Crypt Guardsman
		BERSERKERS.put(21269, 3); // Cave Ant
		BERSERKERS.put(21271, 3); // Cave Ant
		BERSERKERS.put(21410, 3); // Guardian Scarab
		BERSERKERS.put(21420, 3); // Ashuras
		BERSERKERS.put(21615, 1); // Crypt Guardian
		BERSERKERS.put(21619, 1); // Crypt Guardsman
		BERSERKERS.put(21635, 1); // Mausoleum Guardian
		BERSERKERS.put(21636, 1); // Mausoleum Sage
		BERSERKERS.put(21667, 1); // Mercenary of Destruction
		BERSERKERS.put(21781, 1); // Scorn Soldier
		BERSERKERS.put(21826, 1); // Eye of Ruler
		BERSERKERS.put(21846, 1); // Ketra Orc Bandit
		BERSERKERS.put(21851, 1); // Ketra Orc Aide
		BERSERKERS.put(21855, 1); // Ketra Orc Militiaman
		BERSERKERS.put(21858, 1); // Ketra Orc Officer
		BERSERKERS.put(21859, 1); // Ketra Orc Battalion Commander
		BERSERKERS.put(21872, 1); // Varka Silenos Scout
		BERSERKERS.put(21877, 1); // Varka Silenos Warrior
		BERSERKERS.put(21881, 1); // Varka Silenos Sergeant
		BERSERKERS.put(21884, 1); // Varka Silenos' Great Magus
		BERSERKERS.put(21885, 1); // Varka Silenos Officer
	}
	
	private BerserkerMonsters()
	{
		// Any death inside the clans of the berserkers can make them roar.
		final Set<Integer> clans = new HashSet<>();
		for (int npcId : BERSERKERS.keySet())
		{
			final NpcTemplate template = NpcData.getInstance().getTemplate(npcId);
			final Set<Integer> berserkerClans = template == null ? null : template.getClans();
			if (berserkerClans != null)
			{
				clans.addAll(berserkerClans);
			}
		}
		
		for (NpcTemplate template : NpcData.getInstance().getTemplates(clanTemplate -> clanTemplate.isClan(clans)))
		{
			addKillId(template.getId());
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		for (Attackable berserker : World.getVisibleObjectsInRange(npc, Attackable.class, CLAN_HELP_RANGE))
		{
			final Integer maxRoarCount = BERSERKERS.get(berserker.getId());
			if ((maxRoarCount == null) || berserker.isDead() || !berserker.isInMyClan(npc))
			{
				continue;
			}
			
			// The script value counts the roars since spawn, the skill level follows it.
			final int roarCount = berserker.getScriptValue();
			if (roarCount >= maxRoarCount)
			{
				continue;
			}
			
			final Skill skill = SkillData.getInstance().getSkill(RAGE_MIGHT, roarCount + 1);
			if ((skill != null) && (berserker.getCurrentMp() > skill.getMpConsume()) && (berserker.getCurrentHp() > skill.getHpConsume()) && !berserker.isSkillDisabled(skill))
			{
				berserker.setTarget(berserker);
				berserker.doCast(skill);
			}
			
			berserker.setScriptValue(roarCount + 1);
		}
	}
	
	public static void main(String[] args)
	{
		new BerserkerMonsters();
	}
}
