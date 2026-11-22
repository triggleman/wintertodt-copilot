package com.toadfx.wintertodtcopilot.logic;

/** Where you are in the Wintertodt loop. */
public enum Phase
{
	/** Not in the Wintertodt area. */
	OUTSIDE,
	/** Inside the prison, waiting for the next round to start. */
	WAITING,
	/** A round is running. */
	ROUND
}
