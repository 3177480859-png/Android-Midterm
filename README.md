# Android 期中实验 · NotePad 记事本

Android 期末/期中实验项目：基于经典 NotePad 示例扩展的本地记事本应用，使用 **Java + Material 3 + ContentProvider + SQLite** 实现。

![主界面](docs/screenshots/01_home_list.png)

## 功能

- 笔记列表显示相对时间戳（刚刚 / 分钟前 / 今天 / 昨天 / 日期）
- 按标题或内容实时搜索，可与分类筛选叠加
- 笔记分类：默认 / 工作 / 学习 / 生活 / 灵感，带颜色标签
- 排序与偏好设置：修改时间 / 创建时间 / 标题，升降序，持久化
- 主题配色与**夜间模式**（深色模式）
- 导出全部笔记为 TXT 到“下载/NotePad”，支持系统分享
- 编辑自动保存、空笔记不保存、删除二次确认

## 项目结构

```
NotePadLite/
├─ app/src/main/java/com/fjnu/notepad/
│  ├─ data/      ContentProvider、契约类、Repository
│  ├─ model/     Note、Category
│  ├─ ui/        MainActivity、NoteEditorActivity、SettingsActivity、Adapter
│  └─ util/      Prefs、TimeUtil、ExportUtil
├─ app/src/main/res/   布局、菜单、主题、values-night
├─ docs/screenshots/   README 截图
├─ README.md / README.pdf / README.docx
└─ （完整项目已在仓库中，可在 GitHub 页面 Code → Download ZIP 下载）
```

## 构建运行

```bash
cd NotePadLite
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

也可以直接用 Android Studio 打开 `NotePadLite` 目录。最低支持 Android 7.0（API 24）。

## 文档

- 详细 README：[NotePadLite/README.md](NotePadLite/README.md)
- 实验报告：见 `NotePadLite/README.pdf` 及提交包中的实验报告
- 下载完整项目：GitHub 页面右上角 **Code → Download ZIP**

> 说明：GitHub 仓库名仅支持 ASCII 字符，原定的中文名“Android期中”已自动调整为 `Android-Midterm`。
