package com.toadfx.wintertodtcopilot.state;

import java.util.Locale;

/**
 * Sorts item names into the tools Wintertodt needs. Name-based so new axe and outfit variants
 * work without an update. The warm clothing list covers the common pieces, not every one.
 */
public final class GearCheck
{
	private static final String[] WARM = {
		"pyromancer", "clue hunter", "warm gloves", "bruma torch", "fire cape", "infernal cape",
		"fire max cape", "infernal max cape", "max cape", "santa hat", "antisanta", "earmuffs", "woolly",
		"bobble", "rainbow scarf", "rainbow jumper", "yak-hide", "larupia", "graahk", "kyatt",
		"polar camo", "gnome scarf", "gloves of silence", "infernal axe", "infernal pickaxe",
		"dragon candle dagger", "old school jumper", "firemaking cape", "fire battlestaff",
		"mystic fire staff", "staff of fire", "lava battlestaff", "mystic lava staff", "tome of fire",
		"slayer helmet",
	};

	private GearCheck()
	{
	}

	private static String n(String name)
	{
		return name == null ? "" : name.toLowerCase(Locale.ROOT).trim();
	}

	public static boolean isAxe(String name)
	{
		String s = n(name);
		return s.endsWith(" axe") || s.contains(" axe ") || s.contains(" axe(") || s.equals("axe")
			|| s.contains("felling axe");
	}

	public static boolean isKnife(String name)
	{
		String s = n(name);
		return s.equals("knife") || s.startsWith("fletching knife");
	}

	public static boolean isTinderbox(String name)
	{
		String s = n(name);
		return s.equals("tinderbox") || s.startsWith("bruma torch");
	}

	public static boolean isHammer(String name)
	{
		String s = n(name);
		return s.equals("hammer") || s.startsWith("imcando hammer");
	}

	public static boolean isWarm(String name)
	{
		String s = n(name);
		if (s.isEmpty())
		{
			return false;
		}
		for (String w : WARM)
		{
			if (s.contains(w))
			{
				return true;
			}
		}
		return false;
	}
}
