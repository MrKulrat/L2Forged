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
package ai.others.AdditionalServicesAdvisor;

import java.util.List;

import org.l2jmobius.gameserver.data.enums.CategoryType;
import org.l2jmobius.gameserver.data.xml.ClassListData;
import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.appearance.PlayerAppearance;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.actor.enums.player.SubclassInfoType;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.olympiad.Hero;
import org.l2jmobius.gameserver.mechanics.olympiad.Olympiad;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.Disconnection;
import org.l2jmobius.gameserver.network.serverpackets.ExSubjobInfo;
import org.l2jmobius.gameserver.network.serverpackets.ExUserInfoInvenWeight;
import org.l2jmobius.gameserver.network.serverpackets.LeaveWorld;

import ai.others.ClassChange.ClassChangeManager;

/**
 * This class provides advice to players regarding additional services and class changes.<br>
 * It helps users understand the requirements and benefits of different character paths.
 * @author Mobius
 * @URL https://l2.wiki/essence/wiki/gameplay/class-change/en
 */
public class AdditionalServicesAdvisor extends Script
{
	// NPCs
	private static final int JUNI = 34152;
	private static final int HERMIN = 34153;
	
	// Items
	private static final int CLASS_CHANGE_COUPON = 103209;
	private static final int SP_SCROLL = 94829;
	private static final int SPELLBOOK_HUMAN = 90038; // Spellbook: Mount Golden Lion
	private static final int SPELLBOOK_ELF = 90039; // Spellbook: Mount Pegasus
	private static final int SPELLBOOK_DELF = 90040; // Spellbook: Mount Saber Tooth Cougar
	private static final int SPELLBOOK_ORC = 90042; // Spellbook: Mount Black Bear
	private static final int SPELLBOOK_DWARF = 90041; // Spellbook: Mount Kukuru
	private static final int SPELLBOOK_KAMAEL = 91946; // Spellbook: Mount Griffin
	private static final int SPELLBOOK_DEATH_KNIGHT = 93383; // Spellbook: Mount Nightmare Steed
	private static final int SPELLBOOK_SYLPH = 95367; // Spellbook: Mount Elemental Lyn Draco
	
	// Misc
	private static final Location TELEPORT_ADEN_LOCATION = new Location(146856, 25803, -2008);
	private static final Location TELEPORT_GIRAN_LOCATION = new Location(83386, 148014, -3400);
	private static final int INSTANCE_ID = 190;
	
	/**
	 * Private constructor for the {@code AdditionalServicesAdvisor} class.<br>
	 * This constructor initializes the required NPCs and talk IDs.<br>
	 * It should not be called from outside this class.
	 */
	private AdditionalServicesAdvisor()
	{
		addStartNpc(JUNI, HERMIN);
		addFirstTalkId(JUNI, HERMIN);
		addTalkId(JUNI, HERMIN);
	}
	
	/**
	 * Handles specific events for NPCs related to class changes and teleportation.<br>
	 * It processes requests like choosing a class, selecting gender, and confirming the change.<br>
	 * The method also manages item consumption, skill resets, and appearance updates during transitions.
	 * @param event The name of the event or HTML file being requested.
	 * @param npc The {@code Npc} object triggering the event.
	 * @param player The {@code Player} object interacting with the NPC.
	 * @return A {@code String} containing the HTML response or {@code null} if no action is taken.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String html = null;
		switch (npc.getId())
		{
			case JUNI:
			{
				switch (event)
				{
					case "34152.htm":
					case "34152-1.htm":
					{
						html = event;
						break;
					}
					case "teleport_inside":
					{
						html = checkConditions(npc, player);
						if (html == null)
						{
							final Instance instance = InstanceManager.getInstance().createInstance(INSTANCE_ID, player);
							player.teleToLocation(instance.getEnterLocation(), instance);
						}
						break;
					}
				}
				break;
			}
			case HERMIN:
			{
				switch (event)
				{
					case "34153.htm":
					case "34153-1.htm":
					case "34153-class_darkelf.htm":
					case "34153-class_dwarf.htm":
					case "34153-class_elf.htm":
					case "34153-class_human.htm":
					case "34153-class_kamael.htm":
					case "34153-class_orc.htm":
					case "34153-class_sylph.htm":
					case "34153-race.htm":
					case "34153-class_highelf.htm":
					{
						html = event;
						break;
					}
					case "teleport_aden":
					{
						player.teleToLocation(TELEPORT_ADEN_LOCATION, null);
						break;
					}
					case "teleport_giran":
					{
						player.teleToLocation(TELEPORT_GIRAN_LOCATION, null);
						break;
					}
				}
				
				if (event.startsWith("choose_class"))
				{
					final int classId = Integer.parseInt(event.split(" ")[1]);
					final PlayerClass selectedClass = PlayerClass.getPlayerClass(classId);
					if ((selectedClass != null) && (selectedClass.getId() > PlayerClass.SOUL_HOUND.getId()))
					{
						html = getHtm(player, "34153-choose_gender_unavailable.htm");
					}
					else
					{
						html = getHtm(player, "34153-choose_gender.htm");
					}
					
					html = html.replace("%class_id%", String.valueOf(classId));
					html = html.replace("%class_name%", ClassListData.getInstance().getClass(classId).getClassName());
					return html;
				}
				else if (event.startsWith("choose_gender"))
				{
					final String[] split = event.split(" ");
					final int classId = Integer.parseInt(split[1]);
					final PlayerClass selectedClass = PlayerClass.getPlayerClass(classId);
					boolean female = split[2].equals("female");
					if (female && isMaleOnlyClass(selectedClass))
					{
						player.sendMessage("You can't choose female for these classes. Changed to male.");
						female = false;
					}
					
					if (!female && isFemaleOnlyClass(selectedClass))
					{
						player.sendMessage("You can't choose male for these classes. Changed to female.");
						female = true;
					}
					
					html = getHtm(player, "34153-choose_gender_confirm.htm");
					html = html.replace("%class_id%", String.valueOf(classId));
					html = html.replace("%class_name%", ClassListData.getInstance().getClass(classId).getClassName());
					html = html.replace("%sex%", female ? "female" : "male");
				}
				else if (event.startsWith("confirm_class"))
				{
					html = checkConditions(npc, player);
					if (html != null)
					{
						break;
					}
					
					final String[] split = event.split(" ");
					final int classId = Integer.parseInt(split[1]);
					if (player.getPlayerClass().getId() == classId)
					{
						player.sendMessage("You're in the same class now.");
						break;
					}
					
					final PlayerAppearance appearance = player.getAppearance();
					final PlayerClass selectedClass = PlayerClass.getPlayerClass(classId);
					final boolean female = split[2].equals("female");
					if (female && isMaleOnlyClass(selectedClass))
					{
						appearance.setMale();
					}
					
					if (!female && isFemaleOnlyClass(selectedClass))
					{
						appearance.setFemale();
					}
					
					if (hasQuestItems(player, CLASS_CHANGE_COUPON))
					{
						takeItems(player, CLASS_CHANGE_COUPON, 1);
						
						final List<Integer> bookRefunds = ClassChangeManager.getInstance().getSkillBookRefunds(player);
						
						player.stopAllEffects();
						player.getEffectList().stopAllToggles();
						player.getEffectList().stopAllEffectsWithoutExclusions(false, false); // ReplaceSkillBySkill should stop here.
						player.removeAllSkills();
						player.getEffectList().stopAllEffectsWithoutExclusions(false, false); // After removal of skills.
						
						player.setVitalityPoints(0, true);
						player.setExpBeforeDeath(0);
						
						if (female)
						{
							appearance.setFemale();
						}
						else
						{
							appearance.setMale();
						}
						
						player.setPlayerClass(classId);
						player.setBaseClass(player.getActiveClass());
						
						giveItems(player, SP_SCROLL, 50);
						if (player.isInCategory(CategoryType.FOURTH_CLASS_GROUP))
						{
							player.getVariables().set("3rdClassMountRewarded", true);
							if (player.isDeathKnight())
							{
								giveItems(player, SPELLBOOK_DEATH_KNIGHT, 1);
							}
							else
							{
								switch (player.getRace())
								{
									case ELF:
									{
										giveItems(player, SPELLBOOK_ELF, 1);
										break;
									}
									case DARK_ELF:
									{
										giveItems(player, SPELLBOOK_DELF, 1);
										break;
									}
									case ORC:
									{
										if (!player.isVanguard())
										{
											giveItems(player, SPELLBOOK_ORC, 1);
										}
										break;
									}
									case DWARF:
									{
										giveItems(player, SPELLBOOK_DWARF, 1);
										break;
									}
									case KAMAEL:
									{
										giveItems(player, SPELLBOOK_KAMAEL, 1);
										break;
									}
									case HUMAN:
									{
										if (!player.isWarg())
										{
											giveItems(player, SPELLBOOK_HUMAN, 1);
										}
										break;
									}
									case SYLPH:
									{
										giveItems(player, SPELLBOOK_SYLPH, 1);
										break;
									}
								}
							}
						}
						
						for (int refundBookId : bookRefunds)
						{
							giveItems(player, refundBookId, 1);
						}
						
						player.getServitorsAndPets().forEach(s -> s.unSummon(player));
						player.getEffectList().stopAllEffects(true);
						
						// Disarm unusable equipment.
						player.disarmUnusableEquipment();
						
						// Appearance after class change.
						appearance.setHairStyle(0);
						appearance.setHairColor(0);
						appearance.setFace(0);
						
						// Remove olympiad nobless.
						Olympiad.removeNobleStats(player.getObjectId());
						
						player.store(false);
						player.broadcastUserInfo();
						player.sendSkillList();
						player.sendPacket(new ExSubjobInfo(player, SubclassInfoType.CLASS_CHANGED));
						player.sendPacket(new ExUserInfoInvenWeight(player));
						Disconnection.of(player).storeAndDeleteWith(LeaveWorld.STATIC_PACKET);
					}
					else
					{
						html = "34153-no_coupon.htm";
					}
				}
				break;
			}
		}
		
		return html;
	}
	
	/**
	 * Determines the dialogue file to display when a {@code Player} talks to an {@code Npc} for the first time.<br>
	 * This method returns the filename based on the unique ID of the {@code Npc}.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} entity who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".htm";
	}
	
	/**
	 * Validates if the {@code Player} meets all requirements for a class change.<br>
	 * Checks for required items, equipped gear, weight limits, and character status.
	 * @param npc The {@code Npc} interacting with the player.
	 * @param player The {@code Player} attempting to change classes.
	 * @return A string containing the HTML file name for the error message, or {@code null} if all conditions are met.
	 */
	private String checkConditions(Npc npc, Player player)
	{
		if (!hasQuestItems(player, CLASS_CHANGE_COUPON))
		{
			return npc.getId() + "-no_coupon.htm";
		}
		
		for (Item item : player.getInventory().getItems())
		{
			if (item.isEquipped())
			{
				return npc.getId() + "-unequip_items.htm";
			}
		}
		
		if (!player.isInventoryUnder80(false) || (player.getWeightPenalty() >= 3))
		{
			return npc.getId() + "-no_inventory.htm";
		}
		
		if (!player.isInCategory(CategoryType.FOURTH_CLASS_GROUP))
		{
			return npc.getId() + "-3rd_class.htm";
		}
		
		if (player.isInOlympiadMode() || player.isHero() || Hero.getInstance().isHero(player.getObjectId()) || Hero.getInstance().isUnclaimedHero(player.getObjectId()))
		{
			return npc.getId() + "-1.htm";
		}
		
		return null;
	}
	
	/**
	 * Checks if a specific class is restricted to male characters.<br>
	 * Returns {@code true} for male-only classes and {@code false} otherwise.
	 * @param playerClass The {@code PlayerClass} to check.
	 * @return {@code true} if the class is male only, {@code false} if it is not or if the input is {@code null}.
	 */
	private boolean isMaleOnlyClass(PlayerClass playerClass)
	{
		if (playerClass == null)
		{
			return false;
		}
		
		switch (playerClass)
		{
			case DEATH_PILGRIM_HUMAN:
			case DEATH_BLADE_HUMAN:
			case DEATH_MESSENGER_HUMAN:
			case DEATH_KIGHT_HUMAN:
			case DEATH_PILGRIM_ELF:
			case DEATH_BLADE_ELF:
			case DEATH_MESSENGER_ELF:
			case DEATH_KIGHT_ELF:
			case DEATH_PILGRIM_DARK_ELF:
			case DEATH_BLADE_DARK_ELF:
			case DEATH_MESSENGER_DARK_ELF:
			case DEATH_KIGHT_DARK_ELF:
			case SYLPH_GUNNER:
			case SHARPSHOOTER:
			case WIND_SNIPER:
			case STORM_BLASTER:
			case ORC_LANCER:
			case RIDER:
			case DRAGOON:
			case VANGUARD_RIDER:
			case ASSASSIN_MALE_0:
			case ASSASSIN_MALE_1:
			case ASSASSIN_MALE_2:
			case ASSASSIN_MALE_3:
			case DIVINE_TEMPLAR_0:
			case DIVINE_TEMPLAR_1:
			case DIVINE_TEMPLAR_2:
			case DIVINE_TEMPLAR_3:
			case WARG_0:
			case WARG_1:
			case WARG_2:
			case WARG_3:
			case ASHIGARU:
			case HATAMOTO:
			case RONIN:
			case SAMURAI:
			{
				return true;
			}
			default:
			{
				return false;
			}
		}
	}
	
	/**
	 * Checks if a specific class is restricted to female characters.<br>
	 * Returns {@code true} for female assassin variants.<br>
	 * Returns {@code false} for all other classes or if the input is {@code null}.
	 * @param playerClass The {@code PlayerClass} to check.
	 * @return {@code true} if the class is female only, otherwise {@code false}.
	 */
	private boolean isFemaleOnlyClass(PlayerClass playerClass)
	{
		if (playerClass == null)
		{
			return false;
		}
		
		switch (playerClass)
		{
			case ASSASSIN_FEMALE_0:
			case ASSASSIN_FEMALE_1:
			case ASSASSIN_FEMALE_2:
			case ASSASSIN_FEMALE_3:
			case ELEMENT_WEAVER_0:
			case ELEMENT_WEAVER_1:
			case ELEMENT_WEAVER_2:
			case ELEMENT_WEAVER_3:
			case BLOOD_ROSE_0:
			case BLOOD_ROSE_1:
			case BLOOD_ROSE_2:
			case BLOOD_ROSE_3:
			{
				return true;
			}
			default:
			{
				return false;
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code AdditionalServicesAdvisor} class.<br>
	 * It initializes a new instance of the advisor script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new AdditionalServicesAdvisor();
	}
}
