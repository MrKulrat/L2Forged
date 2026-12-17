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
package handlers.dailymissions;

import java.util.function.Consumer;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.DailyMissionStatus;
import org.l2jmobius.gameserver.entity.actor.enums.player.ElementalSpiritType;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionDataHolder;
import org.l2jmobius.gameserver.entity.actor.holders.player.DailyMissionPlayerEntry;
import org.l2jmobius.gameserver.entity.actor.holders.player.ElementalSpirit;
import org.l2jmobius.gameserver.handler.AbstractDailyMissionHandler;
import org.l2jmobius.gameserver.mechanics.events.Containers;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnElementalSpiritUpgrade;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnElementalSpiritLearn;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;

/**
 * Handles the logic for daily missions related to {@code ElementalSpirit} progression.<br>
 * It processes events such as learning new skills or upgrading spirits to update mission progress.
 * @author JoeAlisson
 */
public class SpiritDailyMissionHandler extends AbstractDailyMissionHandler
{
	private final int _amount;
	private final ElementalSpiritType _type;
	
	/**
	 * Initializes a new instance of the {@code SpiritDailyMissionHandler}.<br>
	 * This constructor sets up the required spirit type and completion amount.
	 * @param holder The {@code DailyMissionDataHolder} containing the mission configuration.
	 */
	public SpiritDailyMissionHandler(DailyMissionDataHolder holder)
	{
		super(holder);
		_type = getHolder().getParams().getEnum("element", ElementalSpiritType.class, ElementalSpiritType.NONE);
		_amount = holder.getRequiredCompletions();
	}
	
	/**
	 * Initializes the mission listeners based on the mission kind.<br>
	 * It registers specific event listeners for evolving or learning spirits.
	 */
	@Override
	public void init()
	{
		final MissionKind kind = getHolder().getParams().getEnum("kind", MissionKind.class, null);
		if (MissionKind.EVOLVE == kind)
		{
			Containers.Players().addListener(new ConsumerEventListener(this, EventType.ON_ELEMENTAL_SPIRIT_UPGRADE, (Consumer<OnElementalSpiritUpgrade>) this::onElementalSpiritUpgrade, this));
		}
		else if (MissionKind.LEARN == kind)
		{
			Containers.Players().addListener(new ConsumerEventListener(this, EventType.ON_ELEMENTAL_SPIRIT_LEARN, (Consumer<OnElementalSpiritLearn>) this::onElementalSpiritLearn, this));
		}
	}
	
	/**
	 * Checks if the daily mission is available for a specific player.<br>
	 * It verifies that the player has an entry and the status is {@code AVAILABLE}.
	 * @param player The {@code Player} to check.
	 * @return {@code true} if the mission is available, {@code false} otherwise.
	 */
	@Override
	public boolean isAvailable(Player player)
	{
		final DailyMissionPlayerEntry entry = getPlayerEntry(player.getObjectId(), false);
		return (entry != null) && (entry.getStatus() == DailyMissionStatus.AVAILABLE);
	}
	
	/**
	 * Handles the logic when a player learns an {@code ElementalSpirit}.<br>
	 * This method updates the mission progress to 1.<br>
	 * It also sets the mission status back to {@code AVAILABLE}.
	 * @param event The {@code OnElementalSpiritLearn} event containing the player data.
	 */
	private void onElementalSpiritLearn(OnElementalSpiritLearn event)
	{
		final DailyMissionPlayerEntry missionData = getPlayerEntry(event.getPlayer().getObjectId(), true);
		missionData.setProgress(1);
		missionData.setStatus(DailyMissionStatus.AVAILABLE);
		storePlayerEntry(missionData);
	}
	
	/**
	 * Handles the logic when a player upgrades an elemental spirit.<br>
	 * This method checks if the upgraded spirit matches the required {@code ElementalSpiritType}.<br>
	 * It updates the mission progress based on the new spirit stage.<br>
	 * If the progress meets the required amount, it sets the mission status to {@code DailyMissionStatus.AVAILABLE}.
	 * @param event The {@code OnElementalSpiritUpgrade} event containing the player and spirit data.
	 */
	private void onElementalSpiritUpgrade(OnElementalSpiritUpgrade event)
	{
		final ElementalSpirit spirit = event.getSpirit();
		if (ElementalSpiritType.of(spirit.getType()) != _type)
		{
			return;
		}
		
		final DailyMissionPlayerEntry missionData = getPlayerEntry(event.getPlayer().getObjectId(), true);
		missionData.setProgress(spirit.getStage());
		if (missionData.getProgress() >= _amount)
		{
			missionData.setStatus(DailyMissionStatus.AVAILABLE);
		}
		
		storePlayerEntry(missionData);
	}
	
	private enum MissionKind
	{
		LEARN,
		EVOLVE
	}
}
