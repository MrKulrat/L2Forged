package handlers.skill.effects;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.StatModifierType;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Reduces or increases received enemy skill power (physical and magical) in PvP and PvE
 * using {@code Stat.PHYSICAL_SKILL_DAMAGE_TAKEN} and {@code Stat.MAGICAL_SKILL_DAMAGE_TAKEN}.
 */
public class EnemySkillPower extends AbstractEffect
{
	private final double _amount;
	
	public EnemySkillPower(StatSet params)
	{
		_amount = params.getDouble("amount", 0);
		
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
		effected.getStat().mergeMul(Stat.PHYSICAL_SKILL_DAMAGE_TAKEN, mul);
		effected.getStat().mergeMul(Stat.MAGICAL_SKILL_DAMAGE_TAKEN, mul);
	}
}