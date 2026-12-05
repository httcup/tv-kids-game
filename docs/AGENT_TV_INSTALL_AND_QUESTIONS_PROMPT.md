# Agent: TV install + question authoring

**[简体中文](AGENT_TV_INSTALL_AND_QUESTIONS_PROMPT.zh-CN.md)**

The install-and-authoring procedure is the English skill:

- [`skills/tv-kids-game/SKILL.md`](../skills/tv-kids-game/SKILL.md)
- Raw: https://raw.githubusercontent.com/sliiu/tv-kids-game/main/skills/tv-kids-game/SKILL.md

Copy the filled prompt from the [project site](https://sliiu.github.io/tv-kids-game/#tutorial) (or [agent-prompt.md](agent-prompt.md)). It includes the site language. The assistant must fetch that skill, download the **current** `releases/latest` APK (not a pinned version), launch the app, then ask whether to add questions before writing JSON.
