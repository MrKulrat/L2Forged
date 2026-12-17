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
package org.l2jmobius.gameserver.network.serverpackets.pet;

import java.util.Collection;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.instance.Pet;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;
import org.l2jmobius.gameserver.network.serverpackets.ServerPacket;

/**
 * This packet sends a list of skills to the client for a specific {@code Pet}.<br>
 * It is used to update the UI with available pet abilities.
 * @author Berezkin Nikolay
 */
public class ExPetSkillList extends ServerPacket
{
	private final boolean _onEnter;
	private final Pet _pet;
	private final Collection<Skill> _skills;
	
	/**
	 * Creates a new {@code ExPetSkillList} packet.<br>
	 * This packet contains the skills of a specific {@code Pet}.<br>
	 * It is used to sync skill information with the client.
	 * @param onEnter Determines if the action occurs upon entering an area.
	 * @param pet The {@code Pet} object whose skills will be included in the list.
	 */
	public ExPetSkillList(boolean onEnter, Pet pet)
	{
		_onEnter = onEnter;
		_pet = pet;
		_skills = pet.getAllSkills();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.EX_PET_SKILL_LIST.writeId(this, buffer);
		buffer.writeByte(_onEnter);
		buffer.writeInt(_skills.size());
		for (Skill sk : _skills)
		{
			final int skillId = _pet.getReplacementSkill(sk.getDisplayId());
			buffer.writeInt(skillId);
			buffer.writeInt(sk.getDisplayLevel());
			buffer.writeInt(sk.getReuseDelayGroup());
			buffer.writeByte(0);
			buffer.writeByte(0);
		}
	}
}
