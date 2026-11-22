package com.toadfx.wintertodtcopilot.logic;

import com.toadfx.wintertodtcopilot.model.PlayStyle;
import com.toadfx.wintertodtcopilot.model.PointsGoal;

/** The player's choices that change the plan. */
public final class PlannerSettings
{
	public PlayStyle style = PlayStyle.MAX_POINTS;
	public PointsGoal goal = PointsGoal.STYLE_DEFAULT;
	/** Warn to eat at or below this warmth. */
	public int eatAt = 40;
	/** Tell you to heal downed pyromancers (75 points each). */
	public boolean healPyromancers = true;

	public int target()
	{
		return goal.target(style);
	}

	public static PlannerSettings of(PlayStyle style)
	{
		PlannerSettings s = new PlannerSettings();
		s.style = style;
		return s;
	}
}
