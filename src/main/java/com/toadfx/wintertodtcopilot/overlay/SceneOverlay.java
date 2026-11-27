package com.toadfx.wintertodtcopilot.overlay;

import com.toadfx.wintertodtcopilot.WintertodtCopilotConfig;
import com.toadfx.wintertodtcopilot.WintertodtCopilotPlugin;
import com.toadfx.wintertodtcopilot.logic.Instruction;
import com.toadfx.wintertodtcopilot.logic.Phase;
import com.toadfx.wintertodtcopilot.logic.Snapshot;
import com.toadfx.wintertodtcopilot.logic.Target;
import com.toadfx.wintertodtcopilot.state.Ids;
import com.toadfx.wintertodtcopilot.state.RoundTracker;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.util.ArrayList;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.NPC;
import net.runelite.api.Point;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

/** Brazier outlines, your next target and downed pyromancers. */
public class SceneOverlay extends Overlay
{
	private final Client client;
	private final WintertodtCopilotPlugin plugin;
	private final WintertodtCopilotConfig config;

	@Inject
	public SceneOverlay(Client client, WintertodtCopilotPlugin plugin, WintertodtCopilotConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		RoundTracker tracker = plugin.getTracker();
		Snapshot s = plugin.getSnapshot();
		if (tracker == null || s.phase == Phase.OUTSIDE)
		{
			return null;
		}
		Instruction step = plugin.getInstruction();
		boolean showTarget = config.highlightTarget() && step.getTarget() != Target.NONE;
		GameObject targetObj = showTarget ? plugin.getTargetObject() : null;
		NPC targetNpc = showTarget ? plugin.getTargetNpc() : null;
		String targetLabel = shortLabel(step.getTitle());
		boolean targetIsBrazier = false;

		for (GameObject b : new ArrayList<>(tracker.getBraziers()))
		{
			boolean isMine = b == targetObj;
			targetIsBrazier |= isMine;
			if (!config.highlightBrazier() && !isMine)
			{
				continue;
			}
			Color c;
			String label = null;
			if (isMine)
			{
				c = config.stepColor();
				label = targetLabel;
			}
			else if (b.getId() == Ids.BRAZIER_LIT)
			{
				c = config.litColor();
			}
			else if (b.getId() == Ids.BRAZIER_BROKEN)
			{
				c = config.dangerColor();
				label = "Broken";
			}
			else
			{
				c = config.relightColor();
				label = "Unlit";
			}
			outline(g, b.getConvexHull(), c, isMine ? 3f : 2f);
			if (label != null && (isMine || s.phase == Phase.ROUND))
			{
				text(g, b.getCanvasTextLocation(g, label, 200), label, c);
			}
		}

		// Roots, crates, herbs: whatever the step points at that isn't a brazier.
		if (targetObj != null && !targetIsBrazier)
		{
			outline(g, targetObj.getConvexHull(), config.stepColor(), 2.5f);
			text(g, targetObj.getCanvasTextLocation(g, targetLabel, 120), targetLabel, config.stepColor());
		}
		if (targetNpc != null && targetNpc.getId() != Ids.PYROMANCER_DOWN)
		{
			// A damaged (not yet down) pyromancer in Solo.
			outline(g, targetNpc.getConvexHull(), config.stepColor(), 2f);
			String label = "Heal +75";
			text(g, targetNpc.getCanvasTextLocation(g, label, targetNpc.getLogicalHeight() + 40), label, config.stepColor());
		}

		if (s.phase == Phase.ROUND)
		{
			for (NPC n : new ArrayList<>(tracker.getPyromancers()))
			{
				if (n.getId() != Ids.PYROMANCER_DOWN)
				{
					continue;
				}
				Color c = n == targetNpc ? config.stepColor() : config.dangerColor();
				outline(g, n.getConvexHull(), c, 2f);
				String label = "Down · heal +75";
				text(g, n.getCanvasTextLocation(g, label, n.getLogicalHeight() + 40), label, c);
			}
		}

		return null;
	}

	private static String shortLabel(String title)
	{
		int cut = title.indexOf(" (");
		return cut > 0 ? title.substring(0, cut) : title;
	}

	private static void outline(Graphics2D g, Shape shape, Color c, float width)
	{
		if (shape == null)
		{
			return;
		}
		OverlayUtil.renderPolygon(g, shape, c, new Color(c.getRed(), c.getGreen(), c.getBlue(), 40), new BasicStroke(width));
	}

	private static void text(Graphics2D g, Point p, String text, Color c)
	{
		if (p != null)
		{
			OverlayUtil.renderTextLocation(g, p, text, c);
		}
	}
}
