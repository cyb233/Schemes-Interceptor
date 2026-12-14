# Schemes Interceptor

[English](README.en.md) | 简体中文

一个用于按配置拦截多种 URL Scheme 的 Android 应用。每个 Scheme 提供立即关闭的透明拦截入口，以及显示秒表页面的“Schemes 拦截器计时”入口；用户可以在设置页按 Scheme 管理这两个入口。

## 截图

<img src="./img/choice_zh.png" alt="Scheme 选择器（简体中文）" height="480">

## 功能

- 从 `schemes.json` 自动生成 URL Scheme 对应的 `activity-alias`。
- 同一 Scheme 自动去重，并合并多个描述，例如 `QQ / TIM`。
- 透明拦截 Activity 收到 Intent 后立即 `finish()`。
- “Schemes 拦截器计时”入口会显示从零开始且带毫秒的秒表，应用进入后台时暂停计时；可选 15、30、46 或 60 秒后自动返回，选中项会持续高亮，再次点击可取消，也可手动返回。
- 设置页使用 RecyclerView 展示所有 Scheme。
- 显示能够处理对应 Scheme 的其他已安装应用，并排除本应用。
- 按 Scheme 字母顺序排序。
- 按 Scheme 或描述搜索。
- 通过 `SwitchCompat` 启用或禁用单个 Scheme alias。
- 默认仅显示有其他可用已安装处理应用的 Scheme，右上“显示全部应用”可切换到完整列表。
- 右上“跳转记录”自动保存本应用收到的完整 URI，支持搜索、原始/解码显示、复制原始链接、单条删除和清空；也可通过无障碍观察应用窗口切换，窗口切换不是调用链，也不包含其他应用的原始 URI。
- 支持基础 I18N：界面默认使用英文，中文系统使用中文；`desc` 支持按设备语言选择描述。
- GitHub Actions 自动构建 APK 并上传构建产物。

## 配置 Scheme

配置文件位于：

`app/src/main/assets/schemes.json`

文件格式为 JSON 数组，每项包含 `scheme` 和 `desc`，可选 `example`。当多个应用使用同一 Scheme 时，应为每个应用分别添加一条配置：

```json
[
  {
    "scheme": "mqq",
    "desc": {
      "zh": "QQ",
      "en": "QQ"
    }
  },
  {
    "scheme": "mqq",
    "desc": {
      "zh": "TIM",
      "en": "TIM"
    }
  },
  {
    "scheme": "weixin",
    "desc": {"zh": "微信", "en": "WeChat"}
  }
]
```

### `desc` 的本地化规则

`desc` 统一使用语言映射对象。语言键为 `zh`、`en` 等两位小写字母，也可附加大写地区代码（如 `zh-CN`）；必须提供 `en`：

```json
"desc": {
  "zh-CN": "微信",
  "zh": "微信",
  "en": "WeChat"
}
```

按设备的语言及地区优先匹配（如 `zh-CN`），再匹配语言（如 `zh`），最后回退到 `en`。不支持字符串描述或脚本标签。

### `example` 调试示例

```json
{
  "scheme": "market",
  "desc": {"zh": "Android 应用市场", "en": "Android App Market"},
  "example": "market://details?id=moe.shuvi.schemesinterceptor"
}
```

长按条目优先将 `example` 填入调试输入框；未配置时填入 Scheme。手动调试裸 Scheme 或空的 `scheme://` 时也优先使用配置示例，否则使用 `scheme://`。完整 URI 不会被替换。

示例必须使用该条目的 Scheme，空白字符应进行 URL 编码。同一 Scheme 的重复条目可以省略示例或使用相同示例，不能配置冲突值。

Scheme 必须符合 URL Scheme 格式：以英文字母开头，后续可使用字母、数字、`+`、`-` 和 `.`。[Android 框架中的架构匹配区分大小写，这一点与 RFC 不同。因此，请始终使用小写字母指定架构。](https://developer.android.com/guide/topics/manifest/data-element#scheme)

## 贡献 Scheme

欢迎通过 Pull Request 补充或修正 [`app/src/main/assets/schemes.json`](app/src/main/assets/schemes.json) 中的 Scheme 配置。

提交前请遵循以下约定：

1. 仅添加已经由真实 Android 应用注册并可验证的 URL Scheme；请在 PR 描述中说明对应应用和验证来源。
2. 每个对象只描述一个 `scheme` 与其所属应用；同一 Scheme 被多个应用使用时，保留多条记录，以便界面合并显示多个描述。
3. 避免为同一应用重复添加相同的 `scheme` 与 `desc` 组合；更新现有应用时优先修改已有记录。
4. `scheme` 必须使用小写，并遵守上文的 URL Scheme 格式。`desc` 必须使用两字母语言键或“语言-地区”键的对象，以简洁、易辨识的应用名称作为值，并提供 `en` 回退值。
5. 保持 JSON 格式有效、缩进和现有文件一致；将新条目放在同类应用附近，便于后续维护。
6. `example` 可包含用于调试的公开路径和参数，不要提交账号、令牌或其他敏感数据。

修改后请至少执行一次构建，确认 Manifest 自动生成和 JSON 解析均正常：

```bash
gradle build
```

提交 PR 时请说明新增或修改的 Scheme、对应应用，以及验证方式或来源。

## 构建

### 环境要求

- Android Studio 或 Gradle 环境
- JDK 17
- Android SDK 37
- Android Gradle Plugin 9.3.0

使用兼容的 Gradle 9.7.1 安装执行：

```bash
gradle build
```

构建后的 APK 位于：

```text
app/build/outputs/apk/
```

每个 build type 会生成 ARMv7、ARMv8、x86、x86_64 和 Universal APK，文件名会包含架构与构建类型，例如：

```text
app-ARMv7-release.apk
app-ARMv8-debug.apk
app-Universal-release-unsigned.apk
```

Debug APK 使用仓库中的 `debug.keystore` 签名；release 构建已启用 R8 代码压缩、优化和资源压缩，但当前未配置发布签名，因此 release APK 为未签名包。

安装 debug APK：

```bash
gradle installDebug
```

## Manifest 自动生成

[gradle/scheme-manifest.gradle](gradle/scheme-manifest.gradle) 会在处理主 Manifest 前执行，并将：

- `<!-- SCHEME_QUERIES -->` 替换为对应的 `<queries>` Intent；
- `<!-- SCHEME_ALIASES -->` 替换为对应的 `<activity-alias>`。

源模板为：

`app/src/main/AndroidManifest.xml`

每个 Scheme 会生成一个指向 `.BlankActivity` 的透明拦截 alias，以及一个显示应用名称加“计时”并指向 `.TimedBrowseActivity` 的 alias。两个入口共用 Scheme 开关。

## 项目结构

```text
.
├── app/
│   └── src/main/
│       ├── assets/schemes.json
│       ├── java/moe/shuvi/schemesinterceptor/
│       │   ├── BlankActivity.java
│       │   ├── SchemeAdapter.java
│       │   ├── SchemeManager.java
│       │   └── SettingsActivity.java
│       └── res/
├── gradle/
│   └── scheme-manifest.gradle
└── .github/workflows/build.yml
```

## GitHub Actions

工作流文件为 `.github/workflows/build.yml`，在 push、pull request 或手动触发时：

1. checkout 源码；
2. 配置 JDK 17；
3. 配置 Gradle 9.7.1；
4. 执行 `gradle assembleDebug assembleRelease`；
5. 动态发现每个 APK，并以 APK 文件名创建独立的、未归档 artifact，便于单独下载所需架构与构建类型。

## 许可证

本项目采用 [GNU General Public License v3.0](LICENSE)（GPL-3.0）授权。

你可以依据 GPLv3 的条款使用、研究、复制、修改和分发本项目。分发本项目或其衍生作品时，必须遵守 GPLv3 的适用要求，包括保留版权和许可证声明，并向接收者提供相应的源代码或获取源代码的方式。

本项目按“现状”提供，不提供任何明示或默示担保。完整的许可证条款请参阅 [LICENSE](LICENSE) 文件。
