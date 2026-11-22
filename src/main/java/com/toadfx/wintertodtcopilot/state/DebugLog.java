package com.toadfx.wintertodtcopilot.state;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.runelite.client.RuneLite;

/**
 * Writes what happens around you at Wintertodt to a text file, one line per event with the game
 * tick, so the snow timing and any warning before a brazier attack can be worked out.
 * Files go to .runelite/wintertodt-copilot/ in your home folder, one per day.
 */
public final class DebugLog
{
	public static final File DIR = new File(RuneLite.RUNELITE_DIR, "wintertodt-copilot");

	private BufferedWriter out;
	private String day = "";
	private boolean failed;

	public synchronized void write(int tick, String line)
	{
		if (failed)
		{
			return;
		}
		try
		{
			String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
			if (out == null || !today.equals(day))
			{
				close();
				if (!DIR.exists() && !DIR.mkdirs())
				{
					failed = true;
					return;
				}
				day = today;
				out = Files.newBufferedWriter(new File(DIR, "debug-" + today + ".log").toPath(), StandardCharsets.UTF_8,
					StandardOpenOption.CREATE, StandardOpenOption.APPEND);
			}
			String time = new SimpleDateFormat("HH:mm:ss.SSS").format(new Date());
			out.write(time + " t=" + tick + " " + line);
			out.newLine();
			out.flush();
		}
		catch (IOException e)
		{
			failed = true;
			close();
		}
	}

	public synchronized void close()
	{
		if (out != null)
		{
			try
			{
				out.close();
			}
			catch (IOException ignored)
			{
				// nothing to do
			}
			out = null;
		}
	}

	/** Lets you try again after turning the setting off and on. */
	public synchronized void reset()
	{
		close();
		failed = false;
	}
}
