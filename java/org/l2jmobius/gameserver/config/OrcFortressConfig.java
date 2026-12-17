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
package org.l2jmobius.gameserver.config;

import org.l2jmobius.commons.util.ConfigReader;

/**
 * This class loads all configuration settings related to the Orc Fortress.<br>
 * It provides easy access to these values throughout the game server.
 * @author Mobius
 */
public class OrcFortressConfig
{
	// File
	private static final String ORC_FORTRESS_CONFIG_FILE = "./config/OrcFortress.ini";
	
	// Constants
	public static boolean ORC_FORTRESS_ENABLE;
	public static int ORC_FORTRESS_HOUR;
	public static int ORC_FORTRESS_MINUTE;
	
	/**
	 * Loads the configuration settings for the Orc fortress.<br>
	 * It reads values from the {@code ORC_FORTRESS_CONFIG_FILE}.<br>
	 * This method updates the static fields in this class.
	 */
	public static void load()
	{
		final ConfigReader config = new ConfigReader(ORC_FORTRESS_CONFIG_FILE);
		final String[] orcFortressTime = config.getString("OrcFortressTime", "20:00").trim().split(":");
		ORC_FORTRESS_ENABLE = config.getBoolean("OrcFortressEnable", true);
		ORC_FORTRESS_HOUR = Integer.parseInt(orcFortressTime[0]);
		ORC_FORTRESS_MINUTE = Integer.parseInt(orcFortressTime[1]);
	}
}
