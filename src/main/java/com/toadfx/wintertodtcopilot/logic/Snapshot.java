package com.toadfx.wintertodtcopilot.logic;

/**
 * Everything the planner needs from one game tick. Plain fields so tests can build any situation
 * without a game client.
 */
public final class Snapshot
{
	public Phase phase = Phase.OUTSIDE;

	/** Wintertodt energy 0-100, or -1 when not shown. */
	public int energy = -1;
	/** Points this round. */
	public int points;
	/** Warmth 0-100. */
	public int warmth = 100;
	/** Seconds until the next round starts (only while waiting). */
	public int secondsToStart;
	/** Estimated seconds until the round ends, or -1 when unknown. */
	public int secondsLeft = -1;

	// Inventory
	public int roots;
	public int kindling;
	public int freeSlots = 28;
	public int potionDoses;
	public int food;
	public int unfinishedPotions;
	public int herbs;

	// Gear (carried or worn)
	public boolean axe;
	public boolean knife;
	public boolean tinderbox;
	public boolean hammer;
	public int warmItems;
	/** A knife sits in the last inventory slot (bottom right). */
	public boolean knifeInLastSlot;

	// Surroundings
	public BrazierState myBrazier = BrazierState.UNKNOWN;
	/** Solo's home brazier (the south-west one). */
	public BrazierState homeBrazier = BrazierState.UNKNOWN;
	/** Braziers that are out or broken right now. */
	public int braziersNeedingWork;
	/** Braziers seen in the scene (4 when loaded). */
	public int brazierCount;
	public int litBraziers;
	/** Any pyromancer damaged or down (Solo heals them all). */
	public boolean pyromancerHurt;
	public boolean pyromancerDown;
	public boolean onSnow;
	/** Ticks until the snow on your tile lands, or -1. */
	public int snowTicks = -1;

	public Activity activity = Activity.IDLE;

	/** Points from the round that just finished, or -1 when you haven't finished one since entering. */
	public int lastRoundPoints = -1;

	public boolean inRound()
	{
		return phase == Phase.ROUND;
	}

	/** Points the roots and kindling you're holding are worth if fed as they are. */
	public int inventoryPoints()
	{
		return roots * 10 + kindling * 25;
	}

	/** Points the inventory is worth if every root is fletched first. */
	public int inventoryPointsFletched()
	{
		return (roots + kindling) * 25;
	}

	public boolean full()
	{
		return freeSlots <= 0;
	}

	public boolean canHeal()
	{
		return potionDoses > 0;
	}

	public boolean canEat()
	{
		return potionDoses > 0 || food > 0;
	}
}
