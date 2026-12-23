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
package org.l2jmobius.gameserver.entity.itemcontainer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.gameserver.cache.PaperdollCache;
import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.config.custom.TransmogConfig;
import org.l2jmobius.gameserver.data.holders.ArmorSet;
import org.l2jmobius.gameserver.data.xml.AgathionData;
import org.l2jmobius.gameserver.data.xml.AppearanceItemData;
import org.l2jmobius.gameserver.data.xml.ArmorSetData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.appearance.AppearanceStone;
import org.l2jmobius.gameserver.entity.item.appearance.AppearanceType;
import org.l2jmobius.gameserver.entity.item.enums.BodyPart;
import org.l2jmobius.gameserver.entity.item.enums.ItemLocation;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.enums.ItemSkillType;
import org.l2jmobius.gameserver.entity.item.holders.AgathionSkillHolder;
import org.l2jmobius.gameserver.entity.item.holders.ArmorsetSkillHolder;
import org.l2jmobius.gameserver.entity.item.holders.ItemSkillHolder;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.item.type.ArmorType;
import org.l2jmobius.gameserver.entity.item.type.EtcItemType;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.managers.ItemManager;
import org.l2jmobius.gameserver.mechanics.events.EventDispatcher;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerItemUnequip;
import org.l2jmobius.gameserver.mechanics.options.AugmentationInstance;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.SkillConditionScope;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.network.enums.InventorySlot;
import org.l2jmobius.gameserver.network.serverpackets.ExUserInfoEquipSlot;
import org.l2jmobius.gameserver.network.serverpackets.SkillCoolTime;

/**
 * This class manages the inventory system for entities.<br>
 * It handles the storage, organization, and manipulation of {@code Item} instances within a container.
 */
public abstract class Inventory extends ItemContainer
{
	protected static final Logger LOGGER = Logger.getLogger(Inventory.class.getName());
	
	public interface PaperdollListener
	{
		void notifyEquiped(int slot, Item inst, Inventory inventory);
		
		void notifyUnequiped(int slot, Item inst, Inventory inventory);
	}
	
	// Common Items
	public static final int ADENA_ID = 57;
	public static final int ANCIENT_ADENA_ID = 5575;
	public static final int BEAUTY_TICKET_ID = 36308;
	public static final int AIR_STONE_ID = 39461;
	public static final int TEMPEST_STONE_ID = 39592;
	public static final int ELCYUM_CRYSTAL_ID = 36514;
	public static final int LCOIN_ID = 91663;
	public static final long MAX_ADENA = PlayerConfig.MAX_ADENA;
	public static final int CLAN_EXP = 94481;
	public static final int SP_POUCH = 98232;
	public static final int SP_POINTS = 15624;
	
	public static final int PAPERDOLL_UNDER = 0;
	public static final int PAPERDOLL_HEAD = 1;
	public static final int PAPERDOLL_HAIR = 2;
	public static final int PAPERDOLL_HAIR2 = 3;
	public static final int PAPERDOLL_NECK = 4;
	public static final int PAPERDOLL_RHAND = 5;
	public static final int PAPERDOLL_CHEST = 6;
	public static final int PAPERDOLL_LHAND = 7;
	public static final int PAPERDOLL_REAR = 8;
	public static final int PAPERDOLL_LEAR = 9;
	public static final int PAPERDOLL_GLOVES = 10;
	public static final int PAPERDOLL_LEGS = 11;
	public static final int PAPERDOLL_FEET = 12;
	public static final int PAPERDOLL_RFINGER = 13;
	public static final int PAPERDOLL_LFINGER = 14;
	public static final int PAPERDOLL_LBRACELET = 15;
	public static final int PAPERDOLL_RBRACELET = 16;
	public static final int PAPERDOLL_AGATHION1 = 17;
	public static final int PAPERDOLL_AGATHION2 = 18;
	public static final int PAPERDOLL_AGATHION3 = 19;
	public static final int PAPERDOLL_AGATHION4 = 20;
	public static final int PAPERDOLL_AGATHION5 = 21;
	public static final int PAPERDOLL_DECO1 = 22;
	public static final int PAPERDOLL_DECO2 = 23;
	public static final int PAPERDOLL_DECO3 = 24;
	public static final int PAPERDOLL_DECO4 = 25;
	public static final int PAPERDOLL_DECO5 = 26;
	public static final int PAPERDOLL_DECO6 = 27;
	public static final int PAPERDOLL_CLOAK = 28;
	public static final int PAPERDOLL_BELT = 29;
	public static final int PAPERDOLL_BROOCH = 30;
	public static final int PAPERDOLL_BROOCH_JEWEL1 = 31;
	public static final int PAPERDOLL_BROOCH_JEWEL2 = 32;
	public static final int PAPERDOLL_BROOCH_JEWEL3 = 33;
	public static final int PAPERDOLL_BROOCH_JEWEL4 = 34;
	public static final int PAPERDOLL_BROOCH_JEWEL5 = 35;
	public static final int PAPERDOLL_BROOCH_JEWEL6 = 36;
	public static final int PAPERDOLL_ARTIFACT_BOOK = 37;
	public static final int PAPERDOLL_ARTIFACT1 = 38; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT2 = 39; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT3 = 40; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT4 = 41; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT5 = 42; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT6 = 43; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT7 = 44; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT8 = 45; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT9 = 46; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT10 = 47; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT11 = 48; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT12 = 49; // Artifact Balance
	public static final int PAPERDOLL_ARTIFACT13 = 50; // Artifact Spirit
	public static final int PAPERDOLL_ARTIFACT14 = 51; // Artifact Spirit
	public static final int PAPERDOLL_ARTIFACT15 = 52; // Artifact Spirit
	public static final int PAPERDOLL_ARTIFACT16 = 53; // Artifact Protection
	public static final int PAPERDOLL_ARTIFACT17 = 54; // Artifact Protection
	public static final int PAPERDOLL_ARTIFACT18 = 55; // Artifact Protection
	public static final int PAPERDOLL_ARTIFACT19 = 56; // Artifact Support
	public static final int PAPERDOLL_ARTIFACT20 = 57; // Artifact Support
	public static final int PAPERDOLL_ARTIFACT21 = 58; // Artifact Support
	
	public static final int PAPERDOLL_TOTALSLOTS = 59;
	
	// Speed percentage mods
	public static final double MAX_ARMOR_WEIGHT = 12000;
	
	private final Item[] _paperdoll;
	private final List<PaperdollListener> _paperdollListeners;
	private final PaperdollCache _paperdollCache = new PaperdollCache();
	
	// protected to be accessed from child classes only
	protected int _totalWeight;
	
	// used to quickly check for using of items of special type
	private int _wearedMask;
	
	private long _blockedItemSlotsMask;
	
	// Recorder of alterations in inventory
	private static class ChangeRecorder implements PaperdollListener
	{
		private final Inventory _inventory;
		private final Collection<Item> _changed = new ArrayDeque<>(1);
		
		/**
		 * Constructor of the ChangeRecorder
		 * @param inventory
		 */
		ChangeRecorder(Inventory inventory)
		{
			_inventory = inventory;
			_inventory.addPaperdollListener(this);
		}
		
		/**
		 * Add alteration in inventory when item equipped
		 * @param slot
		 * @param item
		 * @param inventory
		 */
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
			_changed.add(item);
		}
		
		/**
		 * Add alteration in inventory when item unequipped
		 * @param slot
		 * @param item
		 * @param inventory
		 */
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			_changed.add(item);
		}
		
		/**
		 * Returns alterations in inventory
		 * @return Item[] : array of altered items
		 */
		public Collection<Item> getChangedItems()
		{
			return _changed;
		}
	}
	
	private static class BowCrossRodListener implements PaperdollListener
	{
		private static BowCrossRodListener instance = new BowCrossRodListener();
		
		public static BowCrossRodListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			if ((slot != PAPERDOLL_RHAND) || !item.isWeapon())
			{
				return;
			}
			
			switch (item.getWeaponItem().getItemType())
			{
				case BOW:
				case CROSSBOW:
				case TWOHANDCROSSBOW:
				{
					final Item leftHandItem = inventory.getPaperdollItem(PAPERDOLL_LHAND);
					if (((leftHandItem != null) && ((leftHandItem.getItemType()) != ArmorType.SIGIL)))
					{
						inventory.setPaperdollItem(PAPERDOLL_LHAND, null);
					}
					
					final Player owner = inventory.getOwner().asPlayer();
					if (owner != null)
					{
						owner.removeAmmunitionSkills();
					}
					break;
				}
				case PISTOLS:
				{
					final Player owner = inventory.getOwner().asPlayer();
					if (owner != null)
					{
						owner.removeAmmunitionSkills();
					}
					break;
				}
				case FISHINGROD:
				{
					final Item leftHandItem = inventory.getPaperdollItem(PAPERDOLL_LHAND);
					if (leftHandItem != null)
					{
						inventory.setPaperdollItem(PAPERDOLL_LHAND, null);
					}
					break;
				}
			}
		}
		
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
		}
	}
	
	private static class StatsListener implements PaperdollListener
	{
		private static StatsListener instance = new StatsListener();
		
		public static StatsListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			inventory.getOwner().getStat().recalculateStats(true);
		}
		
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
			inventory.getOwner().getStat().recalculateStats(true);
		}
	}
	
	public static class ItemSkillsListener implements PaperdollListener
	{
		private static ItemSkillsListener instance = new ItemSkillsListener();
		
		public static ItemSkillsListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			final Creature owner = inventory.getOwner();
			if (!owner.isPlayable())
			{
				return;
			}
			
			final Playable playable = owner.asPlayable();
			final ItemTemplate it = item.getTemplate();
			final Map<Integer, Skill> addedSkills = new HashMap<>(1);
			final Map<Integer, Skill> removedSkills = new HashMap<>(1);
			boolean update = false;
			boolean updateTimestamp = false;
			final boolean damaged = item.isDamaged();
			
			// Remove augmentation bonuses on unequip.
			if (item.isAugmented() && !damaged)
			{
				item.getAugmentation().removeBonus(playable);
			}
			
			// Recalculate all stats
			playable.getStat().recalculateStats(true);
			
			// Clear enchant bonus
			if (!damaged)
			{
				item.clearEnchantStats();
			}
			
			// Clear SA Bonus
			if (!damaged)
			{
				item.clearSpecialAbilities();
			}
			
			if (it.hasSkills() && !damaged)
			{
				// Retain item skill if an item with the same id is still equipped.
				final long remainingItemCount = inventory.getPaperdollItems(equippedItem -> equippedItem.getId() == item.getId()).size();
				if (remainingItemCount == 0)
				{
					final List<ItemSkillHolder> onEnchantSkills = it.getSkills(ItemSkillType.ON_ENCHANT);
					if (onEnchantSkills != null)
					{
						final int itemEnchantLevel = item.getEnchantLevel();
						for (ItemSkillHolder holder : onEnchantSkills)
						{
							if (itemEnchantLevel < holder.getValue())
							{
								continue;
							}
							
							final Skill skill = holder.getSkill();
							if (skill != null)
							{
								removedSkills.putIfAbsent(skill.getId(), skill);
								update = true;
							}
						}
					}
					
					final List<ItemSkillHolder> onBlessingSkills = it.getSkills(ItemSkillType.ON_BLESSING);
					if ((onBlessingSkills != null) && item.isBlessed())
					{
						for (ItemSkillHolder holder : onBlessingSkills)
						{
							if (item.getEnchantLevel() >= holder.getValue())
							{
								final Skill skill = holder.getSkill();
								if (skill != null)
								{
									boolean stillProvided = false;
									for (Item otherEquipped : inventory.getPaperdollItems())
									{
										if ((otherEquipped != null) && !otherEquipped.equals(item) && otherEquipped.isBlessed())
										{
											final List<ItemSkillHolder> otherBlessing = otherEquipped.getTemplate().getSkills(ItemSkillType.ON_BLESSING);
											if (otherBlessing != null)
											{
												for (ItemSkillHolder otherHolder : otherBlessing)
												{
													if ((otherHolder.getSkillId() == skill.getId()) && (otherEquipped.getEnchantLevel() >= otherHolder.getValue()))
													{
														stillProvided = true;
														break;
													}
												}
											}
										}
										if (stillProvided)
										{
											break;
										}
									}
									
									if (!stillProvided)
									{
										removedSkills.putIfAbsent(skill.getId(), skill);
										update = true;
									}
								}
							}
						}
					}
					
					final List<ItemSkillHolder> normalSkills = it.getSkills(ItemSkillType.NORMAL);
					if (normalSkills != null)
					{
						for (ItemSkillHolder holder : normalSkills)
						{
							final Skill skill = holder.getSkill();
							if (skill != null)
							{
								removedSkills.putIfAbsent(skill.getId(), skill);
								update = true;
							}
						}
					}
				}
				
				if (item.isArmor())
				{
					for (Item itm : inventory.getItems())
					{
						if (!itm.isEquipped() || itm.equals(item))
						{
							continue;
						}
						
						final List<ItemSkillHolder> otherNormalSkills = itm.getTemplate().getSkills(ItemSkillType.NORMAL);
						if (otherNormalSkills == null)
						{
							continue;
						}
						
						for (ItemSkillHolder holder : otherNormalSkills)
						{
							if (playable.getSkillLevel(holder.getSkillId()) != 0)
							{
								continue;
							}
							
							final Skill skill = holder.getSkill();
							if (skill == null)
							{
								continue;
							}
							
							final Skill existingSkill = addedSkills.get(skill.getId());
							if (existingSkill != null)
							{
								if (existingSkill.getLevel() < skill.getLevel())
								{
									addedSkills.put(skill.getId(), skill);
								}
							}
							else
							{
								addedSkills.put(skill.getId(), skill);
							}
							
							if (skill.isActive() && !playable.hasSkillReuse(skill.getReuseHashCode()))
							{
								final int equipDelay = itm.getEquipReuseDelay();
								if (equipDelay > 0)
								{
									playable.addTimeStamp(skill, equipDelay);
									playable.disableSkill(skill, equipDelay);
								}
								
								updateTimestamp = true;
							}
							
							update = true;
						}
					}
				}
			}
			
			// Must check all equipped items for enchant conditions.
			for (Item equipped : inventory.getPaperdollItems())
			{
				final ItemTemplate equippedTemplate = equipped.getTemplate();
				if (!equippedTemplate.hasSkills())
				{
					continue;
				}
				
				final List<ItemSkillHolder> otherEnchantSkills = equippedTemplate.getSkills(ItemSkillType.ON_ENCHANT);
				final List<ItemSkillHolder> otherBlessingSkills = equippedTemplate.getSkills(ItemSkillType.ON_BLESSING);
				if ((otherEnchantSkills == null) && (otherBlessingSkills == null))
				{
					continue;
				}
				
				if (otherEnchantSkills != null)
				{
					for (ItemSkillHolder holder : otherEnchantSkills)
					{
						if (equipped.getEnchantLevel() < holder.getValue())
						{
							continue;
						}
						
						final Skill skill = holder.getSkill();
						if (skill == null)
						{
							continue;
						}
						
						// Check passive skill conditions.
						if (skill.isPassive() && !skill.checkConditions(SkillConditionScope.PASSIVE, playable, playable))
						{
							removedSkills.putIfAbsent(skill.getId(), skill);
							update = true;
						}
					}
				}
				
				if ((otherBlessingSkills != null) && equipped.isBlessed())
				{
					for (ItemSkillHolder holder : otherBlessingSkills)
					{
						if (equipped.getEnchantLevel() < holder.getValue())
						{
							continue;
						}
						
						final Skill skill = holder.getSkill();
						if (skill == null)
						{
							continue;
						}
						
						// Check passive skill conditions.
						if (skill.isPassive() && !skill.checkConditions(SkillConditionScope.PASSIVE, playable, playable))
						{
							removedSkills.putIfAbsent(skill.getId(), skill);
							update = true;
						}
					}
				}
			}
			
			// Must check for toggle and isRemovedOnUnequipWeapon skill item conditions.
			for (Skill skill : playable.getAllSkills())
			{
				if ((skill.isToggle() && playable.isAffectedBySkill(skill.getId()) && !skill.checkConditions(SkillConditionScope.GENERAL, playable, playable)) //
					|| (it.isWeapon() && skill.isRemovedOnUnequipWeapon()))
				{
					playable.stopSkillEffects(SkillFinishType.REMOVED, skill.getId());
					update = true;
				}
			}
			
			// Remember the agathion slot for the unsummon effect.
			if (playable.isPlayer() && (slot >= PAPERDOLL_AGATHION1) && (slot <= PAPERDOLL_AGATHION5))
			{
				playable.asPlayer().setLastAgathionSlot(slot - PAPERDOLL_AGATHION1);
			}
			
			// Apply skill, if item has "skills on unequip".
			it.forEachSkill(ItemSkillType.ON_UNEQUIP, holder -> holder.getSkill().activateSkill(playable, playable, item));
			
			if (update)
			{
				for (Skill skill : removedSkills.values())
				{
					playable.removeSkill(skill, skill.isPassive());
				}
				
				for (Skill skill : addedSkills.values())
				{
					playable.addSkill(skill);
				}
				
				if (playable.isPlayer())
				{
					playable.asPlayer().sendSkillList();
				}
			}
			
			if (updateTimestamp && playable.isPlayer())
			{
				playable.sendPacket(new SkillCoolTime(playable.asPlayer()));
			}
			
			if (item.isWeapon())
			{
				playable.unchargeAllShots();
			}
		}
		
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
			final Creature owner = inventory.getOwner();
			if (!owner.isPlayable())
			{
				return;
			}
			
			final Playable playable = owner.asPlayable();
			final Map<Integer, Skill> addedSkills = new HashMap<>(1);
			boolean updateTimestamp = false;
			final boolean damaged = item.isDamaged();
			
			// Apply augmentation bonuses on equip.
			if (item.isAugmented() && !damaged)
			{
				item.getAugmentation().applyBonus(playable);
			}
			
			// Recalculate all stats
			playable.getStat().recalculateStats(true);
			
			// Apply enchant stats
			if (!damaged)
			{
				item.applyEnchantStats();
			}
			
			// Apply SA skill
			if (!damaged)
			{
				item.applySpecialAbilities();
			}
			
			final ItemTemplate it = item.getTemplate();
			if (it.hasSkills() && !damaged)
			{
				final List<ItemSkillHolder> onEnchantSkills = it.getSkills(ItemSkillType.ON_ENCHANT);
				if (onEnchantSkills != null)
				{
					for (ItemSkillHolder holder : onEnchantSkills)
					{
						if (playable.getSkillLevel(holder.getSkillId()) >= holder.getSkillLevel())
						{
							continue;
						}
						
						if (item.getEnchantLevel() < holder.getValue())
						{
							continue;
						}
						
						final Skill skill = holder.getSkill();
						if (skill == null)
						{
							continue;
						}
						
						// Check passive skill conditions.
						if (skill.isPassive() && !skill.checkConditions(SkillConditionScope.PASSIVE, playable, playable))
						{
							continue;
						}
						
						final Skill existingSkill = addedSkills.get(skill.getId());
						if (existingSkill != null)
						{
							if (existingSkill.getLevel() < skill.getLevel())
							{
								addedSkills.put(skill.getId(), skill);
							}
						}
						else
						{
							addedSkills.put(skill.getId(), skill);
						}
						
						// Active, non offensive, skills start with reuse on equip.
						if (skill.isActive() && !skill.hasNegativeEffect() && !skill.isTransformation() && (PlayerConfig.ITEM_EQUIP_ACTIVE_SKILL_REUSE > 0) && playable.asPlayer().hasEnteredWorld())
						{
							playable.addTimeStamp(skill, skill.getReuseDelay() > 0 ? skill.getReuseDelay() : PlayerConfig.ITEM_EQUIP_ACTIVE_SKILL_REUSE);
							updateTimestamp = true;
						}
					}
				}
				
				if (item.isBlessed())
				{
					final List<ItemSkillHolder> onBlessingSkills = item.getTemplate().getSkills(ItemSkillType.ON_BLESSING);
					if (onBlessingSkills != null)
					{
						for (ItemSkillHolder holder : onBlessingSkills)
						{
							if (playable.getSkillLevel(holder.getSkillId()) >= holder.getSkillLevel())
							{
								continue;
							}
							
							if (item.getEnchantLevel() < holder.getValue())
							{
								continue;
							}
							
							final Skill skill = holder.getSkill();
							if (skill == null)
							{
								continue;
							}
							
							// Check passive skill conditions.
							if (skill.isPassive() && !skill.checkConditions(SkillConditionScope.PASSIVE, playable, playable))
							{
								continue;
							}
							
							final Skill existingSkill = addedSkills.get(skill.getId());
							if (existingSkill != null)
							{
								if (existingSkill.getLevel() < skill.getLevel())
								{
									addedSkills.put(skill.getId(), skill);
								}
							}
							else
							{
								addedSkills.put(skill.getId(), skill);
							}
						}
					}
				}
				
				final List<ItemSkillHolder> normalSkills = item.getTemplate().getSkills(ItemSkillType.NORMAL);
				if (normalSkills != null)
				{
					for (ItemSkillHolder holder : normalSkills)
					{
						if (playable.getSkillLevel(holder.getSkillId()) >= holder.getSkillLevel())
						{
							continue;
						}
						
						final Skill skill = holder.getSkill();
						if (skill == null)
						{
							continue;
						}
						
						// Check passive skill conditions.
						if (skill.isPassive() && !skill.checkConditions(SkillConditionScope.PASSIVE, playable, playable))
						{
							continue;
						}
						
						final Skill existingSkill = addedSkills.get(skill.getId());
						if (existingSkill != null)
						{
							if (existingSkill.getLevel() < skill.getLevel())
							{
								addedSkills.put(skill.getId(), skill);
							}
						}
						else
						{
							addedSkills.put(skill.getId(), skill);
						}
						
						if (skill.isActive())
						{
							if (!playable.hasSkillReuse(skill.getReuseHashCode()))
							{
								final int equipDelay = item.getEquipReuseDelay();
								if (equipDelay > 0)
								{
									playable.addTimeStamp(skill, equipDelay);
									playable.disableSkill(skill, equipDelay);
								}
							}
							
							// Active, non offensive, skills start with reuse on equip.
							if (!skill.hasNegativeEffect() && !skill.isTransformation() && (PlayerConfig.ITEM_EQUIP_ACTIVE_SKILL_REUSE > 0) && playable.asPlayer().hasEnteredWorld())
							{
								playable.addTimeStamp(skill, skill.getReuseDelay() > 0 ? skill.getReuseDelay() : PlayerConfig.ITEM_EQUIP_ACTIVE_SKILL_REUSE);
							}
							
							updateTimestamp = true;
						}
					}
				}
			}
			
			// Must check all equipped items for enchant conditions.
			for (Item equipped : inventory.getPaperdollItems())
			{
				final ItemTemplate equippedTemplate = equipped.getTemplate();
				if (!equippedTemplate.hasSkills())
				{
					continue;
				}
				
				final List<ItemSkillHolder> otherEnchantSkills = equippedTemplate.getSkills(ItemSkillType.ON_ENCHANT);
				final List<ItemSkillHolder> otherBlessingSkills = equippedTemplate.getSkills(ItemSkillType.ON_BLESSING);
				if ((otherEnchantSkills == null) && (otherBlessingSkills == null))
				{
					continue;
				}
				
				if (otherEnchantSkills != null)
				{
					for (ItemSkillHolder holder : otherEnchantSkills)
					{
						if (playable.getSkillLevel(holder.getSkillId()) >= holder.getSkillLevel())
						{
							continue;
						}
						
						if (equipped.getEnchantLevel() < holder.getValue())
						{
							continue;
						}
						
						final Skill skill = holder.getSkill();
						if (skill == null)
						{
							continue;
						}
						
						// Check passive skill conditions.
						if (skill.isPassive() && !skill.checkConditions(SkillConditionScope.PASSIVE, playable, playable))
						{
							continue;
						}
						
						final Skill existingSkill = addedSkills.get(skill.getId());
						if (existingSkill != null)
						{
							if (existingSkill.getLevel() < skill.getLevel())
							{
								addedSkills.put(skill.getId(), skill);
							}
						}
						else
						{
							addedSkills.put(skill.getId(), skill);
						}
						
						// Active, non offensive, skills start with reuse on equip.
						if (skill.isActive() && !skill.hasNegativeEffect() && !skill.isTransformation() && (PlayerConfig.ITEM_EQUIP_ACTIVE_SKILL_REUSE > 0) && playable.asPlayer().hasEnteredWorld())
						{
							playable.addTimeStamp(skill, skill.getReuseDelay() > 0 ? skill.getReuseDelay() : PlayerConfig.ITEM_EQUIP_ACTIVE_SKILL_REUSE);
							updateTimestamp = true;
						}
					}
				}
				
				if (otherBlessingSkills != null)
				{
					for (ItemSkillHolder holder : otherBlessingSkills)
					{
						if (playable.getSkillLevel(holder.getSkillId()) >= holder.getSkillLevel())
						{
							continue;
						}
						
						if (equipped.isBlessed() && (equipped.getEnchantLevel() >= holder.getValue()))
						{
							final Skill skill = holder.getSkill();
							if (skill == null)
							{
								continue;
							}
							
							// Check passive skill conditions.
							if (skill.isPassive() && !skill.checkConditions(SkillConditionScope.PASSIVE, playable, playable))
							{
								continue;
							}
							
							final Skill existingSkill = addedSkills.get(skill.getId());
							if (existingSkill != null)
							{
								if (existingSkill.getLevel() < skill.getLevel())
								{
									addedSkills.put(skill.getId(), skill);
								}
							}
							else
							{
								addedSkills.put(skill.getId(), skill);
							}
						}
					}
				}
			}
			
			// Apply skill, if item has "skills on equip".
			item.getTemplate().forEachSkill(ItemSkillType.ON_EQUIP, holder -> holder.getSkill().activateSkill(playable, playable, item));
			
			if (!addedSkills.isEmpty())
			{
				for (Skill skill : addedSkills.values())
				{
					playable.addSkill(skill);
				}
				
				if (playable.isPlayer())
				{
					playable.asPlayer().sendSkillList();
				}
			}
			
			if (updateTimestamp && playable.isPlayer())
			{
				playable.sendPacket(new SkillCoolTime(playable.asPlayer()));
			}
		}
	}
	
	private static class ArmorSetListener implements PaperdollListener
	{
		private static ArmorSetListener instance = new ArmorSetListener();
		
		public static ArmorSetListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
			if (!inventory.getOwner().isPlayable())
			{
				return;
			}
			
			final Playable playable = inventory.getOwner().asPlayable();
			boolean update = false;
			
			// Verify and apply normal set.
			if (verifyAndApply(playable, item, Item::getId))
			{
				update = true;
			}
			
			// Verify and apply visual set.
			final int itemVisualId = item.getVisualId();
			if (itemVisualId > 0)
			{
				final int appearanceStoneId = item.getAppearanceStoneId();
				final AppearanceStone stone = AppearanceItemData.getInstance().getStone(appearanceStoneId > 0 ? appearanceStoneId : itemVisualId);
				if ((stone != null) && (stone.getType() == AppearanceType.FIXED) && verifyAndApply(playable, item, Item::getVisualId))
				{
					update = true;
				}
			}
			
			if (playable.isPlayer())
			{
				if (update)
				{
					playable.asPlayer().sendSkillList();
				}
				
				if ((item.getTemplate().getBodyPart() == BodyPart.BROOCH_JEWEL) || (item.getTemplate().getBodyPart() == BodyPart.BROOCH))
				{
					playable.asPlayer().updateActiveBroochJewel();
				}
			}
		}
		
		private static boolean applySkills(Playable playable, Item item, ArmorSet armorSet, Function<Item, Integer> idProvider)
		{
			final long piecesCount = armorSet.getPieceCount(playable, idProvider);
			if (piecesCount >= armorSet.getMinimumPieces())
			{
				// Applying all skills that matching the conditions.
				boolean updateTimeStamp = false;
				boolean update = false;
				for (ArmorsetSkillHolder holder : armorSet.getSkills())
				{
					if (playable.getSkillLevel(holder.getSkillId()) >= holder.getSkillLevel())
					{
						continue;
					}
					
					if (holder.validateConditions(playable, armorSet, idProvider))
					{
						final Skill itemSkill = holder.getSkill();
						if (itemSkill == null)
						{
							LOGGER.warning("Inventory.ArmorSetListener.addSkills: Incorrect skill: " + holder);
							continue;
						}
						
						if (itemSkill.isPassive() && !itemSkill.checkConditions(SkillConditionScope.PASSIVE, playable, playable))
						{
							continue;
						}
						
						playable.addSkill(itemSkill);
						if (itemSkill.isActive())
						{
							if ((item != null) && !playable.hasSkillReuse(itemSkill.getReuseHashCode()))
							{
								final int equipDelay = item.getEquipReuseDelay();
								if (equipDelay > 0)
								{
									playable.addTimeStamp(itemSkill, equipDelay);
									playable.disableSkill(itemSkill, equipDelay);
								}
							}
							
							// Active, non offensive, skills start with reuse on equip.
							if (!itemSkill.hasNegativeEffect() && !itemSkill.isTransformation() && (PlayerConfig.ARMOR_SET_EQUIP_ACTIVE_SKILL_REUSE > 0) && playable.asPlayer().hasEnteredWorld())
							{
								playable.addTimeStamp(itemSkill, itemSkill.getReuseDelay() > 0 ? itemSkill.getReuseDelay() : PlayerConfig.ARMOR_SET_EQUIP_ACTIVE_SKILL_REUSE);
							}
							
							updateTimeStamp = true;
						}
						
						update = true;
					}
				}
				
				if (updateTimeStamp && playable.isPlayer())
				{
					playable.sendPacket(new SkillCoolTime(playable.asPlayer()));
				}
				
				return update;
			}
			
			return false;
		}
		
		private static boolean verifyAndApply(Playable playable, Item item, Function<Item, Integer> idProvider)
		{
			boolean update = false;
			final List<ArmorSet> armorSets = ArmorSetData.getInstance().getSets(idProvider.apply(item));
			for (ArmorSet armorSet : armorSets)
			{
				if (applySkills(playable, item, armorSet, idProvider))
				{
					update = true;
				}
			}
			
			return update;
		}
		
		private static boolean verifyAndRemove(Playable playable, Item item, Function<Item, Integer> idProvider)
		{
			boolean update = false;
			final List<ArmorSet> armorSets = ArmorSetData.getInstance().getSets(idProvider.apply(item));
			for (ArmorSet armorSet : armorSets)
			{
				// Remove all skills that doesn't matches the conditions.
				for (ArmorsetSkillHolder holder : armorSet.getSkills())
				{
					if (!holder.validateConditions(playable, armorSet, idProvider))
					{
						final Skill itemSkill = holder.getSkill();
						if (itemSkill == null)
						{
							LOGGER.warning("Inventory.ArmorSetListener.removeSkills: Incorrect skill: " + holder);
							continue;
						}
						
						// Update if a skill has been removed.
						if (playable.removeSkill(itemSkill, itemSkill.isPassive()) != null)
						{
							update = true;
						}
					}
				}
				
				// Attempt to apply lower level skills if possible.
				if (applySkills(playable, item, armorSet, idProvider))
				{
					update = true;
				}
			}
			
			return update;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			if (!inventory.getOwner().isPlayable())
			{
				return;
			}
			
			final Playable playable = inventory.getOwner().asPlayable();
			boolean remove = false;
			
			// Verify and remove normal set bonus.
			if (verifyAndRemove(playable, item, Item::getId))
			{
				remove = true;
			}
			
			// Verify and remove visual set bonus.
			final int itemVisualId = item.getVisualId();
			if (itemVisualId > 0)
			{
				final int appearanceStoneId = item.getAppearanceStoneId();
				final AppearanceStone stone = AppearanceItemData.getInstance().getStone(appearanceStoneId > 0 ? appearanceStoneId : itemVisualId);
				if ((stone != null) && (stone.getType() == AppearanceType.FIXED) && verifyAndRemove(playable, item, Item::getVisualId))
				{
					remove = true;
				}
			}
			
			if (!playable.isPlayer())
			{
				return;
			}
			
			if (remove)
			{
				final Player player = playable.asPlayer();
				player.checkItemRestriction();
				player.sendSkillList();
			}
			
			if ((item.getTemplate().getBodyPart() == BodyPart.BROOCH_JEWEL) || (item.getTemplate().getBodyPart() == BodyPart.BROOCH))
			{
				playable.asPlayer().updateActiveBroochJewel();
			}
		}
	}
	
	private static class BraceletListener implements PaperdollListener
	{
		private static BraceletListener instance = new BraceletListener();
		
		public static BraceletListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			final Player player = item.asPlayer();
			if ((player != null) && player.isChangingClass())
			{
				return;
			}
			
			if (item.getTemplate().getBodyPart() == BodyPart.R_BRACELET)
			{
				inventory.unEquipItemInSlot(PAPERDOLL_DECO1);
				inventory.unEquipItemInSlot(PAPERDOLL_DECO2);
				inventory.unEquipItemInSlot(PAPERDOLL_DECO3);
				inventory.unEquipItemInSlot(PAPERDOLL_DECO4);
				inventory.unEquipItemInSlot(PAPERDOLL_DECO5);
				inventory.unEquipItemInSlot(PAPERDOLL_DECO6);
			}
		}
		
		// Note (April 3, 2009): Currently on equip, talismans do not display properly, do we need checks here to fix this?
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
		}
	}
	
	private static class BroochListener implements PaperdollListener
	{
		private static BroochListener instance = new BroochListener();
		
		public static BroochListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			final Player player = item.asPlayer();
			if ((player != null) && player.isChangingClass())
			{
				return;
			}
			
			if (item.getTemplate().getBodyPart() == BodyPart.BROOCH)
			{
				inventory.unEquipItemInSlot(PAPERDOLL_BROOCH_JEWEL1);
				inventory.unEquipItemInSlot(PAPERDOLL_BROOCH_JEWEL2);
				inventory.unEquipItemInSlot(PAPERDOLL_BROOCH_JEWEL3);
				inventory.unEquipItemInSlot(PAPERDOLL_BROOCH_JEWEL4);
				inventory.unEquipItemInSlot(PAPERDOLL_BROOCH_JEWEL5);
				inventory.unEquipItemInSlot(PAPERDOLL_BROOCH_JEWEL6);
			}
		}
		
		// Note (April 3, 2009): Currently on equip, talismans do not display properly, do we need checks here to fix this?
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
		}
	}
	
	private static class AgathionBraceletListener implements PaperdollListener
	{
		private static AgathionBraceletListener instance = new AgathionBraceletListener();
		
		public static AgathionBraceletListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			final Player player = item.asPlayer();
			if ((player != null) && player.isChangingClass())
			{
				return;
			}
			
			if (item.getTemplate().getBodyPart() == BodyPart.L_BRACELET)
			{
				inventory.unEquipItemInSlot(PAPERDOLL_AGATHION1);
				inventory.unEquipItemInSlot(PAPERDOLL_AGATHION2);
				inventory.unEquipItemInSlot(PAPERDOLL_AGATHION3);
				inventory.unEquipItemInSlot(PAPERDOLL_AGATHION4);
				inventory.unEquipItemInSlot(PAPERDOLL_AGATHION5);
			}
		}
		
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
		}
	}
	
	private static class ArtifactBookListener implements PaperdollListener
	{
		private static ArtifactBookListener instance = new ArtifactBookListener();
		
		public static ArtifactBookListener getInstance()
		{
			return instance;
		}
		
		@Override
		public void notifyUnequiped(int slot, Item item, Inventory inventory)
		{
			final Player player = item.asPlayer();
			if ((player != null) && player.isChangingClass())
			{
				return;
			}
			
			if (item.getTemplate().getBodyPart() == BodyPart.ARTIFACT_BOOK)
			{
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT1);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT2);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT3);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT4);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT5);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT6);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT7);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT8);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT9);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT10);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT11);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT12);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT13);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT14);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT15);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT16);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT17);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT18);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT19);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT20);
				inventory.unEquipItemInSlot(PAPERDOLL_ARTIFACT21);
			}
		}
		
		@Override
		public void notifyEquiped(int slot, Item item, Inventory inventory)
		{
		}
	}
	
	/**
	 * Initializes a new instance of the {@code Inventory} class.<br>
	 * Sets up the internal paperdoll slots and listener lists.<br>
	 * Registers specific listeners if the inventory belongs to a {@code Player}.
	 */
	protected Inventory()
	{
		_paperdoll = new Item[PAPERDOLL_TOTALSLOTS];
		_paperdollListeners = new ArrayList<>();
		
		if (this instanceof PlayerInventory)
		{
			addPaperdollListener(ArmorSetListener.getInstance());
			addPaperdollListener(BowCrossRodListener.getInstance());
			addPaperdollListener(ItemSkillsListener.getInstance());
			addPaperdollListener(BraceletListener.getInstance());
			addPaperdollListener(BroochListener.getInstance());
			addPaperdollListener(AgathionBraceletListener.getInstance());
			addPaperdollListener(ArtifactBookListener.getInstance());
		}
		else if (this instanceof PetInventory)
		{
			addPaperdollListener(ArmorSetListener.getInstance());
			addPaperdollListener(ItemSkillsListener.getInstance());
		}
		
		// common
		addPaperdollListener(StatsListener.getInstance());
	}
	
	protected abstract ItemLocation getEquipLocation();
	
	/**
	 * Creates a new instance of {@code ChangeRecorder}.<br>
	 * This recorder is linked to the current inventory.
	 * @return A new {@code ChangeRecorder} object.
	 */
	private ChangeRecorder newRecorder()
	{
		return new ChangeRecorder(this);
	}
	
	/**
	 * Removes an {@code Item} from the container and drops it into the world.<br>
	 * The method updates the owner, location, and database status of the item.<br>
	 * It returns the modified {@code Item} or {@code null} if the item is not found.
	 * @param process The type of process used to handle the item drop.
	 * @param item The {@code Item} instance to be removed from the container.
	 * @param actor The {@code Player} performing the action.
	 * @param reference An optional object used as a reference for the operation.
	 * @return The dropped {@code Item} or {@code null}.
	 */
	public Item dropItem(ItemProcessType process, Item item, Player actor, Object reference)
	{
		if (item == null)
		{
			return null;
		}
		
		synchronized (item)
		{
			if (!_items.contains(item))
			{
				return null;
			}
			
			removeItem(item);
			item.setOwnerId(process, 0, actor, reference);
			item.setItemLocation(ItemLocation.VOID);
			item.setLastChange(Item.REMOVED);
			
			item.updateDatabase();
			refreshWeight();
		}
		
		return item;
	}
	
	/**
	 * Drops a specific quantity of an item from the container.<br>
	 * This method finds the item by its {@code objectId}.<br>
	 * It handles both partial and full item drops based on the provided {@code count}.
	 * @param process The type of process used for the drop operation.
	 * @param objectId The unique identifier of the item to drop.
	 * @param count The amount of the item to remove from the container.
	 * @param actor The player performing the action.
	 * @param reference An optional object used as a context reference for the operation.
	 * @return The {@code Item} that was dropped, or {@code null} if the item was not found.
	 */
	public Item dropItem(ItemProcessType process, int objectId, long count, Player actor, Object reference)
	{
		Item item = getItemByObjectId(objectId);
		if (item == null)
		{
			return null;
		}
		
		synchronized (item)
		{
			if (!_items.contains(item))
			{
				return null;
			}
			
			// Adjust item quantity and create new instance to drop.
			// Directly drop entire item.
			if (item.getCount() > count)
			{
				item.changeCount(process, -count, actor, reference);
				item.setLastChange(Item.MODIFIED);
				item.updateDatabase();
				
				final Item newItem = ItemManager.createItem(process, item.getId(), count, actor, reference);
				newItem.updateDatabase();
				refreshWeight();
				return newItem;
			}
		}
		
		return dropItem(process, item, actor, reference);
	}
	
	/**
	 * Adds an {@code Item} to the container.<br>
	 * If the item is already equipped, it calls {@code equipItem}.
	 * @param item The {@code Item} to be added.
	 */
	@Override
	protected void addItem(Item item)
	{
		super.addItem(item);
		if (item.isEquipped())
		{
			equipItem(item);
		}
	}
	
	/**
	 * Removes an {@code Item} from the container.<br>
	 * This method checks if the item is currently equipped and unequips it first.<br>
	 * It then calls the parent class to perform the removal.
	 * @param item The {@code Item} to be removed.
	 * @return {@code true} if the item was successfully removed, or {@code false} otherwise.
	 */
	@Override
	protected boolean removeItem(Item item)
	{
		// Unequip item if equiped.
		for (int i = 0; i < _paperdoll.length; i++)
		{
			if (_paperdoll[i] == item)
			{
				unEquipItemInSlot(i);
			}
		}
		
		return super.removeItem(item);
	}
	
	/**
	 * Retrieves the {@code Item} located at a specific paperdoll slot.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The {@code Item} in the specified slot, or {@code null} if empty.
	 */
	public Item getPaperdollItem(int slot)
	{
		return _paperdoll[slot];
	}
	
	/**
	 * Checks if a specific paperdoll slot is currently empty.<br>
	 * It returns {@code true} if the slot contains no item.<br>
	 * It returns {@code false} if an item is equipped in that slot.
	 * @param slot The index of the paperdoll slot to check.
	 * @return {@code true} if the slot is empty, otherwise {@code false}.
	 */
	public boolean isPaperdollSlotEmpty(int slot)
	{
		return _paperdoll[slot] == null;
	}
	
	/**
	 * Checks if a specific paperdoll slot contains an item.<br>
	 * Returns {@code true} if the slot is not empty.<br>
	 * Returns {@code false} if the slot is empty.
	 * @param slot The index of the paperdoll slot to check.
	 * @return {@code true} if there is an item in the slot, {@code false} otherwise.
	 */
	public boolean isPaperdollSlotNotEmpty(int slot)
	{
		return _paperdoll[slot] != null;
	}
	
	/**
	 * Checks if a specific item is currently equipped on the paperdoll.<br>
	 * It searches through all equipped items to find a match for the given ID.
	 * @param itemId The unique identifier of the item to check.
	 * @return {@code true} if the item is equipped, otherwise {@code false}.
	 */
	public boolean isItemEquipped(int itemId)
	{
		for (Item item : _paperdoll)
		{
			if ((item != null) && (item.getId() == itemId))
			{
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Retrieves the paperdoll slot index for a specific body part.<br>
	 * This method maps a {@code BodyPart} to its corresponding integer position.
	 * @param bodyPart The {@code BodyPart} to look up.
	 * @return The integer index of the slot, or -1 if the provided {@code bodyPart} is {@code null}.
	 */
	public static int getPaperdollIndex(BodyPart bodyPart)
	{
		if (bodyPart == null)
		{
			return -1;
		}
		
		return bodyPart.getPaperdollSlot();
	}
	
	/**
	 * Retrieves the {@code Item} currently equipped on a specific body part.<br>
	 * This method finds the correct slot index based on the provided {@code BodyPart}.<br>
	 * It returns {@code null} if no item is found or the part is invalid.
	 * @param bodyPart The {@code BodyPart} to check for an equipped item.
	 * @return The {@code Item} object located in that slot, or {@code null} if empty.
	 */
	public Item getPaperdollItemByBodyPart(BodyPart bodyPart)
	{
		final int index = getPaperdollIndex(bodyPart);
		if (index == -1)
		{
			return null;
		}
		
		return _paperdoll[index];
	}
	
	/**
	 * Finds an {@code Item} in the paperdoll based on its unique ID.<br>
	 * This method searches through all equipped slots to find a match.
	 * @param itemId The unique identifier of the item to search for.
	 * @return The matching {@code Item} object, or {@code null} if no match is found.
	 */
	public Item getPaperdollItemByItemId(int itemId)
	{
		for (int i = 0; i < _paperdoll.length; i++)
		{
			final Item item = _paperdoll[i];
			if ((item != null) && (item.getId() == itemId))
			{
				return item;
			}
		}
		
		return null;
	}
	
	/**
	 * Retrieves the unique identifier for an item in a specific paperdoll slot.<br>
	 * This method checks if the slot contains an item first.<br>
	 * If transmog is enabled, it returns the transmog ID if one exists.<br>
	 * It returns 0 if the slot is empty.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The item ID or transmog ID, or 0 if no item is present.
	 */
	public int getPaperdollItemId(int slot)
	{
		final Item item = _paperdoll[slot];
		if (item != null)
		{
			if (TransmogConfig.ENABLE_TRANSMOG)
			{
				final int transmogId = item.getTransmogId();
				if (transmogId > 0)
				{
					return transmogId;
				}
			}
			
			return item.getId();
		}
		
		return 0;
	}
	
	/**
	 * Retrieves the display ID of the item in a specific paperdoll slot.<br>
	 * This method checks if transmog is enabled and returns the transmog ID if available.<br>
	 * If no transmog is active, it returns the standard display ID of the item.<br>
	 * It returns 0 if the slot is empty.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The display ID of the item or 0 if the slot is empty.
	 */
	public int getPaperdollItemDisplayId(int slot)
	{
		final Item item = _paperdoll[slot];
		if (item != null)
		{
			if (TransmogConfig.ENABLE_TRANSMOG)
			{
				final int transmogId = item.getTransmogId();
				if (transmogId > 0)
				{
					return transmogId;
				}
			}
			
			return item.getDisplayId();
		}
		
		return 0;
	}
	
	/**
	 * Retrieves the visual ID of the item in a specific paperdoll slot.<br>
	 * It returns {@code 0} if the slot is empty.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The visual ID of the item or {@code 0}.
	 */
	public int getPaperdollItemVisualId(int slot)
	{
		final Item item = _paperdoll[slot];
		if (item == null)
		{
			return 0;
		}
		
		if (getOwner().isPlayer())
		{
			if (item.isArmor())
			{
				return getOwner().asPlayer().getArmorShiftedDisplayId(item);
			}
			else if (slot == InventorySlot.RHAND.getSlot())
			{
				return getOwner().asPlayer().getWeaponShiftedDisplayId(item);
			}
		}
		
		return item.getVisualId();
	}
	
	/**
	 * Retrieves the augmentation for an item in a specific paperdoll slot.<br>
	 * This method checks if an item exists at the given {@code slot}.<br>
	 * If the item is found, it returns its associated {@code AugmentationInstance}.<br>
	 * It returns {@code null} if no item is equipped in that slot.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The {@code AugmentationInstance} of the augmentation or {@code null}.
	 */
	public AugmentationInstance getPaperdollAugmentation(int slot)
	{
		final Item item = _paperdoll[slot];
		return (item != null) ? item.getAugmentation() : null;
	}
	
	/**
	 * Retrieves the object ID of the item in a specific paperdoll slot.<br>
	 * It returns {@code 0} if the slot is empty.
	 * @param slot The index of the paperdoll slot to check.
	 * @return The unique object ID of the item, or {@code 0} if no item exists.
	 */
	public int getPaperdollObjectId(int slot)
	{
		final Item item = _paperdoll[slot];
		return (item != null) ? item.getObjectId() : 0;
	}
	
	/**
	 * Re-checks the armor sets of an equipped item, so the set skills that depend on the enchant level apply without a re-equip.
	 * @param item The equipped {@code Item} whose enchant level changed.
	 */
	public void refreshArmorSets(Item item)
	{
		ArmorSetListener.getInstance().notifyEquiped(item.getLocationSlot(), item, this);
	}
	
	/**
	 * Registers a new listener for paperdoll events.<br>
	 * This method adds the provided {@code PaperdollListener} to the internal list of listeners.<br>
	 * It ensures that the same listener is not added more than once.
	 * @param listener The {@code PaperdollListener} to be registered.
	 */
	public synchronized void addPaperdollListener(PaperdollListener listener)
	{
		if (!_paperdollListeners.contains(listener))
		{
			_paperdollListeners.add(listener);
		}
	}
	
	/**
	 * Removes a specific listener from the paperdoll event system.<br>
	 * This method ensures that the provided {@code PaperdollListener} no longer receives updates.
	 * @param listener The {@code PaperdollListener} instance to remove.
	 */
	public synchronized void removePaperdollListener(PaperdollListener listener)
	{
		_paperdollListeners.remove(listener);
	}
	
	/**
	 * Sets an {@code Item} in a specific paperdoll slot.<br>
	 * This method replaces the existing item with a new one if provided.<br>
	 * It updates the character's stats and notifies all registered listeners.
	 * @param slot The index of the paperdoll slot to modify.
	 * @param item The {@code Item} to place in the slot, or {@code null} to remove it.
	 * @return The {@code Item} that was previously in the slot before this operation.
	 */
	public synchronized Item setPaperdollItem(int slot, Item item)
	{
		final Creature owner = getOwner();
		final Item old = _paperdoll[slot];
		if (old != item)
		{
			final boolean isPlayer = owner.isPlayer();
			if (old != null)
			{
				if (isPlayer)
				{
					owner.asPlayer().getCombatPower().removeItemCombatPower(old);
				}
				
				_paperdoll[slot] = null;
				_paperdollCache.getPaperdollItems().remove(old);
				
				// Put old item from paperdoll slot to base location.
				old.setItemLocation(getBaseLocation());
				old.setLastChange(Item.MODIFIED);
				
				// Get the mask for paperdoll.
				int mask = 0;
				for (int i = 0; i < PAPERDOLL_TOTALSLOTS; i++)
				{
					final Item pi = _paperdoll[i];
					if (pi != null)
					{
						mask |= pi.getTemplate().getItemMask();
					}
				}
				
				_wearedMask = mask;
				
				// Notify all paperdoll listener in order to unequip old item in slot.
				for (PaperdollListener listener : _paperdollListeners)
				{
					if (listener == null)
					{
						continue;
					}
					
					listener.notifyUnequiped(slot, old, this);
				}
				
				if (!_isRestoring)
				{
					old.updateDatabase();
				}
				
				// Remove agathion skills.
				if ((slot >= PAPERDOLL_AGATHION1) && (slot <= PAPERDOLL_AGATHION5) && isPlayer)
				{
					final AgathionSkillHolder agathionSkills = AgathionData.getInstance().getSkills(old.getId());
					if (agathionSkills != null)
					{
						boolean update = false;
						final Player player = owner.asPlayer();
						for (Skill skill : agathionSkills.getMainSkills(old.getEnchantLevel()))
						{
							player.removeSkill(skill, false, skill.isPassive());
							update = true;
						}
						
						for (Skill skill : agathionSkills.getSubSkills(old.getEnchantLevel()))
						{
							player.removeSkill(skill, false, skill.isPassive());
							update = true;
						}
						
						if (update && !_isRestoring)
						{
							player.sendSkillList();
						}
					}
				}
			}
			
			// Add new item in slot of paperdoll.
			if (item != null)
			{
				if (isPlayer)
				{
					owner.asPlayer().getCombatPower().addItemCombatPower(item);
				}
				
				_paperdoll[slot] = item;
				_paperdollCache.getPaperdollItems().add(item);
				
				// Put item to equip location.
				item.setItemLocation(getEquipLocation(), slot);
				if (!_isRestoring)
				{
					item.setLastChange(Item.MODIFIED);
				}
				
				// Notify all paperdoll listener in order to equip item in slot.
				_wearedMask |= item.getTemplate().getItemMask();
				for (PaperdollListener listener : _paperdollListeners)
				{
					if (listener == null)
					{
						continue;
					}
					
					listener.notifyEquiped(slot, item, this);
				}
				
				if (!_isRestoring)
				{
					item.updateDatabase();
				}
				
				// Add agathion skills.
				if ((slot >= PAPERDOLL_AGATHION1) && (slot <= PAPERDOLL_AGATHION5) && isPlayer)
				{
					final AgathionSkillHolder agathionSkills = AgathionData.getInstance().getSkills(item.getId());
					if (agathionSkills != null)
					{
						boolean update = false;
						final Player player = owner.asPlayer();
						if (slot == PAPERDOLL_AGATHION1)
						{
							for (Skill skill : agathionSkills.getMainSkills(item.getEnchantLevel()))
							{
								if (skill.isPassive() && !skill.checkConditions(SkillConditionScope.PASSIVE, player, player))
								{
									continue;
								}
								
								player.addSkill(skill, false);
								update = true;
							}
						}
						
						for (Skill skill : agathionSkills.getSubSkills(item.getEnchantLevel()))
						{
							if (skill.isPassive() && !skill.checkConditions(SkillConditionScope.PASSIVE, player, player))
							{
								continue;
							}
							
							player.addSkill(skill, false);
							update = true;
						}
						
						if (update && !_isRestoring)
						{
							player.sendSkillList();
						}
					}
				}
			}
			
			_paperdollCache.clearCachedStats();
			final boolean ownerIsPlayer = owner.isPlayer();
			owner.getStat().recalculateStats(!ownerIsPlayer);
			
			if (ownerIsPlayer)
			{
				owner.sendPacket(new ExUserInfoEquipSlot(owner.asPlayer()));
			}
		}
		
		if (old != null)
		{
			if ((owner != null) && owner.isPlayer())
			{
				// Proper talisman display on login.
				final Player player = owner.asPlayer();
				final ItemTemplate oldTemplate = old.getTemplate();
				if ((slot == PAPERDOLL_RBRACELET) && !player.hasEnteredWorld())
				{
					for (ItemSkillHolder skill : oldTemplate.getAllSkills())
					{
						player.addSkill(skill.getSkill(), false);
					}
				}
				
				// Notify to scripts.
				if (EventDispatcher.getInstance().hasListener(EventType.ON_PLAYER_ITEM_UNEQUIP, oldTemplate))
				{
					EventDispatcher.getInstance().notifyEventAsync(new OnPlayerItemUnequip(player, old), oldTemplate);
				}
			}
		}
		
		return old;
	}
	
	/**
	 * Retrieves the current mask being worn by the entity.<br>
	 * This returns the unique identifier for the mask item.
	 * @return The {@code int} ID of the worn mask.
	 */
	public int getWearedMask()
	{
		return _wearedMask;
	}
	
	/**
	 * Removes an item from a specific body slot and records the changes.<br>
	 * This method handles the unequip logic and returns all affected items.
	 * @param bodyPart The {@code BodyPart} where the item is currently equipped.
	 * @return A {@code Collection} of {@code Item} objects that were changed during this process.
	 */
	public Collection<Item> unEquipItemInBodySlotAndRecord(BodyPart bodyPart)
	{
		final ChangeRecorder recorder = newRecorder();
		try
		{
			unEquipItemInBodySlot(bodyPart);
		}
		finally
		{
			removePaperdollListener(recorder);
		}
		
		return recorder.getChangedItems();
	}
	
	/**
	 * Removes the item from a specific paperdoll slot.<br>
	 * This method sets the item in the given slot to {@code null}.
	 * @param pdollSlot The index of the paperdoll slot to clear.
	 * @return The {@code Item} that was removed from the slot, or {@code null} if the slot was already empty.
	 */
	public Item unEquipItemInSlot(int pdollSlot)
	{
		return setPaperdollItem(pdollSlot, null);
	}
	
	/**
	 * Removes an item from a specific slot and records the change.<br>
	 * This method also refreshes expertise penalties if the owner is a {@code Player}.
	 * @param slot The index of the paperdoll slot to clear.
	 * @return A {@code Collection} of {@code Item} objects that were changed during this operation.
	 */
	public Collection<Item> unEquipItemInSlotAndRecord(int slot)
	{
		final ChangeRecorder recorder = newRecorder();
		try
		{
			unEquipItemInSlot(slot);
		}
		finally
		{
			removePaperdollListener(recorder);
		}
		
		return recorder.getChangedItems();
	}
	
	/**
	 * Removes an item from a specific body part slot.<br>
	 * This method handles special logic for {@code BodyPart.HAIRALL}.<br>
	 * It also refreshes expertise penalties if the owner is a {@code Player}.
	 * @param bodyPart The {@code BodyPart} to remove the item from.
	 * @return The {@code Item} that was removed, or {@code null} if no item existed.
	 */
	public Item unEquipItemInBodySlot(BodyPart bodyPart)
	{
		// Special handling for HAIRALL.
		if (bodyPart == BodyPart.HAIRALL)
		{
			setPaperdollItem(PAPERDOLL_HAIR, null);
		}
		
		final int pdollSlot = BodyPart.getPaperdollIndex(bodyPart);
		if (pdollSlot >= 0)
		{
			return setPaperdollItem(pdollSlot, null);
		}
		
		return null;
	}
	
	/**
	 * Equips a specific item and records all resulting changes.<br>
	 * This method handles the equipment logic and returns a list of modified items.
	 * @param item The {@code Item} to be equipped.
	 * @return A {@code Collection} of {@code Item} objects that were changed during the process.
	 */
	public Collection<Item> equipItemAndRecord(Item item)
	{
		final ChangeRecorder recorder = newRecorder();
		try
		{
			equipItem(item);
		}
		finally
		{
			removePaperdollListener(recorder);
		}
		
		return recorder.getChangedItems();
	}
	
	/**
	 * Equips the specified {@code Item} to the owner's paperdoll.<br>
	 * This method validates if the player can wear the item based on specific rules.<br>
	 * It handles special logic for weapons, arrows, and formal wear.<br>
	 * The item is placed into the correct slot based on its body part.
	 * @param item The {@code Item} to be equipped.
	 */
	public void equipItem(Item item)
	{
		final Creature owner = getOwner();
		if (owner.isPlayer())
		{
			final Player player = owner.asPlayer();
			if (player.isInStoreMode())
			{
				return;
			}
			
			if (!player.isGM() && !player.isHero() && item.isHeroItem())
			{
				return;
			}
		}
		
		final BodyPart bodyPart = item.getTemplate().getBodyPart();
		
		// Check if player is using Formal Wear and item isn't Wedding Bouquet.
		final Item formal = getPaperdollItem(PAPERDOLL_CHEST);
		if ((item.getId() != 21163 /* Wedding Bouquet */) && (formal != null) && (formal.getTemplate().getBodyPart() == BodyPart.ALLDRESS))
		{
			// Only chest target can pass this.
			switch (bodyPart)
			{
				case LR_HAND:
				case L_HAND:
				case R_HAND:
				case LEGS:
				case FEET:
				case GLOVES:
				case HEAD:
				{
					return;
				}
			}
		}
		
		// Handle special cases.
		switch (bodyPart)
		{
			case LR_HAND:
			{
				final Item lh = getPaperdollItem(PAPERDOLL_LHAND);
				if ((lh != null) && lh.isArmor() && (lh.getArmorItem().getItemType() == ArmorType.SHIELD))
				{
					setPaperdollItem(PAPERDOLL_LHAND, null);
				}
				
				setPaperdollItem(PAPERDOLL_RHAND, item);
				break;
			}
			case L_HAND:
			{
				final Item rh = getPaperdollItem(PAPERDOLL_RHAND);
				if ((rh != null) && (rh.getTemplate().getBodyPart() == BodyPart.LR_HAND) && !((rh.getItemType() == WeaponType.FISHINGROD) && (item.getItemType() == EtcItemType.LURE)))
				{
					if (!item.isArmor() || (item.getArmorItem().getItemType() != ArmorType.SIGIL))
					{
						setPaperdollItem(PAPERDOLL_RHAND, null);
					}
				}
				
				setPaperdollItem(PAPERDOLL_LHAND, item);
				break;
			}
			case R_HAND:
			{
				setPaperdollItem(PAPERDOLL_RHAND, item);
				break;
			}
			case L_EAR:
			case R_EAR:
			case LR_EAR:
			{
				if (_paperdoll[PAPERDOLL_LEAR] == null)
				{
					setPaperdollItem(PAPERDOLL_LEAR, item);
				}
				else if (_paperdoll[PAPERDOLL_REAR] == null)
				{
					setPaperdollItem(PAPERDOLL_REAR, item);
				}
				else
				{
					setPaperdollItem(PAPERDOLL_LEAR, item);
				}
				break;
			}
			case L_FINGER:
			case R_FINGER:
			case LR_FINGER:
			{
				if (_paperdoll[PAPERDOLL_LFINGER] == null)
				{
					setPaperdollItem(PAPERDOLL_LFINGER, item);
				}
				else if (_paperdoll[PAPERDOLL_RFINGER] == null)
				{
					setPaperdollItem(PAPERDOLL_RFINGER, item);
				}
				else
				{
					setPaperdollItem(PAPERDOLL_LFINGER, item);
				}
				break;
			}
			case NECK:
			{
				setPaperdollItem(PAPERDOLL_NECK, item);
				break;
			}
			case FULL_ARMOR:
			{
				setPaperdollItem(PAPERDOLL_LEGS, null);
				setPaperdollItem(PAPERDOLL_CHEST, item);
				break;
			}
			case CHEST:
			{
				setPaperdollItem(PAPERDOLL_CHEST, item);
				break;
			}
			case LEGS:
			{
				final Item chest = getPaperdollItem(PAPERDOLL_CHEST);
				if ((chest != null) && (chest.getTemplate().getBodyPart() == BodyPart.FULL_ARMOR))
				{
					setPaperdollItem(PAPERDOLL_CHEST, null);
				}
				
				setPaperdollItem(PAPERDOLL_LEGS, item);
				break;
			}
			case FEET:
			{
				setPaperdollItem(PAPERDOLL_FEET, item);
				break;
			}
			case GLOVES:
			{
				setPaperdollItem(PAPERDOLL_GLOVES, item);
				break;
			}
			case HEAD:
			{
				setPaperdollItem(PAPERDOLL_HEAD, item);
				break;
			}
			case HAIR:
			{
				final Item hair = getPaperdollItem(PAPERDOLL_HAIR);
				if ((hair != null) && (hair.getTemplate().getBodyPart() == BodyPart.HAIRALL))
				{
					setPaperdollItem(PAPERDOLL_HAIR2, null);
				}
				else
				{
					setPaperdollItem(PAPERDOLL_HAIR, null);
				}
				
				setPaperdollItem(PAPERDOLL_HAIR, item);
				break;
			}
			case HAIR2:
			{
				final Item hair2 = getPaperdollItem(PAPERDOLL_HAIR);
				if ((hair2 != null) && (hair2.getTemplate().getBodyPart() == BodyPart.HAIRALL))
				{
					setPaperdollItem(PAPERDOLL_HAIR, null);
				}
				else
				{
					setPaperdollItem(PAPERDOLL_HAIR2, null);
				}
				
				setPaperdollItem(PAPERDOLL_HAIR2, item);
				break;
			}
			case HAIRALL:
			{
				setPaperdollItem(PAPERDOLL_HAIR2, null);
				setPaperdollItem(PAPERDOLL_HAIR, item);
				break;
			}
			case UNDERWEAR:
			{
				setPaperdollItem(PAPERDOLL_UNDER, item);
				break;
			}
			case BACK:
			{
				setPaperdollItem(PAPERDOLL_CLOAK, item);
				break;
			}
			case L_BRACELET:
			{
				setPaperdollItem(PAPERDOLL_LBRACELET, item);
				break;
			}
			case R_BRACELET:
			{
				setPaperdollItem(PAPERDOLL_RBRACELET, item);
				break;
			}
			case DECO:
			{
				equipTalisman(item);
				break;
			}
			case BELT:
			{
				setPaperdollItem(PAPERDOLL_BELT, item);
				break;
			}
			case ALLDRESS:
			{
				setPaperdollItem(PAPERDOLL_LEGS, null);
				setPaperdollItem(PAPERDOLL_LHAND, null);
				setPaperdollItem(PAPERDOLL_RHAND, null);
				setPaperdollItem(PAPERDOLL_HEAD, null);
				setPaperdollItem(PAPERDOLL_FEET, null);
				setPaperdollItem(PAPERDOLL_GLOVES, null);
				setPaperdollItem(PAPERDOLL_CHEST, item);
				break;
			}
			case BROOCH:
			{
				setPaperdollItem(PAPERDOLL_BROOCH, item);
				break;
			}
			case BROOCH_JEWEL:
			{
				equipBroochJewel(item);
				break;
			}
			case AGATHION:
			{
				equipAgathion(item);
				break;
			}
			case ARTIFACT_BOOK:
			{
				setPaperdollItem(PAPERDOLL_ARTIFACT_BOOK, item);
				break;
			}
			case ARTIFACT:
			{
				equipArtifact(item);
				break;
			}
			default:
			{
				LOGGER.warning("Unknown body slot " + bodyPart + " for Item ID: " + item.getId());
				break;
			}
		}
	}
	
	/**
	 * Recalculates the total weight of all items in this container.<br>
	 * It iterates through every {@code Item} and multiplies its template weight by its count.<br>
	 * The final value is stored in {@code _totalWeight} as an integer.
	 */
	@Override
	protected void refreshWeight()
	{
		long weight = 0;
		for (Item item : _items)
		{
			if ((item != null) && (item.getTemplate() != null))
			{
				weight += item.getTemplate().getWeight() * item.getCount();
			}
		}
		
		_totalWeight = (int) Math.min(weight, Integer.MAX_VALUE);
	}
	
	/**
	 * Calculates the total weight of all items in this container.<br>
	 * This value is used to determine if a player can carry more items.
	 * @return The current total weight as an {@code int}.
	 */
	public int getTotalWeight()
	{
		return _totalWeight;
	}
	
	/**
	 * Reduces the count of a specific ammunition type.<br>
	 * This method currently performs no action.
	 * @param type The {@code EtcItemType} of the ammunition to reduce.
	 */
	public void reduceAmmunitionCount(EtcItemType type)
	{
		// Default is to do nothing.
	}
	
	/**
	 * Finds an arrow in the inventory that matches the bow's crystal type.<br>
	 * This method searches for an {@code EtcItem} of type {@code ARROW}.<br>
	 * It ensures the arrow's crystal type matches the provided bow template.
	 * @param bow The {@code ItemTemplate} of the bow to match against.
	 * @return The matching {@code Item} if found, or {@code null} if no match exists.
	 */
	public Item findArrowForBow(ItemTemplate bow)
	{
		if (bow == null)
		{
			return null;
		}
		
		Item arrow = null;
		for (Item item : _items)
		{
			if (item.isEtcItem() && (item.getEtcItem().getItemType() == EtcItemType.ARROW) && (item.getTemplate().getCrystalTypePlus() == bow.getCrystalTypePlus()))
			{
				arrow = item;
				break;
			}
		}
		
		// Get the Item corresponding to the item identifier and return it.
		return arrow;
	}
	
	/**
	 * Searches for a specific bolt in the inventory.<br>
	 * The bolt must match the crystal type of the provided {@code crossbow}.<br>
	 * It returns the first matching {@code EtcItem} found.
	 * @param crossbow The {@code ItemTemplate} used to determine the required crystal type.
	 * @return The matching {@code Item} or {@code null} if no bolt is found.
	 */
	public Item findBoltForCrossBow(ItemTemplate crossbow)
	{
		Item bolt = null;
		for (Item item : _items)
		{
			if (item.isEtcItem() && (item.getEtcItem().getItemType() == EtcItemType.BOLT) && (item.getTemplate().getCrystalTypePlus() == crossbow.getCrystalTypePlus()))
			{
				bolt = item;
				break;
			}
		}
		
		// Get the Item corresponding to the item identifier and return it.
		return bolt;
	}
	
	/**
	 * Finds an elemental orb that matches the crystal type of the provided pistols.<br>
	 * It searches through the current items for a matching {@code EtcItemType.ELEMENTAL_ORB}.
	 * @param pistols The {@code ItemTemplate} used to determine the required crystal type.
	 * @return The matching {@code Item} if found, or {@code null} otherwise.
	 */
	public Item findElementalOrbForPistols(ItemTemplate pistols)
	{
		Item orb = null;
		for (Item item : _items)
		{
			if (item.isEtcItem() && (item.getEtcItem().getItemType() == EtcItemType.ELEMENTAL_ORB) && (item.getTemplate().getCrystalTypePlus() == pistols.getCrystalTypePlus()))
			{
				orb = item;
				break;
			}
		}
		
		// Get the Item corresponding to the item identifier and return it.
		return orb;
	}
	
	/**
	 * Restores the items for the owner from the database.<br>
	 * This method fetches all items belonging to the owner and adds them back to the container.<br>
	 * It handles stackable items by merging quantities where applicable.<br>
	 * The weight of the container is updated after the restoration process.
	 */
	private boolean _isRestoring;
	
	@Override
	public void restore()
	{
		final String baseLoc = getBaseLocation().name();
		final String equipLoc = getEquipLocation().name();
		final List<Item> restoredItems = new ArrayList<>();
		final Map<Integer, Item> itemsById = new HashMap<>();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT * FROM items WHERE owner_id=? AND (loc=? OR loc=?) ORDER BY loc_data"))
		{
			ps.setInt(1, getOwnerId());
			ps.setString(2, baseLoc);
			ps.setString(3, equipLoc);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					try
					{
						final Item item = new Item(rs, false);
						restoredItems.add(item);
						itemsById.put(item.getObjectId(), item);
					}
					catch (Exception e)
					{
						LOGGER.warning("Could not restore item " + rs.getInt("item_id") + " for " + getOwner());
					}
				}
			}
			
			batchRestoreExtras(con, itemsById, baseLoc, equipLoc);
			
			_isRestoring = true;
			try
			{
				for (Item item : restoredItems)
				{
					if (getOwner().isPlayer())
					{
						final Player player = getOwner().asPlayer();
						if (!player.isGM() && !player.isHero() && item.isHeroItem())
						{
							item.setItemLocation(ItemLocation.INVENTORY);
						}
					}
					
					World.addObject(item);
					
					// If stackable item is found in inventory just add to current quantity.
					if (item.isStackable() && (getItemByItemId(item.getId()) != null))
					{
						addItem(ItemProcessType.RESTORE, item, getOwner().asPlayer(), null);
					}
					else
					{
						addItem(item);
					}
				}
			}
			finally
			{
				_isRestoring = false;
			}
			
			refreshWeight();
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Could not restore inventory: " + e.getMessage(), e);
		}
	}
	
	/**
	 * Retrieves the total number of talisman slots available to the owner.<br>
	 * This value is fetched from the player's statistics.
	 * @return The number of talisman slots as an {@code int}.
	 */
	public int getTalismanSlots()
	{
		return getOwner().asPlayer().getStat().getTalismanSlots();
	}
	
	/**
	 * Equips a talisman to the player's paperdoll.<br>
	 * This method checks for available talisman slots and places the {@code item}.<br>
	 * It overwrites existing items of the same type if necessary.<br>
	 * If no free slots are found, it replaces the first available slot.
	 * @param item The {@code Item} to be equipped.
	 */
	private void equipTalisman(Item item)
	{
		final int talismanSlots = getTalismanSlots();
		if (talismanSlots == 0)
		{
			return;
		}
		
		// Find same (or incompatible) talisman type.
		for (int i = PAPERDOLL_DECO1; i < (PAPERDOLL_DECO1 + talismanSlots); i++)
		{
			if ((_paperdoll[i] != null) && (getPaperdollItemId(i) == item.getId()))
			{
				// overwrite
				setPaperdollItem(i, item);
				return;
			}
		}
		
		// no free slot found - put on first free
		for (int i = PAPERDOLL_DECO1; i < (PAPERDOLL_DECO1 + talismanSlots); i++)
		{
			if (_paperdoll[i] == null)
			{
				setPaperdollItem(i, item);
				return;
			}
		}
	}
	
	/**
	 * Retrieves the total number of artifact slots available to the owner.<br>
	 * This value is fetched from the player's statistics.
	 * @return The number of artifact slots as an {@code int}.
	 */
	public int getArtifactSlots()
	{
		return getOwner().asPlayer().getStat().getArtifactSlots();
	}
	
	/**
	 * Equips an {@code Item} into the correct artifact slot.<br>
	 * This method checks for available slots based on the item's type.<br>
	 * It updates the item location to {@code ItemLocation.PAPERDOLL}.
	 * @param item The {@code Item} to be equipped.
	 */
	private void equipArtifact(Item item)
	{
		final int artifactSlots = getArtifactSlots();
		if (artifactSlots == 0)
		{
			return;
		}
		
		final int locationSlot = item.getLocationSlot();
		if ((locationSlot >= PAPERDOLL_ARTIFACT1) && (locationSlot <= PAPERDOLL_ARTIFACT21) && isPaperdollSlotEmpty(locationSlot))
		{
			setPaperdollItem(locationSlot, item);
			item.setItemLocation(ItemLocation.PAPERDOLL, locationSlot);
		}
		else
		{
			switch (item.getTemplate().getArtifactSlot())
			{
				case 1: // Attack
				{
					for (int slot = PAPERDOLL_ARTIFACT13; slot < (PAPERDOLL_ARTIFACT13 + artifactSlots); slot++)
					{
						if ((slot <= PAPERDOLL_ARTIFACT15) && (_paperdoll[slot] == null))
						{
							setPaperdollItem(slot, item);
							item.setItemLocation(ItemLocation.PAPERDOLL, slot);
							return;
						}
					}
					break;
				}
				case 2: // Protection
				{
					for (int slot = PAPERDOLL_ARTIFACT16; slot < (PAPERDOLL_ARTIFACT16 + artifactSlots); slot++)
					{
						if ((slot <= PAPERDOLL_ARTIFACT18) && (_paperdoll[slot] == null))
						{
							setPaperdollItem(slot, item);
							item.setItemLocation(ItemLocation.PAPERDOLL, slot);
							return;
						}
					}
					break;
				}
				case 3: // Support
				{
					for (int slot = PAPERDOLL_ARTIFACT19; slot < (PAPERDOLL_ARTIFACT19 + artifactSlots); slot++)
					{
						if ((slot <= PAPERDOLL_ARTIFACT21) && (_paperdoll[slot] == null))
						{
							setPaperdollItem(slot, item);
							item.setItemLocation(ItemLocation.PAPERDOLL, slot);
							return;
						}
					}
					break;
				}
				case 4: // Balance
				{
					for (int slot = PAPERDOLL_ARTIFACT1; slot < (PAPERDOLL_ARTIFACT1 + (4 * artifactSlots)); slot++)
					{
						if ((slot <= PAPERDOLL_ARTIFACT12) && (_paperdoll[slot] == null))
						{
							setPaperdollItem(slot, item);
							item.setItemLocation(ItemLocation.PAPERDOLL, slot);
							return;
						}
					}
					break;
				}
			}
		}
	}
	
	/**
	 * Retrieves the number of brooch jewel slots available for the owner.<br>
	 * This value is fetched from the player's statistics.
	 * @return The total count of brooch jewel slots.
	 */
	public int getBroochJewelSlots()
	{
		return getOwner().asPlayer().getStat().getBroochJewelSlots();
	}
	
	/**
	 * Equips a brooch jewel to the player's paperdoll.<br>
	 * This method checks for available slots and handles overwriting existing items.<br>
	 * If no free slots are found, it replaces the first available slot.
	 * @param item The {@code Item} to be equipped.
	 */
	private void equipBroochJewel(Item item)
	{
		final int broochJewelSlots = getBroochJewelSlots();
		if (broochJewelSlots == 0)
		{
			return;
		}
		
		// find same (or incompatible) brooch jewel type
		for (int i = PAPERDOLL_BROOCH_JEWEL1; i < (PAPERDOLL_BROOCH_JEWEL1 + broochJewelSlots); i++)
		{
			if ((_paperdoll[i] != null) && (getPaperdollItemId(i) == item.getId()))
			{
				// overwrite
				setPaperdollItem(i, item);
				return;
			}
		}
		
		// no free slot found - put on first free
		for (int i = PAPERDOLL_BROOCH_JEWEL1; i < (PAPERDOLL_BROOCH_JEWEL1 + broochJewelSlots); i++)
		{
			if (_paperdoll[i] == null)
			{
				setPaperdollItem(i, item);
				return;
			}
		}
	}
	
	/**
	 * Retrieves the total number of available Agathion slots for the owner.<br>
	 * This value is fetched from the player's statistics.
	 * @return The number of Agathion slots as an {@code int}.
	 */
	public int getAgathionSlots()
	{
		return getOwner().asPlayer().getStat().getAgathionSlots();
	}
	
	/**
	 * Equips an {@code Item} into the available Agathion slots.<br>
	 * This method checks for existing items of the same type to overwrite them first.<br>
	 * If no matching item is found, it places the item in the first empty slot.
	 * @param item The {@code Item} to be equipped.
	 */
	private void equipAgathion(Item item)
	{
		final int agathionSlots = getAgathionSlots();
		if (agathionSlots == 0)
		{
			return;
		}
		
		// find same (or incompatible) agathion type
		for (int i = PAPERDOLL_AGATHION1; i < (PAPERDOLL_AGATHION1 + agathionSlots); i++)
		{
			if ((_paperdoll[i] != null) && (getPaperdollItemId(i) == item.getId()))
			{
				// overwrite
				setPaperdollItem(i, item);
				return;
			}
		}
		
		// no free slot found - put on first free
		for (int i = PAPERDOLL_AGATHION1; i < (PAPERDOLL_AGATHION1 + agathionSlots); i++)
		{
			if (_paperdoll[i] == null)
			{
				setPaperdollItem(i, item);
				return;
			}
		}
	}
	
	/**
	 * Checks if the owner of this container is allowed to wear a cloak.<br>
	 * This method retrieves the player's stats to verify the requirement.
	 * @return {@code true} if the player can equip a cloak, {@code false} otherwise.
	 */
	public boolean canEquipCloak()
	{
		return getOwner().asPlayer().getStat().canEquipCloak();
	}
	
	/**
	 * Refreshes the list of equipped items for this container.<br>
	 * It notifies all registered {@code PaperdollListener} instances of equipment changes.<br>
	 * If the owner is a {@code Player}, it sends an {@code ExUserInfoEquipSlot} packet to update their view.
	 */
	public void reloadEquippedItems()
	{
		int slot;
		for (Item item : _paperdoll)
		{
			if (item == null)
			{
				continue;
			}
			
			slot = item.getLocationSlot();
			for (PaperdollListener listener : _paperdollListeners)
			{
				if (listener == null)
				{
					continue;
				}
				
				listener.notifyUnequiped(slot, item, this);
				listener.notifyEquiped(slot, item, this);
			}
		}
		
		if (getOwner().isPlayer())
		{
			getOwner().sendPacket(new ExUserInfoEquipSlot(getOwner().asPlayer()));
		}
	}
	
	/**
	 * Retrieves the enchantment level for the current armor set.<br>
	 * This method checks if the owner is a {@code Player}.<br>
	 * It returns {@code 0} if the owner is not a player or is null.
	 * @return The enchantment level of the armor set as an {@code int}.
	 */
	public int getArmorSetEnchant()
	{
		final Creature creature = getOwner();
		if ((creature == null) || !creature.isPlayable())
		{
			return 0;
		}
		
		return _paperdollCache.getArmorSetEnchant(creature.asPlayable());
	}
	
	/**
	 * Retrieves the enchantment level of the weapon in the right hand.<br>
	 * It checks if a weapon is equipped in the {@code PAPERDOLL_RHAND} slot.<br>
	 * If no item is found, it returns {@code 0}.
	 * @return The enchantment level as an {@code int}.
	 */
	public int getWeaponEnchant()
	{
		final Item item = getPaperdollItem(PAPERDOLL_RHAND);
		return item != null ? item.getEnchantLevel() : 0;
	}
	
	/**
	 * Blocks a specific slot on the paperdoll.<br>
	 * This method updates the internal mask to prevent items from being placed in the specified {@code BodyPart}.
	 * @param bodyPart The {@code BodyPart} that should be blocked.
	 */
	public void blockItemSlot(BodyPart bodyPart)
	{
		_blockedItemSlotsMask |= bodyPart.getMask();
	}
	
	/**
	 * Unblocks a specific item slot based on the provided body part.<br>
	 * This method updates the internal mask to allow items in that area.
	 * @param bodyPart The {@code BodyPart} whose slot should be unblocked.
	 */
	public void unblockItemSlot(BodyPart bodyPart)
	{
		_blockedItemSlotsMask &= ~bodyPart.getMask();
	}
	
	/**
	 * Checks if a specific body part slot is blocked.<br>
	 * This method compares the {@code BodyPart} mask against the internal blocked slots mask.
	 * @param bodyPart The {@code BodyPart} to check.
	 * @return {@code true} if the slot is blocked, {@code false} otherwise.
	 */
	public boolean isItemSlotBlocked(BodyPart bodyPart)
	{
		final long bodyPartValue = bodyPart.getMask();
		return (_blockedItemSlotsMask & bodyPartValue) == bodyPartValue;
	}
	
	/**
	 * Sets the mask for blocked item slots based on a specific body part.<br>
	 * This method updates the internal {@code _blockedItemSlotsMask} field.
	 * @param bodyPart The {@code BodyPart} used to determine the new mask.
	 */
	public void setBlockedItemSlotsMask(BodyPart bodyPart)
	{
		_blockedItemSlotsMask = bodyPart.getMask();
	}
	
	/**
	 * Retrieves a collection of items from the paperdoll.<br>
	 * You can provide multiple {@code Predicate} filters to narrow down the results.<br>
	 * If no filters are provided, all items are returned.
	 * @param filters A variable number of predicates used to filter the {@code Item} objects.
	 * @return A {@code Collection} of {@code Item} objects that match all provided filters.
	 */
	@SafeVarargs
	public final Collection<Item> getPaperdollItems(Predicate<Item>... filters)
	{
		if (filters.length == 0)
		{
			return _paperdollCache.getPaperdollItems();
		}
		
		Predicate<Item> filter = Objects::nonNull;
		for (Predicate<Item> additionalFilter : filters)
		{
			filter = filter.and(additionalFilter);
		}
		
		final Collection<Item> items = new ArrayDeque<>();
		for (Item item : _paperdoll)
		{
			if (filter.test(item))
			{
				items.add(item);
			}
		}
		
		return items;
	}
	
	/**
	 * Counts the number of items in the paperdoll that match specific criteria.<br>
	 * If no filters are provided, it returns the total size of the paperdoll cache.<br>
	 * Multiple filters can be combined to narrow down the count.
	 * @param filters A variable list of {@code Predicate} objects used to filter the items.
	 * @return The number of items that satisfy all provided conditions.
	 */
	@SafeVarargs
	public final int getPaperdollItemCount(Predicate<Item>... filters)
	{
		if (filters.length == 0)
		{
			return _paperdollCache.getPaperdollItems().size();
		}
		
		Predicate<Item> filter = Objects::nonNull;
		for (Predicate<Item> additionalFilter : filters)
		{
			filter = filter.and(additionalFilter);
		}
		
		int count = 0;
		for (Item item : _paperdoll)
		{
			if (filter.test(item))
			{
				count++;
			}
		}
		
		return count;
	}
	
	/**
	 * Retrieves the current {@code PaperdollCache} instance.<br>
	 * This cache stores information regarding player equipment and appearances.
	 * @return The {@code PaperdollCache} object.
	 */
	public PaperdollCache getPaperdollCache()
	{
		return _paperdollCache;
	}
	
	/**
	 * Counts the total number of damaged weapons currently stored in the inventory.
	 * @return The count of damaged weapons.
	 */
	public int getDamagedWeaponsCount()
	{
		int count = 0;
		for (Item item : getItems())
		{
			if (item.isWeapon() && item.isDamaged())
			{
				count++;
			}
		}
		return count;
	}
	
	/**
	 * Counts the total number of damaged armor pieces currently stored in the inventory.
	 * @return The count of damaged armor pieces.
	 */
	public int getDamagedArmorCount()
	{
		int count = 0;
		for (Item item : getItems())
		{
			if (item.isArmor() && item.isDamaged())
			{
				count++;
			}
		}
		return count;
	}
}
