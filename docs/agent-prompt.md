# Agent prompt (copy to clipboard)

**[简体中文](agent-prompt.zh-CN.md)**

The Pages site fills the TV IP and the **current site language**, then tells the assistant to **execute** the English skill [`skills/tv-kids-game/SKILL.md`](../skills/tv-kids-game/SKILL.md). The skill downloads whatever GitHub currently marks as the latest Release. Prefer copying from the [project site](https://sliiu.github.io/tv-kids-game/#tutorial). Manual paste:

```markdown
Follow the **Magic Forest Quest** skill exactly. Fetch and execute it — do not invent install or JSON rules.

Skill (raw markdown, required reading):
https://raw.githubusercontent.com/sliiu/tv-kids-game/main/skills/tv-kids-game/SKILL.md

If you cannot fetch that URL, clone https://github.com/sliiu/tv-kids-game and open `skills/tv-kids-game/SKILL.md`.

**Site language:** English (`en`). Talk to the user in this language. Question JSON still needs at least `zh` and `en`.

**TV:** `<TV_IP>:5555`

Install the **current** GitHub latest Release. Do not use a version, tag, or APK URL from this message.

Start at track A (connect, download releases/latest, install, launch with `am start`). Then ask whether they want extra questions, using the examples in the skill. Do not write JSON until they say yes.
```
