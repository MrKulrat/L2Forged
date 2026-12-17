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

import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Handles the application of a bonus drop rate effect specifically for {@code LCoin} items.<br>
 * This class modifies the loot drop probability based on percentage values.
 * @author Mobius
 */
public class BonusDropRateLCoin extends AbstractStatPercentEffect
{
	/**
	 * Creates a new {@code BonusDropRateLCoin} effect.<br>
	 * This constructor initializes the effect using the provided statistics.<br>
	 * It applies the bonus to the {@code Stat.BONUS_DROP_RATE_LCOIN} stat.
	 * @param params The set of statistics used to configure this effect.
	 */
	public BonusDropRateLCoin(StatSet params)
	{
		super(params, Stat.BONUS_DROP_RATE_LCOIN);
	}
}
