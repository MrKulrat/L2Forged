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
package org.l2jmobius.gameserver.managers;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.AdenLaboratoryConfig;
import org.l2jmobius.gameserver.data.enums.AdenLabGameType;
import org.l2jmobius.gameserver.data.holders.AdenLabHolder;
import org.l2jmobius.gameserver.data.holders.AdenLabSkillHolder;
import org.l2jmobius.gameserver.data.holders.AdenLabStageHolder;
import org.l2jmobius.gameserver.data.xml.AdenLaboratoryData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.AdenLabProgress;
import org.l2jmobius.gameserver.entity.actor.request.AdenLabRequest;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.InventoryUpdate;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabBossInfo;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabBossList;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabBossUnlock;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabNormalPlay;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabNormalSlot;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabSpecialFix;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabSpecialPlay;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabSpecialProb;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabSpecialSlot;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabTranscendAnnounce;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabTranscendEnchant;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabTranscendProb;

/**
 * Manages the logic and data for the Aden Laboratory game mode.<br>
 * This class handles laboratory progression, skill rewards, and player requests.<br>
 * It coordinates interactions between {@code Player} entities and the laboratory configuration.
 * @author SaltyMike
 */
public class AdenLaboratoryManager
{
	private static final Logger LOGGER = Logger.getLogger(AdenLaboratoryManager.class.getName());
	
	/**
	 * Compares two byte values for sorting purposes.<br>
	 * This method groups values by tens before comparing them.<br>
	 * It ensures that items in the same group are sorted numerically.
	 * @param p1 The first byte to compare.
	 * @param p2 The second byte to compare.
	 * @return The comparison result as an integer.
	 */
	public static int sortingComparator(byte p1, byte p2)
	{
		final int group1 = p1 / 10;
		final int group2 = p2 / 10;
		if (group1 != group2)
		{
			return Integer.compare(group1, group2);
		}
		
		return Byte.compare(p1, p2);
	}
	
	/**
	 * Calculates the total count of items based on the provided map.<br>
	 * It iterates through all bosses to determine the sum.<br>
	 * The calculation logic changes depending on whether {@code countTypePages} is {@code true} or {@code false}.
	 * @param quickLookupMap The nested map containing boss IDs, page indices, and skill lists.
	 * @param countTypePages If {@code true}, it sums the maximum page indices. If {@code false}, it sums the size of the highest page list.
	 * @return The total calculated count as an {@code int}.
	 */
	public static int getTotalCount(Map<Byte, Map<Byte, List<int[]>>> quickLookupMap, boolean countTypePages)
	{
		int totalCount = 0;
		for (Entry<Byte, Map<Byte, List<int[]>>> bossEntry : quickLookupMap.entrySet())
		{
			// final byte bossId = bossEntry.getKey();
			final Map<Byte, List<int[]>> bossSkills = bossEntry.getValue();
			
			// Get the max page index for this bossId.
			final byte maxPageIndex = bossSkills.keySet().stream().max(AdenLaboratoryManager::sortingComparator).orElse((byte) -1); // Default to -1 if no pages exist for this boss.
			if (maxPageIndex == -1)
			{
				continue; // If no valid page exists, skip this boss.
			}
			
			if (countTypePages)
			{
				totalCount += maxPageIndex;
			}
			else
			{
				// Get the map corresponding to the highest page index for this boss.
				final List<int[]> highestPageSkills = bossSkills.get(maxPageIndex);
				if ((highestPageSkills != null) && !highestPageSkills.isEmpty())
				{
					// Add the size of the highest page (i.e., number of skills at that page).
					totalCount += highestPageSkills.size();
				}
			}
		}
		
		return totalCount;
	}
	
	/**
	 * Adds a specific skill to the internal cache for Aden Laboratory.<br>
	 * This method organizes skills based on boss, page, option, and stage levels.<br>
	 * It ensures that multiple skills can be stored for the same parameters.
	 * @param bossId The unique identifier of the boss.
	 * @param pageIndex The index of the page in the laboratory.
	 * @param optionIndex The specific option index selected.
	 * @param stageLevel The level of the current stage.
	 * @param skill An array where {@code skill[0]} is the ID and {@code skill[1]} is the level.
	 */
	public static void addSkillToCache(int bossId, int pageIndex, int optionIndex, int stageLevel, int[] skill)
	{
		final int skillId = skill[0];
		final int skillLevel = skill[1];
		
		// Create skill holder.
		final AdenLabSkillHolder skillHolder = new AdenLabSkillHolder(skillId, skillLevel);
		
		// Get or initialize the first-level map (bossId -> pages).
		final Map<Byte, Map<Byte, Map<Byte, List<AdenLabSkillHolder>>>> pageMap = AdenLaboratoryData.getInstance().getSkillsLookupTable().computeIfAbsent((byte) bossId, k -> new HashMap<>());
		
		// Get or initialize the second-level map (pageIndex -> optionIndices).
		final Map<Byte, Map<Byte, List<AdenLabSkillHolder>>> optionsMap = pageMap.computeIfAbsent((byte) pageIndex, k -> new HashMap<>());
		
		// Get or initialize the third-level map (optionIndex -> stageLevels).
		final Map<Byte, List<AdenLabSkillHolder>> stageMap = optionsMap.computeIfAbsent((byte) optionIndex, k -> new HashMap<>());
		
		// Get or initialize the list for the stage level.
		final List<AdenLabSkillHolder> skillList = stageMap.computeIfAbsent((byte) stageLevel, k -> new ArrayList<>());
		
		// Add the skill holder instead of replacing.
		skillList.add(skillHolder);
	}
	
	/**
	 * Calculates the total combat power from Aden Laboratory progress.<br>
	 * This method iterates through all boss data to sum up powers from special and transcendent stages.<br>
	 * The final result is saved to the {@code Player} object.
	 * @param player The {@code Player} whose combat power needs to be updated.
	 */
	public static void calculateAdenLabCombatPower(Player player)
	{
		int totalCombatPower = 0;
		for (Entry<Byte, Map<Integer, AdenLabHolder>> bossMap : AdenLaboratoryData.getInstance().getAllAdenLabData().entrySet())
		{
			final byte bossId = bossMap.getKey();
			final Map<Integer, AdenLabHolder> holderMap = bossMap.getValue();
			
			final AdenLabProgress adenLab = player.getAdenLabProgress();
			final int currentPageIndex = adenLab.getUnlockedPage(bossId);
			
			// Special stages.
			for (byte pageIndex : AdenLaboratoryData.getInstance().getSpecialStageIndicesByBossId(bossId))
			{
				if (pageIndex > currentPageIndex)
				{
					continue;
				}
				
				final AdenLabHolder holder = holderMap.get((int) pageIndex);
				if ((holder == null) || (holder.getGameType() != AdenLabGameType.SPECIAL))
				{
					continue;
				}
				
				final Map<Byte, Map<Byte, Integer>> confirmedOptions = adenLab.getConfirmedOptions().get(bossId);
				if (confirmedOptions == null)
				{
					continue;
				}
				
				final Map<Byte, Integer> optionToLevelMap = confirmedOptions.get(pageIndex);
				if (optionToLevelMap == null)
				{
					continue;
				}
				
				OPTIONS: for (Entry<Byte, Integer> entry : optionToLevelMap.entrySet())
				{
					final byte optionIndex = entry.getKey();
					final byte stageLevel = entry.getValue().byteValue();
					
					final List<AdenLabStageHolder> stageList = holder.getStageHolderListByLevel(optionIndex, stageLevel);
					if ((stageList == null) || stageList.isEmpty())
					{
						continue;
					}
					
					for (AdenLabStageHolder stageHolder : stageList)
					{
						if (stageHolder.getStageLevel() == stageLevel)
						{
							totalCombatPower += stageHolder.getCombatPower();
							break OPTIONS;
						}
					}
				}
				
				// totalCombatPower += AdenLabData.getInstance().getSpecialStageCombatPower(bossId, pageIndex); // shortcut
			}
			
			// Transcendent stages.
			final byte transcendentStageLevel = (byte) adenLab.getTranscendLevel(bossId);
			if (transcendentStageLevel > 0)
			{
				for (byte pageIndex : AdenLaboratoryData.getInstance().getTranscendentStageIndicesByBossId(bossId))
				{
					if (pageIndex > currentPageIndex)
					{
						return; // We assume that Transcendent has only 1 page.
					}
					
					totalCombatPower += AdenLaboratoryData.getInstance().getTranscendentCombatPower(bossId, pageIndex, transcendentStageLevel); // shortcut
				}
			}
		}
		
		player.getCombatPower().setAdenLabCombatPower(totalCombatPower);
	}
	
	/**
	 * Calculates the success of an Aden Laboratory attempt.<br>
	 * It determines if a player succeeds based on game type and specific rules.<br>
	 * This method handles special simulations, normal card progression, and incredible stages.
	 * @param bossId The unique identifier for the boss.
	 * @param pageIndex The index of the laboratory page.
	 * @param optionIndex The index of the selected option.
	 * @param player The {@code Player} performing the action.
	 * @param simulateSpecial Whether to run a probability simulation for special games.
	 * @param numberOfSimulations The number of times to run the simulation.
	 * @return A byte value where 1 represents success and 0 represents failure.
	 */
	private static byte calculateSuccess(byte bossId, byte pageIndex, byte optionIndex, Player player, boolean simulateSpecial, long numberOfSimulations)
	{
		final AdenLabHolder holder = AdenLaboratoryData.getInstance().getAdenLabDataByPageIndex(bossId, pageIndex);
		final double random = (Rnd.nextDouble() * 100);
		final float successRate = holder.getGameSuccessRate() * 100;
		final AdenLabProgress adenLab = player.getAdenLabProgress();
		final float bonusChance = adenLab.getBonusChance();
		float finalSuccessRate = 0f;
		
		// Special game type must always pick a stage.
		if (holder.getGameType() == AdenLabGameType.SPECIAL)
		{
			final int result = getWeightedResult(player, holder, optionIndex, false);
			
			// SIMULATION BLOCK
			if (simulateSpecial && (numberOfSimulations > 0))
			{
				// Uncomment below in order to override the value in the method call.
				// numberOfSimulations = 100000;
				player.sendMessage("Initiating simulation of weighted probabilities. Simulating " + numberOfSimulations + " times...");
				
				final Map<Integer, Integer> stageDistribution = new HashMap<>(); // Stores counts of selected stages.
				final long startTime = System.nanoTime();
				
				// Simulate odds
				for (int i = 0; i < numberOfSimulations; i++)
				{
					final int selectedStage = getWeightedResult(player, holder, optionIndex, true); // Run weighted selection.
					stageDistribution.put(selectedStage, stageDistribution.getOrDefault(selectedStage, 0) + 1); // Count occurrences.
				}
				
				final long endTime = System.nanoTime();
				
				// Distribution results
				player.sendMessage("Simulation Results:");
				for (Entry<Integer, Integer> entry : stageDistribution.entrySet())
				{
					final int stage = entry.getKey();
					final int count = entry.getValue();
					final double percentage = ((double) count / numberOfSimulations) * 100f; // Convert to percentage.
					float originalStageChance = 0f;
					for (Entry<Byte, List<AdenLabStageHolder>> stages : holder.getOptions().get(optionIndex).entrySet())
					{
						for (AdenLabStageHolder stageHolder : stages.getValue())
						{
							if (stageHolder.getStageLevel() != stage)
							{
								continue;
							}
							
							originalStageChance = stageHolder.getStageChance() * 100; // Convert to percentage.
						}
					}
					
					player.sendMessage("Stage " + stage + " (" + String.format("%.2f", originalStageChance) + "%): Selected [" + count + "] times or " + String.format("%.2f", percentage) + "% (" + String.format("%+.2f", (percentage - originalStageChance)) + ") of the draws.");
				}
				
				// Display total time taken.
				final long elapsedTimeMs = (endTime - startTime) / 1000000; // Convert nanoseconds to milliseconds.
				player.sendMessage("Total simulation time: " + elapsedTimeMs + " ms");
			}
			
			return (byte) result;
		}
		else if (holder.getGameType() == AdenLabGameType.NORMAL)
		{
			final byte totalCardCount = holder.getCardCount();
			final byte openedCardCount = (byte) adenLab.getOpenedCardsCount(bossId);
			if (openedCardCount >= totalCardCount)
			{
				LOGGER.warning("CHEAT attempt! Player" + player.getName() + "[" + player.getObjectId() + "] tried to open a card that should not exist: total cards=" + totalCardCount + " <= opened cards=" + openedCardCount);
				return 0;
			}
			
			// If there is only one card remaining, automatically return 1 (success = true).
			if ((totalCardCount - openedCardCount) == 1)
			{
				return 1;
			}
			
			final byte totalCards = holder.getCardCount();
			final byte openedCards = (byte) Math.min(adenLab.getOpenedCardsCount(bossId), 5);
			
			// Just a test. The flat values must be rebalanced if used on a live server!
			final float cardProgressionBonus = ((float) openedCards / totalCards) * (25 - successRate);
			
			// Final success rate is limited to 100 for debug msg purposes. Has no effect outside of that.
			finalSuccessRate = Math.min(successRate + bonusChance + cardProgressionBonus, 100f);
		}
		else // Incredible Stage
		{
			final int stageIndex = adenLab.getTranscendLevel(bossId) + 1;
			for (Entry<Byte, List<AdenLabStageHolder>> stages : holder.getOptions().get(optionIndex).entrySet())
			{
				for (AdenLabStageHolder stageHolder : stages.getValue())
				{
					if (stageHolder.getStageLevel() != stageIndex)
					{
						continue;
					}
					
					finalSuccessRate = stageHolder.getStageChance() * 100;
				}
			}
		}
		
		return (byte) ((random <= finalSuccessRate) ? 1 : 0);
	}
	
	/**
	 * Calculates a weighted result for selecting a laboratory stage.<br>
	 * This method determines the outcome based on defined chances.<br>
	 * It uses random values to pick a stage from the available options.
	 * @param player The {@code Player} involved in the action.
	 * @param holder The {@code AdenLabHolder} containing the laboratory data.
	 * @param optionIndex The specific {@code byte} index for the selected option.
	 * @param isSimulation A {@code boolean} flag indicating if this is a simulation.
	 * @return The resulting stage number as an {@code int}.
	 */
	private static int getWeightedResult(Player player, AdenLabHolder holder, byte optionIndex, boolean isSimulation)
	{
		final List<Float> stageWeights = new ArrayList<>();
		float totalWeight = 0f;
		
		// Calculate the weights of each stage based on its chance.
		for (Entry<Byte, List<AdenLabStageHolder>> entry : holder.getOptions().get(optionIndex).entrySet())
		{
			for (AdenLabStageHolder stageHolder : entry.getValue())
			{
				final float originalStageChance = stageHolder.getStageChance() * 100;
				stageWeights.add(originalStageChance);
				totalWeight += originalStageChance;
			}
		}
		
		float randomWeight = Rnd.nextFloat() * totalWeight;
		
		// Select the stage based on the weighted random value.
		float cumulativeWeight = 0f;
		for (int i = 0; i < stageWeights.size(); i++)
		{
			cumulativeWeight += stageWeights.get(i);
			if (randomWeight <= cumulativeWeight)
			{
				return (byte) (i + 1);
			}
		}
		
		// Fallback to stage 1 if no valid stage was selected for whatever reason.
		return 1;
	}
	
	/**
	 * Deducts the required fees from a {@code Player}.<br>
	 * This method handles both {@code adenaAmount} and items stored in {@code feeItemsMap}.<br>
	 * It updates the inventory and sends the necessary packets to the client.
	 * @param player The {@code Player} who is paying the fees.
	 * @param feeItemsMap A map containing the {@Item} objects and their respective quantities to be removed.
	 * @param adenaAmount The amount of adena to be deducted from the player.
	 */
	private static void takeItemsAndUpdateInventory(Player player, Map<Item, Long> feeItemsMap, long adenaAmount)
	{
		// Handle Adena-Only case, if no items in the feeItemsMap.
		if ((feeItemsMap == null) || feeItemsMap.isEmpty())
		{
			if (adenaAmount > 0)
			{
				// Keep the item reference, paying the exact amount destroys the stack.
				final Item adenaItem = player.getInventory().getAdenaInstance();
				player.getInventory().reduceAdena(ItemProcessType.ADENLAB, adenaAmount, player, null);
				
				// Handle Adena Update.
				InventoryUpdate iuAdena = new InventoryUpdate();
				iuAdena.addItem(adenaItem);
				
				player.sendPacket(iuAdena);
				player.updateAdenaAndWeight();
			}
			return;
		}
		
		// Process Adena fee first if any.
		if (adenaAmount > 0)
		{
			// Keep the item reference, paying the exact amount destroys the stack.
			final Item adenaItem = player.getInventory().getAdenaInstance();
			player.getInventory().reduceAdena(ItemProcessType.ADENLAB, adenaAmount, player, null);
			
			// Send Adena Update.
			final InventoryUpdate iuAdena = new InventoryUpdate();
			iuAdena.addItem(adenaItem);
			
			player.sendPacket(iuAdena);
		}
		
		// Process item fees from feeItemsMap.
		for (Entry<Item, Long> entry : feeItemsMap.entrySet())
		{
			final Item item = entry.getKey();
			final long feeAmount = entry.getValue();
			
			// Destroy the item from player's inventory.
			player.getInventory().destroyItemByItemId(ItemProcessType.ADENLAB, item.getId(), feeAmount, player, null);
			
			final InventoryUpdate iuItem = new InventoryUpdate();
			iuItem.addItem(item);
			
			player.sendPacket(iuItem);
		}
		
		// player.sendItemList();
		player.updateAdenaAndWeight();
	}
	
	/**
	 * Retrieves the required items for a specific fee from the cache.<br>
	 * This method checks if the item exists in the {@code Player} inventory.<br>
	 * It returns a map of items and their corresponding amounts.
	 * @param player The {@code Player} whose inventory is checked.
	 * @param feeCache A {@code Map} containing the cached fee data.
	 * @param feeIndex The specific index to retrieve from the {@code feeCache}.
	 * @return A {@code Map} containing the {@code Item} and its required amount.
	 */
	public static Map<Item, Long> getFeeItemsFromCache(Player player, Map<Integer, Object[]> feeCache, int feeIndex)
	{
		final Map<Item, Long> feeItemsMap = new HashMap<>();
		
		// Retrieve the fee details from the cache.
		final Object[] itemFee = feeCache.get(feeIndex);
		if ((itemFee != null) && (itemFee.length == 2))
		{
			try
			{
				final int itemId = (int) itemFee[0];
				final long itemAmount = (long) itemFee[1];
				
				final Item item = player.getInventory().getItemByItemId(itemId);
				if (item != null)
				{
					feeItemsMap.put(item, itemAmount);
				}
				else
				{
					LOGGER.warning("Item with ID " + itemId + " not found in inventory. Skipping.");
				}
			}
			catch (ClassCastException e)
			{
				LOGGER.warning("Invalid fee cache structure for index " + feeIndex + ". Expected (Integer, Long).");
			}
		}
		else
		{
			LOGGER.warning("Fee index " + feeIndex + " not found in cache.");
		}
		
		return feeItemsMap;
	}
	
	/*
	 * * * * * * * * * * * * * * * * * * * SKILLS BLOCK * * * * * * * * * * * * * * * * * *
	 */
	/**
	 * Validates the skills for a specific {@code Player}.<br>
	 * This method iterates through all available Aden Laboratory data.<br>
	 * It processes normal, special, and transcendent skills for each boss.
	 * @param player The {@code Player} whose skills need to be checked.
	 */
	public static void checkPlayerSkills(Player player)
	{
		final AdenLaboratoryData adenLabData = AdenLaboratoryData.getInstance();
		for (Entry<Byte, Map<Integer, AdenLabHolder>> bossEntry : adenLabData.getAllAdenLabData().entrySet())
		{
			final byte bossId = bossEntry.getKey();
			final int currentUnlockedPage = player.getAdenLabProgress().getUnlockedPage(bossId);
			
			processNormalSkills(player, bossId, currentUnlockedPage);
			processSpecialSkills(player, bossId, bossEntry.getValue());
			processTranscendentSkills(player, bossId, bossEntry.getValue());
		}
	}
	
	/**
	 * Grants specific skills to a {@code Player} based on the Aden Laboratory results.<br>
	 * This method checks the data for a specific boss and stage level.<br>
	 * It then adds the corresponding skill to the player if it is available.
	 * @param player The {@code Player} who will receive the skills.
	 * @param bossId The unique identifier for the boss in the laboratory.
	 * @param pageIndex The index of the page where the boss is located.
	 * @param optionIndex The specific option chosen by the player.
	 * @param stageLevel The level of the stage completed.
	 */
	public static void giveAdenLabSkills(Player player, byte bossId, byte pageIndex, byte optionIndex, int stageLevel)
	{
		for (AdenLabStageHolder stageHolder : AdenLaboratoryData.getInstance().getAdenLabDataByPageIndex(bossId, pageIndex).getStageHolderListByLevel(optionIndex, stageLevel))
		{
			if (stageHolder.getStageLevel() == stageLevel)
			{
				final List<AdenLabSkillHolder> skills = stageHolder.getSkills();
				if ((skills == null) || skills.isEmpty())
				{
					continue;
				}
				
				addSkillIfNeeded(player, skills.get(optionIndex - 1).getId(), skills.get(optionIndex - 1).getLvl());
			}
		}
	}
	
	/**
	 * Processes the normal skills for a specific boss and page.<br>
	 * It retrieves all available skills up to the current unlocked page.<br>
	 * Each skill is then added to the {@code Player} if it is not already present.
	 * @param player The {@code Player} receiving the skills.
	 * @param bossId The unique identifier for the boss.
	 * @param currentUnlockedPage The index of the currently unlocked page.
	 */
	private static void processNormalSkills(Player player, byte bossId, int currentUnlockedPage)
	{
		final List<int[]> normalSkills = AdenLaboratoryData.getInstance().getNormalStageSkillsUpToPage(bossId, (byte) currentUnlockedPage);
		for (int[] skill : normalSkills)
		{
			addSkillIfNeeded(player, skill[0], skill[1]);
		}
	}
	
	/**
	 * Processes special skills for a player based on confirmed stages.<br>
	 * This method iterates through all special game pages for a specific boss.<br>
	 * It identifies valid {@code AdenLabHolder} objects of type {@code SPECIAL}.<br>
	 * For each confirmed option, it triggers the skill processing logic.
	 * @param player The {@code Player} who is receiving the skills.
	 * @param bossId The unique identifier for the boss being processed.
	 * @param adenLabHolders A map containing {@code AdenLabHolder} data indexed by page index.
	 */
	private static void processSpecialSkills(Player player, byte bossId, Map<Integer, AdenLabHolder> adenLabHolders)
	{
		final Map<Byte, Map<Byte, Integer>> confirmedStages = player.getAdenLabProgress().getConfirmedOptions().getOrDefault(bossId, Collections.emptyMap());
		for (int pageIndex : AdenLaboratoryData.getInstance().getSpecialStageIndicesByBossId(bossId))
		{
			final AdenLabHolder holder = adenLabHolders.get(pageIndex);
			if ((holder == null) || (holder.getGameType() != AdenLabGameType.SPECIAL))
			{
				continue;
			}
			
			confirmedStages.getOrDefault((byte) pageIndex, Collections.emptyMap()).forEach((optionIndex, stageLevel) -> processStageSkills(player, holder, optionIndex, stageLevel));
		}
	}
	
	/**
	 * Processes and grants skills to a player based on the current stage level.<br>
	 * This method identifies valid stages from the {@code AdenLabHolder}.<br>
	 * It then adds specific skills to the {@code Player} if they meet the criteria.
	 * @param player The {@code Player} who will receive the skills.
	 * @param holder The {@code AdenLabHolder} containing the laboratory data.
	 * @param optionIndex The index used to select the specific skill option.
	 * @param stageLevel The current level of the laboratory stage.
	 */
	private static void processStageSkills(Player player, AdenLabHolder holder, byte optionIndex, int stageLevel)
	{
		final List<AdenLabStageHolder> stageHolders = holder.getStageHolderListByLevel(optionIndex, stageLevel);
		if ((stageHolders == null) || stageHolders.isEmpty())
		{
			return;
		}
		
		for (AdenLabStageHolder stageHolder : stageHolders)
		{
			if (stageHolder.getStageLevel() != stageLevel)
			{
				continue;
			}
			
			final List<AdenLabSkillHolder> skills = stageHolder.getSkills();
			if ((skills == null) || skills.isEmpty())
			{
				continue;
			}
			
			addSkillIfNeeded(player, skills.get(optionIndex - 1).getId(), skills.get(optionIndex - 1).getLvl());
		}
	}
	
	/**
	 * Processes transcendent skills for a specific player.<br>
	 * This method checks the player's current transcendence level for a given boss.<br>
	 * It grants necessary skills from all incredible game types to the player.
	 * @param player The {@code Player} receiving the skills.
	 * @param bossId The unique identifier for the boss.
	 * @param adenLabHolderMap A map containing {@code AdenLabHolder} data.
	 */
	private static void processTranscendentSkills(Player player, byte bossId, Map<Integer, AdenLabHolder> adenLabHolderMap)
	{
		final byte transcendentLevel = (byte) player.getAdenLabProgress().getTranscendLevel(bossId);
		for (Entry<Integer, AdenLabHolder> entry : adenLabHolderMap.entrySet())
		{
			if (entry.getValue().getGameType() != AdenLabGameType.INCREDIBLE)
			{
				continue;
			}
			
			// int pageIndex = entry.getKey();
			final AdenLabHolder holder = entry.getValue();
			for (Entry<Byte, Map<Byte, List<AdenLabStageHolder>>> option : holder.getOptions().entrySet())
			{
				// byte optionIndex = option.getKey();
				final List<AdenLabStageHolder> stageList = option.getValue().get(transcendentLevel);
				if ((stageList != null) && !stageList.isEmpty())
				{
					stageList.forEach(stageHolder ->
					{
						stageHolder.getSkills().forEach(skill ->
						{
							final int skillid = skill.getId();
							final int skillLevel = skill.getLvl();
							addSkillIfNeeded(player, skillid, skillLevel);
						});
					});
				}
			}
		}
	}
	
	/**
	 * Checks if a player already possesses a specific skill at the required level.<br>
	 * If the skill is missing or has a different level, it adds the new skill to the {@code Player}.
	 * @param player The {@code Player} object to modify.
	 * @param skillId The unique identifier for the skill.
	 * @param skillLevel The required level of the skill to be added.
	 */
	private static void addSkillIfNeeded(Player player, int skillId, int skillLevel)
	{
		final Skill existingSkill = player.getKnownSkill(skillId);
		if ((existingSkill == null) || (existingSkill.getLevel() != skillLevel))
		{
			player.addSkill(SkillData.getInstance().getSkill(skillId, skillLevel), false);
		}
	}
	
	/**
	 * Removes specific skills from a {@code Player}.<br>
	 * This method checks the data for a given {@code bossId}.<br>
	 * It removes any known skills that match the laboratory data.
	 * @param player The {@code Player} to modify.
	 * @param bossId The unique identifier for the boss.
	 */
	public static void deletePlayerSkills(Player player, byte bossId)
	{
		for (Entry<Integer, AdenLabHolder> entry : AdenLaboratoryData.getInstance().getAdenLabData(bossId).entrySet())
		{
			// final int pageIndex = entry.getKey();
			final AdenLabHolder holder = entry.getValue();
			for (Entry<Byte, Map<Byte, List<AdenLabStageHolder>>> optionEntries : holder.getOptions().entrySet())
			{
				// final int optionIndex = optionEntries.getKey();
				final Map<Byte, List<AdenLabStageHolder>> stageMap = optionEntries.getValue();
				for (Entry<Byte, List<AdenLabStageHolder>> stageHolder : stageMap.entrySet())
				{
					// final int stageLevel = stageHolder.getKey();
					final List<AdenLabStageHolder> data = stageHolder.getValue();
					if ((data != null) && !data.isEmpty())
					{
						data.forEach(dataHolder ->
						{
							dataHolder.getSkills().forEach(skill ->
							{
								final int skillid = skill.getId();
								final int skillLevel = skill.getLvl();
								if (player.getKnownSkill(skillid) != null)
								{
									Skill toRemove = SkillData.getInstance().getSkill(skillid, skillLevel);
									player.removeSkill(toRemove);
								}
							});
						});
					}
				}
			}
		}
	}
	
	/*
	 * * * * * * * * * * * * * * * * * * PACKETS BLOCK * * * * * * * * * * * * * * * * *
	 */
	// incoming
	/**
	 * Processes and sends information about a specific Aden Lab boss to the player.<br>
	 * It validates if the {@code bossId} exists in the data records.<br>
	 * If valid, it calculates transcendent probabilities and sends the info packet.<br>
	 * If invalid, it logs a warning and sends a failure packet.
	 * @param activeChar The {@code Player} who requested the information.
	 * @param bossId The unique identifier for the boss to look up.
	 */
	public static void processRequestAdenLabBossInfo(Player activeChar, byte bossId)
	{
		final Map<Byte, Map<Integer, AdenLabHolder>> holder = AdenLaboratoryData.getInstance().getAllAdenLabData();
		if ((holder == null) || !holder.containsKey(bossId))
		{
			LOGGER.warning("Player " + activeChar.getName() + " [" + activeChar.getObjectId() + "] requested INFO for a non-existing boss with ID: " + bossId);
			activeChar.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		// Needs to be sent here, else it won't show the Incredible stages' chance.
		processTranscendentProbabilities(activeChar, bossId);
		
		activeChar.sendPacket(new ExAdenLabBossInfo(bossId, activeChar));
	}
	
	/**
	 * Processes a request to retrieve the boss list for Aden Laboratory.<br>
	 * It validates that all provided IDs exist in the data configuration.<br>
	 * If any ID is invalid, it logs a warning and stops processing.<br>
	 * Otherwise, it sends the validated list back to the player.
	 * @param player The {@code Player} who sent the request.
	 * @param bossList A {@code List} of integer IDs representing the bosses requested.
	 */
	public static void processRequestAdenLabBossList(Player player, List<Integer> bossList)
	{
		player.addRequest(new AdenLabRequest(player));
		
		final Map<Byte, Map<Integer, AdenLabHolder>> holder = AdenLaboratoryData.getInstance().getAllAdenLabData();
		if ((holder == null) || holder.isEmpty())
		{
			player.removeRequest(AdenLabRequest.class);
			return;
		}
		
		final List<Integer> effectiveBossList;
		if (bossList.isEmpty())
		{
			effectiveBossList = new ArrayList<>(holder.size());
			for (byte bossId : holder.keySet())
			{
				effectiveBossList.add((int) bossId);
			}
			Collections.sort(effectiveBossList);
		}
		else
		{
			effectiveBossList = bossList;
			for (int bossId : effectiveBossList)
			{
				if (!holder.containsKey((byte) bossId))
				{
					player.removeRequest(AdenLabRequest.class);
					LOGGER.warning("Player " + player.getName() + " [" + player.getObjectId() + "] requested the wrong BOSS LIST, specifically missing a boss with ID: " + bossId);
					return;
				}
			}
		}
		
		final List<Integer> unlockedBossList = new ArrayList<>(effectiveBossList.size());
		final AdenLabProgress adenLab = player.getAdenLabProgress();
		for (int bossId : effectiveBossList)
		{
			if (adenLab.getUnlockedPage((byte) bossId) > 0)
			{
				unlockedBossList.add(bossId);
			}
		}
		
		player.removeRequest(AdenLabRequest.class);
		player.sendPacket(new ExAdenLabBossList(unlockedBossList, player));
	}
	
	/**
	 * Unlocks a specific boss for the player in the Aden Laboratory.<br>
	 * Validates boss data and unlock fee items, consumes the fee, persists state, and sends {@code ExAdenLabBossUnlock}.
	 * @param player The {@code Player} who is requesting the unlock.
	 * @param bossId The unique identifier of the boss to be unlocked.
	 * @param feeIndex The fee option index sent by the client.
	 */
	public static void processRequestAdenLabBossUnlock(Player player, int bossId, int feeIndex)
	{
		player.addRequest(new AdenLabRequest(player));
		
		final Map<Byte, Map<Integer, AdenLabHolder>> adenLabHolder = AdenLaboratoryData.getInstance().getAllAdenLabData();
		if ((adenLabHolder == null) || !adenLabHolder.containsKey((byte) bossId))
		{
			player.removeRequest(AdenLabRequest.class);
			player.sendPacket(new ExAdenLabBossUnlock(bossId, false));
			LOGGER.warning("Player " + player.getName() + " [" + player.getObjectId() + "] tried to unlock missing boss ID " + bossId);
			return;
		}
		
		final Map<Item, Long> feeItemsMap = getFeeItemsFromCache(player, AdenLaboratoryConfig.ADENLAB_BOSS_UNLOCK_FEE_CACHE, feeIndex);
		if (feeItemsMap.isEmpty())
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			player.sendPacket(SystemMessageId.NOT_ENOUGH_ITEMS);
			player.removeRequest(AdenLabRequest.class);
			player.sendPacket(new ExAdenLabBossUnlock(bossId, false));
			return;
		}
		
		for (Entry<Item, Long> entry : feeItemsMap.entrySet())
		{
			final Item item = entry.getKey();
			final long requiredAmount = entry.getValue();
			if ((item == null) || (item.getCount() < requiredAmount))
			{
				player.sendPacket(ActionFailed.STATIC_PACKET);
				player.sendPacket(SystemMessageId.NOT_ENOUGH_ITEMS);
				player.removeRequest(AdenLabRequest.class);
				player.sendPacket(new ExAdenLabBossUnlock(bossId, false));
				return;
			}
		}
		
		takeItemsAndUpdateInventory(player, feeItemsMap, 0);
		
		final AdenLabProgress adenLab = player.getAdenLabProgress();
		adenLab.setUnlockedPage((byte) bossId, Math.max(1, adenLab.getUnlockedPage((byte) bossId)));
		storeAdenLabBossData(player);
		
		player.removeRequest(AdenLabRequest.class);
		player.sendPacket(new ExAdenLabBossUnlock(bossId, true));
	}
	
	/**
	 * Processes a normal game request for the Aden Laboratory.<br>
	 * This method validates the player's currency and items before attempting to open a card.<br>
	 * It updates the player's progress and rewards them if the correct card is found.
	 * @param player The {@code Player} who is initiating the laboratory request.
	 * @param bossId The unique identifier for the boss associated with the lab.
	 * @param pageIndex The current page index being accessed by the player.
	 * @param feeIndex The index used to determine which items are required as a fee.
	 */
	public static void processRequestAdenLabNormalPlay(Player player, byte bossId, byte pageIndex, int feeIndex)
	{
		final AdenLabHolder adenLabHolder = AdenLaboratoryData.getInstance().getAdenLabDataByPageIndex(bossId, pageIndex);
		if (adenLabHolder == null)
		{
			LOGGER.warning("Player " + player.getName() + " [" + player.getObjectId() + "] tried to access missing data for boss with ID " + bossId + " and page with ID " + pageIndex);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.addRequest(new AdenLabRequest(player));
		
		final long adenaCount = AdenLaboratoryConfig.ADENLAB_NORMAL_ADENA_FEE_AMOUNT;
		if (player.getInventory().getAdena() < adenaCount)
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			player.sendPacket(SystemMessageId.NOT_ENOUGH_ADENA);
			player.removeRequest(AdenLabRequest.class);
			return;
		}
		
		// Fetch fee items and validate if the player has enough of them.
		final Map<Item, Long> feeItemsMap = getFeeItemsFromCache(player, AdenLaboratoryConfig.ADENLAB_NORMAL_ROLL_FEE_TYPE_CACHE, feeIndex);
		if (!feeItemsMap.isEmpty())
		{
			for (Entry<Item, Long> entry : feeItemsMap.entrySet())
			{
				final Item item = entry.getKey();
				final long requiredAmount = entry.getValue();
				if ((item == null) || (item.getCount() < requiredAmount))
				{
					player.sendPacket(ActionFailed.STATIC_PACKET);
					player.sendPacket(SystemMessageId.NOT_ENOUGH_ITEMS);
					player.removeRequest(AdenLabRequest.class);
					return;
				}
			}
		}
		
		// Take items and update inventory.
		takeItemsAndUpdateInventory(player, feeItemsMap, adenaCount);
		
		// TODO: Keep an eye out on newer releases since this might change. At the moment we assume that all Normal games have ONLY ONE stage!
		final byte result = calculateSuccess(bossId, pageIndex, (byte) 1, player, false, 0);
		final AdenLabProgress adenLab = player.getAdenLabProgress();
		if (result == 0)
		{
			// We failed to open the correct card, so we increment the count.
			adenLab.incrementOpenedCardsCount(bossId);
		}
		else
		{
			// We have found the right card, so we increment the page number and reset the card count back to 0.
			// Increment the page limit only if a higher page is not already opened to prevent exploits.
			if (adenLab.getUnlockedPage(bossId) == pageIndex)
			{
				adenLab.incrementPage(bossId);
			}
			
			adenLab.setOpenedCardsCount(bossId, 0);
			giveAdenLabSkills(player, bossId, pageIndex, (byte) 1, 1); // optionIndex starts from 1
		}
		
		player.removeRequest(AdenLabRequest.class);
		player.sendPacket(new ExAdenLabNormalPlay(bossId, pageIndex, result));
	}
	
	/**
	 * Processes a request to view the normal slot for a specific boss.<br>
	 * It retrieves the laboratory data and sends the remaining card count to the {@code Player}.<br>
	 * If the requested data is missing, it sends a failure packet.
	 * @param player The {@code Player} who initiated the request.
	 * @param bossId The unique identifier for the boss.
	 * @param pageIndex The specific page index of the laboratory data.
	 */
	public static void processRequestAdenLabNormalSlot(Player player, int bossId, int pageIndex)
	{
		player.addRequest(new AdenLabRequest(player));
		
		final AdenLabHolder adenLabHolder = AdenLaboratoryData.getInstance().getAdenLabDataByPageIndex(bossId, pageIndex);
		if (adenLabHolder == null)
		{
			player.removeRequest(AdenLabRequest.class);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		player.removeRequest(AdenLabRequest.class);
		player.sendPacket(new ExAdenLabNormalSlot(bossId, pageIndex, (byte) (adenLabHolder.getCardCount() - player.getAdenLabProgress().getOpenedCardsCount((byte) bossId))));
	}
	
	/**
	 * Processes a special fix request for the Aden Laboratory.<br>
	 * This method validates the player's adena and applies the selected skills.<br>
	 * It also updates the unlocked pages and recalculates combat power.
	 * @param player The {@code Player} who is performing the action.
	 * @param bossId The unique identifier for the boss in the laboratory.
	 * @param pageIndex The specific page index being processed.
	 * @param feeIndex The index used to determine the required fee.
	 */
	public static void processRequestAdenLabSpecialFix(Player player, byte bossId, byte pageIndex, int feeIndex)
	{
		player.addRequest(new AdenLabRequest(player));
		
		final long adenaCount = AdenLaboratoryConfig.ADENLAB_SPECIAL_CONFIRM_FEE;
		if (player.getInventory().getAdena() < adenaCount)
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			player.sendPacket(SystemMessageId.NOT_ENOUGH_ADENA);
			player.removeRequest(AdenLabRequest.class);
			player.sendPacket(new ExAdenLabSpecialFix(bossId, pageIndex, false));
			return;
		}
		
		// Ensure the first-level map is not null for 'drawnOptions'.
		final AdenLabProgress adenLab = player.getAdenLabProgress();
		Map<Byte, Map<Byte, Integer>> drawnOptionsMap = adenLab.getDrawnOptions().get(bossId);
		if (drawnOptionsMap == null)
		{
			drawnOptionsMap = new HashMap<>(); // Initialize as empty if null.
		}
		
		Map<Byte, Integer> drawnOptions = drawnOptionsMap.get(pageIndex);
		if (drawnOptions == null)
		{
			drawnOptions = new HashMap<>(); // Initialize as empty if null.
		}
		
		final Iterator<Entry<Byte, Integer>> iterator = drawnOptions.entrySet().iterator();
		while (iterator.hasNext())
		{
			final Entry<Byte, Integer> optionsMap = iterator.next();
			final byte optionIndex = optionsMap.getKey();
			final int stageLevel = optionsMap.getValue();
			
			adenLab.setConfirmedOption(bossId, pageIndex, optionIndex, stageLevel);
			
			giveAdenLabSkills(player, bossId, pageIndex, optionIndex, stageLevel);
			
			iterator.remove();
			
			// Reset drawn options.
			adenLab.setDrawnOption(bossId, pageIndex, optionIndex, -1);
		}
		
		// Increment the page limit only if a higher page is not already opened to prevent exploits.
		if (adenLab.getUnlockedPage(bossId) == pageIndex)
		{
			adenLab.incrementPage(bossId);
			
			// Update combat power.
			calculateAdenLabCombatPower(player);
		}
		
		// Self-explanatory.
		takeItemsAndUpdateInventory(player, new HashMap<>(), adenaCount); // Empty map because the fee is only adena.
		
		player.removeRequest(AdenLabRequest.class);
		player.sendPacket(new ExAdenLabSpecialFix(bossId, pageIndex, true));
	}
	
	/**
	 * Processes a special research request for the Aden Laboratory.<br>
	 * It validates the player's adena and calculates success rates for all options.<br>
	 * The method then updates the inventory and sends the result to the player.
	 * @param player The {@code Player} who is performing the action.
	 * @param bossId The unique identifier for the boss.
	 * @param pageIndex The index of the current laboratory page.
	 * @param feeIndex The index used to retrieve the required fees.
	 */
	public static void processRequestAdenLabSpecialPlay(Player player, byte bossId, byte pageIndex, int feeIndex)
	{
		player.addRequest(new AdenLabRequest(player));
		
		final AdenLabHolder adenLabHolder = AdenLaboratoryData.getInstance().getAdenLabDataByPageIndex(bossId, pageIndex);
		if (adenLabHolder == null)
		{
			player.removeRequest(AdenLabRequest.class);
			player.sendPacket(ActionFailed.STATIC_PACKET);
			return;
		}
		
		final long adenaCount = AdenLaboratoryConfig.ADENLAB_SPECIAL_RESEARCH_FEE;
		if (player.getInventory().getAdena() < adenaCount)
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			player.sendPacket(SystemMessageId.NOT_ENOUGH_ADENA);
			player.removeRequest(AdenLabRequest.class);
			return;
		}
		
		// Calculate success based on the number of stageIndices in the holder.
		final Map<Integer, Integer> drawnOptions = new HashMap<>();
		for (int i = 1; i <= adenLabHolder.getOptions().size(); i++)
		{
			final int result = calculateSuccess(bossId, pageIndex, (byte) i, player, false, 0);
			drawnOptions.put(i, result);
		}
		
		// Take items and handle UI update.
		takeItemsAndUpdateInventory(player, new HashMap<>(), adenaCount); // Yes, the empty map is intentionally sent.
		
		for (Entry<Integer, Integer> temp : drawnOptions.entrySet())
		{
			player.getAdenLabProgress().setDrawnOption(bossId, pageIndex, temp.getKey().byteValue(), temp.getValue());
		}
		
		player.removeRequest(AdenLabRequest.class);
		player.sendPacket(new ExAdenLabSpecialPlay(bossId, pageIndex, (byte) drawnOptions.size(), drawnOptions));
	}
	
	/**
	 * Processes the request to retrieve special probabilities for a specific boss and page.<br>
	 * It fetches data from {@code AdenLaboratoryData} and builds a probability map.<br>
	 * If the data is valid, it sends an {@code ExAdenLabSpecialProb} packet to the player.<br>
	 * If no data exists, it sends a failure packet.
	 * @param player The {@code Player} who initiated the request.
	 * @param bossId The unique identifier for the boss.
	 * @param pageIndex The index of the page to retrieve probabilities from.
	 */
	public static void processRequestAdenLabSpecialProbability(Player player, int bossId, int pageIndex)
	{
		player.addRequest(new AdenLabRequest(player));
		
		final AdenLabHolder adenLabHolder = AdenLaboratoryData.getInstance().getAdenLabDataByPageIndex(bossId, pageIndex);
		if (adenLabHolder == null)
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			player.removeRequest(AdenLabRequest.class);
			return;
		}
		
		final Map<Integer, List<Integer>> probMap = new ConcurrentHashMap<>();
		
		int counter = 0;
		for (Entry<Byte, Map<Byte, List<AdenLabStageHolder>>> option : adenLabHolder.getOptions().entrySet())
		{
			final List<Integer> options = new ArrayList<>();
			for (List<AdenLabStageHolder> stages : option.getValue().values())
			{
				for (AdenLabStageHolder stage : stages)
				{
					final int levelIndex = stage.getStageLevel() - 1;
					final int chance = Math.round(stage.getStageChance() * 10000); // Must always multiply by 10000 because every point = 0.01%.
					
					// Ensure the list is large enough.
					while (options.size() <= levelIndex)
					{
						options.add(0); // Fill missing indices with 0.
					}
					
					options.set(levelIndex, chance);
				}
			}
			
			probMap.put(counter, options);
			counter++;
		}
		
		player.removeRequest(AdenLabRequest.class);
		player.sendPacket(new ExAdenLabSpecialProb(bossId, pageIndex, probMap));
	}
	
	/**
	 * Processes the request for a special slot in the Aden Laboratory.<br>
	 * This method retrieves both drawn and confirmed options for a specific boss and page.<br>
	 * It then sends the updated data back to the player as a packet.
	 * @param player The {@code Player} who is making the request.
	 * @param bossId The unique identifier for the boss.
	 * @param pageIndex The index of the page being accessed.
	 */
	public static void processRequestAdenLabSpecialSlot(Player player, int bossId, int pageIndex)
	{
		player.addRequest(new AdenLabRequest(player));
		
		// Ensure the first-level map is not null for 'drawnOptions'.
		final AdenLabProgress adenLab = player.getAdenLabProgress();
		Map<Byte, Map<Byte, Integer>> drawnOptionsMap = adenLab.getDrawnOptions().get((byte) bossId);
		if (drawnOptionsMap == null)
		{
			drawnOptionsMap = new HashMap<>(); // Initialize as empty if null.
		}
		
		Map<Byte, Integer> drawnOptions = drawnOptionsMap.get((byte) pageIndex);
		if (drawnOptions == null)
		{
			drawnOptions = new HashMap<>(); // Initialize as empty if null.
		}
		
		for (Entry<Byte, Integer> stage : drawnOptions.entrySet())
		{
			drawnOptions.putIfAbsent(stage.getKey(), stage.getValue());
		}
		
		// Ensure the first-level map is not null for 'confirmedOptions'.
		Map<Byte, Map<Byte, Integer>> confirmedOptionsMap = adenLab.getConfirmedOptions().get((byte) bossId);
		if (confirmedOptionsMap == null)
		{
			confirmedOptionsMap = new HashMap<>(); // Initialize as empty if null.
		}
		
		Map<Byte, Integer> confirmedOptions = confirmedOptionsMap.get((byte) pageIndex);
		if (confirmedOptions == null)
		{
			confirmedOptions = new HashMap<>(); // Initialize as empty if null.
		}
		
		for (Entry<Byte, Integer> stage : confirmedOptions.entrySet())
		{
			confirmedOptions.putIfAbsent(stage.getKey(), stage.getValue());
		}
		
		player.removeRequest(AdenLabRequest.class);
		player.sendPacket(new ExAdenLabSpecialSlot(bossId, pageIndex, drawnOptions, confirmedOptions));
	}
	
	/**
	 * Processes the request for a Transcendent Enchant in the Aden Laboratory.<br>
	 * This method validates the player's progress and checks if they have enough items to pay the fee.<br>
	 * If successful, it updates the player's transcend level and grants new skills.
	 * @param player The {@code Player} who is attempting the enchantment.
	 * @param bossId The unique identifier for the boss associated with the laboratory.
	 * @param feeIndex The index used to retrieve the required items from the configuration cache.
	 */
	public static void processRequestAdenLabTranscendentEnchant(Player player, byte bossId, int feeIndex)
	{
		if (!AdenLaboratoryConfig.ADENLAB_INCREDIBLE_ROLL_FEE_TYPE_CACHE.containsKey(feeIndex))
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			player.sendPacket(SystemMessageId.THE_FUNCTION_IS_UNAVAILABLE);
			// player.sendPacket(new ExAdenLabTranscendEnchant(bossId,(byte) 0));
			LOGGER.warning("Player " + player.getName() + " [" + player.getObjectId() + "] sent unknown fee index [" + feeIndex + "].");
			return;
		}
		
		player.addRequest(new AdenLabRequest(player));
		final AdenLabProgress adenLab = player.getAdenLabProgress();
		final int currentTranscendLevel = adenLab.getTranscendLevel(bossId);
		final int currentUnlockedPage = adenLab.getUnlockedPage(bossId);
		
		// Make sure the player has unlocked the Transcendent stages.
		for (byte pageIndex : AdenLaboratoryData.getInstance().getTranscendentStageIndicesByBossId(bossId))
		{
			if (currentUnlockedPage < pageIndex)
			{
				player.removeRequest(AdenLabRequest.class);
				return;
			}
		}
		
		// Fetch fee items and validate if the player has enough of them.
		final Map<Item, Long> feeItemsMap = getFeeItemsFromCache(player, AdenLaboratoryConfig.ADENLAB_INCREDIBLE_ROLL_FEE_TYPE_CACHE, feeIndex);
		if (!feeItemsMap.isEmpty())
		{
			for (Entry<Item, Long> entry : feeItemsMap.entrySet())
			{
				final Item item = entry.getKey();
				final long requiredAmount = entry.getValue();
				if ((item == null) || (item.getCount() < requiredAmount))
				{
					player.sendPacket(ActionFailed.STATIC_PACKET);
					player.sendPacket(SystemMessageId.NOT_ENOUGH_ITEMS);
					player.removeRequest(AdenLabRequest.class);
					return;
				}
			}
		}
		else
		{
			player.removeRequest(AdenLabRequest.class);
			player.sendPacket(SystemMessageId.NOT_WORKING_PLEASE_TRY_AGAIN_LATER);
			LOGGER.warning("Missing or incorrectly set incredible stage fees.");
			return;
		}
		
		// Take items and update inventory.
		takeItemsAndUpdateInventory(player, feeItemsMap, 0);
		
		// TODO: keep an eye out on newer releases since this might change.
		// At the moment we assume that all Transcendent stages have a pageIndex of 25 and optionIndex of 1.
		final byte result = calculateSuccess(bossId, (byte) 25, (byte) 1, player, false, 0);
		if (result == 1)
		{
			adenLab.incrementTranscendLevel(bossId);
			
			final int newLevel = currentTranscendLevel + 1;
			giveAdenLabSkills(player, bossId, (byte) 25, (byte) 1, newLevel);
			if (newLevel >= 2)
			{
				player.getInventory().applyItemSkills();
				player.getStat().recalculateStats(false);
			}
			
			calculateAdenLabCombatPower(player);
			
			World.broadcastToAllOnlinePlayers(new ExAdenLabTranscendAnnounce(player.getName(), bossId, (byte) newLevel));
		}
		
		player.removeRequest(AdenLabRequest.class);
		player.sendPacket(new ExAdenLabTranscendEnchant(bossId, result));
	}
	
	/**
	 * Calculates and sends the transcendence probabilities for a specific boss.<br>
	 * This method retrieves data from {@code AdenLaboratoryData}.<br>
	 * It builds a list of chances based on stage levels.<br>
	 * Finally, it sends an {@code ExAdenLabTranscendProb} packet to the player.
	 * @param player The {@code Player} receiving the probability data.
	 * @param bossId The unique identifier for the boss being processed.
	 */
	public static void processTranscendentProbabilities(Player player, byte bossId)
	{
		player.addRequest(new AdenLabRequest(player));
		
		// We assume all Incredible stages have the same index of 25, otherwise we would have to create a new cache or loop through all bosses and pages to find those with gameType equal to AdenLabGameType.INCREDIBLE.
		final AdenLabHolder adenLabHolder = AdenLaboratoryData.getInstance().getAdenLabDataByPageIndex(bossId, 25);
		if (adenLabHolder == null)
		{
			player.sendPacket(ActionFailed.STATIC_PACKET);
			player.removeRequest(AdenLabRequest.class);
			return;
		}
		
		final List<Integer> options = new ArrayList<>();
		
		// The outer loop is not really necessary but makes it future-proof as it allows for multiple option paths for each page.
		for (Entry<Byte, Map<Byte, List<AdenLabStageHolder>>> optionIndices : adenLabHolder.getOptions().entrySet())
		{
			for (List<AdenLabStageHolder> stages : optionIndices.getValue().values())
			{
				for (AdenLabStageHolder holder : stages)
				{
					final int levelIndex = holder.getStageLevel() - 1;
					final int chance = Math.round(holder.getStageChance() * 10000); // Must always multiply by 10000 because every point = 0.01%.
					while (options.size() <= levelIndex)
					{
						options.add(0); // Filling missing indices with 0 as a precaution.
					}
					
					options.set(levelIndex, chance);
				}
			}
		}
		
		player.removeRequest(AdenLabRequest.class);
		player.sendPacket(new ExAdenLabTranscendProb(bossId, options));
	}
	
	/*
	 * * * * * * * * * * * * * * * * * * DAO BLOCK * * * * * * * * * * * * * * * * *
	 */
	/**
	 * Checks if the {@code aden_laboratory} table exists in the database.<br>
	 * Creates the table automatically if it is missing.<br>
	 * Logs an error if a {@code SQLException} occurs during this process.
	 */
	public static void ensureAdenLabTableExists()
	{
		try (Connection con = DatabaseFactory.getConnection())
		{
			final DatabaseMetaData metaData = con.getMetaData();
			final ResultSet result = metaData.getTables(null, null, "aden_laboratory", null);
			if (!result.next())
			{
				try (Statement statement = con.createStatement())
				{
					statement.executeUpdate("CREATE TABLE aden_laboratory (" + "charId INT NOT NULL, " + "bossId INT NOT NULL, " + "unlockedPage INT NOT NULL, " + "openedCardsCount INT NOT NULL, " + "specialDrawnOptions TEXT, " + "specialConfirmedOptions TEXT, " + "transcendLevel INT NOT NULL, " + "UNIQUE (charId, bossId) " + ");");
					LOGGER.info("Missing 'aden_laboratory' table was successfully created.");
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Error creating 'aden_laboratory' table.", e);
		}
	}
	
	/**
	 * Saves the current progress of a {@code Player} in the Aden Laboratory to the database.<br>
	 * This method iterates through all available boss data and updates their specific stats.<br>
	 * It handles values like unlocked pages, card counts, and special options.
	 * @param player The {@code Player} whose laboratory data needs to be saved.
	 */
	public static void storeAdenLabBossData(Player player)
	{
		for (Entry<Byte, Map<Integer, AdenLabHolder>> entry : AdenLaboratoryData.getInstance().getAllAdenLabData().entrySet())
		{
			final byte bossId = entry.getKey();
			final AdenLabProgress adenLab = player.getAdenLabProgress();
			final String drawnOptions = transformSpecialGameOptionsToString(adenLab.getDrawnOptions());
			final String confirmedOptions = transformSpecialGameOptionsToString(adenLab.getConfirmedOptions());
			
			final int objectId = player.getObjectId();
			try (Connection con = DatabaseFactory.getConnection();
				PreparedStatement statement = con.prepareStatement("REPLACE INTO aden_laboratory (charId,bossId,unlockedPage,openedCardsCount,specialDrawnOptions,specialConfirmedOptions,transcendLevel) VALUES (?,?,?,?,?,?,?)"))
			{
				statement.setInt(1, objectId);
				statement.setInt(2, bossId);
				statement.setInt(3, adenLab.getUnlockedPage(bossId));
				statement.setInt(4, adenLab.getOpenedCardsCount(bossId));
				statement.setString(5, drawnOptions);
				statement.setString(6, confirmedOptions);
				statement.setInt(7, adenLab.getTranscendLevel(bossId));
				statement.execute();
			}
			catch (Exception e)
			{
				LOGGER.log(Level.SEVERE, "Could not update Aden Lab data for player: " + objectId, e);
			}
		}
	}
	
	/**
	 * Loads the Aden Laboratory progress from the database.<br>
	 * This method updates the {@code Player} object with saved data.<br>
	 * It handles errors by logging a severe message if the query fails.
	 * @param player The {@code Player} whose data needs to be restored.
	 */
	public static void restorePlayerData(Player player)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT * FROM aden_laboratory WHERE charId=?"))
		{
			ps.setInt(1, player.getObjectId());
			try (ResultSet statement = ps.executeQuery())
			{
				while (statement.next())
				{
					final int bossId = statement.getInt("bossId");
					final int unlockedPage = statement.getInt("unlockedPage");
					final int openedCardsCount = statement.getInt("openedCardsCount");
					final String specialDrawnOptions = statement.getString("specialDrawnOptions");
					final String specialConfirmedOptions = statement.getString("specialConfirmedOptions");
					final int transcendLevel = statement.getInt("transcendLevel");
					setPlayerData(player, (byte) bossId, (byte) unlockedPage, openedCardsCount, specialDrawnOptions, specialConfirmedOptions, transcendLevel);
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not restore Aden Lab data for player " + player.getName() + "[" + player.getObjectId() + "].", e);
		}
	}
	
	/**
	 * Updates the Aden Laboratory progress for a specific {@code Player}.<br>
	 * This method synchronizes multiple game states including unlocked pages and card counts.<br>
	 * It also handles special options and transcendence levels for the laboratory.
	 * @param player The {@code Player} whose data is being updated.
	 * @param bossId The unique identifier for the boss in the Aden Laboratory.
	 * @param unlockedPage The current page index that has been unlocked by the player.
	 * @param openedCardsCount The total number of cards the player has opened.
	 * @param specialDrawnOptions A string representing the options drawn during a special game.
	 * @param specialConfirmedOptions A string representing the confirmed options in a special game.
	 * @param transcendLevel The current transcendence level reached by the player for this boss.
	 */
	private static void setPlayerData(Player player, byte bossId, byte unlockedPage, int openedCardsCount, String specialDrawnOptions, String specialConfirmedOptions, int transcendLevel)
	{
		final AdenLabProgress adenLab = player.getAdenLabProgress();
		adenLab.setUnlockedPage(bossId, unlockedPage);
		adenLab.setOpenedCardsCount(bossId, openedCardsCount);
		adenLab.setDrawnOptions(getSpecialGameOptionsFromString(specialDrawnOptions));
		adenLab.setConfirmedOptions(getSpecialGameOptionsFromString(specialConfirmedOptions));
		adenLab.setTranscendLevel(bossId, transcendLevel);
	}
	
	/**
	 * Removes the {@code aden_laboratory} records from the database.<br>
	 * This method deletes all progress associated with a specific player.
	 * @param player The {@code Player} whose data should be removed.
	 */
	public static void deletePlayerData(Player player)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement statement = con.prepareStatement("DELETE FROM aden_laboratory WHERE charId=?"))
		{
			statement.setInt(1, player.getObjectId());
			statement.execute();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.SEVERE, "Could not delete Aden Lab data for player: " + player.getObjectId(), e);
		}
	}
	
	/**
	 * Converts the nested map of game options into a formatted string.<br>
	 * The string follows the format {@code bossId,pageIndex,optionIndex,stageLevel}.<br>
	 * Multiple entries are separated by semicolons.
	 * @param options A nested {@code Map} containing boss IDs, page indices, option indices, and stage levels.
	 * @return A formatted {@code String} representing all game options.
	 */
	private static String transformSpecialGameOptionsToString(Map<Byte, Map<Byte, Map<Byte, Integer>>> options)
	{
		final StringBuilder sb = new StringBuilder();
		
		for (Entry<Byte, Map<Byte, Map<Byte, Integer>>> bossEntry : options.entrySet())
		{
			byte bossId = bossEntry.getKey();
			
			for (Entry<Byte, Map<Byte, Integer>> pageEntry : bossEntry.getValue().entrySet())
			{
				byte pageIndex = pageEntry.getKey();
				
				for (Entry<Byte, Integer> optionEntry : pageEntry.getValue().entrySet())
				{
					byte optionIndex = optionEntry.getKey();
					int stageLevel = optionEntry.getValue();
					
					// Append the formatted entry.
					if (!sb.isEmpty())
					{
						sb.append(';');
					}
					sb.append(bossId).append(',').append(pageIndex).append(',').append(optionIndex).append(',').append(stageLevel);
				}
			}
		}
		
		return sb.toString();
	}
	
	/**
	 * Parses a formatted string into a nested map of game options.<br>
	 * The input string should contain semicolon-separated entries.<br>
	 * Each entry must contain four comma-separated values for boss ID, page index, option index, and stage level.<br>
	 * Invalid entries or null data will be skipped during processing.
	 * @param data The raw string containing the game options data.
	 * @return A nested map structure mapping {@code bossId} to {@code pageIndex} to {@code optionIndex} with its corresponding {@code stageLevel}.
	 */
	public static Map<Byte, Map<Byte, Map<Byte, Integer>>> getSpecialGameOptionsFromString(String data)
	{
		final Map<Byte, Map<Byte, Map<Byte, Integer>>> options = new HashMap<>();
		if ((data == null) || data.isEmpty())
		{
			return options;
		}
		
		final String[] entries = data.split(";");
		for (String entry : entries)
		{
			String[] parts = entry.split(",");
			
			if (parts.length != 4)
			{
				continue;
			}
			
			try
			{
				byte bossId = Byte.parseByte(parts[0]);
				byte pageIndex = Byte.parseByte(parts[1]);
				byte optionIndex = Byte.parseByte(parts[2]);
				int stageLevel = Integer.parseInt(parts[3]);
				
				options.computeIfAbsent(bossId, k -> new HashMap<>()).computeIfAbsent(pageIndex, k -> new HashMap<>()).put(optionIndex, stageLevel);
			}
			catch (NumberFormatException e)
			{
				LOGGER.log(Level.WARNING, "Skipping invalid entry: " + entry);
			}
		}
		
		return options;
	}
}
