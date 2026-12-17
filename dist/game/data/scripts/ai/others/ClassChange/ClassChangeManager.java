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
package ai.others.ClassChange;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.holders.EnchantItemExpHolder;
import org.l2jmobius.gameserver.data.xml.CategoryData;
import org.l2jmobius.gameserver.data.xml.SkillEnchantData;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.entity.zone.ZoneId;
import org.l2jmobius.gameserver.mechanics.olympiad.Hero;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Manages the logic and data for player class changes.<br>
 * It handles requirements and transitions between different {@code PlayerClass} types.
 * @author Galagard
 */
public class ClassChangeManager implements IXmlReader
{
	private final StatSet _settings = new StatSet();
	private final StatSet _skills = new StatSet();
	
	/** Skill id, required skill level where 0 matches any level, and the sealed book handed back when a class change wipes that skill. */
	private static final int[][] SKILL_BOOK_REFUNDS =
	{
		// @formatter:off
		{ 54102, 0, 95502 }, // White Guardian Transformation -> Spellbook: White Guardian (Sealed)
		{ 54231, 0, 96780 }, // Dragon Slayer Appearance -> Spellbook: Dragon Slayer (Sealed)
		{ 45269, 0, 96614 }, // Expanded Potential of Dyes -> Spellbook: Expanded Potential of Dyes (Sealed)
		{ 45235, 0, 93064 }, // Increased Weight Limit of Glory -> Weight Limit Coupon of Glory (Sealed)
		{ 45234, 0, 93063 }, // Expand Inventory of Glory -> Inventory Expansion Coupon of Glory (Sealed)
		{ 45361, 1, 94046 }, // Glorious Warrior's Ability Lv. 1 -> Spellbook: Glorious Warrior's Ability Lv. 1 (Sealed)
		{ 45361, 2, 95890 }, // Glorious Warrior's Ability Lv. 2 -> Spellbook: Glorious Warrior's Ability Lv. 2 (Sealed)
		{ 45361, 3, 95891 }, // Glorious Warrior's Ability Lv. 3 -> Spellbook: Glorious Warrior's Ability Lv. 3 (Sealed)
		{ 54200, 0, 93059 }, // Mount Glorious Steed -> Spellbook: Mount Glorious Steed (Sealed)
		{ 47867, 0, 93059 }, // Wild Health -> Spellbook: Mount Glorious Steed (Sealed)
		{ 54202, 0, 93061 }, // Mount Shining Lady -> Spellbook: Mount Shining Lady (Sealed)
		{ 47868, 0, 93061 }, // Wild Movement -> Spellbook: Mount Shining Lady (Sealed)
		{ 40140, 0, 93485 }, // Mount Wyvern -> Spellbook: Mount Wyvern (Sealed)
		{ 54227, 0, 95712 }, // Mount Black Wyvern -> Spellbook: Mount Black Wyvern (Sealed)
		{ 54240, 0, 97203 }, // Mount Red Wyvern -> Spellbook: Mount Red Wyvern (Sealed)
		{ 45472, 0, 98838 } // Glorious Warrior: Special Teleport -> Spellbook: Glorious Warrior: Special Teleport (Sealed)
		// @formatter:on
	};
	
	/**
	 * Initializes a new instance of the {@code ClassChangeManager}.<br>
	 * This constructor automatically calls the {@code load()} method.<br>
	 * It prepares the manager for use by loading necessary data.
	 */
	protected ClassChangeManager()
	{
		load();
	}
	
	/**
	 * Loads the configuration data from the XML file.<br>
	 * This method initializes the manager by parsing the required script files.
	 */
	@Override
	public void load()
	{
		parseDatapackFile("data/scripts/ai/others/ClassChange/config.xml");
	}
	
	/**
	 * Parses the provided {@code Document} to load configuration data.<br>
	 * This method reads settings and skills from the XML structure.<br>
	 * It populates the internal {@code _settings} and {@code _skills} sets.
	 * @param document The {@code Document} object containing the XML data.
	 * @param file The {@code File} associated with the parsed document.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		forEach(document, "list", listNode ->
		{
			forEach(listNode, "configuration", configurationNode ->
			{
				forEach(configurationNode, "param", paramNode ->
				{
					final StatSet set = new StatSet(parseAttributes(paramNode));
					_settings.set(set.getString("name"), set.getString("value"));
				});
			});
			
			forEach(listNode, "skills", skillsNode ->
			{
				forEach(skillsNode, "param", paramNode ->
				{
					final StatSet set = new StatSet(parseAttributes(paramNode));
					_skills.set(set.getString("name"), set.getInt("value"));
				});
			});
		});
	}
	
	/**
	 * Retrieves the unique identifier for a skill based on its name.<br>
	 * This method looks up the value in the internal skills map.<br>
	 * It returns {@code 0} if the name is not found.
	 * @param name The name of the skill to search for.
	 * @return The integer ID of the skill or {@code 0}.
	 */
	public int getSkillId(String name)
	{
		return _skills.getInt(name, 0);
	}
	
	/**
	 * Retrieves the unique identifier for a specific coupon.<br>
	 * This method looks up the value based on the provided {@code name}.<br>
	 * It returns {@code 0} if no matching entry is found.
	 * @param name The name of the coupon to look up.
	 * @return The integer ID associated with the coupon name.
	 */
	public int getCouponId(String name)
	{
		return _settings.getInt(name, 0);
	}
	
	/**
	 * Checks if the custom mode is enabled.<br>
	 * This reads the value from the internal settings.
	 * @return {@code true} if custom mode is active, {@code false} otherwise.
	 */
	public boolean isCustomMode()
	{
		return _settings.getBoolean("customMode", false);
	}
	
	/**
	 * Retrieves the reward coupon ID for a specific skill and class.<br>
	 * This method checks the player's class and skill level to determine the correct reward.
	 * @param classId The unique identifier of the player's class.
	 * @param skill The {@code Skill} object associated with the extraction.
	 * @return The integer ID of the reward coupon.
	 */
	public int getExtractionRewardId(int classId, Skill skill)
	{
		if (PlayerClass.getPlayerClass(classId) == PlayerClass.CARDINAL)
		{
			return (skill.getId() == getSkillId("eventideMasterSkill")) ? getCouponId("legendaryCoupon") : getCouponId("heroicCoupon");
		}
		
		return (skill.getLevel() >= 2) ? getCouponId("packCoupon") : getCouponId("heroicCoupon");
	}
	
	/**
	 * Retrieves the high-grade skills for a specific player.<br>
	 * This method checks for special conditions based on the {@code PlayerClass}.<br>
	 * It identifies skills that meet the requirements for star levels or specific masteries.
	 * @param player The {@code Player} object to check.
	 * @return A {@code List} of {@code Skill} objects matching the criteria.
	 */
	public List<Skill> getCurrentHighGradeSkills(Player player)
	{
		final List<Skill> result = new ArrayList<>();
		final PlayerClass currentClass = player.getPlayerClass();
		if (currentClass == PlayerClass.CARDINAL)
		{
			final Skill eventide = player.getKnownSkill(getSkillId("eventideMasterSkill"));
			if (eventide != null)
			{
				final Skill tranquilityMaster = player.getKnownSkill(getSkillId("tranquilityMasterSkill"));
				if (tranquilityMaster != null)
				{
					result.add(tranquilityMaster);
				}
				result.add(eventide);
			}
			else
			{
				final Skill tranquility = player.getKnownSkill(getSkillId("tranquilityBaseSkill"));
				if (tranquility != null)
				{
					result.add(tranquility);
				}
			}
			return result;
		}
		
		final Map<Long, SkillLearn> skillTree = SkillTreeData.getInstance().getCompleteClassSkillTree(currentClass);
		Skill selectedSkill = null;
		
		for (Skill skill : player.getAllSkills())
		{
			final SkillLearn matchedLearn = getBestMatchingLearn(skillTree, skill);
			if ((matchedLearn != null) && hasRequiredBookForStar(matchedLearn, 4))
			{
				if ((selectedSkill == null) || (skill.getLevel() > selectedSkill.getLevel()))
				{
					selectedSkill = skill;
				}
			}
		}
		
		if (selectedSkill != null)
		{
			result.add(selectedSkill);
		}
		
		return result;
	}
	
	/**
	 * Checks if the player has a required book for a specific star level.<br>
	 * This method verifies that at least one required item meets the experience and star requirements.
	 * @param learn The {@code SkillLearn} object containing the required items.
	 * @param expectedStarLevel The target star level to check against.
	 * @return {@code true} if a valid book is found, otherwise {@code false}.
	 */
	public boolean hasRequiredBookForStar(SkillLearn learn, int expectedStarLevel)
	{
		if (learn == null)
		{
			return false;
		}
		
		final List<List<ItemHolder>> requiredItems = learn.getRequiredItems();
		if ((requiredItems == null) || requiredItems.isEmpty())
		{
			return false;
		}
		
		final Map<Integer, EnchantItemExpHolder> enchantItems = SkillEnchantData.getInstance().getEnchantItem(expectedStarLevel);
		if ((enchantItems == null) || enchantItems.isEmpty())
		{
			return false;
		}
		
		for (List<ItemHolder> group : requiredItems)
		{
			for (ItemHolder holder : group)
			{
				final EnchantItemExpHolder enchantItem = enchantItems.get(holder.getId());
				if ((enchantItem != null) && (enchantItem.getStarLevel() == expectedStarLevel) && (enchantItem.getExp() >= 300000))
				{
					return true;
				}
			}
		}
		return false;
	}
	
	/**
	 * Finds the most suitable {@code SkillLearn} from a provided tree.<br>
	 * It searches for a match based on the {@code Skill} ID and level.<br>
	 * The method returns the entry with the highest skill level that does not exceed the target.
	 * @param skillTree A map containing all available {@code SkillLearn} data.
	 * @param skill The {@code Skill} to match against the tree.
	 * @return The best matching {@code SkillLearn} or {@code null} if no match is found.
	 */
	public SkillLearn getBestMatchingLearn(Map<Long, SkillLearn> skillTree, Skill skill)
	{
		SkillLearn best = null;
		
		for (SkillLearn learn : skillTree.values())
		{
			if (learn.getSkillId() != skill.getId())
			{
				continue;
			}
			
			final int learnSkillLevel = learn.getSkillLevel();
			if (learnSkillLevel > skill.getLevel())
			{
				continue;
			}
			
			if ((best == null) || (learnSkillLevel > best.getSkillLevel()))
			{
				best = learn;
			}
		}
		
		return best;
	}
	
	/**
	 * Collects the sealed books that must be handed back to a {@code Player} whose skills are about to be wiped.<br>
	 * These skills come from spell books instead of the class skill tree, so nothing regrants them after a class change.
	 * @param player The {@code Player} about to lose the skills.
	 * @return A {@code List} of item ids to grant, empty when the player owns none of them.
	 */
	public List<Integer> getSkillBookRefunds(Player player)
	{
		final List<Integer> refunds = new ArrayList<>();
		for (int[] refund : SKILL_BOOK_REFUNDS)
		{
			final int skillLevel = player.getSkillLevel(refund[0]);
			final int requiredLevel = refund[1];
			if (requiredLevel == 0)
			{
				if (skillLevel > 0)
				{
					refunds.add(refund[2]);
				}
			}
			else if (skillLevel == requiredLevel)
			{
				refunds.add(refund[2]);
			}
		}
		
		return refunds;
	}
	
	/**
	 * Checks whether a {@code Player} is entitled to a class change coupon at all.<br>
	 * Only a fourth class character that is not a hero may use one.
	 * @param player The {@code Player} holding the coupon.
	 * @return {@code true} when the coupon may be used, otherwise {@code false}.
	 */
	public boolean canUseCoupon(Player player)
	{
		if (!player.isInCategory(CategoryType.FOURTH_CLASS_GROUP))
		{
			return false;
		}
		
		if (player.isInOlympiadMode() || player.isHero() || Hero.getInstance().isHero(player.getObjectId()) || Hero.getInstance().isUnclaimedHero(player.getObjectId()))
		{
			return false;
		}
		
		return true;
	}
	
	/**
	 * Checks whether a {@code Player} may switch to the given class with a class change coupon.<br>
	 * The coupon only moves a fourth class character to a different fourth class.
	 * @param player The {@code Player} requesting the change.
	 * @param classId The identifier of the destination class.
	 * @return {@code true} when the change is allowed, otherwise {@code false}.
	 */
	public boolean canChangeTo(Player player, int classId)
	{
		if (!canUseCoupon(player))
		{
			return false;
		}
		
		if (classId == player.getActiveClass())
		{
			return false;
		}
		
		return CategoryData.getInstance().isInCategory(CategoryType.FOURTH_CLASS_GROUP, classId);
	}
	
	/**
	 * Checks if the player is allowed to perform a class change action.<br>
	 * This method verifies that the {@code Player} is not in combat, dead, or immobilized.<br>
	 * It also ensures the player is in a peaceful zone and not currently transformed or in a store.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if all conditions are met, otherwise {@code false}.
	 */
	public boolean canCheckAction(Player player)
	{
		if (!player.isInsideZone(ZoneId.PEACE))
		{
			return fail(player, SystemMessageId.YOU_CAN_CHANGE_THE_CLASS_ONLY_IN_A_PEACEFUL_ZONE);
		}
		if (player.isInCombat())
		{
			return fail(player, SystemMessageId.NOT_AVAILABLE_IN_COMBAT);
		}
		if (player.isTransformed())
		{
			return fail(player, SystemMessageId.YOU_CANNOT_CHANGE_CLASSES_WHILE_YOU_ARE_TRANSFORMED);
		}
		if (player.isDead())
		{
			return fail(player, SystemMessageId.YOU_CANNOT_PERFORM_THIS_ACTION_WHILE_DEAD);
		}
		if (player.isImmobilized())
		{
			return fail(player, SystemMessageId.YOU_CANNOT_PERFORM_THIS_ACTION_WHILE_IMMOBILIZED_PETRIFIED_PARALIZED_ETC);
		}
		if (player.isInStoreMode() || player.isInStoreSellOrBuyMode())
		{
			return fail(player, SystemMessageId.YOU_CANNOT_PERFORM_THIS_ACTION_WHILE_USING_PRIVATE_WORKSHOP_OR_PRIVATE_STORE);
		}
		
		return true;
	}
	
	/**
	 * Sends a failure notification to the {@code Player}.<br>
	 * Returns {@code false} to indicate the action failed.
	 * @param player The {@code Player} who received the message.
	 * @param messageId The {@code SystemMessageId} to be sent.
	 * @return Always returns {@code false}.
	 */
	private boolean fail(Player player, SystemMessageId messageId)
	{
		player.sendPacket(messageId);
		return false;
	}
	
	/**
	 * Retrieves the singleton instance of {@code ClassChangeManager}.<br>
	 * This provides a global access point for managing class changes.
	 * @return The single instance of {@code ClassChangeManager}.
	 */
	public static ClassChangeManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final ClassChangeManager INSTANCE = new ClassChangeManager();
	}
}