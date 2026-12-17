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
package handlers.skill.effects;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.stat.CreatureStat;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.network.serverpackets.magiclamp.ExMagicLampInfo;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the experience rate modification effect for the {@code MagicLamp} skill.<br>
 * It applies a percentage change to the player's experience gain based on active effects.
 * @author Mobius, Serenitty
 */
public class MagicLampExpRate extends AbstractStatPercentEffect
{
	/**
	 * Creates a new {@code MagicLampExpRate} effect.<br>
	 * This constructor initializes the effect using the provided statistics.
	 * @param params The {@code StatSet} containing the configuration values.
	 */
	public MagicLampExpRate(StatSet params)
	{
		super(params, Stat.MAGIC_LAMP_EXP_RATE);
	}
	
	/**
	 * Applies the experience rate bonus to a {@code Creature}.<br>
	 * It also updates additional lamp stats if a {@code Skill} is provided.<br>
	 * The method sends an update packet to the player if applicable.
	 * @param effected The {@code Creature} receiving the effect.
	 * @param skill The {@code Skill} used to trigger this effect, or {@code null}.
	 */
	@Override
	public void pump(Creature effected, Skill skill)
	{
		effected.getStat().mergeAdd(Stat.MAGIC_LAMP_EXP_RATE, _amount);
		if (skill != null)
		{
			final CreatureStat stat = effected.getStat();
			stat.mergeAdd(Stat.LAMP_BONUS_EXP, _amount);
			stat.mergeAdd(Stat.LAMP_BONUS_BUFFS_COUNT, 1d);
		}
		
		final Player player = effected.asPlayer();
		if (player == null)
		{
			return;
		}
		
		player.sendPacket(new ExMagicLampInfo(player));
	}
}
