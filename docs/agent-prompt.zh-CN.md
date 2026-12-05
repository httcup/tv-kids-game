# 助手提示词（复制）

**[English](agent-prompt.md)**

站点会填入电视 IP 和**当前页面语言**，并要求助手执行英文 skill [`skills/tv-kids-game/SKILL.md`](../skills/tv-kids-game/SKILL.md)。skill 自己去拉 GitHub 当前最新 Release，不指定版本。优先从[项目站](https://sliiu.github.io/tv-kids-game/#tutorial)复制。手工粘贴：

```markdown
Follow the **Magic Forest Quest** skill exactly. Fetch and execute it — do not invent install or JSON rules.

Skill (raw markdown, required reading):
https://raw.githubusercontent.com/sliiu/tv-kids-game/main/skills/tv-kids-game/SKILL.md

If you cannot fetch that URL, clone https://github.com/sliiu/tv-kids-game and open `skills/tv-kids-game/SKILL.md`.

**Site language:** 简体中文 (`zh`). Talk to the user in this language. Question JSON still needs at least `zh` and `en`.

**TV:** `<电视IP>:5555`

Install the **current** GitHub latest Release. Do not use a version, tag, or APK URL from this message.

Start at track A (connect, download releases/latest, install, launch with `am start`). Then ask whether they want extra questions, using the examples in the skill. Do not write JSON until they say yes.
```
