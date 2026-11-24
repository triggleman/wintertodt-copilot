package com.toadfx.wintertodtcopilot.logic;

/** What the scene overlay should outline for the current step. */
public enum Target
{
	NONE,
	/** Your brazier (the south-west one in Solo). */
	BRAZIER,
	/** The nearest brazier that's out or broken. */
	UNLIT_BRAZIER,
	ROOTS,
	PYROMANCER,
	SNOW,
	CRATE_VIAL,
	CRATE_TINDERBOX,
	CRATE_KNIFE,
	CRATE_HAMMER,
	CRATE_AXE,
	/** Sprouting roots, where bruma herbs are picked. */
	HERB
}
