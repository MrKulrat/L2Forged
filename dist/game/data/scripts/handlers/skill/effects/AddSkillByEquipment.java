package handlers.skill.effects;

import java.util.ArrayList;
import java.util.List;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Add Skill By Equipment effect implementation.
 * @author Antigravity, Mobius
 */
public class AddSkillByEquipment extends AbstractEffect
{
	private final List<Integer> _itemIds = new ArrayList<>();
	private final int _addedSkillId;
	private final int _addedSkillLevel;
	private final int _minEnchant;
	private final int _maxEnchant;

	public AddSkillByEquipment(StatSet params)
	{
		for (String id : params.getString("itemIds", "").split(","))
		{
			if (!id.trim().isEmpty())
			{
				_itemIds.add(Integer.parseInt(id.trim()));
			}
		}
		_addedSkillId = params.getInt("addedSkillId", 0);
		_addedSkillLevel = params.getInt("addedSkillLevel", 1);
		_minEnchant = params.getInt("minEnchant", 0);
		_maxEnchant = params.getInt("maxEnchant", 99999);
	}

	@Override
	public void pump(Creature effected, Skill skill)
	{
		if (!effected.isPlayer() || _itemIds.isEmpty() || (_addedSkillId == 0))
		{
			return;
		}

		final Player player = effected.asPlayer();
		boolean conditionsMet = false;

		for (Item item : player.getInventory().getPaperdollItems())
		{
			if ((item != null) && _itemIds.contains(item.getId()))
			{
				final int enchant = item.getEnchantLevel();
				if ((enchant >= _minEnchant) && (enchant <= _maxEnchant))
				{
					conditionsMet = true;
					break;
				}
			}
		}

		final int currentLevel = player.getSkillLevel(_addedSkillId);

		if (conditionsMet)
		{
			if (currentLevel != _addedSkillLevel)
			{
				player.addSkill(SkillData.getInstance().getSkill(_addedSkillId, _addedSkillLevel), false);
				ThreadPool.schedule(() -> {
					player.sendSkillList();
					player.getStat().recalculateStats(false);
					player.broadcastUserInfo();
				}, 100);
			}
		}
		else
		{
			if (currentLevel == _addedSkillLevel)
			{
				player.removeSkill(SkillData.getInstance().getSkill(_addedSkillId, _addedSkillLevel), false);
				player.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, _addedSkillId);
				ThreadPool.schedule(() -> {
					player.sendSkillList();
					player.getStat().recalculateStats(false);
					player.broadcastUserInfo();
				}, 100);
			}
		}
	}

	@Override
	public void onExit(Creature effector, Creature effected, Skill skill)
	{
		if (!effected.isPlayer() || (_addedSkillId == 0))
		{
			return;
		}

		final Player player = effected.asPlayer();
		if (player.getSkillLevel(_addedSkillId) == _addedSkillLevel)
		{
			player.removeSkill(SkillData.getInstance().getSkill(_addedSkillId, _addedSkillLevel), false);
			player.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, _addedSkillId);
			ThreadPool.schedule(() -> {
				player.sendSkillList();
				player.getStat().recalculateStats(false);
				player.broadcastUserInfo();
			}, 100);
		}
	}
}
