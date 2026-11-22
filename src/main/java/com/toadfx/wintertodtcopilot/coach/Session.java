package com.toadfx.wintertodtcopilot.coach;

/** Totals since you logged in or pressed Reset session. */
public final class Session
{
	private long startedAt = System.currentTimeMillis();
	private int games;
	private int subdued;
	private int points;
	private int rewards;
	private int firemakingXp;

	public synchronized void add(RoundRecord r)
	{
		if (games == 0)
		{
			startedAt = Math.min(startedAt, r.endedAt - r.seconds * 1000L);
		}
		games++;
		if (r.subdued)
		{
			subdued++;
		}
		points += r.points;
		rewards += r.rewards();
		firemakingXp += r.firemakingXp;
	}

	public synchronized void reset()
	{
		startedAt = System.currentTimeMillis();
		games = 0;
		subdued = 0;
		points = 0;
		rewards = 0;
		firemakingXp = 0;
	}

	public synchronized int getGames()
	{
		return games;
	}

	public synchronized int getSubdued()
	{
		return subdued;
	}

	public synchronized int getRewards()
	{
		return rewards;
	}

	public synchronized int getFiremakingXp()
	{
		return firemakingXp;
	}

	public synchronized int averagePoints()
	{
		return games == 0 ? 0 : points / games;
	}

	private double hours()
	{
		return Math.max(1.0 / 60, (System.currentTimeMillis() - startedAt) / 3_600_000.0);
	}

	public synchronized double rewardsPerHour()
	{
		return rewards / hours();
	}

	public synchronized double xpPerHour()
	{
		return firemakingXp / hours();
	}
}
