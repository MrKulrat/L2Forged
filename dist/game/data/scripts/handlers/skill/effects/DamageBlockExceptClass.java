package handlers.skill.effects;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDamageReceived;
import org.l2jmobius.gameserver.mechanics.events.listeners.FunctionEventListener;
import org.l2jmobius.gameserver.mechanics.events.returns.DamageReturn;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * An effect that blocks all incoming damage unless the attacker is a player
 * whose class ID is included in the allowedClasses list.
 * @author Mobius
 */
public class DamageBlockExceptClass extends AbstractEffect
{
	private final Set<Integer> _allowedClasses = new HashSet<>();

	public DamageBlockExceptClass(StatSet params)
	{
		final String classes = params.getString("value", "");
		if (!classes.isEmpty())
		{
			for (String classId : classes.split(";"))
			{
				try
				{
					_allowedClasses.add(Integer.parseInt(classId.trim()));
				}
				catch (NumberFormatException e)
				{
					// Ignore invalid class IDs
				}
			}
		}
	}

	private DamageReturn onDamageReceivedEvent(OnCreatureDamageReceived event)
	{
		final Creature attacker = event.getAttacker();
		if (attacker == null)
		{
			// Block damage if there is no attacker
			return new DamageReturn(true, true, false, 0.0);
		}

		final Player player = attacker.isPlayer() ? attacker.asPlayer() : null;
		if (player != null)
		{
			// Allow damage if the player's class ID is in the allowed list
			if (_allowedClasses.contains(player.getPlayerClass().getId()))
			{
				return null; // Do not intercept damage
			}
		}

		// Block damage from anyone else
		return new DamageReturn(true, true, false, 0.0);
	}

	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		effected.removeListenerIf(EventType.ON_CREATURE_DAMAGE_RECEIVED, listener -> listener.getOwner() == this);
	}

	@Override
	public void onStart(Creature effector, Creature effected, Skill skill, Item item)
	{
		effected.addListener(new FunctionEventListener(effected, EventType.ON_CREATURE_DAMAGE_RECEIVED, (OnCreatureDamageReceived event) -> onDamageReceivedEvent(event), this));
	}
}
