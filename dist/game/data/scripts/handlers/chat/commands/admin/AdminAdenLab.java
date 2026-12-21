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
package handlers.chat.commands.admin;

import java.util.Map;
import java.util.Map.Entry;

import org.l2jmobius.gameserver.data.holders.AdenLabHolder;
import org.l2jmobius.gameserver.data.xml.AdenLaboratoryData;
import org.l2jmobius.gameserver.data.xml.AdminData;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.IllegalActionPunishmentType;
import org.l2jmobius.gameserver.handler.IAdminCommandHandler;
import org.l2jmobius.gameserver.managers.AdenLaboratoryManager;
import org.l2jmobius.gameserver.managers.PunishmentManager;
import org.l2jmobius.gameserver.network.serverpackets.adenlab.ExAdenLabBossInfo;

/**
 * Handles administrative commands related to the Aden Laboratory.<br>
 * This class allows administrators to manage laboratory data and interact with {@code AdenLaboratoryManager}.
 * @author SaltyMike
 */
public class AdminAdenLab implements IAdminCommandHandler
{
	private static final String[] ADMIN_COMMANDS =
	{
		"admin_adenlab",
		"admin_adenlab_reset",
		"admin_adenlab_setmax",
		"admin_adenlab_reload"
	};
	
	/**
	 * Processes administrative commands related to the Aden Laboratory.<br>
	 * This method handles reloading data, resetting player progress, and setting maximum progression.
	 * @param command The name of the command to execute.
	 * @param activeChar The {@code Player} who is executing the command.
	 * @return {@code true} if the command was recognized and processed successfully, otherwise {@code false}.
	 */
	@Override
	public boolean onCommand(String command, Player activeChar)
	{
		if (command.equalsIgnoreCase("admin_adenlab"))
		{
			// TODO: Create and handle main menu in HTML.
		}
		else if (command.equalsIgnoreCase("admin_adenlab_reload"))
		{
			activeChar.sendMessage("Reloading Aden Laboratory data...");
			AdenLaboratoryData.getInstance().reload();
			AdminData.getInstance().broadcastMessageToGMs(activeChar.getName() + ": Reloaded Aden Laboratory data.");
		}
		else if (command.equalsIgnoreCase("admin_adenlab_reset"))
		{
			final WorldObject target = activeChar.getTarget();
			if ((target == null) || !target.isPlayer())
			{
				activeChar.sendMessage("You need to have selected a player.");
				return false;
			}
			
			final Player targetPlayer = target.asPlayer();
			for (Entry<Byte, Map<Integer, AdenLabHolder>> entry : AdenLaboratoryData.getInstance().getAllAdenLabData().entrySet())
			{
				final byte bossId = entry.getKey();
				targetPlayer.getAdenLabProgress().setUnlockedPage(bossId, (bossId == 1) ? 1 : 0);
				targetPlayer.getAdenLabProgress().setOpenedCardsCount(bossId, 0);
				targetPlayer.getAdenLabProgress().getDrawnOptions().clear();
				targetPlayer.getAdenLabProgress().getConfirmedOptions().clear();
				targetPlayer.getAdenLabProgress().setTranscendLevel(bossId, 0);
				
				AdenLaboratoryManager.deletePlayerSkills(targetPlayer, bossId);
				targetPlayer.sendPacket(new ExAdenLabBossInfo(bossId, targetPlayer));
			}
			
			AdenLaboratoryManager.deletePlayerData(targetPlayer);
			AdenLaboratoryManager.calculateAdenLabCombatPower(targetPlayer);
			
			targetPlayer.getInventory().applyItemSkills();
			targetPlayer.getStat().recalculateStats(true);
			PunishmentManager.handleIllegalPlayerAction(targetPlayer, "Your Aden Lab progression has been reset by an admin.", IllegalActionPunishmentType.KICK);
		}
		else if (command.startsWith("admin_adenlab_setmax"))
		{
			final WorldObject target = activeChar.getTarget();
			if ((target == null) || !target.isPlayer())
			{
				activeChar.sendMessage("You need to have selected a player.");
				return false;
			}
			
			final String[] parts = command.split(" ");
			if (parts.length != 2)
			{
				activeChar.sendMessage("Aden Lab `setMax` admin command usage: //adenlab_setmax [BOSS_ID]");
				activeChar.sendMessage(" Example: //adenlab_setmax 1");
				return false;
			}
			
			final byte bossId = Byte.parseByte(parts[1]);
			final Map<Integer, AdenLabHolder> bossData = AdenLaboratoryData.getInstance().getAdenLabData(bossId);
			if (bossData == null)
			{
				activeChar.sendMessage("No Aden Lab data found for boss ID " + bossId + ".");
				return false;
			}
			
			final Player targetPlayer = target.asPlayer();
			if ((targetPlayer.getAdenLabProgress().getUnlockedPage(bossId) >= 25) && (targetPlayer.getAdenLabProgress().getTranscendLevel(bossId) >= 3))
			{
				activeChar.sendMessage("Your target's Aden Lab progression is already maxed out.");
				return false;
			}
			
			targetPlayer.getAdenLabProgress().setUnlockedPage(bossId, 25);
			targetPlayer.getAdenLabProgress().setTranscendLevel(bossId, 3);
			for (byte pageIndex : AdenLaboratoryData.getInstance().getSpecialStageIndicesByBossId(bossId))
			{
				final AdenLabHolder holder = bossData.get((int) pageIndex);
				if (holder == null)
				{
					continue;
				}
				holder.getOptions().forEach((optionIndex, stageMap) ->
				{
					final int maxStage = stageMap.keySet().stream().mapToInt(Byte::intValue).max().orElse(0);
					if (maxStage > 0)
					{
						targetPlayer.getAdenLabProgress().setConfirmedOption(bossId, pageIndex, optionIndex, maxStage);
					}
				});
			}
			targetPlayer.getAdenLabProgress().setOpenedCardsCount(bossId, 0);
			
			AdenLaboratoryManager.checkPlayerSkills(targetPlayer);
			AdenLaboratoryManager.calculateAdenLabCombatPower(targetPlayer);
			
			targetPlayer.getInventory().applyItemSkills();
			targetPlayer.getStat().recalculateStats(true);
			targetPlayer.sendPacket(new ExAdenLabBossInfo(bossId, targetPlayer));
		}
		
		return true;
	}
	
	/**
	 * Retrieves the list of available admin commands.<br>
	 * This method returns all valid command strings for this handler.
	 * @return an array of {@code String} containing the command names.
	 */
	@Override
	public String[] getCommandList()
	{
		return ADMIN_COMMANDS;
	}
}
