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
package org.l2jmobius.gameserver.data.enums;

import java.util.Locale;

/**
 * Categories of character style (appearance weapon, kill effect, chat background, appearance armor, appearance hair, L2 pass).
 * @author Brado
 */
public enum CharacterStyleCategoryType
{
	APPEARANCE_WEAPON(0),
	KILL_EFFECT(1),
	CHAT_BACKGROUND(2),
	APPEARANCE_ARMOR(3),
	APPEARANCE_HAIR(4),
	L2_PASS(5);
	
	public final int _categoryId;
	
	/**
	 * Creates a category with the given client id.
	 * @param categoryId The client-side category id.
	 */
	CharacterStyleCategoryType(int categoryId)
	{
		_categoryId = categoryId;
	}
	
	/**
	 * Retrieves this category client id.
	 * @return The client id as an {@code int}.
	 */
	public int getClientId()
	{
		return _categoryId;
	}
	
	/**
	 * Resolves a category from its name, trimmed and upper-cased.
	 * @param s The category name.
	 * @return The matching {@code CharacterStyleCategoryType}.
	 */
	public static CharacterStyleCategoryType from(String s)
	{
		return CharacterStyleCategoryType.valueOf(s.trim().toUpperCase(Locale.ROOT));
	}
	
	/**
	 * Resolves a category from its client id.
	 * @param clientId The client id to match.
	 * @return The matching {@code CharacterStyleCategoryType}, or {@code null} if none.
	 */
	public static CharacterStyleCategoryType getByClientId(int clientId)
	{
		for (CharacterStyleCategoryType style : values())
		{
			if (style.getClientId() == clientId)
			{
				return style;
			}
		}
		
		return null;
	}
}
