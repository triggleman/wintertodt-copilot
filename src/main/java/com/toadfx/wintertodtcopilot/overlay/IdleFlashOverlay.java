package com.toadfx.wintertodtcopilot.overlay;

import com.toadfx.wintertodtcopilot.WintertodtCopilotConfig;
import com.toadfx.wintertodtcopilot.WintertodtCopilotPlugin;
import com.toadfx.wintertodtcopilot.logic.Activity;
import com.toadfx.wintertodtcopilot.state.RoundTracker;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Turns the whole game screen red while you're idle during a round. "Idle" follows the same rules
 * as RuneLite's core Wintertodt plugin (chopping, fletching, feeding, lighting and fixing all count
 * as busy, and pauses between feeds don't count), so it goes red exactly when that plugin says
 * Idle. It comes on at full strength, then pulses gently so you can still see the game.
 */
public class IdleFlashOverlay extends Overlay
{
	/** One full pulse every this many milliseconds. */
	private static final double PULSE_MS = 1000.0;

	private final Client client;
	private final WintertodtCopilotPlugin plugin;
	private final WintertodtCopilotConfig config;

	/** When you stopped, or 0 while you're busy. */
	private long idleSince;

	@Inject
	public IdleFlashOverlay(Client client, WintertodtCopilotPlugin plugin, WintertodtCopilotConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		setPriority(PRIORITY_LOW);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		if (!config.idleFlash() || !plugin.isFlashAllowed())
		{
			idleSince = 0;
			return null;
		}
		RoundTracker tracker = plugin.getTracker();
		boolean idle = tracker != null && tracker.getActivity() == Activity.IDLE;
		long now = System.currentTimeMillis();
		if (!idle)
		{
			idleSince = 0;
			return null;
		}
		if (idleSince == 0)
		{
			idleSince = now;
		}
		long idleFor = now - idleSince;
		if (idleFor < config.idleFlashDelay())
		{
			return null;
		}

		Color c = config.idleFlashColor();
		// Starts at full strength, then eases between 70% and 100% of the chosen alpha.
		double phase = ((idleFor - config.idleFlashDelay()) % (long) PULSE_MS) / PULSE_MS;
		double strength = 0.7 + 0.3 * (0.5 + 0.5 * Math.cos(phase * 2 * Math.PI));
		int alpha = (int) Math.round(c.getAlpha() * strength);
		g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha))));
		g.fillRect(0, 0, client.getCanvasWidth(), client.getCanvasHeight());
		return null;
	}
}
