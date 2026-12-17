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

/**
 * Defines the different types of lamps available in the game world.<br>
 * This enumeration is used to categorize lamp properties and behaviors.
 * @author L2CCCP
 */
public enum LampType
{
	RED(1),
	PURPLE(2),
	BLUE(3),
	GREEN(4);
	
	private int _grade;
	
	/**
	 * Creates a new {@code LampType} with a specific grade.<br>
	 * The {@code _grade} field is set to the provided value.
	 * @param grade The numerical grade assigned to this lamp type.
	 */
	LampType(int grade)
	{
		_grade = grade;
	}
	
	/**
	 * Retrieves the numerical grade of the lamp type.<br>
	 * This value is used to determine the specific level or category.
	 * @return The integer value representing the {@code _grade}.
	 */
	public int getGrade()
	{
		return _grade;
	}
}
