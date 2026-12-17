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
package instances.ValakasTemple.ValakasHermit;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.spawns.NpcSpawnTemplate;
import org.l2jmobius.gameserver.mechanics.script.Script;

import instances.ValakasTemple.ValakasTemple;

/**
 * This class handles the script logic for the {@code ValakasHermit} NPC.<br>
 * It defines the interactions and behaviors for this specific entity within the {@code ValakasTemple} instance.
 * @author Index
 */
public class ValakasHermit extends Script
{
	private static final int HERMIT_NPC_ID = 34337;
	
	/**
	 * Private constructor for the {@code ValakasHermit} class.<br>
	 * It initializes the required NPC IDs for spawning and dialogue.
	 */
	private ValakasHermit()
	{
		addFirstTalkId(HERMIT_NPC_ID);
		addSpawnId(HERMIT_NPC_ID);
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It checks if the NPC is inside the correct instance world.<br>
	 * It assigns a unique group ID to the NPC based on its spawn template.
	 * @param npc The {@code Npc} object that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world == null) || (world.getTemplateId() != ValakasTemple.VALAKAS_TEMPLE_INSTANCE_ID))
		{
			return;
		}
		
		final NpcSpawnTemplate spawn = npc.getSpawn().getNpcSpawnTemplate();
		final String group = spawn.getGroup().getName();
		final int groupId = Integer.parseInt(group.replace("hermit_", ""));
		npc.setScriptValue(groupId);
	}
	
	/**
	 * Handles the dialogue for a {@code Player} talking to an {@code Npc} for the first time.<br>
	 * This method checks if the interaction occurs within the correct instance world.<br>
	 * It returns the specific HTML file path for the hermit's response.
	 * @param npc The {@code Npc} entity being interacted with.
	 * @param player The {@code Player} entity initiating the conversation.
	 * @return A {@code String} representing the path to the dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance world = npc.getInstanceWorld();
		if ((world == null) || (world.getTemplateId() != ValakasTemple.VALAKAS_TEMPLE_INSTANCE_ID))
		{
			return super.onFirstTalk(npc, player);
		}
		
		return HERMIT_NPC_ID + "-0" + npc.getScriptValue() + ".htm";
	}
	
	/**
	 * This is the entry point for the {@code ValakasHermit} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new ValakasHermit();
	}
}
