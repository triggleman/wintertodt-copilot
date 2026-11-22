package com.toadfx.wintertodtcopilot;

import com.toadfx.wintertodtcopilot.coach.Grader;
import com.toadfx.wintertodtcopilot.coach.PersonalBests;
import com.toadfx.wintertodtcopilot.coach.RoundRecord;
import com.toadfx.wintertodtcopilot.coach.Session;
import com.toadfx.wintertodtcopilot.logic.RoundClock;
import com.toadfx.wintertodtcopilot.model.PlayStyle;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class CoachTest
{
	private static RoundRecord good()
	{
		RoundRecord r = new RoundRecord();
		r.subdued = true;
		r.style = PlayStyle.MAX_POINTS;
		r.goal = 1000;
		r.points = 1100;
		r.seconds = 224;
		r.fiveHundredAt = 112;
		r.kindlingFed = 40;
		r.lights = 3;
		r.repairs = 1;
		return r;
	}

	@Test
	public void cleanRoundGradesHigh()
	{
		RoundRecord r = good();
		Grader.grade(r);
		assertEquals(100, r.score);
		assertEquals("S", r.grade);
		assertEquals(0, r.otherPoints());
	}

	@Test
	public void underFiveHundredFails()
	{
		RoundRecord r = good();
		r.points = 300;
		Grader.grade(r);
		assertEquals("F", r.grade);
		assertTrue(r.score <= 40);
		assertTrue(r.tips.get(0).contains("500"));
	}

	@Test
	public void leavingEarlyFails()
	{
		RoundRecord r = good();
		r.subdued = false;
		Grader.grade(r);
		assertEquals("F", r.grade);
		assertTrue(r.tips.get(0).contains("left"));
	}

	@Test
	public void mistakesCostMarksAndGiveTips()
	{
		RoundRecord r = good();
		r.points = 800;
		r.missedRelights = 2;
		r.snowHits = 3;
		r.idleSeconds = 30;
		Grader.grade(r);
		assertTrue(r.score < 80);
		assertTrue(r.tips.size() >= 2);
	}

	@Test
	public void recordRoundTrips()
	{
		RoundRecord r = good();
		r.endedAt = 1_700_000_000_000L;
		Grader.grade(r);
		RoundRecord back = RoundRecord.parse(r.serialize());
		assertNotNull(back);
		assertEquals(r.points, back.points);
		assertEquals(r.kindlingFed, back.kindlingFed);
		assertEquals(PlayStyle.MAX_POINTS, back.style);
		assertEquals(r.grade, back.grade);
		assertNull(RoundRecord.parse("garbage"));
	}

	@Test
	public void bestsTrackRecords()
	{
		PersonalBests b = new PersonalBests();
		RoundRecord r = good();
		Grader.grade(r);
		assertNull(b.update(r));
		RoundRecord better = good();
		better.points = 1300;
		better.fiveHundredAt = 90;
		assertNotNull(b.update(better));
		assertEquals(1300, b.mostPoints);
		assertEquals(90, b.fastest500);
		assertEquals(1300, PersonalBests.parse(b.serialize()).mostPoints);
	}

	@Test
	public void sessionAverages()
	{
		Session s = new Session();
		RoundRecord r = good();
		r.endedAt = System.currentTimeMillis();
		s.add(r);
		s.add(r);
		assertEquals(2, s.getGames());
		assertEquals(1100, s.averagePoints());
		assertEquals(6, s.getRewards());
	}

	@Test
	public void roundClockEstimates()
	{
		RoundClock c = new RoundClock();
		assertEquals(-1, c.secondsLeft());
		// 1% every 3.5 ticks with all four braziers lit.
		for (int t = 0; t <= 35; t++)
		{
			c.sample(t, 60 - t * 2 / 7);
		}
		int left = c.secondsLeft();
		assertTrue("left=" + left, left > 90 && left < 140);
	}
}
