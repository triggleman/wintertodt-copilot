package com.toadfx.wintertodtcopilot.coach;

import com.toadfx.wintertodtcopilot.logic.Rewards;
import com.toadfx.wintertodtcopilot.model.PlayStyle;
import java.util.ArrayList;
import java.util.List;

/** One finished round: points, where they came from, mistakes, and the grade. */
public final class RoundRecord
{
	public long endedAt;
	public PlayStyle style = PlayStyle.MAX_POINTS;
	public int goal = 500;
	public boolean subdued;
	public int points;
	public int seconds;
	/** Seconds into the round when 500 points was reached, or -1. */
	public int fiveHundredAt = -1;
	public int firemakingXp;
	public int idleSeconds;

	public int kindlingFed;
	public int rootsFed;
	public int lights;
	public int repairs;
	public int heals;

	public int snowHits;
	public int brazierHits;
	public int missedRelights;

	public int score;
	public String grade = "-";
	public final List<String> tips = new ArrayList<>();

	public int kindlingPoints()
	{
		return kindlingFed * 25;
	}

	public int rootPoints()
	{
		return rootsFed * 10;
	}

	public int lightPoints()
	{
		return lights * 25;
	}

	public int repairPoints()
	{
		return repairs * 25;
	}

	public int healPoints()
	{
		return heals * 75;
	}

	/** Points the tracked actions don't explain (missed events, other sources). */
	public int otherPoints()
	{
		return Math.max(0, points - kindlingPoints() - rootPoints() - lightPoints() - repairPoints() - healPoints());
	}

	public int rewards()
	{
		return Rewards.guaranteed(points);
	}

	public int bonusChance()
	{
		return Rewards.bonusChance(points);
	}

	public String duration()
	{
		return seconds / 60 + ":" + String.format("%02d", seconds % 60);
	}

	// ------------------------------------------------------------------ storage

	/** One line, '|' separated. Tips aren't stored; they're rebuilt by the grader. */
	public String serialize()
	{
		return endedAt + "|" + style.name() + "|" + goal + "|" + (subdued ? 1 : 0) + "|" + points + "|" + seconds
			+ "|" + fiveHundredAt + "|" + firemakingXp + "|" + idleSeconds + "|" + kindlingFed + "|" + rootsFed
			+ "|" + lights + "|" + repairs + "|" + heals + "|" + snowHits + "|" + brazierHits + "|" + missedRelights
			+ "|" + score + "|" + grade;
	}

	public static RoundRecord parse(String line)
	{
		try
		{
			String[] p = line.split("\\|");
			if (p.length < 19)
			{
				return null;
			}
			RoundRecord r = new RoundRecord();
			r.endedAt = Long.parseLong(p[0]);
			r.style = PlayStyle.valueOf(p[1]);
			r.goal = Integer.parseInt(p[2]);
			r.subdued = "1".equals(p[3]);
			r.points = Integer.parseInt(p[4]);
			r.seconds = Integer.parseInt(p[5]);
			r.fiveHundredAt = Integer.parseInt(p[6]);
			r.firemakingXp = Integer.parseInt(p[7]);
			r.idleSeconds = Integer.parseInt(p[8]);
			r.kindlingFed = Integer.parseInt(p[9]);
			r.rootsFed = Integer.parseInt(p[10]);
			r.lights = Integer.parseInt(p[11]);
			r.repairs = Integer.parseInt(p[12]);
			r.heals = Integer.parseInt(p[13]);
			r.snowHits = Integer.parseInt(p[14]);
			r.brazierHits = Integer.parseInt(p[15]);
			r.missedRelights = Integer.parseInt(p[16]);
			r.score = Integer.parseInt(p[17]);
			r.grade = p[18];
			return r;
		}
		catch (IllegalArgumentException e)
		{
			return null;
		}
	}
}
