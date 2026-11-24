package com.toadfx.wintertodtcopilot;

import com.toadfx.wintertodtcopilot.model.PlayStyle;
import com.toadfx.wintertodtcopilot.model.PointsGoal;
import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(WintertodtCopilotConfig.GROUP)
public interface WintertodtCopilotConfig extends Config
{
	String GROUP = "wintertodtcopilot";

	@ConfigSection(name = "Play style", description = "What you're at Wintertodt for", position = 0)
	String styleSection = "style";

	@ConfigSection(name = "Guidance", description = "The next-step box and highlights", position = 1)
	String guidanceSection = "guidance";

	@ConfigSection(name = "Alerts", description = "Warnings and notifications", position = 2)
	String alertSection = "alerts";

	@ConfigSection(name = "Overlays", description = "What to show on screen", position = 3)
	String overlaySection = "overlays";

	@ConfigSection(name = "Colours", description = "Highlight colours", position = 4, closedByDefault = true)
	String colourSection = "colours";

	@ConfigSection(name = "Other", description = "Report card, reminders and links", position = 5)
	String otherSection = "other";

	// ------------------------------------------------------------------ style

	@ConfigItem(keyName = "playStyle", name = "Play style", description = "Changes the next-step prompts and the default points goal", position = 0, section = styleSection)
	default PlayStyle playStyle()
	{
		return PlayStyle.MAX_POINTS;
	}

	@ConfigItem(keyName = "pointsGoal", name = "Points goal", description = "Points to aim for each round. Style default: 1,000 for Max points, 500 for the rest", position = 1, section = styleSection)
	default PointsGoal pointsGoal()
	{
		return PointsGoal.STYLE_DEFAULT;
	}

	@ConfigItem(keyName = "healPyromancers", name = "Heal pyromancers", description = "Tell you to heal downed pyromancers (75 points per rejuvenation dose)", position = 2, section = styleSection)
	default boolean healPyromancers()
	{
		return true;
	}

	// ------------------------------------------------------------------ guidance

	@ConfigItem(keyName = "showStep", name = "Show next step box", description = "What to do now, with your points progress", position = 0, section = guidanceSection)
	default boolean showStep()
	{
		return true;
	}

	@ConfigItem(keyName = "highlightBrazier", name = "Highlight braziers", description = "Outline braziers: lit, needs relighting, broken, and yours", position = 1, section = guidanceSection)
	default boolean highlightBrazier()
	{
		return true;
	}

	@ConfigItem(keyName = "highlightTarget", name = "Highlight next target", description = "Outline the roots, brazier or pyromancer your next step needs", position = 2, section = guidanceSection)
	default boolean highlightTarget()
	{
		return true;
	}

	@ConfigItem(keyName = "stepsInChat", name = "Steps in chat", description = "Also print each new step in the chatbox", position = 3, section = guidanceSection)
	default boolean stepsInChat()
	{
		return false;
	}

	@ConfigItem(keyName = "soloPath", name = "Solo: path line", description = "In the Solo style, draw a walking line to your next step (brazier, pyromancer, roots, crate or herbs)", position = 4, section = guidanceSection)
	default boolean soloPath()
	{
		return true;
	}

	@ConfigItem(keyName = "minimapPath", name = "Solo: path on minimap", description = "Also draw the Solo path on the minimap", position = 5, section = guidanceSection)
	default boolean minimapPath()
	{
		return true;
	}

	@Range(min = 1, max = 8)
	@ConfigItem(keyName = "pathWidth", name = "Path width", description = "Thickness of the Solo path line", position = 6, section = guidanceSection)
	default int pathWidth()
	{
		return 3;
	}

	@Range(min = 10, max = 90)
	@Units(Units.PERCENT)
	@ConfigItem(keyName = "eatAt", name = "Eat warning at", description = "Tell you to eat or drink at or below this warmth", position = 7, section = guidanceSection)
	default int eatAt()
	{
		return 40;
	}

	// ------------------------------------------------------------------ alerts

	@ConfigItem(keyName = "snowWarning", name = "Snow tile warning", description = "Mark the 3x3 snow attack area and warn when you're in it", position = 0, section = alertSection)
	default boolean snowWarning()
	{
		return true;
	}

	@ConfigItem(keyName = "notifyBrazier", name = "Brazier out / broken", description = "Notify when your brazier goes out or breaks", position = 1, section = alertSection)
	default boolean notifyBrazier()
	{
		return true;
	}

	@ConfigItem(keyName = "notifyPyromancer", name = "Pyromancer down", description = "Notify when the pyromancer by you goes down and you have a rejuvenation dose", position = 2, section = alertSection)
	default boolean notifyPyromancer()
	{
		return false;
	}

	@ConfigItem(keyName = "notifyWarmth", name = "Low warmth", description = "Notify when warmth falls to the eat warning level", position = 3, section = alertSection)
	default boolean notifyWarmth()
	{
		return true;
	}

	@Range(min = 0, max = 30)
	@Units(Units.SECONDS)
	@ConfigItem(keyName = "idleSeconds", name = "Idle alert after", description = "Send a notification after standing still this long during a round (0 = off)", position = 4, section = alertSection)
	default int idleSeconds()
	{
		return 4;
	}

	@ConfigItem(keyName = "idleFlash", name = "Red screen when idle", description = "Turn the screen red during a round whenever you're Idle (same rules as RuneLite's Wintertodt plugin)", position = 5, section = alertSection)
	default boolean idleFlash()
	{
		return true;
	}

	@Range(min = 0, max = 5000)
	@Units(Units.MILLISECONDS)
	@ConfigItem(keyName = "idleFlashDelay", name = "Red screen delay", description = "Wait this long after you stop before the screen turns red (0 = instant)", position = 5, section = alertSection)
	default int idleFlashDelay()
	{
		return 0;
	}

	@Alpha
	@ConfigItem(keyName = "idleFlashColor", name = "Idle flash colour", description = "Colour of the idle screen flash", position = 6, section = alertSection)
	default Color idleFlashColor()
	{
		return new Color(255, 0, 0, 90);
	}

	@ConfigItem(keyName = "notifyRoundStart", name = "Round starting", description = "Notify 10 seconds before the next round starts", position = 7, section = alertSection)
	default boolean notifyRoundStart()
	{
		return true;
	}

	@ConfigItem(keyName = "notifyGoal", name = "Goal reached", description = "Chat message when you reach 500 points and your goal", position = 8, section = alertSection)
	default boolean notifyGoal()
	{
		return true;
	}

	// ------------------------------------------------------------------ overlays

	@ConfigItem(keyName = "showRoundBox", name = "Energy + points box", description = "Energy, points, rewards, round end estimate and braziers", position = 0, section = overlaySection)
	default boolean showRoundBox()
	{
		return true;
	}

	@ConfigItem(keyName = "showWarmthBox", name = "Warmth box", description = "Warmth, healing left and what's in your bag", position = 1, section = overlaySection)
	default boolean showWarmthBox()
	{
		return true;
	}

	@ConfigItem(keyName = "showSessionBox", name = "Session box", description = "Games, average points, rewards and XP per hour", position = 2, section = overlaySection)
	default boolean showSessionBox()
	{
		return false;
	}

	// ------------------------------------------------------------------ colours

	@ConfigItem(keyName = "stepColor", name = "Next step", description = "Next-step text and your target", position = 0, section = colourSection)
	default Color stepColor()
	{
		return new Color(0xFF, 0x00, 0xF1);
	}

	@ConfigItem(keyName = "litColor", name = "Lit brazier", description = "Outline for lit braziers", position = 1, section = colourSection)
	default Color litColor()
	{
		return new Color(0xFF, 0x73, 0x00);
	}

	@ConfigItem(keyName = "relightColor", name = "Needs relight", description = "Outline for unlit braziers and timers", position = 2, section = colourSection)
	default Color relightColor()
	{
		return new Color(0xFF, 0xEB, 0x00);
	}

	@ConfigItem(keyName = "dangerColor", name = "Danger", description = "Broken braziers, snow, urgent steps", position = 3, section = colourSection)
	default Color dangerColor()
	{
		return new Color(0xFF, 0x1E, 0x1E);
	}

	@ConfigItem(keyName = "pathColor", name = "Solo path", description = "Colour of the Solo path line", position = 4, section = colourSection)
	default Color pathColor()
	{
		return new Color(0xFF, 0x00, 0xF1);
	}

	@Alpha
	@ConfigItem(keyName = "snowFill", name = "Snow tile fill", description = "Fill colour for the snow attack tiles", position = 5, section = colourSection)
	default Color snowFill()
	{
		return new Color(255, 30, 30, 70);
	}

	// ------------------------------------------------------------------ other

	@ConfigItem(keyName = "reportCard", name = "Report card in chat", description = "Grade, points breakdown and tips after each round", position = 0, section = otherSection)
	default boolean reportCard()
	{
		return true;
	}

	@ConfigItem(keyName = "bringReminder", name = "What-to-bring reminder", description = "Chat message at the door listing anything missing for your style", position = 1, section = otherSection)
	default boolean bringReminder()
	{
		return true;
	}

	@ConfigItem(keyName = "showSocials", name = "Show channel buttons", description = "ToadFx's channel buttons at the bottom of the side panel (needs a plugin restart)", position = 2, section = otherSection)
	default boolean showSocials()
	{
		return true;
	}

	@ConfigItem(keyName = "debugLog", name = "Debug log", description = "Write snow, brazier, projectile and chat events to .runelite/wintertodt-copilot/ so ToadFx can tune timings. Leave off unless asked", position = 3, section = otherSection)
	default boolean debugLog()
	{
		return false;
	}
}
