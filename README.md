![Wintertodt Copilot](banner.png)

# Wintertodt Copilot

A RuneLite plugin that guides you through Wintertodt: what to do next, how many rewards your points
are worth, when the round will end, which brazier needs you, and a grade with tips after every round.

Built for mass worlds. Made by ToadFx.

<p>
  <a href="https://www.youtube.com/@toadfxx"><img alt="YouTube" src="https://img.shields.io/badge/YouTube-%40toadfxx-FF0000?logo=youtube&logoColor=white"></a>
  <a href="https://www.twitch.tv/toadfxx"><img alt="Twitch" src="https://img.shields.io/badge/Twitch-toadfxx-9146FF?logo=twitch&logoColor=white"></a>
  <a href="https://kick.com/toadfx"><img alt="Kick" src="https://img.shields.io/badge/Kick-toadfx-53FC18?logo=kick&logoColor=black"></a>
  <a href="https://www.tiktok.com/@toadfx"><img alt="TikTok" src="https://img.shields.io/badge/TikTok-%40toadfx-000000?logo=tiktok&logoColor=white"></a>
</p>

It never clicks or plays for you. It only shows information and reminders.

## Play styles

| Style | What it does | Default goal |
|---|---|---|
| **Max points** | Chop a full inventory, fletch it into kindling (25 points each), feed, repeat | 1,000 |
| **Max XP** | Burn roots straight in for the most Firemaking XP | 500 |
| **AFK / low effort** | Chop a full load, fletch it in one go against the wall, feed it all; tells you when you're done | 500 |
| **World hop (XP)** | Burn roots to 500, then hop to the next Wintertodt world with energy left after the kill | 500 |
| **Solo (fletch + heal)** | The OSRS Wiki solo method, the best rewards per hour: light all four braziers to drop the energy to 20-30%, then fletch and feed at the south-west brazier, heal every damaged pyromancer, relight straight away and never light below 8%. Makes potions in the quiet. **Draws a path line to every step.** | As many as possible |

You can set your own points goal (500, 750, 1,000, 1,500 or as many as possible).

## Features

- **Next step box**: one clear step at a time, in this order: step off the snow, eat when warmth is low,
  repair or light your brazier (+25), heal a downed pyromancer (+75), then your style's routine.
  Near the end of the round it tells you to stop chopping, or to fletch only what fits and feed the rest.
- **Solo path line**: in the Solo style only, a line (and minimap route) leads you to the next step:
  the next unlit brazier in the opening, the south-west brazier, the hurt pyromancer, the roots,
  the potion crate or the bruma herbs.
- **Reward maths**: points, rewards so far ("2 + 28%"), points to the next reward. 500 points = 2 rewards,
  each further 500 = 1 more, with a straight-line chance at the next one in between.
- **Round end estimate** from how fast the Wintertodt's energy is falling.
- **Brazier outlines**: lit, unlit, broken, and yours (the one your next step points at).
- **Snow warning**: the 3x3 snow attack area is marked, and the step box says "Step off".
- **Downed pyromancers** are marked with "heal +75".
- **Warmth box**: warmth, your eat-at level, doses and food left, what's in your bag.
- **Alerts**: your brazier went out or broke, low warmth, pyromancer down, idle (the screen turns red whenever RuneLite's Wintertodt plugin would say Idle; feeding, fletching and chopping don't count), round starting in 10s,
  500 points reached and goal reached.
- **What to bring** for your style, checked against your gear, with a chat reminder at the door.
- **Report card** after every round: grade (S to F), points breakdown (kindling, roots, lights, repairs,
  heals), 500 reached time, Firemaking XP and up to three tips.
- **Session, personal bests and recent rounds** in the side panel.

Tip: turn off the core **Wintertodt** plugin's overlay if you don't want two boxes.

## Notes

- The snow tile warning watches for the snow attack graphic. If it doesn't show for you, please open an issue.
- Warm clothing is counted from a list of common pieces (pyromancer, clue hunter, warm gloves,
  bruma torch, fire capes, slayer helmets and more), so a rare warm item may not count.
- Point and reward numbers come from the OSRS Wiki (see NOTICE).
- **Debug log** (Settings > Other, off by default): while you're at Wintertodt it writes snow, brazier,
  projectile, NPC and chat events with the game tick to `.runelite/wintertodt-copilot/debug-<date>.log`
  in your home folder. It's used to tune the snow countdown and look for a warning before brazier attacks.

## Changelog

See [CHANGELOG.md](CHANGELOG.md).
