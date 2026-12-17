package handlers.skill.effects;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.effects.AbstractEffect;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Deactivate On Distance effect implementation.
 * Periodically checks the distance between the effector and the effected creature.
 * If the distance exceeds the skill's affect range, the skill effects are removed.
 * @author Antigravity, Mobius
 */
public class DeactivateOnDistance extends AbstractEffect
{
	public DeactivateOnDistance(StatSet params)
	{
		setTicks(params.getInt("ticks", 2));
	}
	
	@Override
	public boolean onActionTime(Creature effector, Creature effected, Skill skill, Item item)
	{
		if ((effector == null) || (effected == null) || (skill == null))
		{
			return false;
		}
		
		// If the distance between the caster and the target is greater than the skill range, remove the buff.
		if (effector.calculateDistance3D(effected) > skill.getAffectRange())
		{
			effected.getEffectList().stopSkillEffects(SkillFinishType.REMOVED, skill);
			return false;
		}
		
		return true;
	}
}
