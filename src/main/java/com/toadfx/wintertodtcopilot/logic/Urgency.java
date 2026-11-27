package com.toadfx.wintertodtcopilot.logic;

/** How fast a step needs doing; picks its colour. */
public enum Urgency
{
	/** Normal routine step. */
	NORMAL,
	/** Worth doing soon (relight, eat). */
	SOON,
	/** Do it now (warmth very low, missing a tool). */
	NOW
}
