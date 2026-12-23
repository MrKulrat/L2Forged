package ai.others;

import java.util.List;
import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.enums.ItemSkillType;
import org.l2jmobius.gameserver.entity.item.holders.ItemSkillHolder;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.EffectScope;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.serverpackets.ExUserInfoCubic;

/**
 * Ensures equipped Agathions are rendered after login without unequipping/re-equipping
 * items during EnterWorld (zero DB writes, zero stat recalculations, zero skill list resends).
 *
 * Inventory restore already populates _agathionIds via ON_EQUIP skills, but EnterWorld
 * never sends ExUserInfoCubic afterwards, so the client does not display them until a
 * manual re-equip.
 */
public class AgathionLoginSummon extends Script {

    private static final long LOGIN_DELAY_MS = 2000;

    public AgathionLoginSummon() {
    }

    @RegisterEvent(EventType.ON_PLAYER_LOGIN)
    @RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
    public void onPlayerLogin(OnPlayerLogin event) {
        final Player player = event.getPlayer();
        if (player == null) {
            return;
        }
        // Delay until EnterWorld completes so the client does not drop ExUserInfoCubic.
        ThreadPool.schedule(() -> restoreAgathions(player), LOGIN_DELAY_MS);
    }

    public static void restoreAgathions(Player player) {
        if ((player == null) || !player.isOnline()) {
            return;
        }

        boolean hasAgathion = false;
        for (int slot = Inventory.PAPERDOLL_AGATHION1; slot <= Inventory.PAPERDOLL_AGATHION5; slot++) {
            final int index = slot - Inventory.PAPERDOLL_AGATHION1;
            if (player.getAgathionId(index) > 0) {
                hasAgathion = true;
                continue;
            }

            final Item item = player.getInventory().getPaperdollItem(slot);
            if ((item == null) || !item.getTemplate().hasSkills()) {
                continue;
            }

            final List<ItemSkillHolder> onEquipSkills = item.getTemplate().getSkills(ItemSkillType.ON_EQUIP);
            if ((onEquipSkills == null) || onEquipSkills.isEmpty()) {
                continue;
            }

            for (ItemSkillHolder holder : onEquipSkills) {
                final Skill skill = holder.getSkill();
                if (skill == null) {
                    continue;
                }

                final List<AbstractEffect> effects = skill.getEffects(EffectScope.GENERAL);
                if (effects == null) {
                    continue;
                }

                for (AbstractEffect effect : effects) {
                    if ("SummonAgathion".equals(effect.getClass().getSimpleName())) {
                        skill.activateSkill(player, player, item);
                        hasAgathion = true;
                        break;
                    }
                }
            }
        }

        if (hasAgathion) {
            player.sendPacket(new ExUserInfoCubic(player));
            player.broadcastCharInfo();
        }
    }

    public static void main(String[] args) {
        new AgathionLoginSummon();
    }
}
