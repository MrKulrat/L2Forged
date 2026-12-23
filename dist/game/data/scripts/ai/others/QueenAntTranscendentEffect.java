package ai.others;

import org.l2jmobius.gameserver.config.AdenLaboratoryConfig;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.itemcontainer.Inventory;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerItemEquip;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerItemUnequip;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

public class QueenAntTranscendentEffect extends Script {
    private static final byte QUEEN_ANT_BOSS_ID = 1;
    private static final int SPECIAL_SKILL_ID = 85727;
    private static final int[] QUEEN_ANT_RING_IDS = { 6660, 95327 };

    public QueenAntTranscendentEffect() {
        for (int itemId : QUEEN_ANT_RING_IDS) {
            ItemTemplate template = ItemData.getInstance().getTemplate(itemId);
            if (template != null) {
                template.addListener(new ConsumerEventListener(template, EventType.ON_PLAYER_ITEM_EQUIP, (OnPlayerItemEquip event) -> updateEffect(event.getPlayer()), this));
                template.addListener(new ConsumerEventListener(template, EventType.ON_PLAYER_ITEM_UNEQUIP, (OnPlayerItemUnequip event) -> updateEffect(event.getPlayer()), this));
            }
        }
    }

    @RegisterEvent(EventType.ON_PLAYER_LOGIN)
    @RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
    public void onPlayerLogin(OnPlayerLogin event) {
        updateEffect(event.getPlayer());
    }

    public static void updateEffect(Player player) {
        if (player == null || !AdenLaboratoryConfig.ADENLAB_ENABLED) {
            return;
        }

        int transcendLevel = player.getAdenLabProgress().getTranscendLevel(QUEEN_ANT_BOSS_ID);
        int maxEnchant = getHighestEquippedQueenAntRingEnchant(player);

        if (transcendLevel < 2 || maxEnchant < 0) {
            if (player.getKnownSkill(SPECIAL_SKILL_ID) != null) {
                player.removeSkill(SPECIAL_SKILL_ID, false);
                player.sendSkillList();
                player.getStat().recalculateStats(true);
            }
            return;
        }

        int clampedEnchant = Math.min(maxEnchant, 6);
        int skillLevel = (clampedEnchant * 2) + (transcendLevel == 2 ? 1 : 2);

        Skill skill = player.getKnownSkill(SPECIAL_SKILL_ID);
        if (skill == null || skill.getLevel() != skillLevel) {
            skill = SkillData.getInstance().getSkill(SPECIAL_SKILL_ID, skillLevel);
            if (skill != null) {
                player.addSkill(skill, false);
                player.sendSkillList();
                player.getStat().recalculateStats(true);
            }
        }
    }

    private static int getHighestEquippedQueenAntRingEnchant(Player player) {
        int maxEnchant = -1;
        for (int slot : new int[]{Inventory.PAPERDOLL_RFINGER, Inventory.PAPERDOLL_LFINGER}) {
            Item item = player.getInventory().getPaperdollItem(slot);
            if (item != null && isQueenAntRing(item.getId())) {
                int enchant = item.getEnchantLevel();
                if (enchant > maxEnchant) {
                    maxEnchant = enchant;
                }
            }
        }
        return maxEnchant;
    }

    private static boolean isQueenAntRing(int itemId) {
        for (int ringId : QUEEN_ANT_RING_IDS) {
            if (itemId == ringId) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) {
        new QueenAntTranscendentEffect();
    }
}