package com.toadfx.wintertodtcopilot.overlay;

import com.toadfx.wintertodtcopilot.WintertodtCopilotConfig;
import com.toadfx.wintertodtcopilot.WintertodtCopilotPlugin;
import com.toadfx.wintertodtcopilot.logic.Instruction;
import com.toadfx.wintertodtcopilot.logic.Phase;
import com.toadfx.wintertodtcopilot.logic.Snapshot;
import com.toadfx.wintertodtcopilot.logic.Urgency;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/** The next-step box: what to do now and your points progress. */
public class StepOverlay extends OverlayPanel
{
	private static final Color MUTED = new Color(200, 200, 200);

	private final WintertodtCopilotPlugin plugin;
	private final WintertodtCopilotConfig config;

	@Inject
	public StepOverlay(WintertodtCopilotPlugin plugin, WintertodtCopilotConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_CENTER);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		Snapshot s = plugin.getSnapshot();
		Instruction step = plugin.getInstruction();
		if (!config.showStep() || s.phase == Phase.OUTSIDE || step.isEmpty())
		{
			return null;
		}
		panelComponent.setPreferredSize(new Dimension(260, 0));
		panelComponent.getChildren().add(TitleComponent.builder()
			.text("NEXT STEP · " + config.playStyle().shortName().toUpperCase())
			.color(config.stepColor())
			.build());
		Color color = step.getUrgency() == Urgency.NOW ? config.dangerColor()
			: step.getUrgency() == Urgency.SOON ? config.relightColor() : Color.WHITE;
		panelComponent.getChildren().add(TitleComponent.builder().text(step.getTitle()).color(color).build());
		if (!step.getDetail().isEmpty())
		{
			panelComponent.getChildren().add(LineComponent.builder().left(step.getDetail()).leftColor(MUTED).build());
		}
		return super.render(g);
	}
}
