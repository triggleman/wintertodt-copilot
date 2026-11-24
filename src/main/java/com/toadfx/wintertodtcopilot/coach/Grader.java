package com.toadfx.wintertodtcopilot.coach;

import com.toadfx.wintertodtcopilot.logic.Rewards;
import com.toadfx.wintertodtcopilot.model.PlayStyle;

/**
 * Grades a round out of 100 and writes up to three tips. Points against your goal count most;
 * idle time, missed relights and snow hits take marks off.
 */
public final class Grader
{
	private Grader()
	{
	}

	public static void grade(RoundRecord r)
	{
		r.tips.clear();
		if (!r.subdued || r.points < Rewards.MINIMUM)
		{
			r.score = r.points * 40 / Rewards.MINIMUM;
			r.score = Math.max(0, Math.min(40, r.score));
			r.grade = "F";
			if (!r.subdued)
			{
				r.tips.add("You left before the end - points only count if you stay until the Wintertodt is subdued.");
			}
			else
			{
				r.tips.add("Under 500 points means no rewards or bonus XP. Light the brazier at the start and keep feeding.");
			}
			addMistakeTips(r);
			return;
		}

		int goal = r.goal == Integer.MAX_VALUE ? Math.max(1000, r.points) : Math.max(Rewards.MINIMUM, r.goal);
		double ratio = Math.min(1.0, (double) r.points / goal);
		int score = (int) Math.round(50 + ratio * 40);

		// Pace: reaching 500 early is good in every style.
		if (r.fiveHundredAt > 0 && r.seconds > 0)
		{
			double share = (double) r.fiveHundredAt / r.seconds;
			score += share <= 0.5 ? 10 : share <= 0.75 ? 5 : 0;
		}
		else
		{
			score += 5;
		}

		int idlePenalty = Math.min(15, Math.max(0, r.idleSeconds - 5) / 3);
		score -= idlePenalty;
		score -= Math.min(10, r.missedRelights * 4);
		score -= Math.min(8, r.snowHits * 2);
		score = Math.max(0, Math.min(100, score));
		r.score = score;
		r.grade = letter(score);

		if (r.goal != Integer.MAX_VALUE && r.points < r.goal)
		{
			int short_ = r.goal - r.points;
			r.tips.add(String.format("%,d points short of your %,d goal - that's about %d more kindling.", short_, r.goal, (short_ + 24) / 25));
		}
		if (r.style == PlayStyle.MAX_XP || r.style == PlayStyle.WORLD_HOP)
		{
			if (r.kindlingFed > r.rootsFed && r.kindlingFed > 0)
			{
				r.tips.add("You fletched most roots - burning them straight in is faster Firemaking XP.");
			}
		}
		else if ((r.style == PlayStyle.MAX_POINTS || r.style == PlayStyle.SOLO) && r.rootsFed > 5)
		{
			r.tips.add(r.rootsFed + " roots went in unfletched - as kindling they'd have been " + (r.rootsFed * 15) + " more points.");
		}
		addMistakeTips(r);
	}

	private static void addMistakeTips(RoundRecord r)
	{
		if (r.missedRelights > 0 && r.tips.size() < 3)
		{
			r.tips.add("Your brazier sat unlit " + r.missedRelights + (r.missedRelights == 1 ? " time" : " times")
				+ " - each relight is a free 25 points.");
		}
		if (r.snowHits > 1 && r.tips.size() < 3)
		{
			r.tips.add(r.snowHits + " snow hits - fletch against the wall by the roots or 2 tiles from the brazier.");
		}
		if (r.idleSeconds > 15 && r.tips.size() < 3)
		{
			r.tips.add(r.idleSeconds + "s standing still - turn on the idle alert to catch interruptions.");
		}
		if (r.heals == 0 && r.style != PlayStyle.AFK && r.tips.size() < 3 && r.points < 600 && r.subdued)
		{
			r.tips.add("A rejuvenation dose on a downed pyromancer is 75 quick points toward 500.");
		}
	}

	static String letter(int score)
	{
		if (score >= 90)
		{
			return "S";
		}
		if (score >= 80)
		{
			return "A";
		}
		if (score >= 70)
		{
			return "B";
		}
		if (score >= 60)
		{
			return "C";
		}
		if (score >= 50)
		{
			return "D";
		}
		return "F";
	}
}
