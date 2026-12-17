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
package ai.others;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.data.xml.NpcData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Handles the special effect for the {@code Phantom Mask} item.<br>
 * When a player kills a titled monster of level {@code 76} or higher, it may spawn an additional Ghost Knight NPC based on the mask's enchant level.<br>
 * The original monster drops normally while the spawned entity acts as an extra enemy.
 * @author Galagard
 * @since 21/12/2025
 */
public class PhantomMaskEffect extends Script
{
	/** Script value marker for eligible NPCs */
	private static final String PHANTOM_MARK_VAR = "PHANTOM_MARK";
	
	/** Phantom Mask item IDs */
	private static final int PHANTOM_MASK = 100545; // Phantom Mask
	private static final int BLESSED_PHANTOM_MASK = 100545; // Blessed Phantom Mask
	
	/** Mask enchant level -> Ghost Knight NPC ID */
	private static final Map<Integer, Integer> MASK_LEVEL_TO_NPC = new HashMap<>();
	static
	{
		MASK_LEVEL_TO_NPC.put(7, 22899); // Soldier
		MASK_LEVEL_TO_NPC.put(8, 22900); // Fighter
		MASK_LEVEL_TO_NPC.put(9, 22901); // Berserker
		MASK_LEVEL_TO_NPC.put(10, 22902); // Commander
	}
	
	/** Chance out of 1000 */
	private static final int SPAWN_CHANCE = 1000;
	
	/**
	 * Private constructor for the {@code PhantomMaskEffect} class.<br>
	 * This constructor is not intended to be called from outside the class.
	 */
	private PhantomMaskEffect()
	{
		NpcData.getInstance().getTemplates(tpl -> (tpl.getLevel() >= 76) && (tpl.getTitle() != null) && !tpl.getTitle().isEmpty() && !MASK_LEVEL_TO_NPC.containsValue(tpl.getId())).forEach(tpl ->
		{
			final int tplId = tpl.getId();
			addAttackId(tplId);
			addKillId(tplId);
		});
	}
	
	/**
	 * Handles the logic when a {@code Player} attacks an {@code Npc}.<br>
	 * This method checks if the attacker is wearing a specific mask.<br>
	 * It marks eligible NPCs to trigger special effects.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack comes from a summoned entity.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final Item item = attacker.getInventory().getPaperdollItemByBodyPart(BodyPart.HAIR2);
		if (item == null)
		{
			return;
		}
		
		final int itemId = item.getId();
		if ((itemId != PHANTOM_MASK) && (itemId != BLESSED_PHANTOM_MASK))
		{
			return;
		}
		
		if (item.getEnchantLevel() < 7)
		{
			return;
		}
		
		if (npc.getVariables().hasVariable(PHANTOM_MARK_VAR))
		{
			return;
		}
		
		npc.getVariables().set(PHANTOM_MARK_VAR, true);
	}
	
	/**
	 * This method handles the logic when an {@code Npc} is killed.<br>
	 * It checks if the {@code Player} killer has a high-level Phantom Mask equipped.<br>
	 * If all conditions are met, it may spawn an additional ghost enemy.
	 * @param npc The {@code Npc} that was just killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if ((killer == null) || !npc.getVariables().hasVariable(PHANTOM_MARK_VAR))
		{
			return;
		}
		
		final Item item = killer.getInventory().getPaperdollItemByBodyPart(BodyPart.HAIR2);
		if (item == null)
		{
			return;
		}
		
		final int itemId = item.getId();
		if ((itemId != PHANTOM_MASK) && (itemId != BLESSED_PHANTOM_MASK))
		{
			return;
		}
		
		final int enchantLevel = item.getEnchantLevel();
		if (enchantLevel < 7)
		{
			return;
		}
		
		final Integer ghostNpcId = MASK_LEVEL_TO_NPC.get(enchantLevel);
		if (ghostNpcId == null)
		{
			return;
		}
		
		if (getRandom(1000) >= SPAWN_CHANCE)
		{
			return;
		}
		
		final Creature attacker = isSummon ? killer.asSummon() : killer;
		addSpawn(ghostNpcId, npc.getX(), npc.getY(), npc.getZ() + 20, npc.getHeading(), true, 0, true).asAttackable().addDamageHate(attacker, 0, 500);
	}
	
	/**
	 * This is the main entry point for the {@code PhantomMaskEffect} class.<br>
	 * It initializes a new instance of the script to start the logic.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new PhantomMaskEffect();
	}
}
