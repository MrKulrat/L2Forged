package handlers.skill.effects;

import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

public class PveDamageBonus extends AbstractStatPercentEffect
{
	public PveDamageBonus(StatSet params)
	{
		super(params, Stat.PVE_DAMAGE_BONUS);
	}
}
