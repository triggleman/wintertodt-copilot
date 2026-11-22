package com.toadfx.wintertodtcopilot.overlay;

import com.toadfx.wintertodtcopilot.WintertodtCopilotConfig;
import com.toadfx.wintertodtcopilot.WintertodtCopilotPlugin;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/** Pulses the whole game screen red while you're idle during a round. */
public class IdleFlashOverlay extends Overlay
{
	/** One full pulse (fade in and out) every this many milliseconds. */
	private static final double PULSE_MS = 1200.0;

	private final Client client;
	private final WintertodtCopilotPlugin plugin;
	private final WintertodtCopilotConfig config;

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
		if (!config.idleFlash() || !plugin.isIdle())
		{
			return null;
		}
		Color c = config.idleFlashColor();
		// Ease between 40% and 100% of the chosen alpha so it's noticeable but not blinding.
		double phase = (System.currentTimeMillis() % (long) PULSE_MS) / PULSE_MS;
		double strength = 0.4 + 0.6 * (0.5 - 0.5 * Math.cos(phase * 2 * Math.PI));
		int alpha = (int) Math.round(c.getAlpha() * strength);
		g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alpha))));
		g.fillRect(0, 0, client.getCanvasWidth(), client.getCanvasHeight());
		return null;
	}
}
