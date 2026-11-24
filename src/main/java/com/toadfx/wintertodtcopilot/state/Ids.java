package com.toadfx.wintertodtcopilot.state;

import com.toadfx.wintertodtcopilot.logic.Activity;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.SpotanimID;

/** Game IDs for the Wintertodt prison. */
public final class Ids
{
	/** The prison and the area around the door (same region the core Wintertodt plugin uses). */
	public static final int REGION = 6462;

	public static final int BRAZIER_UNLIT = ObjectID.WINT_BRAZIER;
	public static final int BRAZIER_BROKEN = ObjectID.WINT_BRAZIER_BROKEN;
	public static final int BRAZIER_LIT = ObjectID.WINT_BRAZIER_LIT;
	public static final int ROOTS = ObjectID.WINT_ROOTS;

	public static final int PYROMANCER = NpcID.WINT_WIZARD;
	public static final int PYROMANCER_DOWN = NpcID.WINT_WIZARD_DOWN;

	/**
	 * The snow attack. The game shows a falling-snow graphic over the 3x3 before it lands.
	 * Both of these are watched; whichever appears marks the area.
	 */
	public static final int SNOW_GRAPHIC = SpotanimID.WINT_AREA_ATTACK_SPOT;
	public static final int SNOW_OBJECT = ObjectID.CLANWARS_SNOWFALLING;
	public static final int SNOW_OBJECT_2 = ObjectID.WINT_AREA_ATTACK_SNOW;
	public static final int SNOW_OBJECT_3 = ObjectID.WINT_AREA_ATTACK_ICICLE;

	public static final int CRATE_VIAL = ObjectID.WINT_CHEST_VIAL;
	public static final int CRATE_TINDERBOX = ObjectID.WINT_CHEST_TINDERBOX;
	public static final int CRATE_KNIFE = ObjectID.WINT_CHEST_KNIFE;
	public static final int CRATE_HAMMER = ObjectID.WINT_CHEST_HAMMER;
	public static final int CRATE_AXE = ObjectID.WINT_CHEST_AXE;
	public static final int HERB_ROOTS = ObjectID.WINT_HERB_ROOTS;
	/** Ticks from the snow appearing to it landing (approximate). */
	public static final int SNOW_TICKS = 4;

	public static final int ROOT = ItemID.WINT_BRUMA_ROOT;
	public static final int KINDLING = ItemID.WINT_BRUMA_KINDLING;
	public static final int VIAL = ItemID.WINT_VIAL;
	public static final int HERB = ItemID.WINT_HERB;
	public static final int TORCH = ItemID.WINT_TORCH;
	public static final int TORCH_OFFHAND = ItemID.WINT_TORCH_OFFHAND;

	private Ids()
	{
	}

	public static boolean isSnowObject(int id)
	{
		return id == SNOW_OBJECT || id == SNOW_OBJECT_2 || id == SNOW_OBJECT_3;
	}

	public static boolean isCrateOrHerb(int id)
	{
		return id == CRATE_VIAL || id == CRATE_TINDERBOX || id == CRATE_KNIFE || id == CRATE_HAMMER || id == CRATE_AXE
			|| id == HERB_ROOTS;
	}

	/** Rejuvenation potion doses for an item id, or 0. */
	public static int doses(int itemId)
	{
		switch (itemId)
		{
			case ItemID.WINT_POTION4:
				return 4;
			case ItemID.WINT_POTION3:
				return 3;
			case ItemID.WINT_POTION2:
				return 2;
			case ItemID.WINT_POTION1:
				return 1;
			default:
				return 0;
		}
	}

	public static Activity activity(int anim)
	{
		switch (anim)
		{
			case AnimationID.HUMAN_WOODCUTTING_BRONZE_AXE:
			case AnimationID.HUMAN_WOODCUTTING_IRON_AXE:
			case AnimationID.HUMAN_WOODCUTTING_STEEL_AXE:
			case AnimationID.HUMAN_WOODCUTTING_BLACK_AXE:
			case AnimationID.HUMAN_WOODCUTTING_MITHRIL_AXE:
			case AnimationID.HUMAN_WOODCUTTING_ADAMANT_AXE:
			case AnimationID.HUMAN_WOODCUTTING_RUNE_AXE:
			case AnimationID.HUMAN_WOODCUTTING_GILDED_AXE:
			case AnimationID.HUMAN_WOODCUTTING_DRAGON_AXE:
			case AnimationID.HUMAN_WOODCUTTING_TRAILBLAZER_AXE_NO_INFERNAL:
			case AnimationID.HUMAN_WOODCUTTING_INFERNAL_AXE:
			case AnimationID.HUMAN_WOODCUTTING_3A_AXE:
			case AnimationID.HUMAN_WOODCUTTING_CRYSTAL_AXE:
			case AnimationID.HUMAN_OPENHEAVYCHEST:
			case AnimationID.HUMAN_WOODCUTTING_TRAILBLAZER_RELOADED_AXE_NO_INFERNAL:
			case AnimationID.HUMAN_WOODCUTTING_TRAILBLAZER_AXE:
			case AnimationID.HUMAN_WOODCUTTING_TRAILBLAZER_RELOADED_AXE:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_BRONZE:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_IRON:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_STEEL:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_BLACK:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_MITHRIL:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_ADAMANT:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_RUNE:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_DRAGON:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_CRYSTAL:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_CRYSTAL_INACTIVE:
			case AnimationID.FORESTRY_2H_AXE_CHOPPING_3A:
				return Activity.CHOPPING;
			case AnimationID.HUMAN_FLETCHING:
				return Activity.FLETCHING;
			case AnimationID.HUMAN_PICKUPTABLE:
				return Activity.FEEDING;
			case AnimationID.HUMAN_CREATEFIRE:
				return Activity.LIGHTING;
			case AnimationID.HUMAN_POH_BUILD:
			case AnimationID.HUMAN_POH_BUILD_IMCANDO_HAMMER:
				return Activity.FIXING;
			default:
				return null;
		}
	}
}
