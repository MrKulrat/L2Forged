package handlers.skill.effects;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.StatModifierType;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Universal Damage Bonus (PvP & PvE).
 * Normalizes "Damage +X%" effects across physical, magical, regular attacks and skills.
 * 
 * @author Essence - Crow
 */
public class DamageBonus extends AbstractEffect
{
	private final double _amount;
	
	public DamageBonus(StatSet params)
	{
		_amount = params.getDouble("amount", 1);
		
		if (params.getEnum("mode", StatModifierType.class, StatModifierType.PER) != StatModifierType.PER)
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " can only use PER mode.");
		}
		
		if (params.contains("power"))
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " should use amount instead of power.");
		}
	}
	
	@Override
	public void pump(Creature effected, Skill skill)
	{
		final double mul = (_amount / 100.0) + 1.0;
		effected.getStat().mergeMul(Stat.PVP_DAMAGE_BONUS, mul);
		effected.getStat().mergeMul(Stat.PVE_DAMAGE_BONUS, mul);
	}
}
