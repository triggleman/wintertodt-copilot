package com.toadfx.wintertodtcopilot.overlay;

import com.toadfx.wintertodtcopilot.WintertodtCopilotConfig;
import com.toadfx.wintertodtcopilot.WintertodtCopilotPlugin;
import com.toadfx.wintertodtcopilot.logic.BrazierState;
import com.toadfx.wintertodtcopilot.logic.Phase;
import com.toadfx.wintertodtcopilot.logic.Rewards;
import com.toadfx.wintertodtcopilot.logic.Snapshot;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.ProgressBarComponent;

/** Energy, points, rewards so far, round end estimate and brazier status. */
public class RoundOverlay extends OverlayPanel
{
	private static final Color ICE = new Color(127, 212, 255);
	private static final Color GOOD = new Color(63, 191, 111);

	private final WintertodtCopilotPlugin plugin;
	private final WintertodtCopilotConfig config;

	@Inject
	public RoundOverlay(WintertodtCopilotPlugin plugin, WintertodtCopilotConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		Snapshot s = plugin.getSnapshot();
		if (!config.showRoundBox() || s.phase == Phase.OUTSIDE)
		{
			return null;
		}
		panelComponent.setPreferredSize(new Dimension(190, 0));

		if (s.phase == Phase.WAITING)
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Next round").leftColor(ICE)
				.right(s.secondsToStart > 0 ? s.secondsToStart / 60 + ":" + String.format("%02d", s.secondsToStart % 60) : "soon")
				.rightColor(config.relightColor())
				.build());
			if (s.lastRoundPoints >= 0)
			{
				panelComponent.getChildren().add(LineComponent.builder()
					.left("Last round").right(String.format("%,d", s.lastRoundPoints)).build());
			}
			return super.render(g);
		}

		panelComponent.getChildren().add(LineComponent.builder()
			.left("Wintertodt energy").leftColor(ICE)
			.right(s.energy + "%")
			.build());
		ProgressBarComponent bar = new ProgressBarComponent();
		bar.setMaximum(100);
		bar.setValue(Math.max(0, s.energy));
		bar.setForegroundColor(ICE);
		bar.setBackgroundColor(new Color(27, 37, 48));
		bar.setLabelDisplayMode(ProgressBarComponent.LabelDisplayMode.TEXT_ONLY);
		bar.setCenterLabel("");
		panelComponent.getChildren().add(bar);

		int goal = plugin.currentSettings().target();
		String target = goal == Integer.MAX_VALUE ? "" : " / " + String.format("%,d", goal);
		panelComponent.getChildren().add(LineComponent.builder()
			.left("Points")
			.right(String.format("%,d", s.points) + target)
			.rightColor(s.points >= Rewards.MINIMUM ? GOOD : Color.WHITE)
			.build());
		panelComponent.getChildren().add(LineComponent.builder()
			.left("Rewards now").right(Rewards.describe(s.points)).build());
		if (s.secondsLeft >= 0)
		{
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Round ends in")
				.right("~" + s.secondsLeft / 60 + ":" + String.format("%02d", s.secondsLeft % 60))
				.rightColor(config.relightColor())
				.build());
		}
		panelComponent.getChildren().add(LineComponent.builder()
			.left("Braziers lit").right(s.litBraziers + " / 4")
			.rightColor(s.litBraziers >= 3 ? config.litColor() : config.relightColor())
			.build());
		if (s.myBrazier != BrazierState.UNKNOWN)
		{
			Color c = s.myBrazier == BrazierState.LIT ? config.litColor()
				: s.myBrazier == BrazierState.BROKEN ? config.dangerColor() : config.relightColor();
			panelComponent.getChildren().add(LineComponent.builder()
				.left("Your brazier").right(s.myBrazier.name().charAt(0) + s.myBrazier.name().substring(1).toLowerCase())
				.rightColor(c)
				.build());
		}
		return super.render(g);
	}
}
