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
package org.l2jmobius.gameserver.network.serverpackets;

import java.util.Collection;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.holders.player.Shortcut;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.options.AugmentationInstance;
import org.l2jmobius.gameserver.network.GameClient;
import org.l2jmobius.gameserver.network.ServerPackets;

/**
 * This packet initializes the shortcut data for a {@code Player}.<br>
 * It sends the list of available {@code Shortcut} objects to the client.<br>
 * Use this to synchronize the player's shortcuts upon login or state change.
 * @author Mobius
 */
public class ShortcutInit extends ServerPacket
{
	private final Player _player;
	private final Collection<Shortcut> _shortcuts;
	
	/**
	 * Initializes the shortcut data for a specific player.<br>
	 * This constructor retrieves all shortcuts belonging to the {@code Player}.
	 * @param player The {@code Player} instance whose shortcuts need to be initialized.
	 */
	public ShortcutInit(Player player)
	{
		_player = player;
		_shortcuts = player.getAllShortcuts();
		player.restoreAutoShortcutVisual();
	}
	
	@Override
	public void writeImpl(GameClient client, WriteBuffer buffer)
	{
		ServerPackets.INIT_SHORTCUT.writeId(this, buffer);
		buffer.writeInt(_shortcuts.size());
		for (Shortcut sc : _shortcuts)
		{
			buffer.writeInt(sc.getType().ordinal());
			buffer.writeInt(sc.getSlot() + (sc.getPage() * 12));
			buffer.writeByte(sc.isAutoUse()); // 228
			final int scId = sc.getId();
			switch (sc.getType())
			{
				case ITEM:
				{
					buffer.writeInt(scId);
					buffer.writeInt(1); // Enabled or not.
					buffer.writeInt(sc.getSharedReuseGroup());
					buffer.writeInt(0);
					buffer.writeInt(0);
					
					final Item item = _player.getInventory().getItemByObjectId(scId);
					if (item != null)
					{
						final AugmentationInstance augment = item.getAugmentation();
						if (augment != null)
						{
							buffer.writeInt(augment.getOption1Id());
							buffer.writeInt(augment.getOption2Id());
							buffer.writeInt(augment.getOption3Id());
						}
						else
						{
							buffer.writeInt(0);
							buffer.writeInt(0);
							buffer.writeInt(0);
						}
						
						buffer.writeInt(item.getVisualId());
					}
					else
					{
						buffer.writeInt(0);
						buffer.writeInt(0);
						buffer.writeInt(0);
						buffer.writeInt(0);
					}
					break;
				}
				case SKILL:
				{
					buffer.writeInt(scId);
					buffer.writeShort(sc.getLevel());
					buffer.writeShort(sc.getSubLevel());
					buffer.writeInt(sc.getSharedReuseGroup());
					buffer.writeByte(0); // C5.
					buffer.writeInt(1); // C6.
					break;
				}
				case ACTION:
				case MACRO:
				case RECIPE:
				case BOOKMARK:
				{
					buffer.writeInt(scId);
					buffer.writeInt(1); // C6.
					break;
				}
			}
		}
	}
}
