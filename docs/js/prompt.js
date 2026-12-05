/**
 * Clipboard prompt: bind site context, then tell the agent to follow the skill.
 * Placeholders: {{TV_IP}}, {{TV_ADB}}, {{RELEASE_TAG}}, {{APK_URL}}, {{RELEASE_NOTES_URL}}, {{GITHUB_REPO}}, {{SKILL_URL}}
 */
window.TVGAME_PROMPT = {
  GITHUB_REPO: "https://github.com/sliiu/tv-kids-game",
  GITHUB_API_LATEST: "https://api.github.com/repos/sliiu/tv-kids-game/releases/latest",
  SKILL_EN:
    "https://raw.githubusercontent.com/sliiu/tv-kids-game/main/skills/tv-kids-game/SKILL.md",
  SKILL_ZH:
    "https://raw.githubusercontent.com/sliiu/tv-kids-game/main/skills/tv-kids-game/SKILL.zh-CN.md",

  en(tvIp, release) {
    return this._fill(this._enTemplate, tvIp, release, this.SKILL_EN, "<YOUR_TV_IP>");
  },

  zh(tvIp, release) {
    return this._fill(this._zhTemplate, tvIp, release, this.SKILL_ZH, "<你的电视IP>");
  },

  _fill(template, tvIp, release, skillUrl, emptyIp) {
    const ip = (tvIp || "").trim() || emptyIp;
    const adb = ip.includes(":") ? ip : `${ip}:5555`;
    const tag = release?.tag_name || "<LATEST_RELEASE_TAG>";
    const apk =
      release?.apkUrl ||
      `https://github.com/sliiu/tv-kids-game/releases/latest/download/tv-kids-game-${tag}.apk`;
    const notes = release?.html_url || "https://github.com/sliiu/tv-kids-game/releases/latest";
    return template
      .replaceAll("{{TV_IP}}", ip)
      .replaceAll("{{TV_ADB}}", adb)
      .replaceAll("{{RELEASE_TAG}}", tag)
      .replaceAll("{{APK_URL}}", apk)
      .replaceAll("{{RELEASE_NOTES_URL}}", notes)
      .replaceAll("{{GITHUB_REPO}}", this.GITHUB_REPO)
      .replaceAll("{{SKILL_URL}}", skillUrl)
      .trim();
  },

  _enTemplate: `Follow the **Magic Forest Quest** skill exactly. Fetch and execute it — do not invent install or JSON rules.

Skill (raw markdown, required reading):
{{SKILL_URL}}

If you cannot fetch that URL, clone {{GITHUB_REPO}} and open \`skills/tv-kids-game/SKILL.md\`.

**User context from the project site (do not ask again unless connect fails):**
- TV network ADB: \`{{TV_ADB}}\` (IP \`{{TV_IP}}\`, default port 5555)
- Release to install: **{{RELEASE_TAG}}**
- Release page: {{RELEASE_NOTES_URL}}
- APK: {{APK_URL}}
- Repo: {{GITHUB_REPO}}

Replace the skill's \`{{TV_ADB}}\` / \`{{TV_IP}}\` / \`{{APK_URL}}\` / \`{{RELEASE_TAG}}\` with the values above.

Start at track A (connect, install, launch with \`am start\`). Then ask whether they want extra questions, using the examples in the skill. Do not write JSON until they say yes.`,

  _zhTemplate: `请**严格按**「魔法森林探险」skill 执行，先拉取再动手，不要自己发明安装或 JSON 规则。

Skill（必读，原始 Markdown）：
{{SKILL_URL}}

若打不开该 URL，克隆 {{GITHUB_REPO}}，打开 \`skills/tv-kids-game/SKILL.zh-CN.md\`。

**用户已在项目站填写（连接失败前不要再问 IP）：**
- 电视网络 adb：\`{{TV_ADB}}\`（IP \`{{TV_IP}}\`，默认端口 5555）
- 要安装的版本：**{{RELEASE_TAG}}**
- Release 页：{{RELEASE_NOTES_URL}}
- APK：{{APK_URL}}
- 仓库：{{GITHUB_REPO}}

把 skill 里的 \`{{TV_ADB}}\` / \`{{TV_IP}}\` / \`{{APK_URL}}\` / \`{{RELEASE_TAG}}\` 换成上面的值。

从 A 开始：连接、安装、用 \`am start\` 启动应用。然后按 skill 里的例子询问要不要加题。对方说要之前不要写 JSON。`,
};
