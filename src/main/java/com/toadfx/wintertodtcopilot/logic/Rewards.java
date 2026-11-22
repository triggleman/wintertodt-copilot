package com.toadfx.wintertodtcopilot.logic;

/**
 * Reward cart maths (OSRS Wiki): 500 points earns 2 rewards, each further 500 one more, and the
 * points past the last 500 give a straight-line chance at the next one (1,200 = 3 + 40%).
 */
public final class Rewards
{
	public static final int MINIMUM = 500;

	private Rewards()
	{
	}

	/** Rewards you are sure to get with these points. */
	public static int guaranteed(int points)
	{
		if (points < MINIMUM)
		{
			return 0;
		}
		return points / MINIMUM + 1;
	}

	/** Percent chance (0-99) of one more reward on top of {@link #guaranteed}. */
	public static int bonusChance(int points)
	{
		if (points < MINIMUM)
		{
			return 0;
		}
		return (points % MINIMUM) * 100 / MINIMUM;
	}

	/** Expected rewards including the bonus chance, e.g. 1,200 points = 3.4. */
	public static double expected(int points)
	{
		return guaranteed(points) + bonusChance(points) / 100.0;
	}

	/** Points still needed for the next guaranteed reward. */
	public static int toNext(int points)
	{
		if (points < MINIMUM)
		{
			return MINIMUM - points;
		}
		return MINIMUM - points % MINIMUM;
	}

	/** "2 + 28%" style text. */
	public static String describe(int points)
	{
		int g = guaranteed(points);
		int c = bonusChance(points);
		if (g == 0)
		{
			return "0 (need 500)";
		}
		return c > 0 ? g + " + " + c + "%" : String.valueOf(g);
	}
}
