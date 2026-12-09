/**
 * Clipboard prompt: bind TV IP and the site language, then follow the English skill.
 * The skill itself resolves GitHub releases/latest. Do not pin a tag or APK URL here.
 * Placeholders: {{TV_IP}}, {{TV_ADB}}, {{LANG}}, {{LANG_NAME}}, {{GITHUB_REPO}}, {{SKILL_URL}}
 */
window.TVGAME_PROMPT = {
  SITE_URL: "https://forest.sliiu.app/",
  GITHUB_REPO: "https://github.com/sliiu/tv-kids-game",
  GITHUB_API_LATEST: "https://api.github.com/repos/sliiu/tv-kids-game/releases/latest",
  GITEE_REPO: "https://gitee.com/sliiu/tv-kids-game",
  SKILL_URL:
    "https://raw.githubusercontent.com/sliiu/tv-kids-game/main/skills/tv-kids-game/SKILL.md",
  SKILL_OSS_URL:
    "https://sliiu-open.oss-cn-shanghai.aliyuncs.com/tv-kids-game/skill/SKILL.md",
  SKILL_PROXY_URL:
    "https://edgeone.gh-proxy.com/https://raw.githubusercontent.com/sliiu/tv-kids-game/main/skills/tv-kids-game/SKILL.md",
  SKILL_GITEE_URL:
    "https://gitee.com/sliiu/tv-kids-game/raw/main/skills/tv-kids-game/SKILL.md",

  build(tvIp, lang, langName) {
    const ip = (tvIp || "").trim() || "<YOUR_TV_IP>";
    const adb = ip.includes(":") ? ip : `${ip}:5555`;
    const code = lang || "en";
    const name = langName || code;
    return this._template
      .replaceAll("{{TV_IP}}", ip)
      .replaceAll("{{TV_ADB}}", adb)
      .replaceAll("{{LANG}}", code)
      .replaceAll("{{LANG_NAME}}", name)
      .replaceAll("{{GITHUB_REPO}}", this.GITHUB_REPO)
      .replaceAll("{{GITEE_REPO}}", this.GITEE_REPO)
      .replaceAll("{{SKILL_URL}}", this.SKILL_URL)
      .replaceAll("{{SKILL_OSS_URL}}", this.SKILL_OSS_URL)
      .replaceAll("{{SKILL_PROXY_URL}}", this.SKILL_PROXY_URL)
      .replaceAll("{{SKILL_GITEE_URL}}", this.SKILL_GITEE_URL)
      .trim();
  },

  _template: `Follow the **Magic Forest Quest** skill exactly. Fetch and execute it — do not invent install or JSON rules.

Skill (raw markdown, required reading — prefer Aliyun OSS / GitHub direct first; use proxy/Gitee fallback if blocked):
- Aliyun OSS (direct): {{SKILL_OSS_URL}}
- GitHub (direct): {{SKILL_URL}}
- Proxy / Gitee fallback: {{SKILL_PROXY_URL}} or {{SKILL_GITEE_URL}}

If you cannot fetch any URL above, clone {{GITHUB_REPO}} (or {{GITEE_REPO}}) and open \`skills/tv-kids-game/SKILL.md\`.

**Site language:** {{LANG_NAME}} (\`{{LANG}}\`). Talk to the user in this language. Question JSON still needs at least \`zh\` and \`en\`.

**TV (do not ask again unless connect fails):** \`{{TV_ADB}}\` (IP \`{{TV_IP}}\`, default port 5555).

Install the **current** latest Release (resolved at run time from GitHub \`releases/latest\` or Aliyun OSS \`releases/latest/latest.json\`). Do not use a version, tag, or APK URL from this message.

Start at track A (connect, download latest release APK, install, launch with \`am start\`). Then ask whether they want extra questions, using the examples in the skill. Do not write JSON until they say yes.`,
};
