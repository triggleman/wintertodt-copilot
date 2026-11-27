package com.toadfx.wintertodtcopilot;

import com.google.inject.Provides;
import com.toadfx.wintertodtcopilot.coach.Grader;
import com.toadfx.wintertodtcopilot.coach.PersonalBests;
import com.toadfx.wintertodtcopilot.coach.RoundRecord;
import com.toadfx.wintertodtcopilot.coach.Session;
import com.toadfx.wintertodtcopilot.logic.BrazierState;
import com.toadfx.wintertodtcopilot.logic.Instruction;
import com.toadfx.wintertodtcopilot.logic.Phase;
import com.toadfx.wintertodtcopilot.logic.Planner;
import com.toadfx.wintertodtcopilot.logic.PlannerSettings;
import com.toadfx.wintertodtcopilot.logic.Rewards;
import com.toadfx.wintertodtcopilot.logic.Snapshot;
import com.toadfx.wintertodtcopilot.logic.Target;
import com.toadfx.wintertodtcopilot.model.Loadout;
import com.toadfx.wintertodtcopilot.model.PlayStyle;
import com.toadfx.wintertodtcopilot.overlay.IdleFlashOverlay;
import com.toadfx.wintertodtcopilot.overlay.RoundOverlay;
import com.toadfx.wintertodtcopilot.overlay.SceneOverlay;
import com.toadfx.wintertodtcopilot.overlay.SessionOverlay;
import com.toadfx.wintertodtcopilot.overlay.StepOverlay;
import com.toadfx.wintertodtcopilot.overlay.WarmthOverlay;
import com.toadfx.wintertodtcopilot.state.GearCheck;
import com.toadfx.wintertodtcopilot.state.Ids;
import com.toadfx.wintertodtcopilot.state.RoundTracker;
import com.toadfx.wintertodtcopilot.ui.WintertodtCopilotPanel;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.Notifier;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.ImageUtil;

@PluginDescriptor(
	name = "Wintertodt Copilot",
	description = "Wintertodt: next-step guidance for mass worlds, play styles (max points, max XP, AFK, world hop), brazier alerts, reward maths and a report card after every round",
	tags = {"wintertodt", "firemaking", "minigame", "boss", "skilling", "copilot", "guide", "brazier", "bruma", "mass", "points"}
)
public class WintertodtCopilotPlugin extends Plugin
{
	private static final String KEY_HISTORY = "history";
	private static final String KEY_BESTS = "bests";
	private static final int HISTORY_MAX = 50;
	private static final Color CHAT = new Color(0xB0, 0x00, 0xA6);

	@Inject
	private Client client;

	@Inject
	private WintertodtCopilotConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private Notifier notifier;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ItemManager itemManager;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private StepOverlay stepOverlay;

	@Inject
	private RoundOverlay roundOverlay;

	@Inject
	private WarmthOverlay warmthOverlay;

	@Inject
	private SessionOverlay sessionOverlay;

	@Inject
	private SceneOverlay sceneOverlay;

	@Inject
	private IdleFlashOverlay idleFlashOverlay;

	private RoundTracker tracker;
	private final Planner planner = new Planner();
	private WintertodtCopilotPanel panel;
	private NavigationButton navButton;

	private volatile Snapshot snapshot = new Snapshot();
	private volatile Instruction instruction = Instruction.NONE;
	private volatile boolean flashAllowed;

	// Next-step target (outlined in the scene)
	private volatile GameObject targetObject;
	private volatile NPC targetNpc;

	private final Session session = new Session();
	private final List<RoundRecord> history = Collections.synchronizedList(new ArrayList<>());
	private volatile PersonalBests bests = new PersonalBests();
	private volatile RoundRecord lastRound;
	private volatile int kills = -1;
	private boolean historyLoaded;

	// Alert bookkeeping
	private Phase lastPhase = Phase.OUTSIDE;
	private int enteredTick = -1;
	private boolean bringChecked;
	private boolean warned500;
	private boolean warnedGoal;
	private boolean warnedIdle;
	private boolean warnedWarmth;
	private boolean warnedPyro;
	private boolean warnedStart;
	private BrazierState lastBrazier = BrazierState.UNKNOWN;
	private String lastChatStep = "";
	private int panelTick;

	@Provides
	WintertodtCopilotConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(WintertodtCopilotConfig.class);
	}

	@Override
	protected void startUp()
	{
		tracker = new RoundTracker(client);
		tracker.setOnRoundEnd(this::onRoundEnd);
		overlayManager.add(stepOverlay);
		overlayManager.add(roundOverlay);
		overlayManager.add(warmthOverlay);
		overlayManager.add(sessionOverlay);
		overlayManager.add(sceneOverlay);
		overlayManager.add(idleFlashOverlay);

		BufferedImage logo = ImageUtil.loadImageResource(WintertodtCopilotPlugin.class, "panel_logo.png");
		BufferedImage icon = ImageUtil.loadImageResource(WintertodtCopilotPlugin.class, "panel_icon.png");
		panel = new WintertodtCopilotPanel(this, config, configManager, logo);
		navButton = NavigationButton.builder()
			.tooltip("Wintertodt Copilot")
			.icon(icon)
			.priority(7)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		historyLoaded = false;
		if (client.getGameState() == GameState.LOGGED_IN)
		{
			loadHistory();
		}
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(stepOverlay);
		overlayManager.remove(roundOverlay);
		overlayManager.remove(warmthOverlay);
		overlayManager.remove(sessionOverlay);
		overlayManager.remove(sceneOverlay);
		overlayManager.remove(idleFlashOverlay);
		clientToolbar.removeNavigation(navButton);
		tracker = null;
		planner.reset();
		snapshot = new Snapshot();
		instruction = Instruction.NONE;
		targetObject = null;
		targetNpc = null;
	}

	// ------------------------------------------------------------------ events

	@Subscribe
	public void onGameStateChanged(GameStateChanged e)
	{
		if (tracker == null)
		{
			return;
		}
		GameState s = e.getGameState();
		if (s == GameState.LOADING || s == GameState.LOGIN_SCREEN || s == GameState.HOPPING)
		{
			tracker.clearScene();
		}
		if (s == GameState.LOGGED_IN && !historyLoaded)
		{
			loadHistory();
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned e)
	{
		if (tracker != null)
		{
			tracker.objectSpawned(e.getGameObject());
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned e)
	{
		if (tracker != null)
		{
			tracker.objectDespawned(e.getGameObject());
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned e)
	{
		if (tracker != null)
		{
			tracker.npcSpawned(e.getNpc());
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned e)
	{
		if (tracker != null)
		{
			tracker.npcDespawned(e.getNpc());
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged e)
	{
		if (tracker != null && e.getActor() != null && e.getActor() == client.getLocalPlayer() && tracker.inRegion())
		{
			tracker.animationChanged(e.getActor().getAnimation());
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage e)
	{
		if (tracker == null)
		{
			return;
		}
		if (e.getType() == ChatMessageType.GAMEMESSAGE || e.getType() == ChatMessageType.SPAM)
		{
			tracker.chat(e.getMessage());
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged e)
	{
		if (tracker == null)
		{
			return;
		}
		int id = e.getContainerId();
		if (id != InventoryID.INV && id != InventoryID.WORN)
		{
			return;
		}
		sortItems();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged e)
	{
		if (!WintertodtCopilotConfig.GROUP.equals(e.getGroup()))
		{
			return;
		}
		if (panel != null)
		{
			SwingUtilities.invokeLater(panel::syncSettings);
		}
	}

	@Subscribe
	public void onGameTick(GameTick t)
	{
		if (tracker == null)
		{
			return;
		}
		tracker.tick();
		Snapshot s = tracker.getSnapshot();
		snapshot = s;

		PlannerSettings settings = settings();
		Instruction step = planner.next(s, settings);
		instruction = step;
		updateTarget(s, settings, step);

		flashAllowed = s.phase == Phase.ROUND
			&& !(settings.style == PlayStyle.AFK && s.points >= settings.target() && s.roots == 0 && s.kindling == 0);
		alerts(s, settings, step);
		lastPhase = s.phase;

		if (++panelTick % 2 == 0 && panel != null)
		{
			SwingUtilities.invokeLater(panel::refresh);
		}
	}

	// ------------------------------------------------------------------ target

	/** Finds the object or NPC the step points at, for the scene outline. */
	private void updateTarget(Snapshot s, PlannerSettings settings, Instruction step)
	{
		Player me = client.getLocalPlayer();
		WorldPoint here = me == null ? null : me.getWorldLocation();
		GameObject obj = null;
		NPC npc = null;
		if (s.phase != Phase.OUTSIDE && here != null)
		{
			GameObject brazier = settings.style.solo() ? tracker.getHomeBrazier() : tracker.getMyBrazier();
			Target t = step.getTarget();
			switch (t)
			{
				case BRAZIER:
					obj = brazier;
					break;
				case UNLIT_BRAZIER:
					obj = tracker.nearestNeedingWork(here);
					break;
				case ROOTS:
					obj = nearest(tracker.getRoots(), brazier != null ? brazier.getWorldLocation() : here);
					break;
				case PYROMANCER:
					npc = settings.style.solo() ? tracker.nearestHurtPyromancer(here) : downNear(brazier);
					break;
				case CRATE_VIAL:
					obj = tracker.nearestFixture(Ids.CRATE_VIAL, here);
					break;
				case CRATE_TINDERBOX:
					obj = tracker.nearestFixture(Ids.CRATE_TINDERBOX, here);
					break;
				case CRATE_KNIFE:
					obj = tracker.nearestFixture(Ids.CRATE_KNIFE, here);
					break;
				case CRATE_HAMMER:
					obj = tracker.nearestFixture(Ids.CRATE_HAMMER, here);
					break;
				case CRATE_AXE:
					obj = tracker.nearestFixture(Ids.CRATE_AXE, here);
					break;
				case HERB:
					obj = tracker.nearestFixture(Ids.HERB_ROOTS, here);
					break;
				default:
					break;
			}
		}
		targetObject = obj;
		targetNpc = npc;
	}

	private NPC downNear(GameObject brazier)
	{
		if (brazier == null)
		{
			return null;
		}
		NPC best = null;
		int bestD = Integer.MAX_VALUE;
		for (NPC n : tracker.getPyromancers())
		{
			int d = n.getWorldLocation().distanceTo(brazier.getWorldLocation());
			if (n.getId() == Ids.PYROMANCER_DOWN && d < bestD)
			{
				bestD = d;
				best = n;
			}
		}
		return best;
	}

	private static GameObject nearest(List<GameObject> objects, WorldPoint from)
	{
		GameObject best = null;
		int bestD = Integer.MAX_VALUE;
		for (GameObject o : objects)
		{
			int d = o.getWorldLocation().distanceTo(from);
			if (d < bestD)
			{
				bestD = d;
				best = o;
			}
		}
		return best;
	}

	// ------------------------------------------------------------------ inventory

	private void sortItems()
	{
		ItemContainer inv = client.getItemContainer(InventoryID.INV);
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		int roots = 0;
		int kindling = 0;
		int used = 0;
		int doses = 0;
		int food = 0;
		int vials = 0;
		int herbs = 0;
		boolean axe = false;
		boolean knife = false;
		boolean tinder = false;
		boolean hammer = false;
		int warm = 0;
		boolean knifeLast = false;

		if (inv != null)
		{
			Item[] items = inv.getItems();
			if (items.length >= 28 && items[27].getId() > 0)
			{
				knifeLast = GearCheck.isKnife(itemManager.getItemComposition(items[27].getId()).getName());
			}
			for (Item item : items)
			{
				int id = item.getId();
				if (id <= 0)
				{
					continue;
				}
				used++;
				if (id == Ids.ROOT)
				{
					roots++;
					continue;
				}
				if (id == Ids.KINDLING)
				{
					kindling++;
					continue;
				}
				int d = Ids.doses(id);
				if (d > 0)
				{
					doses += d;
					continue;
				}
				if (id == Ids.VIAL)
				{
					vials++;
					continue;
				}
				if (id == Ids.HERB)
				{
					herbs++;
					continue;
				}
				ItemComposition c = itemManager.getItemComposition(id);
				String name = c.getName();
				axe |= GearCheck.isAxe(name);
				knife |= GearCheck.isKnife(name);
				tinder |= GearCheck.isTinderbox(name);
				hammer |= GearCheck.isHammer(name);
				if (isFood(c))
				{
					food += Math.max(1, item.getQuantity());
				}
			}
		}
		if (worn != null)
		{
			for (Item item : worn.getItems())
			{
				int id = item.getId();
				if (id <= 0)
				{
					continue;
				}
				String name = itemManager.getItemComposition(id).getName();
				axe |= GearCheck.isAxe(name);
				tinder |= GearCheck.isTinderbox(name);
				hammer |= GearCheck.isHammer(name);
				if (GearCheck.isWarm(name))
				{
					warm++;
				}
			}
		}
		tracker.setInventory(roots, kindling, Math.max(0, 28 - used), doses, food, vials, herbs);
		tracker.setGear(axe, knife, tinder, hammer, Math.min(4, warm));
		tracker.setKnifeInLastSlot(knifeLast);
	}

	private static boolean isFood(ItemComposition c)
	{
		String[] actions = c.getInventoryActions();
		if (actions == null)
		{
			return false;
		}
		for (String a : actions)
		{
			if ("Eat".equals(a))
			{
				return true;
			}
		}
		String name = c.getName() == null ? "" : c.getName().toLowerCase();
		return name.contains("brew");
	}

	// ------------------------------------------------------------------ alerts

	private void alerts(Snapshot s, PlannerSettings settings, Instruction step)
	{
		int tick = client.getTickCount();
		if (s.phase != Phase.OUTSIDE && lastPhase == Phase.OUTSIDE)
		{
			enteredTick = tick;
			bringChecked = false;
		}
		if (!bringChecked && s.phase != Phase.OUTSIDE && enteredTick >= 0 && tick - enteredTick >= 3)
		{
			bringChecked = true;
			if (config.bringReminder())
			{
				String missing = Loadout.missing(settings.style, s);
				if (!missing.isEmpty())
				{
					chat("For " + settings.style.shortName() + " you're missing: " + missing + ".");
				}
			}
		}

		if (s.phase == Phase.WAITING)
		{
			if (s.secondsToStart > 10)
			{
				warnedStart = false;
			}
			else if (!warnedStart && s.secondsToStart > 0 && config.notifyRoundStart())
			{
				warnedStart = true;
				notifier.notify("Wintertodt round starting in " + s.secondsToStart + " seconds");
			}
		}

		if (s.phase == Phase.ROUND && lastPhase != Phase.ROUND)
		{
			warned500 = false;
			warnedGoal = false;
			warnedIdle = false;
			warnedWarmth = false;
			warnedPyro = false;
			lastBrazier = s.myBrazier;
		}

		if (s.phase == Phase.ROUND)
		{
			int goal = settings.target();
			if (config.notifyGoal())
			{
				if (!warned500 && s.points >= Rewards.MINIMUM)
				{
					warned500 = true;
					chat("500 points - rewards and bonus XP locked in.");
				}
				if (!warnedGoal && goal > Rewards.MINIMUM && goal != Integer.MAX_VALUE && s.points >= goal)
				{
					warnedGoal = true;
					chat(String.format("Goal reached: %,d points (%s rewards).", s.points, Rewards.describe(s.points)));
				}
			}

			if (config.notifyBrazier() && s.myBrazier != lastBrazier)
			{
				if (s.myBrazier == BrazierState.BROKEN)
				{
					notifier.notify("Your brazier broke - repair it (+25)");
				}
				else if (s.myBrazier == BrazierState.UNLIT && lastBrazier == BrazierState.LIT)
				{
					notifier.notify("Your brazier went out - relight it (+25)");
				}
			}
			lastBrazier = s.myBrazier;

			if (s.warmth > settings.eatAt)
			{
				warnedWarmth = false;
			}
			else if (!warnedWarmth && config.notifyWarmth())
			{
				warnedWarmth = true;
				notifier.notify("Warmth " + s.warmth + "% - eat or drink a rejuvenation dose");
			}

			if (!s.pyromancerDown)
			{
				warnedPyro = false;
			}
			else if (!warnedPyro && s.canHeal() && config.notifyPyromancer())
			{
				warnedPyro = true;
				notifier.notify("Pyromancer down - heal her for 75 points");
			}

			int idleLimit = config.idleSeconds();
			boolean afkDone = settings.style == PlayStyle.AFK && s.points >= goal;
			if (tracker.getIdleTicks() == 0)
			{
				warnedIdle = false;
			}
			else if (idleLimit > 0 && !warnedIdle && !afkDone && tracker.getIdleTicks() * 0.6 >= idleLimit)
			{
				warnedIdle = true;
				notifier.notify("Wintertodt: you've stopped - " + step.getTitle());
			}
		}

		if (config.stepsInChat() && !step.isEmpty() && !step.getTitle().equals(lastChatStep))
		{
			lastChatStep = step.getTitle();
			if (s.phase == Phase.ROUND)
			{
				chat(step.getTitle());
			}
		}
	}

	// ------------------------------------------------------------------ rounds

	private void onRoundEnd(RoundRecord r)
	{
		PlannerSettings settings = settings();
		r.style = settings.style;
		r.goal = settings.target();
		Grader.grade(r);
		session.add(r);
		String record = bests.update(r);
		lastRound = r;
		history.add(0, r);
		while (history.size() > HISTORY_MAX)
		{
			history.remove(history.size() - 1);
		}
		saveHistory();
		kills = tracker.kills();

		if (config.reportCard())
		{
			if (r.subdued)
			{
				chat(String.format("Round over: %,d points · %s rewards · grade %s (%d) · %s", r.points,
					Rewards.describe(r.points), r.grade, r.score, r.duration()));
			}
			else
			{
				chat("You left before the end - those points don't count.");
			}
			for (String tip : r.tips)
			{
				chat("Tip: " + tip);
			}
			if (record != null)
			{
				chat(record);
			}
		}
	}

	public void resetSession()
	{
		session.reset();
		if (panel != null)
		{
			SwingUtilities.invokeLater(panel::refresh);
		}
	}

	// ------------------------------------------------------------------ storage

	private void loadHistory()
	{
		historyLoaded = true;
		history.clear();
		String raw = configManager.getRSProfileConfiguration(WintertodtCopilotConfig.GROUP, KEY_HISTORY);
		if (raw != null && !raw.isEmpty())
		{
			for (String line : raw.split("~"))
			{
				RoundRecord r = RoundRecord.parse(line);
				if (r != null)
				{
					Grader.grade(r);
					history.add(r);
				}
			}
		}
		lastRound = history.isEmpty() ? null : history.get(0);
		bests = PersonalBests.parse(configManager.getRSProfileConfiguration(WintertodtCopilotConfig.GROUP, KEY_BESTS));
	}

	private void saveHistory()
	{
		if (!historyLoaded)
		{
			return;
		}
		StringBuilder sb = new StringBuilder();
		synchronized (history)
		{
			for (RoundRecord r : history)
			{
				if (sb.length() > 0)
				{
					sb.append('~');
				}
				sb.append(r.serialize());
			}
		}
		configManager.setRSProfileConfiguration(WintertodtCopilotConfig.GROUP, KEY_HISTORY, sb.toString());
		configManager.setRSProfileConfiguration(WintertodtCopilotConfig.GROUP, KEY_BESTS, bests.serialize());
	}

	// ------------------------------------------------------------------ helpers

	private PlannerSettings settings()
	{
		PlannerSettings p = new PlannerSettings();
		p.style = config.playStyle();
		p.goal = config.pointsGoal();
		p.eatAt = config.eatAt();
		p.healPyromancers = config.healPyromancers();
		return p;
	}

	private void chat(String text)
	{
		String msg = ColorUtil.wrapWithColorTag("[Wintertodt Copilot] " + text, CHAT);
		chatMessageManager.queue(QueuedMessage.builder()
			.type(ChatMessageType.GAMEMESSAGE)
			.runeLiteFormattedMessage(msg)
			.build());
	}

	// ------------------------------------------------------------------ getters for overlays / panel

	public Snapshot getSnapshot()
	{
		return snapshot;
	}

	public Instruction getInstruction()
	{
		return instruction;
	}

	/** True during a round when the red idle screen may show (off once the AFK goal is done). */
	public boolean isFlashAllowed()
	{
		return flashAllowed;
	}

	public RoundTracker getTracker()
	{
		return tracker;
	}

	public GameObject getTargetObject()
	{
		return targetObject;
	}

	public NPC getTargetNpc()
	{
		return targetNpc;
	}

	public Session getSession()
	{
		return session;
	}

	public PersonalBests getBests()
	{
		return bests;
	}

	public RoundRecord getLastRound()
	{
		return lastRound;
	}

	public List<RoundRecord> getHistory()
	{
		synchronized (history)
		{
			return new ArrayList<>(history);
		}
	}

	public int getKills()
	{
		return kills;
	}

	public PlannerSettings currentSettings()
	{
		return settings();
	}
}
