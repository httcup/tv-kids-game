# 助手提示词（复制）

**[English](agent-prompt.md)**

站点会填入电视 IP 和最新 Release，并要求助手**按** [`skills/tv-kids-game/SKILL.zh-CN.md`](../skills/tv-kids-game/SKILL.zh-CN.md) **执行**。优先从[项目站](https://sliiu.github.io/tv-kids-game/#tutorial)复制。手工粘贴：

```markdown
请**严格按**「魔法森林探险」skill 执行，先拉取再动手，不要自己发明安装或 JSON 规则。

Skill（必读，原始 Markdown）：
https://raw.githubusercontent.com/sliiu/tv-kids-game/main/skills/tv-kids-game/SKILL.zh-CN.md

若打不开该 URL，克隆 https://github.com/sliiu/tv-kids-game，打开 `skills/tv-kids-game/SKILL.zh-CN.md`。

**用户上下文：**
- 电视网络 adb：`<电视IP>:5555`
- 要安装的版本：https://github.com/sliiu/tv-kids-game/releases/latest
- 仓库：https://github.com/sliiu/tv-kids-game

从 A 开始：连接、安装、用 `am start` 启动应用。然后按 skill 里的例子询问要不要加题。对方说要之前不要写 JSON。
```
