package handlers.skill.effects;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.StatModifierType;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Adds a percentage of one {@code Stat} (e.g. {@code MAX_HP}) to another {@code Stat} (e.g. {@code PHYSICAL_DEFENCE}).
 */
public class StatPercentByStat extends AbstractEffect
{
	private final Stat _stat;
	private final Stat _addStat;
	private final double _amount;
	
	public StatPercentByStat(StatSet params)
	{
		_stat = params.getEnum("stat", Stat.class);
		_addStat = params.getEnum("addStat", Stat.class);
		_amount = params.getDouble("amount", 0);
		
		if (_stat == _addStat)
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " cannot use the same stat for stat and addStat.");
		}
		
		if (params.getEnum("mode", StatModifierType.class, StatModifierType.DIFF) != StatModifierType.DIFF)
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " can only use DIFF mode.");
		}
		
		if (params.contains("power"))
		{
			throw new IllegalArgumentException(getClass().getSimpleName() + " should use amount instead of power.");
		}
	}
	
	@Override
	public boolean delayPump()
	{
		return true;
	}
	
	@Override
	public void pump(Creature effected, Skill skill)
	{
		final double sourceValue = effected.getStat().getValue(_stat);
		if (sourceValue > 0)
		{
			effected.getStat().mergeAdd(_addStat, sourceValue * (_amount / 100.0));
		}
	}
}