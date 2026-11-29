# NotePad 记事本（Android 期中实验）

> 基于 Android 经典 NotePad 示例扩展的本地记事本应用  
> Java · Material 3 · ContentProvider + SQLite · Gradle

![笔记列表](docs/screenshots/01_home_list.png)

## 一、项目简介

本项目以课程提供的 NotePad 示例为基础，在保留其 "ContentProvider + SQLite" 数据组织方式的前提下，
完成了笔记时间戳、标题/内容搜索两项基本功能，并扩展了笔记分类、排序与偏好设置、主题配色与
**夜间模式**、笔记导出与分享四项扩展功能。界面使用 Material 3 组件重新设计，支持 4 套主题配色与
深色模式，数据全部保存在本地，无需联网。

- 包名：`com.fjnu.notepad`
- 最低版本：Android 7.0（API 24）
- 编译 / 目标 SDK：compileSdk 37，targetSdk 34
- 测试环境：雷电模拟器 14，Android 14（API 34），1080×1920

## 二、功能完成情况（对应评分细则）

| 评分项 | 分值 | 实现情况 | 状态 |
| --- | --- | --- | --- |
| 基本功能 1：笔记列表时间戳 | 5 | 列表显示“刚刚 / x 分钟前 / 今天 HH:mm / 昨天 HH:mm / M月d日 HH:mm / yyyy年M月d日”，编辑页显示完整创建与修改时间 | 已完成 |
| 基本功能 2：标题或内容搜索 | 5 | 顶部搜索框实时对 title 与 note 做联合 LIKE 查询，可与分类筛选叠加，显示结果数量与空状态 | 已完成 |
| 扩展功能 1：笔记分类 | 4 | 默认 / 工作 / 学习 / 生活 / 灵感五类，列表色条 + 分类标签，支持按分类筛选 | 已完成 |
| 扩展功能 2：排序与偏好设置 | 4 | 按修改时间 / 创建时间 / 标题排序，升降序，SharedPreferences 持久化 | 已完成 |
| 扩展功能 3：主题配色与夜间模式 | 4 | 靛蓝、青碧、暖橙、玫瑰四套 Material 3 主题；**夜间模式**开关，全局生效并持久化 | 已完成 |
| 扩展功能 4：导出与分享 | 4 | 导出全部笔记为 TXT 到“下载/NotePad”，支持系统分享全部或单条笔记 | 已完成 |
| README 文档 | 2 | 本文档（README.md / README.pdf），含功能说明、页面截图与技术实现 | 已完成 |

> 评分细则中扩展功能每项 4 分、完成 2 项以上最高 8 分。本项目完成 4 项扩展功能，达到该项上限。

## 三、界面预览

### 3.1 笔记列表与时间戳

列表卡片左侧用分类颜色竖条区分，底部显示分类标签与相对时间。时间戳规则：1 分钟内“刚刚”，
1 小时内“x 分钟前”，当天“今天 HH:mm”，昨天“昨天 HH:mm”，今年内“M月d日 HH:mm”，更早显示年份。

![笔记列表](docs/screenshots/01_home_list.png)

### 3.2 标题或内容搜索

搜索框输入即触发查询，同时匹配标题与正文，文本框右侧提供一键清除；无结果时显示空状态提示。

| 按内容搜索“时间戳” | 按标题搜索“周会” |
| --- | --- |
| ![内容搜索](docs/screenshots/02_search_content.png) | ![标题搜索](docs/screenshots/03_search_title.png) |

### 3.3 笔记分类

五类笔记用不同颜色标识，列表顶部 Chip 可切换分类；编辑页可选择分类，分类会随笔记一起保存。

![分类筛选](docs/screenshots/04_category_filter.png)

### 3.4 排序与偏好设置

主界面排序菜单与设置页共享同一份 SharedPreferences：支持按修改时间、创建时间、标题排序，
并可切换升序 / 降序；标题排序使用 `COLLATE LOCALIZED`，中文按本地化规则排序。

| 列表排序菜单 | 设置页 |
| --- | --- |
| ![排序菜单](docs/screenshots/05_sort_menu.png) | ![设置页](docs/screenshots/08_settings.png) |

### 3.5 夜间模式（重点扩展）

入口：**设置 → 外观 → 夜间模式**。打开后所有页面立即切换为 Material 3 暗色主题，状态栏、
卡片、文字、分类标签与输入框均做了对比度适配；开关状态保存在 SharedPreferences 中，重启应用后保持。
实现上使用 `AppCompatDelegate.setDefaultNightMode()` 切换 DayNight 模式，并在 `values-night/colors.xml`
中为浅色容器提供深色替代值。

| 夜间模式开关 | 夜间模式下的笔记列表 |
| --- | --- |
| ![夜间模式设置](docs/screenshots/12_dark_settings.png) | ![夜间模式列表](docs/screenshots/10_dark_mode.png) |

### 3.6 导出与分享

导出全部笔记为 UTF-8 编码的 TXT 文件，Android 10+ 通过 MediaStore 写入“下载/NotePad”目录，
无需存储权限；导出完成对话框显示条数与保存位置，并可直接分享文本。列表长按菜单可分享或删除单条笔记。

![导出](docs/screenshots/11_export.png)

### 3.7 编辑、自动保存与删除

编辑页包含标题、正文、分类与创建/修改时间；返回、保存按钮或 `onPause()` 都会触发自动保存。
若标题与正文均为空则不生成空笔记；删除操作提供二次确认。

| 编辑已有笔记 | 新建笔记 |
| --- | --- |
| ![编辑](docs/screenshots/06_editor.png) | ![新建](docs/screenshots/07_new_note.png) |

## 四、技术实现

### 4.1 总体架构

界面层（Activity / Adapter）→ 数据访问层（NoteRepository / ContentResolver）→
ContentProvider（NotePadProvider）→ SQLite（notepad.db）；工具类负责时间、分类、偏好与导出。

![架构](docs/screenshots/00_architecture.png)

### 4.2 数据存储

- ContentProvider authority：`com.fjnu.notepad.provider`
- 集合 URI：`content://com.fjnu.notepad.provider/notes`
- 数据库：`notepad.db`，表 `notes`

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `_id` | INTEGER | 主键，自增 |
| `title` | TEXT | 标题，空标题保存为“无标题笔记” |
| `note` | TEXT | 正文 |
| `created` | INTEGER | 创建时间（毫秒时间戳） |
| `modified` | INTEGER | 修改时间（毫秒时间戳），默认按此字段降序 |
| `category` | TEXT | 分类：默认 / 工作 / 学习 / 生活 / 灵感 |

`NotePadProvider` 使用 `UriMatcher` 匹配集合与单条 URI，实现 query / insert / update / delete / getType，
写入后调用 `notifyChange` 通知数据变化；插入与更新会自动补全时间戳与默认分类。

### 4.3 关键类

| 类 | 职责 |
| --- | --- |
| `ui/MainActivity` | 列表、搜索、分类筛选、排序菜单、导出 |
| `ui/NoteEditorActivity` | 新建 / 编辑、自动保存、分享、删除 |
| `ui/SettingsActivity` | 排序、主题配色、夜间模式 |
| `ui/NoteAdapter` | 列表项渲染与点击 / 长按事件 |
| `data/NotePadProvider` | ContentProvider 与 SQLite 实现 |
| `data/NoteRepository` | 查询条件、排序与 CRUD 封装 |
| `util/TimeUtil` | 相对时间与完整时间格式化 |
| `util/Prefs` | 排序、主题、夜间模式偏好读写 |
| `util/ExportUtil` | 导出 TXT 与系统分享 |

### 4.4 搜索与排序

搜索使用 `(title LIKE ? OR note LIKE ?)`，关键字通过 `selectionArgs` 传入，避免 SQL 注入；
分类筛选以 `AND category = ?` 叠加。排序语句由 `Prefs.getSortOrder()` 生成，标题排序使用
`COLLATE LOCALIZED`，方向由升序开关控制。

### 4.5 夜间模式

`Prefs.applyNightMode()` 在 Application 启动时调用 `AppCompatDelegate.setDefaultNightMode()`；
设置页开关切换后立即生效并保存到 `notepad_prefs`。四套主题样式分别覆盖 `colorPrimary`、
`colorPrimaryContainer`、`colorOnPrimaryContainer` 与状态栏颜色，夜间模式下由 DayNight 主题与
`values-night` 资源共同适配。

## 五、构建与运行

```bash
cd NotePadLite
./gradlew assembleDebug        # Windows 使用 gradlew.bat assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

也可以直接用 Android Studio 打开 `NotePadLite` 目录。首次启动自动创建数据库，无需额外配置。

## 六、目录结构

```
NotePadLite/
├─ app/src/main/AndroidManifest.xml
├─ app/src/main/java/com/fjnu/notepad/
│  ├─ NotePadApp.java
│  ├─ data/NotePadContract.java
│  ├─ data/NotePadProvider.java
│  ├─ data/NoteRepository.java
│  ├─ model/Note.java
│  ├─ model/Category.java
│  ├─ ui/MainActivity.java
│  ├─ ui/NoteEditorActivity.java
│  ├─ ui/SettingsActivity.java
│  ├─ ui/NoteAdapter.java
│  ├─ ui/CategoryChips.java
│  └─ util/{Prefs, TimeUtil, ExportUtil}.java
├─ app/src/main/res/            layout / menu / values / values-night / drawable / mipmap
└─ docs/screenshots/            README 使用的页面截图
```

## 七、已知不足与后续改进

- 数据仅保存在本地，尚未实现云备份与恢复；
- 笔记仅支持纯文本，暂未支持图片、语音、视频等多媒体；
- 尚未实现待办提醒、桌面便签、OCR 等功能；
- 搜索为 LIKE 匹配，数据量很大时可改用 FTS 或 Room 全文检索。

后续可使用 Room 重构数据层、接入云同步、增加待办与便签小部件，并补充分页加载与无障碍支持。
