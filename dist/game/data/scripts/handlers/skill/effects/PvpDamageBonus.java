package handlers.skill.effects;

import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

public class PvpDamageBonus extends AbstractStatPercentEffect
{
	public PvpDamageBonus(StatSet params)
	{
		super(params, Stat.PVP_DAMAGE_BONUS);
	}
}
