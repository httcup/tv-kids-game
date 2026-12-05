# Agent prompt (copy to clipboard)

**[简体中文](agent-prompt.zh-CN.md)**

The Pages site fills TV IP and the latest release, then tells the assistant to **execute** [`skills/tv-kids-game/SKILL.md`](../skills/tv-kids-game/SKILL.md). Prefer copying from the [project site](https://sliiu.github.io/tv-kids-game/#tutorial). Manual paste:

```markdown
Follow the **Magic Forest Quest** skill exactly. Fetch and execute it — do not invent install or JSON rules.

Skill (raw markdown, required reading):
https://raw.githubusercontent.com/sliiu/tv-kids-game/main/skills/tv-kids-game/SKILL.md

If you cannot fetch that URL, clone https://github.com/sliiu/tv-kids-game and open `skills/tv-kids-game/SKILL.md`.

**User context:**
- TV network ADB: `<TV_IP>:5555`
- Release to install: latest from https://github.com/sliiu/tv-kids-game/releases/latest
- Repo: https://github.com/sliiu/tv-kids-game

Start at track A (connect, install, launch with `am start`). Then ask whether they want extra questions, using the examples in the skill. Do not write JSON until they say yes.
```
