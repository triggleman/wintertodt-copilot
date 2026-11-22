package com.toadfx.wintertodtcopilot.logic;

import com.toadfx.wintertodtcopilot.model.PlayStyle;

/**
 * Picks the next step. Safety comes first (snow, warmth), then free points (relight, repair,
 * heal), then the style's routine: chop a full inventory, fletch if the style fletches, feed.
 * <p>
 * It remembers one thing between ticks: whether you're working through a full inventory
 * (so an interruption mid-feed doesn't send you back to chop).
 */
public final class Planner
{
	/** Rough seconds per action, used only to judge whether a load fits before the round ends. */
	static final double CHOP_SECONDS = 2.4;
	static final double FLETCH_SECONDS = 1.8;
	static final double FEED_SECONDS = 1.2;
	/** Walk between the roots and the brazier, plus slack. */
	static final double WALK_SECONDS = 4.0;

	public static final String[] HOP_WORLDS = {"307", "309", "311", "389", "402", "636"};

	private boolean processing;

	/** Forget the inventory cycle (new round, left the area). */
	public void reset()
	{
		processing = false;
	}

	public Instruction next(Snapshot s, PlannerSettings settings)
	{
		switch (s.phase)
		{
			case OUTSIDE:
				processing = false;
				return Instruction.NONE;
			case WAITING:
				processing = false;
				return waiting(s, settings);
			default:
				return round(s, settings);
		}
	}

	// ------------------------------------------------------------------ between rounds

	private Instruction waiting(Snapshot s, PlannerSettings settings)
	{
		PlayStyle style = settings.style;
		if (style == PlayStyle.WORLD_HOP && s.lastRoundPoints >= Rewards.MINIMUM)
		{
			return new Instruction("Hop worlds now", "Pick a Wintertodt world with 50%+ energy: "
				+ String.join(", ", HOP_WORLDS), Urgency.SOON, Target.NONE);
		}
		String when = s.secondsToStart > 0 ? "Round starts in " + clock(s.secondsToStart) : "Round starting";
		if (!s.axe)
		{
			return new Instruction("Get an axe", "You need one to chop bruma roots", Urgency.NOW, Target.NONE);
		}
		if (!s.tinderbox)
		{
			return new Instruction("Grab a tinderbox", "From the crates by the door - lighting is +25 each time", Urgency.SOON, Target.NONE);
		}
		if (settings.style.fletches() && !s.knife)
		{
			return new Instruction("Grab a knife", "From the crates by the door - kindling is worth 25 vs 10", Urgency.SOON, Target.NONE);
		}
		if (s.potionDoses == 0 && s.food == 0)
		{
			if (s.unfinishedPotions > 0 && s.herbs > 0)
			{
				return new Instruction("Make a rejuvenation potion", "Use a bruma herb on the vial", Urgency.SOON, Target.NONE);
			}
			if (s.unfinishedPotions > 0)
			{
				return new Instruction("Pick a bruma herb", "From the sprouting roots, then add it to your vial", Urgency.SOON, Target.NONE);
			}
			return new Instruction("Get some healing", "Take a vial from the crate and add a bruma herb", Urgency.SOON, Target.NONE);
		}
		return new Instruction(when, "Stand by your brazier - light it the moment the round starts (+25)", Urgency.NORMAL, Target.BRAZIER);
	}

	// ------------------------------------------------------------------ during a round

	private Instruction round(Snapshot s, PlannerSettings settings)
	{
		PlayStyle style = settings.style;
		int goal = settings.target();

		if (s.onSnow)
		{
			String when = s.snowTicks >= 0 ? " · " + String.format("%.1fs", s.snowTicks * 0.6) : "";
			return new Instruction("Step off the snow!" + when, "Move one tile out of the 3x3", Urgency.NOW, Target.SNOW);
		}

		if (s.warmth <= settings.eatAt)
		{
			Urgency u = s.warmth <= Math.max(15, settings.eatAt / 2) ? Urgency.NOW : Urgency.SOON;
			if (s.canEat())
			{
				String what = s.potionDoses > 0 ? "Drink a rejuvenation dose (+30%)" : "Eat (+35%)";
				return new Instruction("Warmth " + s.warmth + "% - " + (s.potionDoses > 0 ? "drink" : "eat"), what, u, Target.NONE);
			}
			return new Instruction("Warmth " + s.warmth + "% and no healing", "Make a rejuvenation potion or step back to the door", Urgency.NOW, Target.NONE);
		}

		if (!s.axe && s.roots == 0 && s.kindling == 0)
		{
			return new Instruction("You need an axe", "Bruma roots can't be chopped without one", Urgency.NOW, Target.NONE);
		}

		if (s.myBrazier == BrazierState.BROKEN && s.hammer)
		{
			return new Instruction("Repair your brazier (+25)", "Then light it for another +25", Urgency.SOON, Target.BRAZIER);
		}
		if (s.myBrazier == BrazierState.UNLIT && s.tinderbox)
		{
			return new Instruction("Light your brazier (+25)", "Always worth stopping for", Urgency.SOON, Target.BRAZIER);
		}

		if (s.pyromancerDown && s.canHeal() && settings.healPyromancers)
		{
			return new Instruction("Heal the pyromancer (+75)", "One rejuvenation dose", Urgency.SOON, Target.PYROMANCER);
		}

		boolean fletch = style.fletches() && s.knife;
		String progress = progress(s, goal, fletch);

		if (style == PlayStyle.AFK && s.points >= goal && s.roots == 0 && s.kindling == 0)
		{
			processing = false;
			return new Instruction("Goal reached - you're done", s.points + " points · " + Rewards.describe(s.points)
				+ " rewards. Keep going for more, or wait it out", Urgency.NORMAL, Target.NONE);
		}

		Instruction endgame = endgame(s, fletch, progress);
		if (endgame != null)
		{
			return endgame;
		}

		// Start working through the load once the bag is full (or the AFK goal is already covered).
		if (s.full() && (s.roots > 0 || s.kindling > 0))
		{
			processing = true;
		}
		if (style == PlayStyle.AFK && s.points + (fletch ? s.inventoryPointsFletched() : s.inventoryPoints()) >= goal
			&& (s.roots > 0 || s.kindling > 0))
		{
			processing = true;
		}
		if (s.roots == 0 && s.kindling == 0)
		{
			processing = false;
		}

		if (s.full() && s.roots == 0 && s.kindling == 0)
		{
			return new Instruction("Inventory full", "Drop something to make room for roots", Urgency.NOW, Target.NONE);
		}

		if (processing)
		{
			if (fletch && s.roots > 0)
			{
				String how = style == PlayStyle.AFK ? "One click - stand against the wall by the roots" : "Fletch as you walk back to the brazier";
				return new Instruction("Fletch " + s.roots + (s.roots == 1 ? " root" : " roots"), how + " · " + progress, Urgency.NORMAL, Target.BRAZIER);
			}
			int items = s.roots + s.kindling;
			String what = s.kindling > 0 && s.roots > 0 ? items + " roots + kindling" : s.kindling > 0 ? s.kindling + " kindling" : s.roots + " roots";
			return new Instruction("Feed " + what, progress, Urgency.NORMAL, Target.BRAZIER);
		}

		String chop = s.freeSlots > 0 ? "Chop roots (" + s.freeSlots + " free)" : "Chop roots";
		String why = style.fletches() && !s.knife ? "No knife - burning roots instead · " + progress : progress;
		return new Instruction(chop, why, Urgency.NORMAL, Target.ROOTS);
	}

	/** Near the end of a round: don't start a load you can't finish. */
	private Instruction endgame(Snapshot s, boolean fletch, String progress)
	{
		if (s.secondsLeft < 0)
		{
			return null;
		}
		int held = s.roots + s.kindling;
		if (held == 0)
		{
			return null;
		}
		double feedAll = held * FEED_SECONDS + WALK_SECONDS;
		double fletchAll = s.roots * FLETCH_SECONDS;
		if (fletch && s.roots > 0 && s.secondsLeft < fletchAll + feedAll)
		{
			// Not enough time to fletch every root: fletch what fits, then feed the lot.
			processing = true;
			int fit = (int) Math.floor((s.secondsLeft - feedAll) / FLETCH_SECONDS);
			if (fit <= 1)
			{
				return new Instruction("Feed everything now", "Round ending - no time to fletch · " + progress, Urgency.NOW, Target.BRAZIER);
			}
			return new Instruction((s.full() ? "Fletch only " : "Stop chopping - fletch ") + fit + ", then feed", "Round ending soon · " + progress, Urgency.SOON, Target.BRAZIER);
		}
		if (!processing && s.secondsLeft < feedAll + (fletch ? fletchAll : 0) + CHOP_SECONDS * 3)
		{
			processing = true;
			return new Instruction("Stop chopping - go feed", "Round ending soon · " + progress, Urgency.SOON, Target.BRAZIER);
		}
		return null;
	}

	private static String progress(Snapshot s, int goal, boolean fletch)
	{
		int potential = s.points + (fletch ? s.inventoryPointsFletched() : s.inventoryPoints());
		if (goal == Integer.MAX_VALUE)
		{
			return s.points + " pts (" + potential + " with bag)";
		}
		if (s.points >= goal)
		{
			return s.points + "/" + goal + " pts - goal reached";
		}
		return s.points + "/" + goal + " pts (" + potential + " with bag)";
	}

	static String clock(int seconds)
	{
		return seconds / 60 + ":" + String.format("%02d", seconds % 60);
	}
}
