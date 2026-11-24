package com.toadfx.wintertodtcopilot.model;

import com.toadfx.wintertodtcopilot.logic.Snapshot;
import java.util.ArrayList;
import java.util.List;

/** What to bring for each style, checked against what you're carrying and wearing. */
public final class Loadout
{
	public enum Status
	{
		OK,
		LOW,
		MISSING
	}

	public static final class Line
	{
		public final String item;
		public final String have;
		public final Status status;

		Line(String item, String have, Status status)
		{
			this.item = item;
			this.have = have;
			this.status = status;
		}
	}

	private Loadout()
	{
	}

	public static List<Line> check(PlayStyle style, Snapshot s)
	{
		List<Line> out = new ArrayList<>();
		out.add(yesNo("Axe (steel+ at 46 Woodcutting)", s.axe, true));
		out.add(yesNo("Tinderbox or bruma torch", s.tinderbox, true));
		if (style.fletchFirstLoadOnly())
		{
			Status k = s.knifeInLastSlot ? Status.OK : s.knife ? Status.LOW : Status.MISSING;
			out.add(new Line("Knife in the last slot", s.knifeInLastSlot ? "yes" : s.knife ? "move it" : "missing", k));
		}
		else if (style.fletches())
		{
			out.add(yesNo("Knife (fletching knife is faster)", s.knife, true));
		}
		boolean needHammer = style.solo() || style.fletchFirstLoadOnly();
		out.add(yesNo("Hammer (repairs +25)", s.hammer, needHammer));
		Status warm = s.warmItems >= 4 ? Status.OK : s.warmItems >= 2 ? Status.LOW : Status.MISSING;
		out.add(new Line("Warm clothing", s.warmItems + " / 4", warm));
		int healing = s.potionDoses + s.food;
		int want = style.solo() ? 16 : style.fletchFirstLoadOnly() ? 8 : 6;
		Status heal = healing >= want ? Status.OK : healing > 0 ? Status.LOW : Status.MISSING;
		String have = s.potionDoses > 0 && s.food > 0 ? s.potionDoses + " doses + " + s.food + " food"
			: s.potionDoses > 0 ? s.potionDoses + " doses" : s.food + " food";
		out.add(new Line(style.fletchFirstLoadOnly() ? "2-3 rejuvenation potions" : "Rejuvenation / food", have, heal));
		return out;
	}

	/** Short "missing: knife, hammer" text for the chat reminder, or empty when ready. */
	public static String missing(PlayStyle style, Snapshot s)
	{
		List<String> miss = new ArrayList<>();
		for (Line l : check(style, s))
		{
			if (l.status == Status.MISSING)
			{
				String name = l.item;
				int cut = name.indexOf(" (");
				miss.add((cut > 0 ? name.substring(0, cut) : name).toLowerCase());
			}
			else if (l.status == Status.LOW && l.item.startsWith("Warm"))
			{
				miss.add("warm clothing (" + s.warmItems + "/4)");
			}
			else if (l.status == Status.LOW && l.item.startsWith("Knife in"))
			{
				miss.add("knife in the last slot");
			}
		}
		return String.join(", ", miss);
	}

	private static Line yesNo(String item, boolean have, boolean required)
	{
		return new Line(item, have ? "yes" : required ? "missing" : "none", have ? Status.OK : required ? Status.MISSING : Status.LOW);
	}
}
