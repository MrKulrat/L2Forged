package handlers.skill.effects;

import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

public class PvpDamageDecrease extends AbstractStatPercentEffect
{
	public PvpDamageDecrease(StatSet params)
	{
		super(params, Stat.PVP_DAMAGE_DECREASE);
	}
}
