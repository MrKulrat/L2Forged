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
package org.l2jmobius.gameserver.data.xml;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.AbstractMap.SimpleEntry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.logging.Logger;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.util.IXmlReader;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.RelicSystemConfig;
import org.l2jmobius.gameserver.data.holders.RelicCompoundFeeHolder;
import org.l2jmobius.gameserver.data.holders.RelicDataHolder;
import org.l2jmobius.gameserver.data.holders.RelicEnchantHolder;
import org.l2jmobius.gameserver.data.holders.RelicSummonCategoryHolder;
import org.l2jmobius.gameserver.entity.actor.enums.player.RelicGrade;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the loading and management of relic data from XML files.<br>
 * It parses configuration settings to define various relic properties and attributes.
 * @author CostyKiller, Brado
 */
public class RelicData implements IXmlReader
{
	private static final Logger LOGGER = Logger.getLogger(RelicData.class.getName());
	
	private static final int MAX_ACTIVE_CATEGORIES = 2;
	private static final List<Integer> ENCHANT_CHANCES = new ArrayList<>();
	private static ItemHolder ENCHANT_FEE_HOLDER;
	private static final Map<Integer, RelicSummonCategoryHolder> SUMMON_CATEGORIES = new HashMap<>(4); // Max Size (Client Restriction)
	private static final Set<RelicSummonCategoryHolder> ACTIVE_SUMMON_CATEGORIES = new HashSet<>(MAX_ACTIVE_CATEGORIES); // Max Size (Client Restriction)
	private static final Map<Integer, RelicDataHolder> RELICS = new HashMap<>();
	private static final Map<RelicGrade, Set<RelicDataHolder>> GRADE_RELICS = new HashMap<>();
	private static final Map<RelicGrade, RelicCompoundFeeHolder> GRADE_COMPOUND_FEES = new HashMap<>();
	
	/**
	 * Initializes a new instance of the {@code RelicData} class.<br>
	 * This constructor checks if the relic system is enabled in the configuration.<br>
	 * If enabled, it automatically calls the {@code load()} method to populate data.
	 */
	protected RelicData()
	{
		if (RelicSystemConfig.RELIC_SYSTEM_ENABLED)
		{
			load();
		}
	}
	
	/**
	 * Loads the relic data from the configuration files.<br>
	 * This method clears existing data and parses the XML file if enabled.<br>
	 * It logs the total number of relics loaded to the console.
	 */
	@Override
	public void load()
	{
		RELICS.clear();
		
		if (RelicSystemConfig.RELIC_SYSTEM_ENABLED)
		{
			parseDatapackFile("data/RelicData.xml");
			generateGradeRelics();
		}
		
		if (!RELICS.isEmpty())
		{
			LOGGER.info(getClass().getSimpleName() + ": Loaded " + RELICS.size() + " relics.");
		}
		else
		{
			LOGGER.info(getClass().getSimpleName() + ": System is disabled.");
		}
	}
	
	/**
	 * Parses the provided {@code Document} to populate the relic data.<br>
	 * It reads all entries from the XML file and stores them in a map.
	 * @param document The {@code Document} object containing the XML content.
	 * @param file The {@code File} source of the XML data.
	 */
	@Override
	public void parseDocument(Document document, File file)
	{
		for (Node n = document.getFirstChild(); n != null; n = n.getNextSibling())
		{
			if ("list".equalsIgnoreCase(n.getNodeName()))
			{
				for (Node d = n.getFirstChild(); d != null; d = d.getNextSibling())
				{
					final String dName = d.getNodeName();
					if ("relicSummonCategoryData".equalsIgnoreCase(dName))
					{
						for (Node b = d.getFirstChild(); b != null; b = b.getNextSibling())
						{
							if ("summonCategory".equalsIgnoreCase(b.getNodeName()))
							{
								NamedNodeMap attrs = b.getAttributes();
								final int categoryId = parseInteger(attrs, "id");
								final int priceId = parseInteger(attrs, "priceId");
								final long amount = parseLong(attrs, "amount");
								final boolean active = parseBoolean(attrs, "active");
								final int summonCount = parseInteger(attrs, "summonCount");
								final RelicSummonCategoryHolder holder = new RelicSummonCategoryHolder(categoryId, priceId, amount, summonCount);
								SUMMON_CATEGORIES.put(categoryId, holder);
								if (active && (ACTIVE_SUMMON_CATEGORIES.size() < MAX_ACTIVE_CATEGORIES))
								{
									ACTIVE_SUMMON_CATEGORIES.add(holder);
								}
							}
						}
					}
					else if ("relicEnchantData".equalsIgnoreCase(dName))
					{
						for (Node b = d.getFirstChild(); b != null; b = b.getNextSibling())
						{
							final String bName = b.getNodeName();
							if ("enchantFee".equalsIgnoreCase(bName))
							{
								NamedNodeMap attrs = b.getAttributes();
								final int feeId = parseInteger(attrs, "feeItemId", 57);
								final long feeCount = parseLong(attrs, "feeCount", 100L);
								ENCHANT_FEE_HOLDER = new ItemHolder(feeId, feeCount);
							}
							
							if ("enchantData".equalsIgnoreCase(bName))
							{
								NamedNodeMap attrs = b.getAttributes();
								final String[] chances = parseString(attrs, "chancePerIngredients").split(",");
								for (String chance : chances)
								{
									ENCHANT_CHANCES.add(Integer.parseInt(chance.trim()));
								}
							}
						}
					}
					else if ("relicCombineData".equalsIgnoreCase(dName))
					{
						for (Node b = d.getFirstChild(); b != null; b = b.getNextSibling())
						{
							if ("combineCategory".equalsIgnoreCase(b.getNodeName()))
							{
								NamedNodeMap attrs = b.getAttributes();
								final RelicGrade grade = RelicGrade.valueOf(parseString(attrs, "grade"));
								final int feeId = parseInteger(attrs, "feeItemId", 57);
								final long feeCount = parseLong(attrs, "feeCount", 100L);
								final RelicCompoundFeeHolder holder = new RelicCompoundFeeHolder(grade, feeId, feeCount);
								GRADE_COMPOUND_FEES.put(grade, holder);
							}
						}
					}
					else if ("relic".equalsIgnoreCase(dName))
					{
						NamedNodeMap attrs = d.getAttributes();
						Node att;
						final StatSet set = new StatSet();
						for (int i = 0; i < attrs.getLength(); i++)
						{
							att = attrs.item(i);
							set.set(att.getNodeName(), att.getNodeValue());
						}
						
						final int relicId = parseInteger(attrs, "id");
						final String name = parseString(attrs, "name", "");
						final int parentRelicId = parseInteger(attrs, "baseRelicId");
						final RelicGrade grade = RelicGrade.valueOf(parseString(attrs, "grade"));
						final long summonChance = parseLong(attrs, "summonChance");
						final float compoundChanceModifier = parseFloat(attrs, "compoundChanceModifier", 3.3f);
						final float compoundUpGradeChanceModifier = parseFloat(attrs, "compoundUpGradeChanceModifier", 3.3f);
						int enchantLevel = 0;
						int skillId = 0;
						int skillLevel = 0;
						int combatPower = 0;
						List<RelicEnchantHolder> enchantHolder = new ArrayList<>();
						for (Node b = d.getFirstChild(); b != null; b = b.getNextSibling())
						{
							attrs = b.getAttributes();
							if ("relicStat".equalsIgnoreCase(b.getNodeName()))
							{
								enchantLevel = parseInteger(attrs, "enchantLevel");
								skillId = parseInteger(attrs, "skillId");
								skillLevel = parseInteger(attrs, "skillLevel");
								combatPower = parseInteger(attrs, "combatPower", 0);
								enchantHolder.add(new RelicEnchantHolder(enchantLevel, skillId, skillLevel, combatPower));
							}
						}
						
						final RelicDataHolder template = new RelicDataHolder(relicId, name, parentRelicId, grade, summonChance, enchantHolder, compoundChanceModifier, compoundUpGradeChanceModifier);
						RELICS.put(relicId, template);
					}
				}
			}
		}
	}
	
	/**
	 * Populates the internal maps with relics grouped by their grade.<br>
	 * This method categorizes every {@code RelicDataHolder} into common and shining sets.<br>
	 * It ensures that all relics are indexed correctly for easy retrieval.
	 */
	private void generateGradeRelics()
	{
		for (RelicDataHolder holder : RELICS.values())
		{
			GRADE_RELICS.computeIfAbsent(holder.getGrade(), _ -> new HashSet<>()).add(holder);
		}
	}
	
	/**
	 * Retrieves a collection of relics based on the specified grade.<br>
	 * This method looks up the data for all relics associated with a {@code RelicGrade}.
	 * @param grade The {@code RelicGrade} to filter by.
	 * @return A {@code Collection} of {@code RelicDataHolder} objects matching the grade.
	 */
	public Collection<RelicDataHolder> getRelicsByGrade(RelicGrade grade)
	{
		return GRADE_RELICS.get(grade);
	}
	
	/**
	 * Retrieves a specific relic based on its unique identifier.<br>
	 * This method looks up the data in the internal registry.
	 * @param id The unique integer ID of the relic to find.
	 * @return The {@code RelicDataHolder} associated with the given ID, or {@code null} if not found.
	 */
	public RelicDataHolder getRelic(int id)
	{
		return RELICS.get(id);
	}
	
	/**
	 * Retrieves the skill ID for a specific relic based on its enchantment level.<br>
	 * This method looks up the relic data using the provided {@code id}.<br>
	 * It then finds the corresponding skill associated with the {@code enchant} value.
	 * @param id The unique identifier of the relic.
	 * @param enchant The current enchantment level of the relic.
	 * @return The integer ID of the relic skill.
	 */
	public int getRelicSkillId(int id, int enchant)
	{
		return RELICS.get(id).getEnchantHolderByEnchant(enchant).getSkillId();
	}
	
	/**
	 * Retrieves the skill level for a specific relic.<br>
	 * This method looks up the relic by its unique identifier and enchantment level.
	 * @param id The unique identification number of the relic.
	 * @param enchant The current enchantment level of the relic.
	 * @return The integer value representing the skill level.
	 */
	public int getRelicSkillLevel(int id, int enchant)
	{
		return RELICS.get(id).getEnchantHolderByEnchant(enchant).getSkillLevel();
	}
	
	/**
	 * Retrieves the compound fee holder for a specific grade.<br>
	 * This method looks up the fees associated with the provided {@code RelicGrade}.
	 * @param grade The {@code RelicGrade} to look up.
	 * @return The {@code RelicCompoundFeeHolder} corresponding to the given grade.
	 */
	public RelicCompoundFeeHolder getCompoundFeeHolderByGrade(RelicGrade grade)
	{
		return GRADE_COMPOUND_FEES.get(grade);
	}
	
	/**
	 * Retrieves all loaded relic data.<br>
	 * This method returns a collection of every {@code RelicDataHolder} in the system.
	 * @return A {@code Collection} containing all {@code RelicDataHolder} objects.
	 */
	public Collection<RelicDataHolder> getRelics()
	{
		return RELICS.values();
	}
	
	/**
	 * Retrieves the map of relic summon categories.<br>
	 * This method returns the internal collection of {@code RelicSummonCategoryHolder} objects.
	 * @return A {@code Map} where the key is an {@code Integer} and the value is a {@code RelicSummonCategoryHolder}.
	 */
	public Map<Integer, RelicSummonCategoryHolder> getRelicSummonCategories()
	{
		return SUMMON_CATEGORIES;
	}
	
	/**
	 * Retrieves the list of active summon categories.<br>
	 * This method returns all categories currently enabled for relic summons.
	 * @return A {@code Collection} of {@code RelicSummonCategoryHolder} objects.
	 */
	public Collection<RelicSummonCategoryHolder> getRelicActiveCategories()
	{
		return ACTIVE_SUMMON_CATEGORIES;
	}
	
	/**
	 * Retrieves a specific summon category based on its unique ID.<br>
	 * This method looks up the data in the internal {@code SUMMON_CATEGORIES} map.
	 * @param categoryId The unique identifier for the relic summon category.
	 * @return The {@code RelicSummonCategoryHolder} associated with the provided ID, or {@code null} if not found.
	 */
	public RelicSummonCategoryHolder getRelicSummonCategory(int categoryId)
	{
		return SUMMON_CATEGORIES.get(categoryId);
	}
	
	/**
	 * Retrieves the item used as a fee for enchanting.
	 * @return the {@code ItemHolder} representing the enchantment fee.
	 */
	public ItemHolder getEnchantFee()
	{
		return ENCHANT_FEE_HOLDER;
	}
	
	/**
	 * Calculates the enchantment success rate based on the number of ingredients.<br>
	 * This method retrieves the chance from the internal {@code ENCHANT_CHANCES} map.
	 * @param count The total number of ingredients used for the enchantment.
	 * @return The integer value representing the enchantment success rate.
	 */
	public int getEnchantRateByIngredientCount(int count)
	{
		return ENCHANT_CHANCES.get(count - 1);
	}
	
	/**
	 * Selects a random relic based on its summon chance.<br>
	 * This method calculates the total weight of all relics with a positive chance.<br>
	 * It then picks one relic using a weighted random distribution.
	 * @return The {@code int} ID of the selected relic, or 0 if no valid relics exist.
	 */
	public int getRelicBySummon()
	{
		final List<RelicDataHolder> relics = RelicData.getInstance().getRelics().stream().filter(relic -> relic.getSummonChance() > 0).toList();
		final long totalWeight = relics.stream().mapToLong(RelicDataHolder::getSummonChance).sum();
		if (totalWeight <= 0)
		{
			LOGGER.warning("No valid relics available for summoning.");
			return 0;
		}
		
		final long rng = Rnd.get(totalWeight);
		long cumulativeWeight = 0;
		for (RelicDataHolder relic : relics)
		{
			cumulativeWeight += relic.getSummonChance();
			if (rng < cumulativeWeight)
			{
				return relic.getRelicId();
			}
		}
		
		return 0;
	}
	
	/**
	 * Calculates the result of a relic compound attempt based on the provided grade.<br>
	 * It determines if the attempt succeeded and selects a resulting relic ID.<br>
	 * If no valid relics are found, it returns a failure status with an ID of 0.
	 * @param grade The {@code RelicGrade} used to determine chances and result pools.
	 * @return An {@code Entry} containing a {@code Boolean} for success and an {@code Integer} for the relic ID.
	 */
	public Entry<Boolean, Integer> getRelicByCompound(RelicGrade grade)
	{
		final RelicGrade successGrade = RelicGrade.values()[grade.ordinal() + 1];
		final long successWeight = getRelicsByGrade(successGrade).stream().mapToLong(relic ->
		{
			final float div = Math.max(1.0f, relic.getCompoundUpGradeChanceModifier());
			final long summonChance = relic.getSummonChance() / 100_000_000L;
			final long scaledSummonChance = Math.max(1, summonChance);
			return Math.max(1, (long) (scaledSummonChance / div));
		}).sum();
		if (successWeight <= 0)
		{
			return new SimpleEntry<>(false, 0);
		}
		
		final int normalizedSuccessWeight = (int) Math.min(100, successWeight);
		final boolean success = Rnd.get(100) < normalizedSuccessWeight;
		final RelicGrade resultGrade = success ? successGrade : grade;
		final Collection<RelicDataHolder> relics = getRelicsByGrade(resultGrade);
		if (relics.isEmpty())
		{
			return new SimpleEntry<>(success, 0);
		}
		
		final long totalWeight = Math.max(1, relics.stream().mapToLong(relic -> calculateCompoundChance(relic.getRelicId(), grade)).sum());
		final long relicRng = Rnd.get(totalWeight);
		long cumulativeWeight = 0;
		final List<RelicDataHolder> relicList = new ArrayList<>(relics);
		for (RelicDataHolder relic : relicList)
		{
			final int relicId = relic.getRelicId();
			cumulativeWeight += calculateCompoundChance(relicId, grade);
			if (relicRng < cumulativeWeight)
			{
				return new SimpleEntry<>(success, relicId);
			}
		}
		
		final RelicDataHolder randomRelic = relicList.get(Rnd.get(relicList.size() - 1)); // ERROR
		return new SimpleEntry<>(success, randomRelic.getRelicId());
	}
	
	/**
	 * Calculates the compound chance for a specific relic based on its grade.<br>
	 * This method determines if a relic can be compounded and returns the resulting probability.<br>
	 * It handles modifiers for both same-grade and different-grade compounding.
	 * @param relicId The unique identifier of the relic to check.
	 * @param grade The {@code RelicGrade} of the relic being processed.
	 * @return The calculated compound chance as a {@code long}.
	 */
	public long calculateCompoundChance(int relicId, RelicGrade grade)
	{
		final RelicDataHolder relic = RelicData.getInstance().getRelic(relicId);
		final boolean sameGrade = relic.getGrade() == grade;
		final float div = sameGrade ? relic.getCompoundChanceModifier() : relic.getCompoundUpGradeChanceModifier();
		final long summonChance = relic.getSummonChance();
		final long combineChance = summonChance == 0 ? (sameGrade ? 1000000000L : 100000000L) : summonChance;
		return new BigDecimal((combineChance / div) / 100000000f).setScale(4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100000000)).longValue();
	}
	
	/**
	 * Retrieves a random relic ID for a compound success.<br>
	 * This method calculates the weight of each possible relic based on its chance.<br>
	 * It returns a valid {@code int} ID or 0 if no relics are available.
	 * @param grade The current {@code RelicGrade} of the item being compounded.
	 * @return The unique identifier of the resulting relic, or 0 if none exist.
	 */
	public int getGuaranteedRelicByCompound(RelicGrade grade)
	{
		final RelicGrade successGrade = RelicGrade.values()[grade.ordinal() + 1];
		final Collection<RelicDataHolder> relics = getRelicsByGrade(successGrade);
		if ((relics == null) || relics.isEmpty())
		{
			return 0;
		}
		
		final long totalWeight = Math.max(1, relics.stream().mapToLong(relic -> calculateCompoundChance(relic.getRelicId(), grade)).sum());
		final long relicRng = Rnd.get(totalWeight);
		long cumulativeWeight = 0;
		final List<RelicDataHolder> relicList = new ArrayList<>(relics);
		for (RelicDataHolder relic : relicList)
		{
			final int relicId = relic.getRelicId();
			cumulativeWeight += calculateCompoundChance(relicId, grade);
			if (relicRng < cumulativeWeight)
			{
				return relicId;
			}
		}
		
		return relicList.get(Rnd.get(relicList.size())).getRelicId();
	}
	
	/**
	 * Generates a list of random relic IDs based on the specified count.<br>
	 * This method calls {@code getRelicBySummon()} for each iteration.
	 * @param summonCount The number of relics to generate.
	 * @return A {@code List} containing the generated relic IDs.
	 */
	public List<Integer> generateSummonRelics(int summonCount)
	{
		final List<Integer> relics = new ArrayList<>();
		for (int i = 1; i <= summonCount; i++)
		{
			final int obtainedRelicId = getRelicBySummon();
			relics.add(obtainedRelicId);
		}
		
		return relics;
	}
	
	/**
	 * Retrieves a list of {@code RelicDataHolder} objects that belong to a specific parent.<br>
	 * This method filters all registered relics based on their {@code parentRelicId}.
	 * @param parentRelicId The unique identifier of the parent relic.
	 * @return A {@code List} containing the matching {@code RelicDataHolder} objects.
	 */
	public List<RelicDataHolder> getRelicsByParentId(int parentRelicId)
	{
		final List<RelicDataHolder> relics = new ArrayList<>();
		for (RelicDataHolder relic : RELICS.values())
		{
			if (relic.getParentRelicId() == parentRelicId)
			{
				relics.add(relic);
			}
		}
		
		return relics;
	}
	
	/**
	 * Retrieves the singleton instance of {@code RelicData}.<br>
	 * This method provides a global access point to the relic data.
	 * @return The single instance of {@code RelicData}.
	 */
	public static RelicData getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final RelicData INSTANCE = new RelicData();
	}
}
