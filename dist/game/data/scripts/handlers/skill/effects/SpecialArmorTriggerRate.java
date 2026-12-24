package handlers.skill.effects;

import java.util.Set;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.mechanics.stats.Stat;
import org.l2jmobius.gameserver.util.StatSet;

public class SpecialArmorTriggerRate extends AbstractStatPercentEffect {
    private static final Set<Integer> SPECIAL_ARMOR_SKILL_IDS = Set.of(50272, 50308, 50309, 50336, 50337, 50338, 50349, 50350, 50351, 50360, 50361, 50362, 50383, 50387, 50431, 50481, 50482, 50489, 50496, 50544, 50548, 50552, 50693, 50838, 51491, 51493, 51494, 51496, 51498, 51500);

    public SpecialArmorTriggerRate(StatSet params) {
        super(params, Stat.SPECIAL_ARMOR_TRIGGER_RATE);
    }

    public static double adjustChance(Creature owner, int baseChance, int skillId) {
        if (owner == null || !SPECIAL_ARMOR_SKILL_IDS.contains(skillId)) {
            return baseChance;
        }
        final double mul = owner.getStat().getMul(Stat.SPECIAL_ARMOR_TRIGGER_RATE);
        return (mul == 1d) ? baseChance : Math.max(0d, baseChance * mul);
    }
}