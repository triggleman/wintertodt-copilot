package com.toadfx.wintertodtcopilot;

import com.toadfx.wintertodtcopilot.logic.Activity;
import com.toadfx.wintertodtcopilot.logic.BrazierState;
import com.toadfx.wintertodtcopilot.logic.Instruction;
import com.toadfx.wintertodtcopilot.logic.Phase;
import com.toadfx.wintertodtcopilot.logic.Planner;
import com.toadfx.wintertodtcopilot.logic.PlannerSettings;
import com.toadfx.wintertodtcopilot.logic.Snapshot;
import com.toadfx.wintertodtcopilot.logic.Target;
import com.toadfx.wintertodtcopilot.logic.Urgency;
import com.toadfx.wintertodtcopilot.model.PlayStyle;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class PlannerTest
{
	private static Snapshot round()
	{
		Snapshot s = new Snapshot();
		s.phase = Phase.ROUND;
		s.energy = 80;
		s.warmth = 90;
		s.axe = true;
		s.knife = true;
		s.tinderbox = true;
		s.hammer = true;
		s.potionDoses = 4;
		s.myBrazier = BrazierState.LIT;
		s.freeSlots = 22;
		return s;
	}

	@Test
	public void outsideSaysNothing()
	{
		assertTrue(new Planner().next(new Snapshot(), PlannerSettings.of(PlayStyle.MAX_POINTS)).isEmpty());
	}

	@Test
	public void snowComesFirst()
	{
		Snapshot s = round();
		s.onSnow = true;
		s.myBrazier = BrazierState.UNLIT;
		Instruction i = new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_POINTS));
		assertEquals(Urgency.NOW, i.getUrgency());
		assertEquals(Target.SNOW, i.getTarget());
	}

	@Test
	public void lowWarmthBeatsRelight()
	{
		Snapshot s = round();
		s.warmth = 30;
		s.myBrazier = BrazierState.UNLIT;
		Instruction i = new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_POINTS));
		assertTrue(i.getTitle(), i.getTitle().startsWith("Warmth 30%"));
	}

	@Test
	public void relightAndRepair()
	{
		Snapshot s = round();
		s.myBrazier = BrazierState.UNLIT;
		assertTrue(new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_XP)).getTitle().startsWith("Light your brazier"));
		s.myBrazier = BrazierState.BROKEN;
		assertTrue(new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_XP)).getTitle().startsWith("Repair your brazier"));
		s.hammer = false;
		assertTrue(new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_XP)).getTitle().startsWith("Chop"));
	}

	@Test
	public void healDownedPyromancer()
	{
		Snapshot s = round();
		s.pyromancerDown = true;
		assertEquals(Target.PYROMANCER, new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_POINTS)).getTarget());
		PlannerSettings off = PlannerSettings.of(PlayStyle.MAX_POINTS);
		off.healPyromancers = false;
		assertEquals(Target.ROOTS, new Planner().next(s, off).getTarget());
	}

	@Test
	public void maxPointsChopsThenFletchesThenFeeds()
	{
		Planner p = new Planner();
		PlannerSettings st = PlannerSettings.of(PlayStyle.MAX_POINTS);
		Snapshot s = round();
		s.roots = 5;
		s.freeSlots = 17;
		assertEquals(Target.ROOTS, p.next(s, st).getTarget());

		s.roots = 22;
		s.freeSlots = 0;
		assertTrue(p.next(s, st).getTitle().startsWith("Fletch 22"));

		// Half fletched and interrupted: keep fletching, don't go back to chop.
		s.roots = 10;
		s.kindling = 12;
		s.freeSlots = 0;
		assertTrue(p.next(s, st).getTitle().startsWith("Fletch 10"));

		s.roots = 0;
		s.kindling = 22;
		assertTrue(p.next(s, st).getTitle().startsWith("Feed 22 kindling"));

		// Partly fed (slots free again) - keep feeding.
		s.kindling = 9;
		s.freeSlots = 13;
		assertTrue(p.next(s, st).getTitle().startsWith("Feed 9 kindling"));

		s.kindling = 0;
		s.freeSlots = 22;
		assertEquals(Target.ROOTS, p.next(s, st).getTarget());
	}

	@Test
	public void maxXpBurnsRoots()
	{
		Planner p = new Planner();
		Snapshot s = round();
		s.roots = 22;
		s.freeSlots = 0;
		assertTrue(p.next(s, PlannerSettings.of(PlayStyle.MAX_XP)).getTitle().startsWith("Feed 22 roots"));
	}

	@Test
	public void noKnifeFallsBackToBurning()
	{
		Planner p = new Planner();
		Snapshot s = round();
		s.knife = false;
		s.roots = 22;
		s.freeSlots = 0;
		assertTrue(p.next(s, PlannerSettings.of(PlayStyle.MAX_POINTS)).getTitle().startsWith("Feed 22 roots"));
	}

	@Test
	public void afkStopsAtGoal()
	{
		Planner p = new Planner();
		Snapshot s = round();
		s.points = 520;
		assertTrue(p.next(s, PlannerSettings.of(PlayStyle.AFK)).getTitle().startsWith("Goal reached"));
		// Max points keeps going.
		assertEquals(Target.ROOTS, new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_POINTS)).getTarget());
	}

	@Test
	public void afkProcessesEarlyWhenBagCoversGoal()
	{
		Planner p = new Planner();
		Snapshot s = round();
		s.points = 400;
		s.roots = 5;
		s.freeSlots = 17;
		// 400 + 5 * 25 = 525 >= 500: fletch now, no need to fill up.
		assertTrue(p.next(s, PlannerSettings.of(PlayStyle.AFK)).getTitle().startsWith("Fletch 5"));
	}

	@Test
	public void endgameStopsChoppingAndSkipsFletching()
	{
		Planner p = new Planner();
		PlannerSettings st = PlannerSettings.of(PlayStyle.MAX_POINTS);
		Snapshot s = round();
		s.roots = 15;
		s.freeSlots = 7;
		s.secondsLeft = 40;
		assertTrue(p.next(s, st).getTitle().startsWith("Stop chopping"));

		Planner q = new Planner();
		s.secondsLeft = 22;
		Instruction i = q.next(s, st);
		assertTrue(i.getTitle(), i.getTitle().startsWith("Feed everything now"));
	}

	@Test
	public void waitingChecksGear()
	{
		Snapshot s = new Snapshot();
		s.phase = Phase.WAITING;
		s.secondsToStart = 25;
		s.axe = true;
		s.tinderbox = false;
		assertTrue(new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_XP)).getTitle().startsWith("Grab a tinderbox"));
		s.tinderbox = true;
		s.knife = false;
		assertTrue(new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_POINTS)).getTitle().startsWith("Grab a knife"));
		s.knife = true;
		s.potionDoses = 4;
		assertTrue(new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_POINTS)).getTitle().startsWith("Round starts in 0:25"));
	}

	@Test
	public void worldHopAfterAKill()
	{
		Snapshot s = new Snapshot();
		s.phase = Phase.WAITING;
		s.axe = true;
		s.tinderbox = true;
		s.lastRoundPoints = 610;
		assertTrue(new Planner().next(s, PlannerSettings.of(PlayStyle.WORLD_HOP)).getTitle().startsWith("Hop worlds"));
		assertTrue(new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_XP)).getTitle().startsWith("Take an unfinished potion"));
	}

	@Test
	public void activityIsIgnoredSafely()
	{
		Snapshot s = round();
		s.activity = Activity.CHOPPING;
		assertEquals(Target.ROOTS, new Planner().next(s, PlannerSettings.of(PlayStyle.MAX_XP)).getTarget());
	}

	// ------------------------------------------------------------------ solo

	private static Snapshot solo()
	{
		Snapshot s = round();
		s.brazierCount = 4;
		s.homeBrazier = BrazierState.LIT;
		s.potionDoses = 16;
		return s;
	}

	@Test
	public void soloOpensByLightingEverything()
	{
		Snapshot s = solo();
		s.energy = 95;
		s.braziersNeedingWork = 3;
		Instruction i = new Planner().next(s, PlannerSettings.of(PlayStyle.SOLO));
		assertTrue(i.getTitle(), i.getTitle().startsWith("Light all braziers (3 left)"));
		assertEquals(Target.UNLIT_BRAZIER, i.getTarget());
	}

	@Test
	public void soloHealsAnyHurtPyromancer()
	{
		Snapshot s = solo();
		s.energy = 20;
		s.pyromancerHurt = true;
		assertEquals(Target.PYROMANCER, new Planner().next(s, PlannerSettings.of(PlayStyle.SOLO)).getTarget());
	}

	@Test
	public void soloRelightsHomeOnlyAboveEightPercent()
	{
		Snapshot s = solo();
		s.energy = 20;
		s.homeBrazier = BrazierState.UNLIT;
		assertTrue(new Planner().next(s, PlannerSettings.of(PlayStyle.SOLO)).getTitle().startsWith("Relight the south-west"));
		s.energy = 6;
		Instruction i = new Planner().next(s, PlannerSettings.of(PlayStyle.SOLO));
		assertEquals(Target.ROOTS, i.getTarget());
		assertTrue(i.getDetail(), i.getDetail().startsWith("Below 8%"));
	}

	@Test
	public void soloHoldsKindlingBelowEight()
	{
		Snapshot s = solo();
		s.energy = 5;
		s.homeBrazier = BrazierState.UNLIT;
		s.kindling = 26;
		s.freeSlots = 0;
		assertTrue(new Planner().next(s, PlannerSettings.of(PlayStyle.SOLO)).getTitle().startsWith("Hold your kindling"));
	}

	@Test
	public void soloMakesPotionsInTheQuiet()
	{
		Snapshot s = solo();
		s.energy = 5;
		s.potionDoses = 4;
		s.unfinishedPotions = 1;
		Instruction i = new Planner().next(s, PlannerSettings.of(PlayStyle.SOLO));
		assertEquals(Target.HERB, i.getTarget());
	}

	@Test
	public void soloFletchesAndFeedsAtHome()
	{
		Planner p = new Planner();
		Snapshot s = solo();
		s.energy = 22;
		s.roots = 20;
		s.freeSlots = 0;
		assertTrue(p.next(s, PlannerSettings.of(PlayStyle.SOLO)).getTitle().startsWith("Fletch 20"));
		s.roots = 0;
		s.kindling = 20;
		assertTrue(p.next(s, PlannerSettings.of(PlayStyle.SOLO)).getTitle().startsWith("Feed 20 kindling"));
	}

	@Test
	public void soloWaitingWantsHammerAndPotions()
	{
		Snapshot s = new Snapshot();
		s.phase = Phase.WAITING;
		s.axe = true;
		s.tinderbox = true;
		s.knife = true;
		assertEquals(Target.CRATE_HAMMER, new Planner().next(s, PlannerSettings.of(PlayStyle.SOLO)).getTarget());
		s.hammer = true;
		s.potionDoses = 8;
		assertEquals(Target.CRATE_VIAL, new Planner().next(s, PlannerSettings.of(PlayStyle.SOLO)).getTarget());
		s.potionDoses = 16;
		assertEquals(Target.BRAZIER, new Planner().next(s, PlannerSettings.of(PlayStyle.SOLO)).getTarget());
	}

	// ------------------------------------------------------------------ ToadFx route

	@Test
	public void toadfxFletchesFirstLoadThenBurns()
	{
		Planner p = new Planner();
		PlannerSettings st = PlannerSettings.of(PlayStyle.TOADFX);
		Snapshot s = round();
		s.roots = 0;
		s.freeSlots = 22;
		assertTrue(p.next(s, st).getDetail().startsWith("Full load, then fletch"));

		s.roots = 22;
		s.freeSlots = 0;
		assertTrue(p.next(s, st).getTitle().startsWith("Fletch 22"));
		s.roots = 0;
		s.kindling = 22;
		assertTrue(p.next(s, st).getTitle().startsWith("Feed 22 kindling"));
		s.kindling = 0;
		s.freeSlots = 22;
		Instruction chop = p.next(s, st);
		assertEquals(Target.ROOTS, chop.getTarget());
		assertTrue(chop.getDetail(), chop.getDetail().startsWith("Then burn them unfletched"));

		// Second load: burn, don't fletch.
		s.roots = 22;
		s.freeSlots = 0;
		assertTrue(p.next(s, st).getTitle().startsWith("Feed 22 roots"));
		s.roots = 0;
		s.freeSlots = 22;
		s.roots = 22;
		s.freeSlots = 0;
		assertTrue("third load burns too", p.next(s, st).getTitle().startsWith("Feed 22 roots"));
	}

	@Test
	public void toadfxResetsEachRound()
	{
		Planner p = new Planner();
		PlannerSettings st = PlannerSettings.of(PlayStyle.TOADFX);
		Snapshot s = round();
		s.roots = 22;
		s.freeSlots = 0;
		p.next(s, st);
		s.roots = 0;
		s.kindling = 0;
		s.freeSlots = 22;
		p.next(s, st);
		Snapshot wait = new Snapshot();
		wait.phase = Phase.WAITING;
		p.next(wait, st);
		s.roots = 22;
		s.freeSlots = 0;
		assertTrue(p.next(s, st).getTitle().startsWith("Fletch 22"));
	}

	@Test
	public void toadfxWaitingChecks()
	{
		Snapshot s = new Snapshot();
		s.phase = Phase.WAITING;
		s.axe = true;
		s.tinderbox = true;
		s.knife = true;
		PlannerSettings st = PlannerSettings.of(PlayStyle.TOADFX);
		assertEquals(Target.CRATE_HAMMER, new Planner().next(s, st).getTarget());
		s.hammer = true;
		assertTrue(new Planner().next(s, st).getTitle().startsWith("Move your knife"));
		s.knifeInLastSlot = true;
		s.potionDoses = 4;
		assertEquals(Target.CRATE_VIAL, new Planner().next(s, st).getTarget());
		s.potionDoses = 12;
		assertEquals(Target.BRAZIER, new Planner().next(s, st).getTarget());
	}
}
