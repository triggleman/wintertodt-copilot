package com.toadfx.wintertodtcopilot.logic;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Estimates when the round ends from how fast the Wintertodt's energy is falling over the last
 * ~30 seconds. Energy only drops while braziers burn, so the estimate moves with the room.
 */
public final class RoundClock
{
	/** Ticks of history used for the rate (about 30 seconds). */
	static final int WINDOW = 50;
	/** Need at least this much history before guessing. */
	static final int MIN_TICKS = 10;

	private final Deque<int[]> samples = new ArrayDeque<>();

	public void reset()
	{
		samples.clear();
	}

	public void sample(int tick, int energy)
	{
		if (energy < 0)
		{
			return;
		}
		samples.addLast(new int[]{tick, energy});
		while (samples.size() > 1 && tick - samples.peekFirst()[0] > WINDOW)
		{
			samples.removeFirst();
		}
	}

	/** Estimated seconds until energy hits 0, or -1 when it can't tell yet. */
	public int secondsLeft()
	{
		if (samples.size() < 2)
		{
			return -1;
		}
		int[] first = samples.peekFirst();
		int[] last = samples.peekLast();
		int ticks = last[0] - first[0];
		int dropped = first[1] - last[1];
		if (ticks < MIN_TICKS || dropped <= 0)
		{
			return -1;
		}
		double ticksPerPercent = (double) ticks / dropped;
		return (int) Math.round(last[1] * ticksPerPercent * 0.6);
	}
}
