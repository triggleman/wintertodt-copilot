package com.toadfx.wintertodtcopilot.ui;

import com.toadfx.wintertodtcopilot.WintertodtCopilotConfig;
import com.toadfx.wintertodtcopilot.WintertodtCopilotPlugin;
import com.toadfx.wintertodtcopilot.coach.PersonalBests;
import com.toadfx.wintertodtcopilot.coach.RoundRecord;
import com.toadfx.wintertodtcopilot.coach.Session;
import com.toadfx.wintertodtcopilot.logic.Instruction;
import com.toadfx.wintertodtcopilot.logic.Phase;
import com.toadfx.wintertodtcopilot.logic.Rewards;
import com.toadfx.wintertodtcopilot.logic.Snapshot;
import com.toadfx.wintertodtcopilot.logic.Urgency;
import com.toadfx.wintertodtcopilot.model.Loadout;
import com.toadfx.wintertodtcopilot.model.PlayStyle;
import com.toadfx.wintertodtcopilot.model.PointsGoal;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

/**
 * The sidebar tab: style and goal pickers, what to bring, the next step, this round, the session,
 * the last round's report card, personal bests and recent rounds.
 */
public class WintertodtCopilotPanel extends PluginPanel
{
	private static final Color ICE = new Color(127, 212, 255);
	private static final Color MAGENTA = new Color(0xFF, 0x00, 0xF1);
	private static final Color GOLD = new Color(0xFF, 0xEB, 0x00);
	private static final Color NOW = new Color(0xFF, 0x1E, 0x1E);
	private static final Color GOOD = new Color(63, 191, 111);
	private static final Color MUTED = ColorScheme.LIGHT_GRAY_COLOR;
	private static final int HISTORY_ROWS = 8;

	private final WintertodtCopilotPlugin plugin;
	private final WintertodtCopilotConfig config;
	private final ConfigManager configManager;

	private final JComboBox<PlayStyle> styleBox = new JComboBox<>(PlayStyle.values());
	private final JComboBox<PointsGoal> goalBox = new JComboBox<>(PointsGoal.values());
	private final JLabel styleNote = new JLabel();
	private final JLabel stepTitle = new JLabel();
	private final JLabel stepDetail = new JLabel();
	private final JPanel bringRows = new JPanel();
	private final JPanel roundRows = new JPanel();
	private final JPanel sessionRows = new JPanel();
	private final JPanel lastRows = new JPanel();
	private final JPanel bestRows = new JPanel();
	private final JPanel historyRows = new JPanel();
	private boolean syncing;

	public WintertodtCopilotPanel(WintertodtCopilotPlugin plugin, WintertodtCopilotConfig config, ConfigManager configManager, BufferedImage logo)
	{
		super(true);
		this.plugin = plugin;
		this.config = config;
		this.configManager = configManager;

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(ColorScheme.DARK_GRAY_COLOR);
		add(content, BorderLayout.NORTH);

		if (logo != null)
		{
			JLabel logoLabel = new JLabel(new ImageIcon(logo));
			logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
			JPanel logoRow = new JPanel(new BorderLayout());
			logoRow.setBackground(ColorScheme.DARK_GRAY_COLOR);
			logoRow.add(logoLabel, BorderLayout.CENTER);
			logoRow.setBorder(new EmptyBorder(0, 0, 8, 0));
			content.add(logoRow);
		}

		content.add(section("Play style", settingsCard()));
		content.add(section("What to bring", rows(bringRows)));

		JPanel stepCard = card();
		stepTitle.setFont(FontManager.getRunescapeBoldFont());
		stepTitle.setForeground(MAGENTA);
		stepDetail.setFont(FontManager.getRunescapeSmallFont());
		stepDetail.setForeground(Color.WHITE);
		stepCard.add(stepTitle);
		stepCard.add(Box.createVerticalStrut(2));
		stepCard.add(stepDetail);
		content.add(section("Next step", stepCard));

		content.add(section("This round", rows(roundRows)));
		content.add(section("Session", rows(sessionRows)));
		content.add(section("Last round", rows(lastRows)));
		content.add(section("Personal bests", rows(bestRows)));
		content.add(section("Recent rounds", rows(historyRows)));

		JButton reset = new JButton("Reset session");
		reset.setFocusPainted(false);
		reset.addActionListener(e -> plugin.resetSession());
		JPanel buttons = new JPanel(new GridLayout(1, 1));
		buttons.setBackground(ColorScheme.DARK_GRAY_COLOR);
		buttons.add(reset);
		buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
		content.add(buttons);

		JLabel credit = new JLabel("Made by ToadFx");
		credit.setFont(FontManager.getRunescapeSmallFont());
		credit.setForeground(new Color(140, 140, 140));
		credit.setBorder(new EmptyBorder(8, 2, 0, 0));
		content.add(credit);
		if (config.showSocials())
		{
			JPanel socials = SocialLinks.row();
			socials.setBorder(new EmptyBorder(4, 0, 0, 0));
			content.add(socials);
		}

		refresh();
	}

	// ------------------------------------------------------------------ settings

	private JPanel settingsCard()
	{
		JPanel p = card();
		styleBox.setSelectedItem(config.playStyle());
		goalBox.setSelectedItem(config.pointsGoal());
		styleBox.setAlignmentX(Component.LEFT_ALIGNMENT);
		goalBox.setAlignmentX(Component.LEFT_ALIGNMENT);
		styleNote.setFont(FontManager.getRunescapeSmallFont());
		styleNote.setForeground(MUTED);
		styleNote.setAlignmentX(Component.LEFT_ALIGNMENT);
		styleBox.addActionListener(e ->
		{
			if (!syncing && styleBox.getSelectedItem() != null)
			{
				configManager.setConfiguration(WintertodtCopilotConfig.GROUP, "playStyle", styleBox.getSelectedItem());
			}
		});
		goalBox.addActionListener(e ->
		{
			if (!syncing && goalBox.getSelectedItem() != null)
			{
				configManager.setConfiguration(WintertodtCopilotConfig.GROUP, "pointsGoal", goalBox.getSelectedItem());
			}
		});
		p.add(small("Style"));
		p.add(styleBox);
		p.add(Box.createVerticalStrut(6));
		p.add(small("Points goal"));
		p.add(goalBox);
		p.add(Box.createVerticalStrut(6));
		p.add(styleNote);
		updateStyleNote();
		return p;
	}

	/** Called when the config changes from the settings screen. */
	public void syncSettings()
	{
		syncing = true;
		try
		{
			styleBox.setSelectedItem(config.playStyle());
			goalBox.setSelectedItem(config.pointsGoal());
		}
		finally
		{
			syncing = false;
		}
		updateStyleNote();
		refresh();
	}

	private void updateStyleNote()
	{
		styleNote.setText(html(config.playStyle().note()));
	}

	// ------------------------------------------------------------------ refresh

	public void refresh()
	{
		Snapshot s = plugin.getSnapshot();
		PlayStyle style = config.playStyle();

		bringRows.removeAll();
		for (Loadout.Line line : Loadout.check(style, s))
		{
			Color c = line.status == Loadout.Status.OK ? GOOD : line.status == Loadout.Status.LOW ? GOLD : NOW;
			addRow(bringRows, line.item, line.have, c);
		}
		bringRows.add(small("Checked from what you're carrying and wearing."));

		Instruction step = plugin.getInstruction();
		if (step.isEmpty())
		{
			stepTitle.setText("Head to Wintertodt");
			stepTitle.setForeground(MAGENTA);
			stepDetail.setText(html("Steps show up once you're in the prison."));
		}
		else
		{
			stepTitle.setText(html(step.getTitle()));
			stepTitle.setForeground(step.getUrgency() == Urgency.NOW ? NOW : step.getUrgency() == Urgency.SOON ? GOLD : MAGENTA);
			stepDetail.setText(html(step.getDetail()));
		}

		roundRows.removeAll();
		if (s.phase == Phase.ROUND)
		{
			addRow(roundRows, "Points", String.format("%,d", s.points), s.points >= Rewards.MINIMUM ? GOOD : Color.WHITE);
			addRow(roundRows, "Rewards so far", Rewards.describe(s.points), GOLD);
			addRow(roundRows, "To next reward", String.format("%,d", Rewards.toNext(s.points)), MUTED);
			addRow(roundRows, "Energy", s.energy + "%", ICE);
			if (s.secondsLeft >= 0)
			{
				addRow(roundRows, "Round ends in", "~" + clock(s.secondsLeft), GOLD);
			}
			addRow(roundRows, "Warmth", s.warmth + "%", s.warmth <= config.eatAt() ? NOW : Color.WHITE);
		}
		else if (s.phase == Phase.WAITING)
		{
			addRow(roundRows, "Next round", s.secondsToStart > 0 ? clock(s.secondsToStart) : "soon", GOLD);
		}
		else
		{
			addRow(roundRows, "Not at Wintertodt", "", MUTED);
		}

		Session session = plugin.getSession();
		sessionRows.removeAll();
		addRow(sessionRows, "Games", String.valueOf(session.getGames()), Color.WHITE);
		if (session.getGames() > 0)
		{
			addRow(sessionRows, "Average points", String.format("%,d", session.averagePoints()), Color.WHITE);
			addRow(sessionRows, "Rewards earned", String.valueOf(session.getRewards()), GOLD);
			addRow(sessionRows, "Rewards / hr", String.format("%.0f", session.rewardsPerHour()), Color.WHITE);
			addRow(sessionRows, "Firemaking XP", String.format("%,d", session.getFiremakingXp()), Color.WHITE);
			addRow(sessionRows, "Firemaking XP / hr", String.format("%,.0f", session.xpPerHour()), Color.WHITE);
		}

		lastRows.removeAll();
		RoundRecord last = plugin.getLastRound();
		if (last == null)
		{
			addRow(lastRows, "Finish a round for your report card", "", MUTED);
		}
		else
		{
			addRow(lastRows, (last.subdued ? "Subdued" : "Left early") + " · " + last.duration(), last.grade + " (" + last.score + ")", gradeColor(last.grade));
			addRow(lastRows, "Points", String.format("%,d", last.points), Color.WHITE);
			addRow(lastRows, "Rewards", Rewards.describe(last.points), GOLD);
			if (last.fiveHundredAt > 0)
			{
				addRow(lastRows, "500 reached at", clock(last.fiveHundredAt), MUTED);
			}
			addRow(lastRows, "Kindling (" + last.kindlingFed + ")", String.format("%,d", last.kindlingPoints()), MUTED);
			addRow(lastRows, "Roots (" + last.rootsFed + ")", String.format("%,d", last.rootPoints()), MUTED);
			addRow(lastRows, "Lights / repairs", String.format("%,d", last.lightPoints() + last.repairPoints()), MUTED);
			addRow(lastRows, "Pyromancer heals (" + last.heals + ")", String.format("%,d", last.healPoints()), MUTED);
			if (last.otherPoints() > 0)
			{
				addRow(lastRows, "Other", String.format("%,d", last.otherPoints()), MUTED);
			}
			addRow(lastRows, "Firemaking XP", String.format("%,d", last.firemakingXp), Color.WHITE);
			for (int i = 0; i < last.tips.size(); i++)
			{
				JLabel tip = new JLabel(html((i + 1) + ". " + last.tips.get(i)));
				tip.setFont(FontManager.getRunescapeSmallFont());
				tip.setForeground(Color.WHITE);
				tip.setBorder(new EmptyBorder(3, 0, 0, 0));
				lastRows.add(tip);
			}
		}

		bestRows.removeAll();
		PersonalBests b = plugin.getBests();
		if (b.isEmpty())
		{
			addRow(bestRows, "No rounds saved yet", "", MUTED);
		}
		else
		{
			addRow(bestRows, "Most points", String.format("%,d", b.mostPoints), Color.WHITE);
			if (b.fastest500 > 0)
			{
				addRow(bestRows, "Fastest 500", clock(b.fastest500), Color.WHITE);
			}
			if (b.bestScore >= 0)
			{
				addRow(bestRows, "Best score", String.valueOf(b.bestScore), GOLD);
			}
			addRow(bestRows, "Rounds tracked", String.valueOf(b.roundsTracked), MUTED);
		}
		if (plugin.getKills() > 0)
		{
			addRow(bestRows, "Wintertodt kills", String.format("%,d", plugin.getKills()), MUTED);
		}

		historyRows.removeAll();
		List<RoundRecord> history = plugin.getHistory();
		if (history.isEmpty())
		{
			addRow(historyRows, "None yet", "", MUTED);
		}
		else
		{
			SimpleDateFormat fmt = new SimpleDateFormat("MMM d HH:mm");
			for (int i = 0; i < Math.min(HISTORY_ROWS, history.size()); i++)
			{
				RoundRecord r = history.get(i);
				addRow(historyRows, fmt.format(new Date(r.endedAt)) + " · " + String.format("%,d", r.points), r.grade, gradeColor(r.grade));
			}
		}

		revalidate();
		repaint();
	}

	// ------------------------------------------------------------------ helpers

	private static String clock(int seconds)
	{
		return seconds / 60 + ":" + String.format("%02d", seconds % 60);
	}

	private static Color gradeColor(String grade)
	{
		switch (grade)
		{
			case "S":
				return MAGENTA;
			case "A":
				return GOOD;
			case "B":
				return ICE;
			case "C":
				return GOLD;
			case "D":
				return new Color(255, 140, 60);
			default:
				return NOW;
		}
	}

	private static String html(String s)
	{
		return "<html><body style='width:150px'>" + s.replace("&", "&amp;").replace("<", "&lt;") + "</body></html>";
	}

	private static JLabel small(String text)
	{
		JLabel l = new JLabel(text);
		l.setFont(FontManager.getRunescapeSmallFont());
		l.setForeground(MUTED);
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	private static JPanel card()
	{
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		p.setBorder(new EmptyBorder(6, 8, 6, 8));
		return p;
	}

	private static JPanel rows(JPanel inner)
	{
		inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
		inner.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		inner.setBorder(new EmptyBorder(6, 8, 6, 8));
		return inner;
	}

	private static JPanel section(String title, JPanel body)
	{
		JPanel wrap = new JPanel(new BorderLayout());
		wrap.setBackground(ColorScheme.DARK_GRAY_COLOR);
		wrap.setBorder(new EmptyBorder(0, 0, 8, 0));
		JLabel label = new JLabel(title);
		label.setFont(FontManager.getRunescapeBoldFont());
		label.setForeground(Color.WHITE);
		label.setBorder(new EmptyBorder(0, 2, 3, 0));
		wrap.add(label, BorderLayout.NORTH);
		wrap.add(body, BorderLayout.CENTER);
		return wrap;
	}

	private static void addRow(JPanel panel, String left, String right, Color rightColor)
	{
		JPanel row = new JPanel(new BorderLayout());
		row.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel l = new JLabel(left);
		l.setFont(FontManager.getRunescapeSmallFont());
		l.setForeground(right.isEmpty() ? rightColor : MUTED);
		JLabel r = new JLabel(right);
		r.setFont(FontManager.getRunescapeSmallFont());
		r.setForeground(rightColor);
		row.add(l, BorderLayout.WEST);
		row.add(r, BorderLayout.EAST);
		panel.add(row);
	}
}
