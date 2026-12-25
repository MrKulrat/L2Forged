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
package org.l2jmobius.gameserver.network.serverpackets;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.stat.PlayerStat;
import org.l2jmobius.gameserver.entity.item.enums.ItemGrade;
import org.l2jmobius.gameserver.entity.item.enums.ShotType;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.mechanics.stats.TraitType;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This class represents a packet containing extended user view information.<br>
 * It is used to synchronize specific player data with the client.
 * @author Mobius
 */
public class ExUserViewInfoParameter extends ServerPacket
{
	private final Player _player;
	
	/**
	 * Creates a new {@code ExUserViewInfoParameter} object.<br>
	 * This constructor initializes the packet with specific player data.
	 * @param player The {@code Player} instance to associate with this packet.
	 */
	public ExUserViewInfoParameter(Player player)
	{
		_player = player;
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_USER_VIEW_INFO_PARAMETER.writeId(this, buffer);
		
		final PlayerStat stat = _player.getStat();
		int index = 0;
		
		// Number of parameters.
		buffer.writeInt(196);
		
		// Attack percentage.
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getMul(Stat.PHYSICAL_ATTACK) - 1) * 10000));
		
		// P. Atk. (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.PHYSICAL_ATTACK));
		
		// M. Atk. (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getMul(Stat.MAGIC_ATTACK) - 1) * 10000));
		
		// M. Atk. (num)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.MAGIC_ATTACK));
		
		// Soulshot Damage - Activation
		buffer.writeShort(index++);
		buffer.writeInt((_player.isChargedShot(ShotType.BLESSED_SOULSHOTS) || _player.isChargedShot(ShotType.SOULSHOTS)) ? (10000 + (_player.getActiveRubyJewel() != null ? (int) _player.getActiveRubyJewel().getBonus() * 1000 : 0)) : 0);
		
		// Spiritshot Damage - Activation
		buffer.writeShort(index++);
		buffer.writeInt((_player.isChargedShot(ShotType.BLESSED_SPIRITSHOTS) || _player.isChargedShot(ShotType.SPIRITSHOTS)) ? (30000 + (_player.getActiveSapphireJewel() != null ? (int) _player.getActiveSapphireJewel().getBonus() * 1000 : 0)) : 0);
		
		// Soulshot Damage - Enchanted Weapons
		buffer.writeShort(index++);
		buffer.writeInt((((_player.getActiveWeaponInstance() != null) && _player.getActiveWeaponInstance().isEnchanted() && (_player.getActiveWeaponItem() != null)) ? (int) (_player.getActiveWeaponInstance().getEnchantLevel() * (_player.getActiveWeaponItem().getItemGrade() == ItemGrade.S ? 1.6 : _player.getActiveWeaponItem().getItemGrade() == ItemGrade.A ? 1.4 : _player.getActiveWeaponItem().getItemGrade() == ItemGrade.B ? 0.7 : _player.getActiveWeaponItem().getItemGrade().equals(ItemGrade.C) ? 0.4 : _player.getActiveWeaponItem().getItemGrade().equals(ItemGrade.D) ? 0.4 : 0) * 100) : 0));
		
		// Spiritshot Damage - Enchanted Weapons
		buffer.writeShort(index++);
		buffer.writeInt((((_player.getActiveWeaponInstance() != null) && _player.getActiveWeaponInstance().isEnchanted() && (_player.getActiveWeaponItem() != null)) ? (int) (_player.getActiveWeaponInstance().getEnchantLevel() * (_player.getActiveWeaponItem().getItemGrade() == ItemGrade.S ? 1.6 : _player.getActiveWeaponItem().getItemGrade() == ItemGrade.A ? 1.4 : _player.getActiveWeaponItem().getItemGrade() == ItemGrade.B ? 0.7 : _player.getActiveWeaponItem().getItemGrade().equals(ItemGrade.C) ? 0.4 : _player.getActiveWeaponItem().getItemGrade().equals(ItemGrade.D) ? 0.4 : 0) * 100) : 0));
		
		// Soulshot Damage - Misc.
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.SHOTS_BONUS) - 1) * 10000));
		
		// Spiritshot Damage - Misc.
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.SHOTS_BONUS) - 1) * 10000));
		
		// Basic PvP Damage
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.PVP_PHYSICAL_ATTACK_DAMAGE, 100) - 100) * 100));
		
		// P. Skill Damage in PvP
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.PVP_PHYSICAL_SKILL_DAMAGE, 100) - 100) * 100));
		
		// M. Skill Damage in PvP
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.PVP_MAGICAL_SKILL_DAMAGE, 100) - 100) * 100));
		
		// Inflicted PvP Damage
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// PvP Damage Decrease Ignore
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Basic PvE Damage
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.PVE_PHYSICAL_ATTACK_DAMAGE, 100) - 100) * 100));
		
		// P. Skill Damage in PvE
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.PVE_PHYSICAL_SKILL_DAMAGE, 100) - 100) * 100));
		
		// M. Skill Damage in PvE
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.PVE_MAGICAL_SKILL_DAMAGE, 100) - 100) * 100));
		
		// PvE Damage
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.PVE_DAMAGE_TAKEN, 100) - 100) * 100);
		
		// PvE Damage Decrease Ignore
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Basic Power
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// P. Skill Power
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.PHYSICAL_SKILL_POWER, 100) - 100) * 100));
		
		// M. Skill Power
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.MAGICAL_SKILL_POWER, 100) - 100) * 100));
		
		// AoE Skill Damage
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.AREA_OF_EFFECT_DAMAGE_MODIFY, 100) - 100) * 100);
		
		// Damage Bonus - Sword
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.SWORD) * 100 * 100) - 10000);
		
		// Damage Bonus - Sword Two hand
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.SWORD) * 100 * 100) - 10000);
		
		// Damage Bonus - Magic Sword
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.SWORD) * 100 * 100) - 10000);
		
		// Damage Bonus - Ancient Sword
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.ANCIENTSWORD) * 100 * 100) - 10000);
		
		// Damage Bonus - Dagger
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.DAGGER) * 100 * 100) - 10000);
		
		// Damage Bonus - Rapier
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.RAPIER) * 100 * 100) - 10000);
		
		// Damage Bonus - Blunt Weapon (one hand)
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.BLUNT) * 100 * 100) - 10000);
		
		// Damage Bonus - Blunt Weapon (two hand)
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.BLUNT) * 100 * 100) - 10000);
		
		// Damage Bonus - Magic Blunt Weapon (one hand)
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.BLUNT) * 100 * 100) - 10000);
		
		// Damage Bonus - Magic Blunt Weapon (two hand)
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.BLUNT) * 100 * 100) - 10000);
		
		// Damage Bonus - Spear
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.POLE) * 100 * 100) - 10000);
		
		// Damage Bonus - Fists
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.DUALFIST) * 100 * 100) - 10000);
		
		// Damage Bonus - Dual Swords
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.DUAL) * 100 * 100) - 10000);
		
		// Damage Bonus - Bow
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.BOW) * 100 * 100) - 10000);
		
		// Damage Bonus - Firearms
		buffer.writeShort(index++);
		buffer.writeInt(((int) stat.getAttackTrait(TraitType.PISTOLS) * 100 * 100) - 10000);
		
		// Defense percentage.
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getMul(Stat.PHYSICAL_DEFENCE) - 1) * 10000));
		
		// P. Def. (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.PHYSICAL_DEFENCE));
		
		// M. Def. (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getMul(Stat.MAGICAL_DEFENCE) - 1) * 10000));
		
		// M. Def. (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.MAGICAL_DEFENCE));
		
		// Soulshot Damage Resistance
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.SOULSHOT_RESISTANCE, 100) - 100) * 100);
		
		// Spiritshot Damage Resistance
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.SPIRITSHOT_RESISTANCE, 100) - 100) * 100);
		
		// Received basic PvP Damage
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.PVP_PHYSICAL_ATTACK_DEFENCE, 100) - 100) * 100 * -1);
		
		// Received P. Skill Damage in PvP
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.PVP_PHYSICAL_SKILL_DEFENCE, 100) - 100) * 100 * -1);
		
		// Received M. Skill Damage in PvP
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.PVP_MAGICAL_SKILL_DEFENCE, 100) - 100) * 100 * -1);
		
		// Received PvP Damage
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.PVP_DAMAGE_TAKEN, 100) - 100) * 100);
		
		// PvP Damage Decrease
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Received basic PvE Damage
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.PVE_PHYSICAL_ATTACK_DEFENCE, 100) - 100) * 100 * -1);
		
		// Received P. Skill Damage in PvE
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.PVE_PHYSICAL_SKILL_DEFENCE, 100) - 100) * 100 * -1);
		
		// Received M. Skill Damage in PvE
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.PVE_MAGICAL_SKILL_DEFENCE, 100) - 100) * 100 * -1);
		
		// Received PvE Damage
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.PVE_DAMAGE_TAKEN, 100) - 100) * 100);
		
		// PvE Damage Decrease
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Received basic damage power
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// P. Skill Power when hit
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// M. Skill Power when hit
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Received AoE Skill Damage
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.AREA_OF_EFFECT_DAMAGE_DEFENCE, 100) - 100) * 100);
		
		// Damage Resistance Bonus - One hand Sword
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.SWORD) * 100);
		
		// Damage Resistance Bonus - Two hand Sword
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.SWORD) * 100);
		
		// Damage Resistance Bonus - Magic Sword
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.SWORD) * 100);
		
		// Damage Resistance Bonus - Ancient Sword
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.ANCIENTSWORD) * 100);
		
		// Damage Resistance Bonus - Dagger
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.DAGGER) * 100);
		
		// Damage Resistance Bonus - Rapier
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.RAPIER) * 100);
		
		// Damage Resistance Bonus - Blunt Weapon one hand
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.BLUNT) * 100);
		
		// Damage Resistance Bonus - Blunt Weapon two hand
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.BLUNT) * 100);
		
		// Damage Resistance Bonus - Magic Blunt Weapon (one hand)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.BLUNT) * 100);
		
		// Damage Resistance Bonus - Magic Blunt Weapon (two hand)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.BLUNT) * 100);
		
		// Damage Resistance Bonus - Spear
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.POLE) * 100);
		
		// Damage Resistance Bonus - Fists
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.FIST) * 100);
		
		// Damage Resistance Bonus - Dual Swords
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.DUAL) * 100);
		
		// Damage Resistance Bonus - Bow
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.BOW) * 100);
		
		// Damage Resistance Bonus - Firearms
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getDefenceTrait(TraitType.PISTOLS) * 100);
		
		// Shield Defense (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Shield Defence (num.)
		buffer.writeShort(index++);
		buffer.writeInt(_player.getShldDef());
		
		// Shield Defence Rate
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getMul(Stat.SHIELD_DEFENCE_RATE) - 1) * 10000));
		
		// M. Damage Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.MAGIC_SUCCESS_RES, 100) - 100) * 100);
		
		// M. Damage Resistance (num.)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// M. Damage Reflection (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.VENGEANCE_SKILL_MAGIC_DAMAGE, 100) - 100) * 100);
		
		// M. Damage Reflection Resistance
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Received Fixed Damage (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.REAL_DAMAGE_RESIST, 100) - 100) * 100);
		
		// Casting Interruption Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.ATTACK_CANCEL, 100) - 100) * 100);
		
		// Casting Interruption Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Accuracy percentage.
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// P. Accuracy (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.ACCURACY_COMBAT));
		
		// M. Accuracy (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// M. Accuracy (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.ACCURACY_MAGIC));
		
		// Vital Point Attack Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.BLOW_RATE, 100) - 100) * 100);
		
		// Vital Point Attack Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Evasion percentage.
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// P. Evasion (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.EVASION_RATE));
		
		// M. Evasion (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// M. Evasion (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.MAGIC_EVASION_RATE));
		
		// Received Vital Point Attack Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.BLOW_RATE_DEFENCE, 100) - 100) * 100);
		
		// Received Vital Point Attack Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// P. Skill Evasion (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getSkillEvasionTypeValue(0) * 100);
		
		// M. Skill Evasion (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getSkillEvasionTypeValue(1) * 100);
		
		// Attack Speed (%).
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getMul(Stat.PHYSICAL_ATTACK_SPEED) - 1) * 10000));
		
		// Atk. Spd. (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.PHYSICAL_ATTACK_SPEED));
		
		// Casting Spd. (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getMul(Stat.MAGIC_ATTACK_SPEED) - 1) * 10000));
		
		// Casting Spd. (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.MAGIC_ATTACK_SPEED));
		
		// Speed (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Speed (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.RUN_SPEED));
		
		// Basic Critical Rate (%).
		buffer.writeShort(index++);
		buffer.writeInt(stat.getCriticalHit() * 10);
		
		// Basic Critical Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.CRITICAL_RATE));
		
		// P. Skill Critical Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getMul(Stat.CRITICAL_RATE_SKILL) - 1) * 10000));
		
		// P. Skill Critical Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.CRITICAL_RATE_SKILL));
		
		// M. Skill Critical Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getMul(Stat.MAGIC_CRITICAL_RATE) - 1) * 10000));
		
		// M. Skill Critical Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.MAGIC_CRITICAL_RATE));
		
		// Received basic Critical Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.DEFENCE_CRITICAL_RATE, 100) - 100) * 100 * -1));
		
		// Received basic Critical Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getValue(Stat.DEFENCE_CRITICAL_RATE_ADD));
		
		// Received P. Skill Critical Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.DEFENCE_PHYSICAL_SKILL_CRITICAL_RATE, 100) - 100) * 100 * -1));
		
		// Received P. Skill Critical Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getValue(Stat.DEFENCE_PHYSICAL_SKILL_CRITICAL_RATE_ADD));
		
		// Received M. Skill Critical Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.DEFENCE_MAGIC_CRITICAL_RATE, 100) - 100) * 100 * -1));
		
		// Received M. Skill Critical Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getValue(Stat.DEFENCE_MAGIC_CRITICAL_RATE_ADD));
		
		// Basic Critical Damage (%).
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.CRITICAL_DAMAGE, 100) - 100) * 100);
		
		// Basic Critical Damage (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getCriticalDmg(0));
		
		// P. Skill Critical Damage (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.PHYSICAL_SKILL_CRITICAL_DAMAGE, 100) - 100) * 100);
		
		// P. Skill Critical Damage (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getValue(Stat.PHYSICAL_SKILL_CRITICAL_DAMAGE_ADD));
		
		// M. Skill Critical Damage (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.MAGIC_CRITICAL_DAMAGE, 100) - 100) * 100);
		
		// M. Skill Critical Damage (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getValue(Stat.MAGIC_CRITICAL_DAMAGE_ADD));
		
		// Received Basic Critical Damage (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.DEFENCE_CRITICAL_DAMAGE, 100) - 100) * 100 * -1);
		
		// Received Basic Critical Damage (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getValue(Stat.DEFENCE_CRITICAL_DAMAGE_ADD));
		
		// Received P. Skill Critical Damage (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.DEFENCE_PHYSICAL_SKILL_CRITICAL_DAMAGE, 100) - 100) * 100 * -1);
		
		// Received P. Skill Critical Damage (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getValue(Stat.DEFENCE_PHYSICAL_SKILL_CRITICAL_DAMAGE_ADD));
		
		// Received M. Skill Critical Damage (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.DEFENCE_MAGIC_CRITICAL_DAMAGE, 100) - 100) * 100 * -1);
		
		// Received M. Skill Critical Damage (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getValue(Stat.DEFENCE_MAGIC_CRITICAL_DAMAGE_ADD));
		
		// HP Recovery Potions' effect percentage.
		buffer.writeShort(index++);
		buffer.writeInt((int) (stat.getValue(Stat.ADDITIONAL_POTION_HP_PER, 100) - 100) * 100);
		
		// HP Recovery Potions' Effect (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getValue(Stat.ADDITIONAL_POTION_HP));
		
		// MP Recovery Potions' Effect (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getValue(Stat.ADDITIONAL_POTION_MP_PER, 100) - 100) * 100));
		
		// MP Recovery Potions' Effect (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getValue(Stat.ADDITIONAL_POTION_MP));
		
		// HP Recovery Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// HP Recovery Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.REGENERATE_HP_RATE));
		
		// HP Recovery Rate while standing (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// HP Recovery Rate while standing (num.)
		buffer.writeShort(index++);
		buffer.writeInt(!_player.isMoving() ? stat.getHpRegen() : 0);
		
		// HP Recovery Rate while sitting (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// HP Recovery Rate while sitting (num.)
		buffer.writeShort(index++);
		buffer.writeInt(_player.isSitting() ? stat.getHpRegen() : 0);
		
		// HP Recovery Rate while walking (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// HP Recovery Rate while walking (num.)
		buffer.writeShort(index++);
		buffer.writeInt((_player.isMoving() && !_player.isRunning()) ? stat.getHpRegen() : 0);
		
		// HP Recovery Rate while running (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// HP Recovery Rate while running (num.)
		buffer.writeShort(index++);
		buffer.writeInt(_player.isRunning() ? stat.getHpRegen() : 0);
		
		// MP Recovery Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// MP Recovery Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getAdd(Stat.REGENERATE_MP_RATE));
		
		// MP Recovery Rate while standing (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// MP Recovery Rate while standing (num.)
		buffer.writeShort(index++);
		buffer.writeInt(!_player.isMoving() ? stat.getMpRegen() : 0);
		
		// MP Recovery Rate while sitting (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// MP Recovery Rate while sitting (num.)
		buffer.writeShort(index++);
		buffer.writeInt(_player.isSitting() ? stat.getMpRegen() : 0);
		
		// MP Recovery Rate while walking (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// MP Recovery Rate while walking (num.)
		buffer.writeShort(index++);
		buffer.writeInt((_player.isMoving() && !_player.isRunning()) ? stat.getMpRegen() : 0);
		
		// MP Recovery Rate while running (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// MP Recovery Rate while running (num.)
		buffer.writeShort(index++);
		buffer.writeInt(_player.isRunning() ? stat.getMpRegen() : 0);
		
		// CP Recovery Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// CP Recovery Rate (num.)
		buffer.writeShort(index++);
		buffer.writeInt(stat.getCpRegen());
		
		// CP Recovery Rate while standing (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// CP Recovery Rate while standing (num.)
		buffer.writeShort(index++);
		buffer.writeInt(!_player.isMoving() ? stat.getCpRegen() : 0);
		
		// CP Recovery Rate while sitting (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// CP Recovery Rate while sitting (num.)
		buffer.writeShort(index++);
		buffer.writeInt(_player.isSitting() ? stat.getCpRegen() : 0);
		
		// CP Recovery Rate while walking (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// CP Recovery Rate while walking (num.)
		buffer.writeShort(index++);
		buffer.writeInt((_player.isMoving() && !_player.isRunning()) ? stat.getCpRegen() : 0);
		
		// CP Recovery Rate while running (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// CP Recovery Rate while running (num.)
		buffer.writeShort(index++);
		buffer.writeInt(_player.isRunning() ? stat.getCpRegen() : 0);
		
		// Skill cooldown percentage.
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getReuseTypeValue(0) - 1) * 10000));
		
		// M. Skill Cooldown (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getReuseTypeValue(1) - 1) * 10000));
		
		// Song/ Dance Cooldown (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getReuseTypeValue(3) - 1) * 10000));
		
		// P. Skill MP Consumption Decrease (%).
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getMpConsumeTypeValue(0) * 100 * 100);
		
		// M. Skill MP Consumption Decrease (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) ((stat.getMpConsumeTypeValue(1) - 1) * 10000));
		
		// Song/ Dance MP Consumption Decrease (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) stat.getMpConsumeTypeValue(3) * 100 * 100);
		
		// P. Skill MP Consumption Decrease (num.)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// M. Skill MP Consumption Decrease (num.)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Song/ Dance MP Consumption Decrease (num.)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Buff Cancel Resistance Bonus (%).
		buffer.writeShort(index++);
		buffer.writeInt((int) Math.round((100 - stat.getValue(Stat.RESIST_DISPEL_BUFF, 100)) * 100));
		
		// Debuff/ Anomaly Resistance Bonus (%)
		buffer.writeShort(index++);
		buffer.writeInt((int) Math.round((100 - stat.getValue(Stat.RESIST_ABNORMAL_DEBUFF, 100)) * 100));
		
		// Unequip Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(0);
		
		// Paralysis Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.PARALYZE) - 1) * 10000));
		
		// Shock Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.SHOCK) - 1) * 10000));
		
		// Knockback Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.KNOCKBACK) - 1) * 10000));
		
		// Sleep Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.SLEEP) - 1) * 10000));
		
		// Imprisonment Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.IMPRISON) - 1) * 10000));
		
		// Pull Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.PULL) - 1) * 10000));
		
		// Fear Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.FEAR) - 1) * 10000));
		
		// Silence Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.SILENCE) - 1) * 10000));
		
		// Hold Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.HOLD) - 1) * 10000));
		
		// Suppression Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.SUPPRESSION) - 1) * 10000));
		
		// Infection Atk. Rate (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round((stat.getAttackTrait(TraitType.INFECTION) - 1) * 10000));
		
		// Paralysis Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.PARALYZE) * 10000));
		
		// Shock Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.SHOCK) * 10000));
		
		// Knockback Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.KNOCKBACK) * 10000));
		
		// Sleep Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.SLEEP) * 10000));
		
		// Imprisonment Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.IMPRISON) * 10000));
		
		// Pull Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.PULL) * 10000));
		
		// Fear Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.FEAR) * 10000));
		
		// Silence Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.SILENCE) * 10000));
		
		// Hold Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.HOLD) * 10000));
		
		// Suppresion Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.SUPPRESSION) * 10000));
		
		// Infection Resistance (%)
		buffer.writeShort(index++);
		buffer.writeInt(Math.round(stat.getDefenceTrait(TraitType.INFECTION) * 10000));
	}
}
