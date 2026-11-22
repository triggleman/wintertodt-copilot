package com.toadfx.wintertodtcopilot.overlay;

import com.toadfx.wintertodtcopilot.WintertodtCopilotConfig;
import com.toadfx.wintertodtcopilot.WintertodtCopilotPlugin;
import com.toadfx.wintertodtcopilot.coach.Session;
import com.toadfx.wintertodtcopilot.logic.Phase;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;

/** Games, average points, rewards and XP per hour this session. */
public class SessionOverlay extends OverlayPanel
{
	private static final Color ICE = new Color(127, 212, 255);

	private final WintertodtCopilotPlugin plugin;
	private final WintertodtCopilotConfig config;

	@Inject
	public SessionOverlay(WintertodtCopilotPlugin plugin, WintertodtCopilotConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.BOTTOM_RIGHT);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		Session session = plugin.getSession();
		if (!config.showSessionBox() || plugin.getSnapshot().phase == Phase.OUTSIDE || session.getGames() == 0)
		{
			return null;
		}
		panelComponent.setPreferredSize(new Dimension(170, 0));
		panelComponent.getChildren().add(LineComponent.builder().left("Session · " + session.getGames() + " games").leftColor(ICE).build());
		panelComponent.getChildren().add(LineComponent.builder().left("Avg points").right(String.format("%,d", session.averagePoints())).build());
		panelComponent.getChildren().add(LineComponent.builder().left("Rewards").right(String.valueOf(session.getRewards())).build());
		panelComponent.getChildren().add(LineComponent.builder().left("Rewards/hr").right(String.format("%.0f", session.rewardsPerHour())).build());
		panelComponent.getChildren().add(LineComponent.builder().left("FM XP/hr").right(String.format("%,.0fk", session.xpPerHour() / 1000)).build());
		return super.render(g);
	}
}
