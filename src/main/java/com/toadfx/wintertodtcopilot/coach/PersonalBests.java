package com.toadfx.wintertodtcopilot.coach;

/** Best rounds saved per account. */
public final class PersonalBests
{
	public int mostPoints;
	/** Fastest time to 500 points, in seconds, or 0. */
	public int fastest500;
	public int bestScore = -1;
	public int roundsTracked;

	public boolean isEmpty()
	{
		return roundsTracked == 0;
	}

	/** Updates the bests; returns a short line for each record broken. */
	public String update(RoundRecord r)
	{
		if (!r.subdued)
		{
			return null;
		}
		roundsTracked++;
		StringBuilder broke = new StringBuilder();
		if (r.points > mostPoints)
		{
			if (mostPoints > 0)
			{
				broke.append("New best: ").append(String.format("%,d", r.points)).append(" points. ");
			}
			mostPoints = r.points;
		}
		if (r.fiveHundredAt > 0 && (fastest500 == 0 || r.fiveHundredAt < fastest500))
		{
			if (fastest500 > 0)
			{
				broke.append("Fastest 500 yet: ").append(r.fiveHundredAt / 60).append(':')
					.append(String.format("%02d", r.fiveHundredAt % 60)).append(". ");
			}
			fastest500 = r.fiveHundredAt;
		}
		if (r.score > bestScore)
		{
			bestScore = r.score;
		}
		return broke.length() == 0 ? null : broke.toString().trim();
	}

	public String serialize()
	{
		return mostPoints + "|" + fastest500 + "|" + bestScore + "|" + roundsTracked;
	}

	public static PersonalBests parse(String s)
	{
		PersonalBests b = new PersonalBests();
		if (s == null || s.isEmpty())
		{
			return b;
		}
		try
		{
			String[] p = s.split("\\|");
			b.mostPoints = Integer.parseInt(p[0]);
			b.fastest500 = Integer.parseInt(p[1]);
			b.bestScore = Integer.parseInt(p[2]);
			b.roundsTracked = Integer.parseInt(p[3]);
		}
		catch (RuntimeException e)
		{
			return new PersonalBests();
		}
		return b;
	}
}
