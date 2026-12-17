package handlers.skill.effects;

import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

public class PveDamageDecrease extends AbstractStatPercentEffect
{
	public PveDamageDecrease(StatSet params)
	{
		super(params, Stat.PVE_DAMAGE_DECREASE);
	}
}
