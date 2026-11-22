package com.toadfx.wintertodtcopilot.logic;

/** What a brazier looks like right now. */
public enum BrazierState
{
	LIT,
	UNLIT,
	BROKEN,
	UNKNOWN;

	public boolean needsWork()
	{
		return this == UNLIT || this == BROKEN;
	}
}
