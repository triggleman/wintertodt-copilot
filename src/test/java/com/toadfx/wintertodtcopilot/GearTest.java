package com.toadfx.wintertodtcopilot;

import com.toadfx.wintertodtcopilot.logic.Snapshot;
import com.toadfx.wintertodtcopilot.model.Loadout;
import com.toadfx.wintertodtcopilot.model.PlayStyle;
import com.toadfx.wintertodtcopilot.state.GearCheck;
import com.toadfx.wintertodtcopilot.state.RoundTracker;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class GearTest
{
	@Test
	public void tools()
	{
		assertTrue(GearCheck.isAxe("Steel axe"));
		assertTrue(GearCheck.isAxe("Crystal axe (inactive)"));
		assertTrue(GearCheck.isAxe("Bronze felling axe"));
		assertFalse(GearCheck.isAxe("Dragon pickaxe"));
		assertFalse(GearCheck.isAxe("Dragon battleaxe"));
		assertTrue(GearCheck.isKnife("Fletching knife"));
		assertFalse(GearCheck.isKnife("Bronze knife"));
		assertTrue(GearCheck.isTinderbox("Bruma torch"));
		assertTrue(GearCheck.isHammer("Imcando hammer"));
		assertFalse(GearCheck.isHammer("Dragon warhammer"));
	}

	@Test
	public void warmClothing()
	{
		assertTrue(GearCheck.isWarm("Pyromancer hood"));
		assertTrue(GearCheck.isWarm("Clue hunter garb"));
		assertTrue(GearCheck.isWarm("Slayer helmet (i)"));
		assertFalse(GearCheck.isWarm("Rune platebody"));
	}

	@Test
	public void loadoutMissing()
	{
		Snapshot s = new Snapshot();
		s.axe = true;
		s.tinderbox = true;
		s.warmItems = 3;
		s.potionDoses = 8;
		assertEquals("knife, warm clothing (3/4)", Loadout.missing(PlayStyle.MAX_POINTS, s));
		assertEquals("warm clothing (3/4)", Loadout.missing(PlayStyle.MAX_XP, s));
	}

	@Test
	public void toadfxLoadout()
	{
		Snapshot s = new Snapshot();
		s.axe = true;
		s.tinderbox = true;
		s.knife = true;
		s.hammer = true;
		s.warmItems = 4;
		s.potionDoses = 8;
		assertEquals("knife in the last slot", Loadout.missing(PlayStyle.TOADFX, s));
		s.knifeInLastSlot = true;
		assertEquals("", Loadout.missing(PlayStyle.TOADFX, s));
	}

	@Test
	public void widgetNumbers()
	{
		assertEquals(38, RoundTracker.parseNumber("<col=00ff00>Wintertodt's Energy: 38%</col>"));
		assertEquals(1120, RoundTracker.parseNumber("Points<br>1,120"));
		assertEquals(-1, RoundTracker.parseNumber("Points"));
	}
}
