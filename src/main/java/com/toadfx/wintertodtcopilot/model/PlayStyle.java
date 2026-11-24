package com.toadfx.wintertodtcopilot.model;

/** What you're at Wintertodt for. Each style changes the next-step prompts and the points goal. */
public enum PlayStyle
{
	MAX_POINTS("Max points (fletch)", true, 1000,
		"Fletch every root into kindling (25 points each). Aim for 1,000+ for 3 or more rewards."),
	MAX_XP("Max XP (burn roots)", false, 500,
		"Burn roots straight in for the most Firemaking XP. 500 points is enough for the bonus XP."),
	AFK("AFK / low effort", true, 500,
		"Chop a full inventory, fletch it in one go, feed it all. Two loads gets you past 500."),
	WORLD_HOP("World hop (XP)", false, 500,
		"Burn roots, reach 500, then hop to the next Wintertodt world with energy left after the kill."),
	TOADFX("ToadFx route", true, 500,
		"ToadFx's mass route: chop a full inventory and fletch it all, feed the kindling, then chop and burn roots unfletched until the round ends. Bring a hammer, a knife in the last slot and 2-3 potions."),
	SOLO("Solo (fletch + heal)", true, Integer.MAX_VALUE,
		"Best rewards per hour. Light all four braziers to drop energy to 20-30%, then fletch and feed at the south-west brazier, heal every pyromancer, and never light below 8%.");

	private final String label;
	private final boolean fletch;
	private final int goal;
	private final String note;

	PlayStyle(String label, boolean fletch, int goal, String note)
	{
		this.label = label;
		this.fletch = fletch;
		this.goal = goal;
		this.note = note;
	}

	/** True when this style turns roots into kindling before feeding. */
	public boolean fletches()
	{
		return fletch;
	}

	/** The points this style aims for when the goal setting is "Style default". */
	public int defaultGoal()
	{
		return goal;
	}

	/** True when only the first inventory of the round is fletched; the rest is burned (ToadFx route). */
	public boolean fletchFirstLoadOnly()
	{
		return this == TOADFX;
	}

	/** True for the solo method (its own steps). */
	public boolean solo()
	{
		return this == SOLO;
	}

	public String note()
	{
		return note;
	}

	public String shortName()
	{
		switch (this)
		{
			case MAX_POINTS:
				return "Max points";
			case MAX_XP:
				return "Max XP";
			case AFK:
				return "AFK";
			case SOLO:
				return "Solo";
			case TOADFX:
				return "ToadFx";
			default:
				return "World hop";
		}
	}

	@Override
	public String toString()
	{
		return label;
	}
}
