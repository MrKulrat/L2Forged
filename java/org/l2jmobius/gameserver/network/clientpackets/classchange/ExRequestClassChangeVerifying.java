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
package org.l2jmobius.gameserver.network.clientpackets.classchange;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.network.clientpackets.ClientPacket;
import org.l2jmobius.gameserver.network.serverpackets.classchange.ExClassChangeSetAlarm;

/**
 * Handles the client request to verify a character's class change.<br>
 * This packet ensures that all requirements for changing a {@code PlayerClass} are met.<br>
 * It validates the current state of the player and any associated quest progress.
 * @author Mobius
 */
public class ExRequestClassChangeVerifying extends ClientPacket
{
	private int _classId;
	
	@Override
	protected void readImpl()
	{
		_classId = readInt();
	}
	
	@Override
	protected void runImpl()
	{
		final Player player = getPlayer();
		if (player == null)
		{
			return;
		}
		
		if (_classId != player.getPlayerClass().getId())
		{
			return;
		}
		
		if (player.isInCategory(CategoryType.FOURTH_CLASS_GROUP))
		{
			return;
		}
		
		if (player.isInCategory(CategoryType.THIRD_CLASS_GROUP))
		{
			if (!thirdClassCheck(player))
			{
				return;
			}
		}
		else if (player.isInCategory(CategoryType.SECOND_CLASS_GROUP))
		{
			if (!secondClassCheck(player))
			{
				return;
			}
		}
		else if (player.isInCategory(CategoryType.FIRST_CLASS_GROUP))
		{
			if (!firstClassCheck(player))
			{
				return;
			}
		}
		
		player.sendPacket(ExClassChangeSetAlarm.STATIC_PACKET);
	}
	
	/**
	 * Verifies if the {@code Player} has completed the required tutorial.<br>
	 * This check is skipped if tutorials are disabled in the configuration.<br>
	 * It checks for the completion of a specific quest state.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if the requirements are met, {@code false} otherwise.
	 */
	private boolean firstClassCheck(Player player)
	{
		QuestState qs = null;
		if (player.isDeathKnight())
		{
			final Quest quest = ScriptManager.getInstance().getQuest(10101);
			qs = player.getQuestState(quest.getName());
		}
		else if (player.isAssassin())
		{
			final Quest quest = ScriptManager.getInstance().getQuest(10123);
			qs = player.getQuestState(quest.getName());
		}
		else if (player.isWarg())
		{
			final Quest quest = ScriptManager.getInstance().getQuest(10144);
			qs = player.getQuestState(quest.getName());
		}
		else
		{
			switch (player.getRace())
			{
				case HUMAN:
				{
					if (player.getPlayerClass() == PlayerClass.FIGHTER)
					{
						final Quest quest = ScriptManager.getInstance().getQuest(10009);
						qs = player.getQuestState(quest.getName());
					}
					else
					{
						final Quest quest = ScriptManager.getInstance().getQuest(10020);
						qs = player.getQuestState(quest.getName());
					}
					break;
				}
				case ELF:
				{
					final Quest quest = ScriptManager.getInstance().getQuest(10033);
					qs = player.getQuestState(quest.getName());
					break;
				}
				case DARK_ELF:
				{
					final Quest quest = ScriptManager.getInstance().getQuest(10046);
					qs = player.getQuestState(quest.getName());
					break;
				}
				case ORC:
				{
					final Quest quest = ScriptManager.getInstance().getQuest(10057);
					qs = player.getQuestState(quest.getName());
					break;
				}
				case DWARF:
				{
					final Quest quest = ScriptManager.getInstance().getQuest(10079);
					qs = player.getQuestState(quest.getName());
					break;
				}
				case KAMAEL:
				{
					final Quest quest = ScriptManager.getInstance().getQuest(10090);
					qs = player.getQuestState(quest.getName());
					break;
				}
				case SYLPH:
				{
					final Quest quest = ScriptManager.getInstance().getQuest(10112);
					qs = player.getQuestState(quest.getName());
					break;
				}
				case HIGH_ELF:
				{
					final Quest quest = ScriptManager.getInstance().getQuest(10123);
					qs = player.getQuestState(quest.getName());
					break;
				}
			}
		}
		
		return (qs != null) && qs.isCompleted();
	}
	
	/**
	 * Performs the second validation check for a class change.<br>
	 * It checks if the {@code Player} has reached at least level 40.
	 * @param player The {@code Player} object to validate.
	 * @return {@code true} if the requirements are met, {@code false} otherwise.
	 */
	private boolean secondClassCheck(Player player)
	{
		// SecondClassChange.java has only level check.
		return player.getLevel() >= 40;
	}
	
	/**
	 * Verifies if the {@code Player} meets the minimum level requirement.<br>
	 * The required level for this check is {@code 76}.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if the player's level is at least {@code 76}, otherwise {@code false}.
	 */
	private boolean thirdClassCheck(Player player)
	{
		// ThirdClassChange.java has only level check.
		return player.getLevel() >= 76;
	}
}
