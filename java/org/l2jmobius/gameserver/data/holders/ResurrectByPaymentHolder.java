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
package org.l2jmobius.gameserver.data.holders;

/**
 * This class holds the data required for a resurrection action triggered by a payment.<br>
 * It stores information related to the transaction and the target player.
 * @author Index
 */
public class ResurrectByPaymentHolder
{
	private final int _time;
	private final int _amount;
	private final double _resurrectPercent;
	
	/**
	 * Creates a new {@code ResurrectByPaymentHolder} object.<br>
	 * This constructor initializes the resurrection settings.
	 * @param time The duration of the effect in seconds.
	 * @param amount The quantity of currency required for payment.
	 * @param percent The percentage of health to restore upon resurrection.
	 */
	public ResurrectByPaymentHolder(int time, int amount, double percent)
	{
		_time = time;
		_amount = amount;
		_resurrectPercent = percent;
	}
	
	/**
	 * Retrieves the resurrection time.<br>
	 * This value is stored in the {@code ResurrectByPaymentHolder} instance.
	 * @return The current time as an {@code int}.
	 */
	public int getTime()
	{
		return _time;
	}
	
	/**
	 * Retrieves the total amount associated with this holder.<br>
	 * This value is stored as an {@code int}.
	 * @return The current amount.
	 */
	public int getAmount()
	{
		return _amount;
	}
	
	/**
	 * Returns the percentage of resurrection.<br>
	 * This value is stored in the {@code ResurrectByPaymentHolder} instance.
	 * @return The resurrection percentage as a {@code double}.
	 */
	public double getResurrectPercent()
	{
		return _resurrectPercent;
	}
}
