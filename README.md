# Steven's Mod API(English)

A personal NeoForge API library that shares common code — such as creative tabs and utility classes — across my other mods.   

[![Available on GitHub](https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Favailable%2Fgithub_vector.svg&n=-1)](https://github.com/Steven23334/Steven_Mod_API)

## 📦 Features

- **Creative Tab Contribution**
  Sub-mods can register their items into this API's creative tab `steven_tab`:

  ```java
  ApiTabContributors.register(() -> List.of(
      new ItemStack(MyItems.MY_ITEM.get())
  ));
  ```

- **Maid Animation Wand**
  Adds `steven_mod_api:animation_wand` to the `steven_tab` creative tab. Right-click a maid with it to open an animation browser. Animations are automatically grouped into browser-like tabs by the mod that provides them, and the tab bar is paginated when many mods are installed. The screen has a scrollable animation list and a stop button.
  - Touhou Little Maid GeckoLib animations are read from the maid's current model.
  - YSM roulette animations are read from the YSM model manifest when the maid uses a YSM model.
  - If Touhou Little Maid is not installed, the item only opens a dependency prompt with a Modrinth link and an exit button.

- **Animation Provider API**
  Mods can implement `AnimationProvider` and register it with `AnimationProviderRegistry`, or expose it through `META-INF/services/com.github.steven23334.steven_mod_api.client.animation.AnimationProvider`. Server-side playback handlers can be registered with `ServerAnimationRegistry`.

- **Configuration Book**
  Adds `steven_mod_api:config_book` to the creative tab. Right-click to open the configuration browser:
  - A **mod menu** dropdown at the top. Click it to expand the mod list; the list has up/down arrows for pagination and collapses automatically after a mod is selected.
  - The number of mods shown per page adapts to the window size, while the dropdown width and text width stay stable.
  - Each mod entry can have a fully custom display name and icon.
  - A category sidebar and NeoForge-like controls: boolean toggle, integer/decimal sliders, text field, enum cycle button, action button and jump button.
  - Jump buttons can open another category/provider or run a custom action such as opening any screen.
  - All text fields use `Component`, so every name, description, label and button text supports translation keys.

  ```java
  ConfigBookRegistry.register(new ConfigBookProvider() {
      @Override
      public String id() {
          return "mymod";
      }

      @Override
      public List<ConfigCategory> categories() {
          return List.of(new ConfigCategory("general",
              Component.translatable("config.mymod.category.general"),
              List.of(
                  ConfigBookEntries.bool(
                      Component.translatable("config.mymod.option.enabled"),
                      Component.translatable("config.mymod.option.enabled.desc"),
                      MyConfig::isEnabled, MyConfig::setEnabled, MyConfig::save),
                  ConfigBookEntries.jumpToCategory(
                      Component.translatable("config.mymod.option.other"),
                      Component.translatable("config.mymod.option.other.desc"),
                      Component.translatable("config.mymod.option.other.button"),
                      "othermod", "general"))));
      }
  });
  ```

  Providers can also be discovered through
  `META-INF/services/com.github.steven23334.steven_mod_api.configbook.ConfigBookProvider`.

## 🔧 Adding as a Dependency

**Option 1: Source Subproject**

`settings.gradle`:
```groovy
include ':steven_mod_api'
project(':steven_mod_api').projectDir = file('../Steven_Mod_API')
```

`build.gradle`:
```groovy
dependencies {
    implementation project(':steven_mod_api')
}
```

**Option 2: Local JAR**

Place the built JAR into `libs/`, then:
```groovy
implementation 'blank:steven_mod_api:1.0.0'
```

`neoforge.mods.toml`:
```toml
[[dependencies.your_mod_id]]
    modId = "steven_mod_api"
    type = "required"
    versionRange = "[1.0.0,)"
    ordering = "AFTER"
    side = "BOTH"
```

## 🧩 Public API

- `ApiTabContributors.register(Supplier<List<ItemStack>>)` — Register items to be shown in the API's creative tab
- `ApiTabContributors.collectAll()` — Collect all contributed items (internal use)
- `ConfigBookRegistry.register(ConfigBookProvider)` — Register a mod's configuration pages
- `ConfigBookEntries.*` — Factory methods for boolean/integer/decimal/string/enum/action/jump entries

## ⚠️ Requirements

- **Minecraft**: 1.21.1
- **NeoForge**: 21.1.188+
- **Java**: 21

## 📜 License

- Assets and Code: [MIT License](https://mit-license.org/)

## 🙏 Authors

- Programmer: Steven23334   
---

# Steven's Mod API（中文）

一个个人向的 NeoForge 前置 API 库，用于在我的其他模组之间共享公共代码（如物品标签页、工具类等）。   

[![Available on GitHub](https://wsrv.nl/?url=https%3A%2F%2Fcdn.jsdelivr.net%2Fnpm%2F%40intergrav%2Fdevins-badges%403%2Fassets%2Fcozy%2Favailable%2Fgithub_vector.svg&n=-1)](https://github.com/Steven23334/Steven_Mod_API)

## 📦 功能

- **物品标签页贡献**
  子模组可以把物品注册进本 API 的创造模式标签页 `steven_tab`：

  ```java
  ApiTabContributors.register(() -> List.of(
      new ItemStack(MyItems.MY_ITEM.get())
  ));
  ```

- **女仆动画魔杖**
  在 `steven_tab` 创造模式标签页中加入 `steven_mod_api:animation_wand`。对女仆右键打开动画浏览器：
  - 按“提供动画的模组”自动分组为类似浏览器的标签页；模组较多时标签栏会自动分页。
  - 动画列表可滚动，点击即可播放，界面底部有停止按钮。
  - 车万女仆（Touhou Little Maid）动画从女仆当前模型的 GeckoLib 动画文件读取。
  - 女仆使用 YSM 模型时，从 YSM 模型清单读取轮盘动画。
  - 未安装车万女仆时，物品只会打开依赖提示界面，提供 Modrinth 链接和退出按钮。

- **动画提供者 API**
  模组可以实现 `AnimationProvider` 并通过 `AnimationProviderRegistry` 注册，或通过 `META-INF/services/com.github.steven23334.steven_mod_api.client.animation.AnimationProvider` 自动发现。服务端播放处理器可通过 `ServerAnimationRegistry` 注册。

- **配置书**
  在创造模式标签页中加入 `steven_mod_api:config_book`。右键打开配置浏览器：
  - 顶部为“模组菜单”下拉框。点击展开模组列表，列表上下箭头用于翻页，点击某个模组后自动收起。
  - 每页显示的模组数量随窗口大小自适应，下拉框宽度和文字宽度保持稳定。
  - 每个模组条目都可以完全自定义名称和图标。
  - 下方提供分类侧栏和类似 NeoForge 的控件：开关、整数/浮点滑动条、文本框、枚举循环按钮、动作按钮和跳转按钮。
  - 跳转按钮可以打开其他分类/其他模组，也可以执行自定义动作（例如打开任意界面）。
  - 所有文本字段都是 `Component`，因此名称、描述、标签和按钮文字全部支持翻译键。

  ```java
  ConfigBookRegistry.register(new ConfigBookProvider() {
      @Override
      public String id() {
          return "mymod";
      }

      @Override
      public List<ConfigCategory> categories() {
          return List.of(new ConfigCategory("general",
              Component.translatable("config.mymod.category.general"),
              List.of(
                  ConfigBookEntries.bool(
                      Component.translatable("config.mymod.option.enabled"),
                      Component.translatable("config.mymod.option.enabled.desc"),
                      MyConfig::isEnabled, MyConfig::setEnabled, MyConfig::save),
                  ConfigBookEntries.jumpToCategory(
                      Component.translatable("config.mymod.option.other"),
                      Component.translatable("config.mymod.option.other.desc"),
                      Component.translatable("config.mymod.option.other.button"),
                      "othermod", "general"))));
      }
  });
  ```

  也可以通过
  `META-INF/services/com.github.steven23334.steven_mod_api.configbook.ConfigBookProvider`
  自动发现配置提供者。

## 🔧 作为前置引入

**方式一：源码子项目**

`settings.gradle`：
```groovy
include ':steven_mod_api'
project(':steven_mod_api').projectDir = file('../Steven_Mod_API')
```

`build.gradle`：
```groovy
dependencies {
    implementation project(':steven_mod_api')
}
```

**方式二：本地 JAR**

把构建出的 JAR 放入 `libs/`，然后：
```groovy
implementation 'blank:steven_mod_api:1.0.0'
```

`neoforge.mods.toml`：
```toml
[[dependencies.your_mod_id]]
    modId = "steven_mod_api"
    type = "required"
    versionRange = "[1.0.0,)"
    ordering = "AFTER"
    side = "BOTH"
```

## 🧩 公开 API

- `ApiTabContributors.register(Supplier<List<ItemStack>>)` — 注册要显示在 API 标签页里的物品
- `ApiTabContributors.collectAll()` — 收集所有贡献物品（内部使用）
- `ConfigBookRegistry.register(ConfigBookProvider)` — 注册一个模组的配置页面
- `ConfigBookEntries.*` — 布尔/整数/浮点/字符串/枚举/动作/跳转配置项的工厂方法

## ⚠️ 前置要求

- **Minecraft**：1.21.1
- **NeoForge**：21.1.188+
- **Java**：21

## 📜 许可证

- 资产与代码：[MIT License](https://mit-license.org/)

## 🙏 作者

- 程序：Steven23334