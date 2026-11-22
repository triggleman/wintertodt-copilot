package com.toadfx.wintertodtcopilot.model;

/** How many points to aim for in a round. */
public enum PointsGoal
{
	STYLE_DEFAULT("Style default", -1),
	P500("500 (2 rewards)", 500),
	P750("750", 750),
	P1000("1,000 (3 rewards)", 1000),
	P1500("1,500 (4 rewards)", 1500),
	MAX("As many as possible", Integer.MAX_VALUE);

	private final String label;
	private final int points;

	PointsGoal(String label, int points)
	{
		this.label = label;
		this.points = points;
	}

	/** The points target for a style. */
	public int target(PlayStyle style)
	{
		return points < 0 ? style.defaultGoal() : points;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
