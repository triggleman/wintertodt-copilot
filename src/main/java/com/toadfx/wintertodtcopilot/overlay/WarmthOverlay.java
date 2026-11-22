package com.toadfx.wintertodtcopilot.overlay;

import com.toadfx.wintertodtcopilot.WintertodtCopilotConfig;
import com.toadfx.wintertodtcopilot.WintertodtCopilotPlugin;
import com.toadfx.wintertodtcopilot.logic.Phase;
import com.toadfx.wintertodtcopilot.logic.Snapshot;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;

/** Warmth, healing left and what's in your bag. */
public class WarmthOverlay extends OverlayPanel
{
	private static final Color MUTED = new Color(200, 200, 200);

	private final WintertodtCopilotPlugin plugin;
	private final WintertodtCopilotConfig config;

	@Inject
	public WarmthOverlay(WintertodtCopilotPlugin plugin, WintertodtCopilotConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_RIGHT);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		Snapshot s = plugin.getSnapshot();
		if (!config.showWarmthBox() || s.phase != Phase.ROUND)
		{
			return null;
		}
		panelComponent.setPreferredSize(new Dimension(170, 0));
		int eatAt = config.eatAt();
		Color c = s.warmth <= Math.max(15, eatAt / 2) ? config.dangerColor() : s.warmth <= eatAt ? config.relightColor() : Color.WHITE;
		panelComponent.getChildren().add(LineComponent.builder().left("Warmth").right(s.warmth + "%").rightColor(c).build());
		String heal = s.potionDoses + " doses" + (s.food > 0 ? " + " + s.food + " food" : "");
		panelComponent.getChildren().add(LineComponent.builder().left("Eat at " + eatAt + "%").leftColor(MUTED).right(heal).rightColor(MUTED).build());
		panelComponent.getChildren().add(LineComponent.builder()
			.left("Bag").leftColor(MUTED)
			.right(s.kindling + " kindling · " + s.roots + " roots")
			.rightColor(MUTED)
			.build());
		return super.render(g);
	}
}
