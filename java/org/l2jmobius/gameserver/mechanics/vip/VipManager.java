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
package org.l2jmobius.gameserver.mechanics.vip;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.function.Consumer;

import org.l2jmobius.gameserver.config.VipSystemConfig;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.data.xml.VipData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.Containers;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLoad;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.variables.AccountVariables;
import org.l2jmobius.gameserver.network.serverpackets.ExBRNewIconCashBtnWnd;
import org.l2jmobius.gameserver.network.serverpackets.vip.ReceiveVipInfo;

/**
 * Manages the VIP system for players within the game server.<br>
 * This class handles VIP status, benefits, and data synchronization for {@code Player} entities.
 * @author marciox25
 */
public class VipManager
{
	private static final byte VIP_MAX_TIER = (byte) VipSystemConfig.VIP_SYSTEM_MAX_TIER;
	
	private final ConsumerEventListener _vipLoginListener = new ConsumerEventListener(null, EventType.ON_PLAYER_LOGIN, (Consumer<OnPlayerLogin>) this::onVipLogin, this);
	
	/**
	 * Initializes the {@code VipManager} instance.<br>
	 * This constructor checks if the VIP system is enabled in the configuration.<br>
	 * It registers a listener for the {@code ON_PLAYER_LOAD} event to handle player data loading.
	 */
	protected VipManager()
	{
		if (!VipSystemConfig.VIP_SYSTEM_ENABLED)
		{
			return;
		}
		
		Containers.Global().addListener(new ConsumerEventListener(Containers.Global(), EventType.ON_PLAYER_LOAD, (Consumer<OnPlayerLoad>) this::onPlayerLoaded, this));
	}
	
	/**
	 * Handles the logic when a player is loaded into the game.<br>
	 * It sets the {@code vipTier} for the {@code Player}.<br>
	 * If the tier is greater than {@code 0}, it manages the tier and adds a login listener.<br>
	 * Otherwise, it sends default VIP information packets to the player.
	 * @param event The {@code OnPlayerLoad} event containing the {@code Player} data.
	 */
	private void onPlayerLoaded(OnPlayerLoad event)
	{
		final Player player = event.getPlayer();
		player.setVipTier(getVipTier(player));
		if (player.getVipTier() > 0)
		{
			manageTier(player);
			player.addListener(_vipLoginListener);
		}
		else
		{
			player.sendPacket(new ReceiveVipInfo(player));
			player.sendPacket(new ExBRNewIconCashBtnWnd((byte) 0));
		}
	}
	
	/**
	 * Checks if a {@code Player} is eligible to receive a VIP gift.<br>
	 * This method verifies that the VIP system is enabled and the player has an active tier.<br>
	 * It also ensures the player has not already purchased the item.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the player can receive the gift, {@code false} otherwise.
	 */
	private boolean canReceiveGift(Player player)
	{
		if (!VipSystemConfig.VIP_SYSTEM_ENABLED)
		{
			return false;
		}
		
		if (player.getVipTier() <= 0)
		{
			return false;
		}
		
		return player.getAccountVariables().getLong(AccountVariables.VIP_ITEM_BOUGHT, 0) <= 0;
	}
	
	/**
	 * Handles the logic when a player logs into the game.<br>
	 * It checks if the player is eligible to receive a gift.<br>
	 * The method sends the appropriate UI packet and removes the login listener.<br>
	 * Finally, it sends the current VIP information to the player.
	 * @param event The {@code OnPlayerLogin} event containing the player data.
	 */
	private void onVipLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		if (canReceiveGift(player))
		{
			player.sendPacket(new ExBRNewIconCashBtnWnd((byte) 1));
		}
		else
		{
			player.sendPacket(new ExBRNewIconCashBtnWnd((byte) 0));
		}
		
		player.removeListener(_vipLoginListener);
		player.sendPacket(new ReceiveVipInfo(player));
	}
	
	/**
	 * Updates the VIP status and skills for a specific player.<br>
	 * This method checks if the VIP tier is active and sends the relevant packet.<br>
	 * It removes old skills from the previous tier and adds new skills for the current tier.
	 * @param player The {@code Player} whose VIP status needs to be updated.
	 */
	public void manageTier(Player player)
	{
		if (!checkVipTierExpiration(player))
		{
			player.sendPacket(new ReceiveVipInfo(player));
		}
		
		final byte vipTier = player.getVipTier();
		if (vipTier > 1)
		{
			final int oldSkillId = VipData.getInstance().getSkillId((byte) (vipTier - 1));
			if (oldSkillId > 0)
			{
				final Skill oldSkill = SkillData.getInstance().getSkill(oldSkillId, 1);
				if (oldSkill != null)
				{
					player.removeSkill(oldSkill);
				}
			}
		}
		
		final int skillId = VipData.getInstance().getSkillId(vipTier);
		if (skillId > 0)
		{
			final Skill skill = SkillData.getInstance().getSkill(skillId, 1);
			if (skill != null)
			{
				player.addSkill(skill);
			}
		}
	}
	
	/**
	 * Retrieves the current VIP tier of a specific player.<br>
	 * This method fetches the {@code VipInfo} for the provided {@code Player}.
	 * @param player The {@code Player} object to check.
	 * @return The current VIP tier as a {@code byte}.
	 */
	public byte getVipTier(Player player)
	{
		return getVipInfo(player).getTier();
	}
	
	/**
	 * Calculates the {@code byte} tier based on a given number of points.<br>
	 * This method ensures the result does not exceed the maximum allowed tier.
	 * @param points The total amount of points to evaluate.
	 * @return The calculated VIP tier as a {@code byte}.
	 */
	public byte getVipTier(long points)
	{
		byte temp = getVipInfo(points).getTier();
		if (temp > VIP_MAX_TIER)
		{
			temp = VIP_MAX_TIER;
		}
		
		return temp;
	}
	
	/**
	 * Retrieves the {@code VipInfo} for a specific {@code Player}.<br>
	 * This method fetches information based on the player's current points.
	 * @param player The {@code Player} whose VIP information is being requested.
	 * @return The {@code VipInfo} object associated with the player.
	 */
	private VipInfo getVipInfo(Player player)
	{
		return getVipInfo(player.getVipPoints());
	}
	
	/**
	 * Retrieves the {@code VipInfo} corresponding to a specific point value.<br>
	 * It finds the highest tier that the provided points can afford.<br>
	 * If the points exceed all requirements, it returns the maximum tier.
	 * @param points The total number of points used to determine the VIP tier.
	 * @return The {@code VipInfo} object for the calculated tier.
	 */
	private VipInfo getVipInfo(long points)
	{
		for (byte i = 0; i < VipData.getInstance().getVipTiers().size(); i++)
		{
			if (points < VipData.getInstance().getVipTiers().get(i).getPointsRequired())
			{
				byte temp = (byte) (i - 1);
				if (temp > VIP_MAX_TIER)
				{
					temp = VIP_MAX_TIER;
				}
				
				return VipData.getInstance().getVipTiers().get(temp);
			}
		}
		
		return VipData.getInstance().getVipTiers().get(VIP_MAX_TIER);
	}
	
	/**
	 * Retrieves the number of points lost when a player reaches a specific VIP level.<br>
	 * This value is fetched from the {@code VipData} configuration.
	 * @param vipTier The tier level to check.
	 * @return The amount of depreciated points for the given tier, or 0 if the tier does not exist.
	 */
	public long getPointsDepreciatedOnLevel(byte vipTier)
	{
		final VipInfo tier = VipData.getInstance().getVipTiers().get(vipTier);
		if (tier == null)
		{
			return 0;
		}
		
		return tier.getPointsDepreciated();
	}
	
	/**
	 * Calculates the points required to reach a specific VIP level.<br>
	 * It retrieves data from {@code VipData}.<br>
	 * Returns 0 if the tier is invalid.
	 * @param vipTier The tier level to check.
	 * @return The number of points needed for that tier.
	 */
	public long getPointsToLevel(byte vipTier)
	{
		final VipInfo tier = VipData.getInstance().getVipTiers().get(vipTier);
		if (tier == null)
		{
			return 0;
		}
		
		return tier.getPointsRequired();
	}
	
	/**
	 * Checks if the {@code Player} VIP tier has expired.<br>
	 * If it is expired, it updates the player's points and sets a new expiration date.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the VIP tier was expired and updated, {@code false} otherwise.
	 */
	public boolean checkVipTierExpiration(Player player)
	{
		final Instant now = Instant.now();
		if (now.isAfter(Instant.ofEpochMilli(player.getVipTierExpiration())))
		{
			player.updateVipPoints(-getPointsDepreciatedOnLevel(player.getVipTier()));
			player.setVipTierExpiration(Instant.now().plus(30, ChronoUnit.DAYS).toEpochMilli());
			return true;
		}
		
		return false;
	}
	
	/**
	 * Retrieves the singleton instance of the {@code VipManager}.<br>
	 * Use this method to access the global manager for VIP system operations.
	 * @return The active {@code VipManager} instance.
	 */
	public static VipManager getInstance()
	{
		return Singleton.INSTANCE;
	}
	
	private static class Singleton
	{
		protected static final VipManager INSTANCE = new VipManager();
	}
}
