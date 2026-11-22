package com.toadfx.wintertodtcopilot;

import com.toadfx.wintertodtcopilot.logic.Rewards;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class RewardsTest
{
	@Test
	public void underFiveHundredEarnsNothing()
	{
		assertEquals(0, Rewards.guaranteed(499));
		assertEquals(0, Rewards.bonusChance(499));
		assertEquals(1, Rewards.toNext(499));
	}

	@Test
	public void wikiExamples()
	{
		assertEquals(2, Rewards.guaranteed(500));
		assertEquals(3, Rewards.guaranteed(1000));
		// 1,200 points = 3 rewards + 40% (OSRS Wiki)
		assertEquals(3, Rewards.guaranteed(1200));
		assertEquals(40, Rewards.bonusChance(1200));
		assertEquals("2 + 28%", Rewards.describe(640));
		assertEquals(360, Rewards.toNext(640));
	}

	@Test
	public void twoFiveHundredGamesBeatOneThousand()
	{
		assertEquals(4, Rewards.guaranteed(500) * 2);
		assertEquals(3, Rewards.guaranteed(1000));
	}
}
