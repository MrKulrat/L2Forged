/*
 * This file is part of L2J Mobius. The L2J Mobius project is distributed with
 * GNU Affero General Public License v3. You can find the license in the downloaded
 * source code composition. If you did not receive a copy of the license and are not
 * allowed to use this file, you are asked to contact the author to get a copy of the
 * license as well as a proper setup of the project.
 */

package handlers.skill.effects;

import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

public class ArmorBasePhysicalDefence extends AbstractStatPercentEffect {
    public ArmorBasePhysicalDefence(StatSet params) {
        super(params, Stat.ARMOR_BASE_PHYSICAL_DEFENCE);
    }
}
