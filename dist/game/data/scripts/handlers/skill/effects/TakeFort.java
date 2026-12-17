/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package handlers.skill.effects;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.entity.itemcontainer.Mail;
import org.l2jmobius.gameserver.managers.FortManager;
import org.l2jmobius.gameserver.managers.FortSiegeManager;
import org.l2jmobius.gameserver.managers.MailManager;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.siege.Fort;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.enums.MailType;
import org.l2jmobius.gameserver.network.holders.MailMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class handles the logic for the {@code TakeFort} skill effect.<br>
 * It manages how a creature interacts with or captures a {@code Fort}.
 * @author Adry_85
 */
public class TakeFort extends AbstractEffect
{
	/**
	 * This constructor initializes a new {@code TakeFort} effect.<br>
	 * It uses the provided {@code StatSet} to configure the effect properties.
	 * @param params The {@code StatSet} containing the configuration values for this effect.
	 */
	public TakeFort(StatSet params)
	{
	}
	
	/**
	 * Checks if the effect happens immediately.<br>
	 * This method always returns {@code true}.
	 * @return {@code true} if the effect is instant.
	 */
	@Override
	public boolean isInstant()
	{
		return true;
	}
	
	/**
	 * Executes the instant effect of a skill.<br>
	 * This method checks if the {@code effector} is a player.<br>
	 * It ends the siege for the clan of the player if they are in a {@code Fort}.
	 * @param effector The creature performing the action.
	 * @param effected The creature receiving the effect.
	 * @param skill The skill being used.
	 * @param item The item involved in the skill.
	 */
	@Override
	public void instant(Creature effector, Creature effected, Skill skill, Item item)
	{
		if (!effector.isPlayer())
		{
			return;
		}
		
		final Fort fort = FortManager.getInstance().getFort(effector);
		if ((fort != null) && (fort.getResidenceId() == FortManager.ORC_FORTRESS))
		{
			if (fort.getSiege().isInProgress())
			{
				fort.endOfSiege(effector.getClan());
				if (effector.isPlayer())
				{
					final Player player = effector.asPlayer();
					FortSiegeManager.getInstance().dropCombatFlag(player, FortManager.ORC_FORTRESS);
					
					final MailMessage mail = new MailMessage(player.getObjectId(), "Orc Fortress", "", MailType.NPC);
					final Mail attachment = mail.createAttachments();
					attachment.addItem(ItemProcessType.REWARD, Inventory.ADENA_ID, 30_000_000, player, player);
					MailManager.getInstance().sendMessage(mail);
				}
			}
		}
	}
}
