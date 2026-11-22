package com.toadfx.wintertodtcopilot.logic;

import java.util.Objects;

/** One next step: a short title, a line of detail, how urgent it is, and what to highlight. */
public final class Instruction
{
	public static final Instruction NONE = new Instruction("", "", Urgency.NORMAL, Target.NONE);

	private final String title;
	private final String detail;
	private final Urgency urgency;
	private final Target target;

	public Instruction(String title, String detail, Urgency urgency, Target target)
	{
		this.title = title;
		this.detail = detail == null ? "" : detail;
		this.urgency = urgency;
		this.target = target;
	}

	public String getTitle()
	{
		return title;
	}

	public String getDetail()
	{
		return detail;
	}

	public Urgency getUrgency()
	{
		return urgency;
	}

	public Target getTarget()
	{
		return target;
	}

	public boolean isEmpty()
	{
		return title.isEmpty();
	}

	@Override
	public boolean equals(Object o)
	{
		if (!(o instanceof Instruction))
		{
			return false;
		}
		Instruction i = (Instruction) o;
		return title.equals(i.title) && detail.equals(i.detail) && urgency == i.urgency && target == i.target;
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(title, detail, urgency, target);
	}

	@Override
	public String toString()
	{
		return title + (detail.isEmpty() ? "" : " - " + detail);
	}
}
