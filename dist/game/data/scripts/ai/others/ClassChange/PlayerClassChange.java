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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.SkillTreeData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.enums.player.ShortcutType;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerClassChangeRequest;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillLearn;
import org.l2jmobius.gameserver.mechanics.variables.PlayerVariables;
import org.l2jmobius.gameserver.network.ConnectionState;
import org.l2jmobius.gameserver.network.Disconnection;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.CharSelectionInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExAcquireSkillResult;
import org.l2jmobius.gameserver.network.serverpackets.RestartResponse;
import org.l2jmobius.gameserver.network.serverpackets.classchange.ExClassChangeFail;

/**
 * Handles the logic for players changing their character classes.<br>
 * This script manages requirements and execution for {@code OnPlayerClassChangeRequest} events.
 * @author Galagard
 */
public class PlayerClassChange extends Script
{
	/**
	 * Handles the logic for a player requesting to change their class.<br>
	 * This method validates requirements like active coupons and zone location.<br>
	 * It manages skill extraction and history saving based on the request type.<br>
	 * Finally, it applies the new class and restarts the client if successful.
	 * @param event The {@code OnPlayerClassChangeRequest} containing all necessary change details.
	 */
	@RegisterEvent(EventType.ON_PLAYER_CLASS_CHANGE_REQUEST)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onClassChangeRequest(OnPlayerClassChangeRequest event)
	{
		final Player player = event.getPlayer();
		if (player == null)
		{
			return;
		}
		
		final ClassChangeManager manager = ClassChangeManager.getInstance();
		if (!player.getVariables().getBoolean(PlayerVariables.CLASS_CHANGE_COUPON_ACTIVE, false) || !manager.canCheckAction(player))
		{
			player.sendPacket(ExClassChangeFail.STATIC_PACKET);
			return;
		}
		
		final PlayerClass newClass = PlayerClass.getPlayerClass(event.getClassId());
		if ((newClass == null) || !manager.canChangeTo(player, event.getClassId()))
		{
			player.sendPacket(ExClassChangeFail.STATIC_PACKET);
			return;
		}
		
		final int couponItemId = player.getVariables().getInt(PlayerVariables.CLASS_CHANGE_COUPON_ITEM_ID, -1);
		final Item coupon = couponItemId > 0 ? player.getInventory().getItemByItemId(couponItemId) : null;
		if (coupon == null)
		{
			player.sendPacket(ExClassChangeFail.STATIC_PACKET);
			return;
		}
		
		// The client names the item it wants to pay the extraction with, but the fee is a server side setting.
		final int commissionId = event.getCommissionId();
		final int feeId = manager.getCouponId("extractionFee");
		if (event.isExtractSkill() && (commissionId > 0) && (commissionId != feeId))
		{
			LOGGER.warning(getClass().getSimpleName() + ": " + player + " requested a skill extraction paid with item " + commissionId + " while the configured fee is " + feeId + ".");
		}
		
		final boolean originHasSkills = !manager.getCurrentHighGradeSkills(player).isEmpty();
		final boolean destHasHistory = hasHistoryForClass(player, event.getClassId());
		
		// Case 1: origin has skills, destination has NO history.
		// extract = extracts from the source, endpoint
		// no extract = saves source in history
		if (originHasSkills && !destHasHistory)
		{
			if (event.isExtractSkill())
			{
				if (!extractFromPlayer(player))
				{
					player.sendPacket(ExClassChangeFail.STATIC_PACKET);
					return;
				}
			}
			else
			{
				saveClassHistory(player);
			}
		}
		// Case 2: origin has NO skills, destination has history.
		// extract = extracts from the destination's history, clears the entry
		// no extract = keeps destination history intact
		else if (!originHasSkills && destHasHistory)
		{
			if (event.isExtractSkill() && !extractFromHistory(player, event.getClassId()))
			{
				player.sendPacket(ExClassChangeFail.STATIC_PACKET);
				return;
			}
		}
		// Case 3: Origin has skills AND destination has history.
		// extract = extracts from destination history + saves source (required by the changelog)
		// no extract = saves source in history
		else if (originHasSkills && destHasHistory)
		{
			if (event.isExtractSkill() && !extractFromHistory(player, event.getClassId()))
			{
				player.sendPacket(ExClassChangeFail.STATIC_PACKET);
				return;
			}
			
			saveClassHistory(player);
		}
		
		// Case 4: nobody has the skill - just a class change.
		// Skills granted by spell books are wiped along with the rest, so they are handed back sealed.
		final List<Integer> bookRefunds = manager.getSkillBookRefunds(player);
		wipePlayer(player);
		applyClass(player, event.getClassId(), event.getSex());
		learnSkills(player, newClass);
		for (int refundId : bookRefunds)
		{
			player.addItem(ItemProcessType.REWARD, refundId, 1, player, true);
		}
		
		finalizeChange(player, coupon);
		clientRestart(player);
	}
	
	/**
	 * Checks if the {@code Player} has a recorded history for a specific {@code classId}.<br>
	 * It retrieves the data from the player's variables.<br>
	 * Returns {@code true} if the history string is not {@code null} and not empty.
	 * @param player The {@code Player} to check.
	 * @param classId The unique identifier for the class.
	 * @return {@code true} if history exists, otherwise {@code false}.
	 */
	private boolean hasHistoryForClass(Player player, int classId)
	{
		final String data = player.getVariables().getString(PlayerVariables.CLASS_CHANGE_HISTORY + classId, null);
		return (data != null) && !data.isEmpty();
	}
	
	/**
	 * Extracts the high grade skills the {@code Player} owns right now.<br>
	 * The extraction fee is consumed first, so the skills are only removed once they are paid for.
	 * @param player The {@code Player} performing the extraction.
	 * @return {@code true} when the extraction was paid for and applied, otherwise {@code false}.
	 */
	private boolean extractFromPlayer(Player player)
	{
		final ClassChangeManager manager = ClassChangeManager.getInstance();
		final List<Skill> toExtract = manager.getCurrentHighGradeSkills(player);
		if (toExtract.isEmpty())
		{
			return false;
		}
		
		if (!takeExtractionFee(player))
		{
			return false;
		}
		
		final int currentClassId = player.getActiveClass();
		for (Skill skill : toExtract)
		{
			final int rewardId = manager.getExtractionRewardId(currentClassId, skill);
			if (rewardId > 0)
			{
				player.addItem(ItemProcessType.REWARD, rewardId, 1, player, true);
				player.removeSkill(skill, true, true);
			}
		}
		
		player.getInventory().updateDatabase();
		return true;
	}
	
	/**
	 * Extracts the high grade skills stored in the history of the destination class.<br>
	 * The extraction fee is consumed first and the history entry is cleared once the rewards are granted.
	 * @param player The {@code Player} performing the extraction.
	 * @param destClassId The identifier of the destination class.
	 * @return {@code true} when the extraction was paid for and applied, otherwise {@code false}.
	 */
	private boolean extractFromHistory(Player player, int destClassId)
	{
		final String historyKey = PlayerVariables.CLASS_CHANGE_HISTORY + destClassId;
		final String data = player.getVariables().getString(historyKey, null);
		if ((data == null) || data.isEmpty())
		{
			return false;
		}
		
		final List<Skill> toExtract = new ArrayList<>();
		for (String s : data.split("\\|"))
		{
			final String[] p = s.split(",");
			if (p.length >= 3)
			{
				final Skill sk = SkillData.getInstance().getSkill(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]));
				if (sk != null)
				{
					toExtract.add(sk);
				}
			}
		}
		
		if (toExtract.isEmpty())
		{
			return false;
		}
		
		if (!takeExtractionFee(player))
		{
			return false;
		}
		
		final ClassChangeManager manager = ClassChangeManager.getInstance();
		if (PlayerClass.getPlayerClass(destClassId) == PlayerClass.CARDINAL)
		{
			// Cardinal: each skill has its own reward.
			// Tranquility (base or Master) = heroic, Eventide = legendary
			for (Skill skill : toExtract)
			{
				final int rewardId = manager.getExtractionRewardId(destClassId, skill);
				if (rewardId > 0)
				{
					player.addItem(ItemProcessType.REWARD, rewardId, 1, player, true);
				}
			}
		}
		else
		{
			// Normal classes: use the highest level skill to determine the reward.
			// lv1 = heroic, lv2 = pack (already contains heroic + legendary, not both separately)
			Skill best = toExtract.get(0);
			for (Skill s : toExtract)
			{
				if (s.getLevel() > best.getLevel())
				{
					best = s;
				}
			}
			
			final int rewardId = manager.getExtractionRewardId(destClassId, best);
			if (rewardId > 0)
			{
				player.addItem(ItemProcessType.REWARD, rewardId, 1, player, true);
			}
		}
		
		// Delete the entry from the destination's history after extraction.
		player.getVariables().remove(historyKey);
		player.getVariables().storeMe();
		player.getInventory().updateDatabase();
		return true;
	}
	
	/**
	 * Consumes the item required to extract a heroic or legendary skill.<br>
	 * The item is the one configured as {@code extractionFee}, never the one the client asked for.
	 * @param player The {@code Player} paying the fee.
	 * @return {@code true} when the fee was consumed, otherwise {@code false}.
	 */
	private boolean takeExtractionFee(Player player)
	{
		final int feeId = ClassChangeManager.getInstance().getCouponId("extractionFee");
		if (feeId <= 0)
		{
			return false;
		}
		
		return player.destroyItemByItemId(ItemProcessType.FEE, feeId, 1, player, true);
	}
	
	/**
	 * Saves the high-grade skill history for the player's current class.<br>
	 * This method updates the {@code PlayerVariables} based on the player's skills.<br>
	 * It handles different logic depending on whether the player is a {@code CARDINAL}.
	 * @param player The {@code Player} whose history needs to be saved.
	 */
	private void saveClassHistory(Player player)
	{
		final int currentClassId = player.getActiveClass();
		final List<Skill> highGradeSkills = ClassChangeManager.getInstance().getCurrentHighGradeSkills(player);
		if (highGradeSkills.isEmpty())
		{
			player.getVariables().set(PlayerVariables.CLASS_CHANGE_HISTORY + currentClassId, "");
			player.getVariables().storeMe();
			return;
		}
		
		final StringBuilder sb = new StringBuilder();
		if (player.getPlayerClass() == PlayerClass.CARDINAL)
		{
			// Cardinal: saves exactly the skills you have.
			for (Skill s : highGradeSkills)
			{
				if (sb.length() > 0)
				{
					sb.append('|');
				}
				sb.append(s.getId()).append(',').append(s.getLevel()).append(',').append(s.getSubLevel());
			}
		}
		else
		{
			final Skill best = highGradeSkills.get(0);
			final int bestId = best.getId();
			final Skill lv1 = SkillData.getInstance().getSkill(bestId, 1, 0);
			if (lv1 != null)
			{
				sb.append(lv1.getId()).append(',').append(lv1.getLevel()).append(',').append(lv1.getSubLevel());
			}
			
			if (best.getLevel() >= 2)
			{
				final Skill lv2 = SkillData.getInstance().getSkill(bestId, 2, 0);
				if (lv2 != null)
				{
					if (sb.length() > 0)
					{
						sb.append('|');
					}
					sb.append(lv2.getId()).append(',').append(lv2.getLevel()).append(',').append(lv2.getSubLevel());
				}
			}
		}
		
		player.getVariables().set(PlayerVariables.CLASS_CHANGE_HISTORY + currentClassId, sb.toString());
		player.getVariables().storeMe();
	}
	
	/**
	 * Removes all equipment and skills from the specified {@code Player}.<br>
	 * This method clears weapons, shields, unusable gear, and skill shortcuts.<br>
	 * It is used to reset a player's state during class changes.
	 * @param player The {@code Player} object to be wiped.
	 */
	private void wipePlayer(Player player)
	{
		player.disarmWeapons();
		player.disarmShield();
		player.disarmUnusableEquipment();
		new ArrayList<>(player.getAllSkills()).forEach(s -> player.removeSkill(s, true, true));
		player.getAllShortcuts().stream().filter(sc -> sc.getType() == ShortcutType.SKILL).forEach(sc -> player.deleteShortcut(sc.getSlot(), sc.getPage()));
	}
	
	/**
	 * Updates the character class and appearance for a specific player.<br>
	 * This method sets the new class ID and adjusts the gender based on the provided value.<br>
	 * It also triggers a data save for the {@code Player}.
	 * @param player The {@code Player} object to modify.
	 * @param id The new class identifier to apply.
	 * @param sex The gender value where {@code 1} represents female and other values represent male.
	 */
	private void applyClass(Player player, int id, int sex)
	{
		player.setPlayerClass(id);
		player.setBaseClass(id);
		if (sex == 1)
		{
			player.getAppearance().setFemale();
		}
		else
		{
			player.getAppearance().setMale();
		}
		player.store(false);
	}
	
	/**
	 * Grants the player skills based on their new class.<br>
	 * This method also removes specific skills that are no longer applicable.<br>
	 * It handles special logic for the {@code PlayerClass.CARDINAL} type.
	 * @param player The {@code Player} receiving the new skills.
	 * @param newClass The {@code PlayerClass} the player is changing into.
	 */
	private void learnSkills(Player player, PlayerClass newClass)
	{
		player.giveAvailableSkills(false, true, true);
		
		final ClassChangeManager manager = ClassChangeManager.getInstance();
		if (newClass == PlayerClass.CARDINAL)
		{
			// Cardinal: removes all variants of Tranquility and Eventide.
			final int[] cardinalSkills =
			{
				manager.getSkillId("tranquilityBaseSkill"),
				manager.getSkillId("tranquilityMasterSkill"),
				manager.getSkillId("eventideMasterSkill")
			};
			
			for (int skillId : cardinalSkills)
			{
				final Skill known = player.getKnownSkill(skillId);
				if (known != null)
				{
					player.removeSkill(known, true, true);
				}
			}
		}
		else
		{
			final Map<Long, SkillLearn> newClassTree = SkillTreeData.getInstance().getCompleteClassSkillTree(newClass);
			for (SkillLearn learn : newClassTree.values())
			{
				if (manager.hasRequiredBookForStar(learn, 4))
				{
					final Skill known = player.getKnownSkill(learn.getSkillId());
					if (known != null)
					{
						player.removeSkill(known, true, true);
					}
				}
			}
		}
	}
	
	/**
	 * Completes the class change process for a player.<br>
	 * This method removes the {@code coupon} item from the inventory.<br>
	 * It clears relevant variables and updates the player's stats.<br>
	 * Finally, it broadcasts the updated information to all clients.
	 * @param player The {@code Player} undergoing the class change.
	 * @param coupon The {@code Item} used as a coupon for the change.
	 */
	private void finalizeChange(Player player, Item coupon)
	{
		player.destroyItem(ItemProcessType.FEE, coupon, 1, player, true);
		player.getVariables().remove(PlayerVariables.CLASS_CHANGE_COUPON_ACTIVE);
		player.getVariables().remove(PlayerVariables.CLASS_CHANGE_COUPON_ITEM_ID);
		player.getStat().recalculateStats(false);
		player.getVariables().storeMe();
		player.broadcastUserInfo();
		player.sendSkillList();
		player.sendPacket(new ExAcquireSkillResult(0, 0, true, SystemMessageId.CONGRATULATIONS_YOU_VE_COMPLETED_THE_CLASS_CHANGE));
	}
	
	/**
	 * Restarts the game client for a specific player.<br>
	 * This method disconnects and reconnects the {@code GameClient}.<br>
	 * It sends a restart response and updates the character selection info.
	 * @param player The {@code Player} object to restart.
	 */
	private void clientRestart(Player player)
	{
		final GameClient client = player.getClient();
		if (client != null)
		{
			Disconnection.of(client, player).storeAndDelete();
			client.setConnectionState(ConnectionState.AUTHENTICATED);
			client.sendPacket(RestartResponse.TRUE);
			final CharSelectionInfo cl = new CharSelectionInfo(client.getAccountName(), client.getSessionId().playOkID1);
			client.sendPacket(cl);
			client.setCharSelection(cl.getCharInfo());
		}
	}
	
	/**
	 * This is the entry point for the {@code ClassChange} application.<br>
	 * It initializes a new instance of {@code PlayerClassChange}.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new PlayerClassChange();
	}
}