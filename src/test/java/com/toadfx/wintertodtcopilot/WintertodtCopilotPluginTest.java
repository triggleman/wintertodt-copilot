package com.toadfx.wintertodtcopilot;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/** Launches RuneLite with Wintertodt Copilot loaded. Run this from IntelliJ, or use the Gradle "run" task. */
public class WintertodtCopilotPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(WintertodtCopilotPlugin.class);
		RuneLite.main(args);
	}
}
