package com.toadfx.wintertodtcopilot.state;

import com.toadfx.wintertodtcopilot.coach.RoundRecord;
import com.toadfx.wintertodtcopilot.logic.Activity;
import com.toadfx.wintertodtcopilot.logic.BrazierState;
import com.toadfx.wintertodtcopilot.logic.Phase;
import com.toadfx.wintertodtcopilot.logic.RoundClock;
import com.toadfx.wintertodtcopilot.logic.Snapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;

/**
 * Reads the game each tick and keeps the round's running totals. Client thread only; the
 * plugin hands a fresh {@link Snapshot} to the overlays.
 */
public class RoundTracker
{
	private static final Pattern NUMBER = Pattern.compile("(\\d[\\d,]*)");
	/** How close a brazier must be to count as "yours". */
	private static final int MY_BRAZIER_RANGE = 12;
	/** A pyromancer this close to your brazier counts as yours to heal. */
	private static final int PYRO_RANGE = 6;
	/** An outage on your brazier longer than this (ticks) counts as a missed relight. */
	private static final int MISSED_RELIGHT_TICKS = 15;

	private final Client client;

	// Scene
	private final List<GameObject> braziers = new ArrayList<>();
	private final List<GameObject> roots = new ArrayList<>();
	private final List<NPC> pyromancers = new ArrayList<>();
	/** Supply crates and sprouting roots (herbs). */
	private final List<GameObject> fixtures = new ArrayList<>();
	/** Snow centre -> tick it lands (or Integer.MAX_VALUE while its object is up). */
	private final Map<WorldPoint, Integer> snow = new HashMap<>();

	// Inventory & gear (set from container events)
	private int invRoots;
	private int invKindling;
	private int freeSlots = 28;
	private int doses;
	private int food;
	private int vials;
	private int herbs;
	private boolean axe;
	private boolean knife;
	private boolean tinderbox;
	private boolean hammer;
	private int warmItems;
	private boolean knifeInLastSlot;

	// Round state
	private Phase phase = Phase.OUTSIDE;
	private final RoundClock clock = new RoundClock();
	private RoundRecord current;
	private int roundStartTick;
	private int startXp;
	private int lastPoints;
	private int pointsAtLastTick;
	private int lastRoundPoints = -1;
	private int explainedThisTick;
	private int idleTicks;
	private int roundIdleTicks;
	private GameObject myBrazier;
	private BrazierState myState = BrazierState.UNKNOWN;
	private int outageStart = -1;
	private boolean outageCounted;
	/** Same rules as RuneLite's core Wintertodt plugin: set by animations and chat, idle after 3s. */
	private volatile Activity activity = Activity.IDLE;
	private long lastActionMillis;
	private boolean wasInRegion;
	private boolean pyroDown;
	/** A finished round waits a few ticks so the subdue XP is counted. */
	private RoundRecord pending;
	private int pendingTick;

	private Snapshot snapshot = new Snapshot();
	private Consumer<RoundRecord> onRoundEnd = r ->
	{
	};

	public RoundTracker(Client client)
	{
		this.client = client;
	}

	public void setOnRoundEnd(Consumer<RoundRecord> listener)
	{
		this.onRoundEnd = listener;
	}

	public Snapshot getSnapshot()
	{
		return snapshot;
	}

	public RoundRecord getCurrent()
	{
		return current;
	}

	public int getIdleTicks()
	{
		return idleTicks;
	}

	// ------------------------------------------------------------------ scene events

	public void clearScene()
	{
		braziers.clear();
		roots.clear();
		pyromancers.clear();
		fixtures.clear();
		snow.clear();
		myBrazier = null;
	}

	public void objectSpawned(GameObject o)
	{
		int id = o.getId();
		if (id == Ids.BRAZIER_LIT || id == Ids.BRAZIER_UNLIT || id == Ids.BRAZIER_BROKEN)
		{
			braziers.add(o);
		}
		else if (id == Ids.ROOTS)
		{
			roots.add(o);
		}
		else if (Ids.isCrateOrHerb(id))
		{
			fixtures.add(o);
		}
		else if (Ids.isSnowObject(id) && inRegion())
		{
			snow.put(o.getWorldLocation(), Integer.MAX_VALUE);
		}
	}

	public void objectDespawned(GameObject o)
	{
		braziers.remove(o);
		roots.remove(o);
		fixtures.remove(o);
		if (Ids.isSnowObject(o.getId()))
		{
			snow.remove(o.getWorldLocation());
		}
		if (o == myBrazier)
		{
			myBrazier = null;
		}
	}

	public void snowGraphic(WorldPoint centre)
	{
		if (centre != null && inRegion())
		{
			snow.put(centre, client.getTickCount() + Ids.SNOW_TICKS);
		}
	}

	public void npcSpawned(NPC npc)
	{
		int id = npc.getId();
		if (id == Ids.PYROMANCER || id == Ids.PYROMANCER_DOWN)
		{
			pyromancers.add(npc);
		}
	}

	public void npcDespawned(NPC npc)
	{
		pyromancers.remove(npc);
	}

	public List<GameObject> getBraziers()
	{
		return braziers;
	}

	public List<GameObject> getRoots()
	{
		return roots;
	}

	public List<NPC> getPyromancers()
	{
		return pyromancers;
	}

	public Map<WorldPoint, Integer> getSnow()
	{
		return snow;
	}

	public GameObject getMyBrazier()
	{
		return myBrazier;
	}

	/** The south-west brazier, Solo's home: the one with the lowest x + y. */
	public GameObject getHomeBrazier()
	{
		GameObject best = null;
		int bestSum = Integer.MAX_VALUE;
		for (GameObject b : braziers)
		{
			WorldPoint p = b.getWorldLocation();
			int sum = p.getX() + p.getY();
			if (sum < bestSum)
			{
				bestSum = sum;
				best = b;
			}
		}
		return best;
	}

	/** The closest brazier that's out or broken, or null. */
	public GameObject nearestNeedingWork(WorldPoint from)
	{
		GameObject best = null;
		int bestD = Integer.MAX_VALUE;
		for (GameObject b : braziers)
		{
			if (b.getId() == Ids.BRAZIER_LIT || from == null)
			{
				continue;
			}
			int d = b.getWorldLocation().distanceTo(from);
			if (d < bestD)
			{
				bestD = d;
				best = b;
			}
		}
		return best;
	}

	/** The closest crate or herb patch with this object id, or null. */
	public GameObject nearestFixture(int id, WorldPoint from)
	{
		GameObject best = null;
		int bestD = Integer.MAX_VALUE;
		for (GameObject o : fixtures)
		{
			if (o.getId() != id || from == null)
			{
				continue;
			}
			int d = o.getWorldLocation().distanceTo(from);
			if (d < bestD)
			{
				bestD = d;
				best = o;
			}
		}
		return best;
	}

	/** A pyromancer that's down, or showing a damaged health bar. */
	public static boolean isHurt(NPC n)
	{
		if (n.getId() == Ids.PYROMANCER_DOWN)
		{
			return true;
		}
		int ratio = n.getHealthRatio();
		int scale = n.getHealthScale();
		return ratio >= 0 && scale > 0 && ratio < scale;
	}

	/** The closest hurt or downed pyromancer, or null. */
	public NPC nearestHurtPyromancer(WorldPoint from)
	{
		NPC best = null;
		int bestD = Integer.MAX_VALUE;
		for (NPC n : pyromancers)
		{
			if (!isHurt(n) || from == null)
			{
				continue;
			}
			int d = n.getWorldLocation().distanceTo(from);
			if (d < bestD)
			{
				bestD = d;
				best = n;
			}
		}
		return best;
	}

	// ------------------------------------------------------------------ inventory

	/** Called from the plugin after it has sorted the inventory and equipment. */
	public void setInventory(int roots, int kindling, int free, int doses, int food, int vials, int herbs)
	{
		if (phase == Phase.ROUND && current != null)
		{
			int dK = kindling - invKindling;
			int dR = roots - invRoots;
			int fletched = Math.max(0, dK);
			int fedRoots = Math.max(0, -dR - fletched);
			int fedKindling = Math.max(0, -dK);
			current.rootsFed += fedRoots;
			current.kindlingFed += fedKindling;
			explainedThisTick += fedRoots * 10 + fedKindling * 25;
		}
		if (roots == 0 && activity == Activity.FLETCHING)
		{
			activity = Activity.IDLE;
		}
		else if (roots == 0 && kindling == 0 && activity == Activity.FEEDING)
		{
			activity = Activity.IDLE;
		}
		this.invRoots = roots;
		this.invKindling = kindling;
		this.freeSlots = free;
		this.doses = doses;
		this.food = food;
		this.vials = vials;
		this.herbs = herbs;
	}

	public void setKnifeInLastSlot(boolean knifeInLastSlot)
	{
		this.knifeInLastSlot = knifeInLastSlot;
	}

	public void setGear(boolean axe, boolean knife, boolean tinderbox, boolean hammer, int warmItems)
	{
		this.axe = axe;
		this.knife = knife;
		this.tinderbox = tinderbox;
		this.hammer = hammer;
		this.warmItems = warmItems;
	}

	// ------------------------------------------------------------------ chat

	public void chat(String message)
	{
		if (!inRegion())
		{
			return;
		}
		activityFromChat(message);
		if (phase != Phase.ROUND || current == null)
		{
			return;
		}
		if (message.startsWith("You light the brazier"))
		{
			current.lights++;
			explainedThisTick += 25;
		}
		else if (message.startsWith("You fix the brazier"))
		{
			current.repairs++;
			explainedThisTick += 25;
		}
		else if (message.startsWith("The freezing cold attack"))
		{
			current.snowHits++;
		}
		else if (message.startsWith("The brazier is broken and shrapnel"))
		{
			current.brazierHits++;
		}
	}

	/** The core Wintertodt plugin's activity rules for chat messages. */
	private void activityFromChat(String m)
	{
		if (m.startsWith("You carefully fletch the root"))
		{
			setActivity(Activity.FLETCHING);
			return;
		}
		boolean damage = m.startsWith("The cold of") || m.startsWith("The freezing cold attack")
			|| m.startsWith("The brazier is broken and shrapnel");
		if (damage)
		{
			// Damage interrupts everything except chopping.
			if (activity != Activity.CHOPPING)
			{
				activity = Activity.IDLE;
			}
			return;
		}
		if (m.startsWith("You have run out of bruma roots") || m.startsWith("Your inventory is too full")
			|| m.startsWith("The brazier has gone out.") || m.startsWith("You fix the brazier")
			|| m.startsWith("You light the brazier"))
		{
			activity = Activity.IDLE;
		}
	}

	/** Called on every animation change of your own player while in the Wintertodt area. */
	public void animationChanged(int animation)
	{
		Activity a = Ids.activity(animation);
		if (a != null)
		{
			setActivity(a);
		}
	}

	private void setActivity(Activity a)
	{
		activity = a;
		lastActionMillis = System.currentTimeMillis();
	}

	public Activity getActivity()
	{
		return activity;
	}

	// ------------------------------------------------------------------ tick

	public void tick()
	{
		Player me = client.getLocalPlayer();
		int tick = client.getTickCount();
		boolean inRegion = inRegion();

		int energy = -1;
		int points = 0;
		int warmth = 100;
		int respawn = 0;
		if (inRegion)
		{
			energy = readNumber(InterfaceID.WintStatus.ENERGY);
			if (energy < 0)
			{
				energy = readNumber(InterfaceID.WintStatus.ENERGY_TITLE);
			}
			points = Math.max(0, readNumber(InterfaceID.WintStatus.POINTS));
			warmth = Math.max(0, Math.min(100, client.getVarbitValue(VarbitID.WINT_WARMTH) / 10));
			respawn = client.getVarbitValue(VarbitID.WINT_TRANSMIT_RESPAWNDELAY);
		}

		Phase next;
		if (!inRegion)
		{
			next = Phase.OUTSIDE;
		}
		else if (respawn > 0 || energy == 0)
		{
			next = Phase.WAITING;
		}
		else if (energy < 0)
		{
			// HUD not readable this tick: keep what we had rather than ending the round.
			next = phase == Phase.ROUND ? Phase.ROUND : Phase.WAITING;
		}
		else
		{
			next = Phase.ROUND;
		}

		// Transitions
		flushPending(tick, false);
		if (phase == Phase.ROUND && next != Phase.ROUND)
		{
			endRound(next != Phase.OUTSIDE, tick);
		}
		if (next == Phase.ROUND && phase != Phase.ROUND)
		{
			flushPending(tick, true);
			startRound(tick);
		}
		if (next == Phase.OUTSIDE && phase != Phase.OUTSIDE)
		{
			lastRoundPoints = -1;
		}
		phase = next;

		// Snow expiry
		for (Iterator<Map.Entry<WorldPoint, Integer>> it = snow.entrySet().iterator(); it.hasNext(); )
		{
			if (it.next().getValue() < tick)
			{
				it.remove();
			}
		}

		WorldPoint pos = me == null ? null : me.getWorldLocation();
		updateActivity(me, inRegion);
		updateMyBrazier(pos, tick);

		if (phase == Phase.ROUND && current != null)
		{
			clock.sample(tick, energy);
			if (points > lastPoints)
			{
				lastPoints = points;
			}
			// Points this tick that inventory and chat don't explain: heals are 75 each.
			int delta = points - pointsAtLastTick;
			int unexplained = delta - explainedThisTick;
			if (pointsAtLastTick > 0 && unexplained >= 75)
			{
				current.heals += unexplained / 75;
			}
			if (current.fiveHundredAt < 0 && points >= 500)
			{
				current.fiveHundredAt = (int) Math.round((tick - roundStartTick) * 0.6);
			}
			if (idleTicks > 3)
			{
				roundIdleTicks++;
				current.idleSeconds = (int) Math.round(roundIdleTicks * 0.6);
			}
		}
		pointsAtLastTick = points;
		explainedThisTick = 0;

		Snapshot s = new Snapshot();
		s.phase = phase;
		s.energy = energy;
		s.points = phase == Phase.ROUND ? points : 0;
		s.warmth = warmth;
		s.secondsToStart = respawn * 30 / 50;
		s.secondsLeft = phase == Phase.ROUND ? clock.secondsLeft() : -1;
		s.roots = invRoots;
		s.kindling = invKindling;
		s.freeSlots = freeSlots;
		s.potionDoses = doses;
		s.food = food;
		s.unfinishedPotions = vials;
		s.herbs = herbs;
		s.axe = axe;
		s.knife = knife;
		s.tinderbox = tinderbox;
		s.hammer = hammer;
		s.warmItems = warmItems;
		s.knifeInLastSlot = knifeInLastSlot;
		s.myBrazier = myState;
		GameObject home = getHomeBrazier();
		s.homeBrazier = home == null ? BrazierState.UNKNOWN : stateOf(home.getId());
		s.brazierCount = braziers.size();
		s.braziersNeedingWork = braziers.size() - countLit();
		s.litBraziers = countLit();
		for (NPC n : pyromancers)
		{
			if (isHurt(n))
			{
				s.pyromancerHurt = true;
			}
		}
		s.pyromancerDown = pyroDown;
		s.activity = activity;
		s.lastRoundPoints = lastRoundPoints;
		if (pos != null)
		{
			for (Map.Entry<WorldPoint, Integer> e : snow.entrySet())
			{
				WorldPoint c = e.getKey();
				if (c.getPlane() == pos.getPlane() && Math.abs(c.getX() - pos.getX()) <= 1 && Math.abs(c.getY() - pos.getY()) <= 1)
				{
					s.onSnow = true;
					s.snowTicks = e.getValue() == Integer.MAX_VALUE ? -1 : Math.max(0, e.getValue() - tick);
				}
			}
		}
		snapshot = s;
	}

	private void startRound(int tick)
	{
		current = new RoundRecord();
		roundStartTick = tick;
		startXp = client.getSkillExperience(Skill.FIREMAKING);
		lastPoints = 0;
		pointsAtLastTick = 0;
		clock.reset();
		outageStart = -1;
		outageCounted = false;
		idleTicks = 0;
		roundIdleTicks = 0;
	}

	private void endRound(boolean subdued, int tick)
	{
		RoundRecord r = current;
		current = null;
		clock.reset();
		if (r == null)
		{
			return;
		}
		r.endedAt = System.currentTimeMillis();
		r.subdued = subdued;
		r.points = lastPoints;
		r.seconds = (int) Math.round((tick - roundStartTick) * 0.6);
		lastRoundPoints = subdued ? r.points : -1;
		// A round under 20 seconds is a join at the very end; don't report it.
		if (r.seconds >= 20)
		{
			pending = r;
			pendingTick = tick + 3;
		}
	}

	private void flushPending(int tick, boolean force)
	{
		if (pending != null && (force || tick >= pendingTick))
		{
			RoundRecord r = pending;
			pending = null;
			r.firemakingXp = Math.max(0, client.getSkillExperience(Skill.FIREMAKING) - startXp);
			onRoundEnd.accept(r);
		}
	}

	private void updateActivity(Player me, boolean inRegion)
	{
		if (inRegion != wasInRegion)
		{
			// Core plugin resets to idle when entering or leaving.
			activity = Activity.IDLE;
			lastActionMillis = 0;
			wasInRegion = inRegion;
		}
		if (me != null && activity != Activity.IDLE && me.getAnimation() == -1 && lastActionMillis > 0
			&& System.currentTimeMillis() - lastActionMillis >= 3000)
		{
			activity = Activity.IDLE;
		}
		if (phase == Phase.ROUND && activity == Activity.IDLE)
		{
			idleTicks++;
		}
		else
		{
			idleTicks = 0;
		}
	}

	private void updateMyBrazier(WorldPoint pos, int tick)
	{
		if (pos == null)
		{
			return;
		}
		GameObject nearest = null;
		int best = Integer.MAX_VALUE;
		for (GameObject b : braziers)
		{
			int d = b.getWorldLocation().distanceTo(pos);
			if (d < best)
			{
				best = d;
				nearest = b;
			}
		}
		if (nearest != null && best <= MY_BRAZIER_RANGE)
		{
			// Keep the same spot when the object is swapped (lit -> unlit -> broken).
			myBrazier = nearest;
		}
		else if (myBrazier != null && myBrazier.getWorldLocation().distanceTo(pos) > MY_BRAZIER_RANGE * 2)
		{
			myBrazier = null;
		}
		BrazierState state = myBrazier == null ? BrazierState.UNKNOWN : stateOf(myBrazier.getId());

		if (phase == Phase.ROUND && current != null)
		{
			if (state.needsWork() && !myState.needsWork())
			{
				outageStart = tick;
				outageCounted = false;
			}
			if (state.needsWork() && outageStart >= 0 && !outageCounted && tick - outageStart > MISSED_RELIGHT_TICKS
				&& (state == BrazierState.UNLIT ? tinderbox : hammer))
			{
				current.missedRelights++;
				outageCounted = true;
			}
			if (!state.needsWork())
			{
				outageStart = -1;
			}
		}
		myState = state;

		pyroDown = false;
		if (myBrazier != null)
		{
			WorldPoint b = myBrazier.getWorldLocation();
			for (NPC n : pyromancers)
			{
				if (n.getId() == Ids.PYROMANCER_DOWN && n.getWorldLocation().distanceTo(b) <= PYRO_RANGE)
				{
					pyroDown = true;
				}
			}
		}
	}

	public static BrazierState stateOf(int id)
	{
		if (id == Ids.BRAZIER_LIT)
		{
			return BrazierState.LIT;
		}
		if (id == Ids.BRAZIER_UNLIT)
		{
			return BrazierState.UNLIT;
		}
		if (id == Ids.BRAZIER_BROKEN)
		{
			return BrazierState.BROKEN;
		}
		return BrazierState.UNKNOWN;
	}

	private int countLit()
	{
		int lit = 0;
		for (GameObject b : braziers)
		{
			if (b.getId() == Ids.BRAZIER_LIT)
			{
				lit++;
			}
		}
		return lit;
	}

	public boolean inRegion()
	{
		Player me = client.getLocalPlayer();
		return me != null && me.getWorldLocation().getRegionID() == Ids.REGION;
	}

	public int kills()
	{
		return client.getVarpValue(VarPlayerID.TOTAL_WINTERTODT_KILLS);
	}

	private int readNumber(int componentId)
	{
		Widget w = client.getWidget(componentId);
		if (w == null || w.isHidden())
		{
			return -1;
		}
		return parseNumber(w.getText());
	}

	/** First number in a widget's text, ignoring colour tags; -1 if none. */
	public static int parseNumber(String text)
	{
		if (text == null)
		{
			return -1;
		}
		Matcher m = NUMBER.matcher(text.replaceAll("<[^>]*>", " "));
		if (!m.find())
		{
			return -1;
		}
		try
		{
			return Integer.parseInt(m.group(1).replace(",", ""));
		}
		catch (NumberFormatException e)
		{
			return -1;
		}
	}
}
