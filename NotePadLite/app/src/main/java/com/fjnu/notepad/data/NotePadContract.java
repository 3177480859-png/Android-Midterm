package com.fjnu.notepad.data;

import android.net.Uri;
import android.provider.BaseColumns;

/**
 * 笔记数据库的契约类：统一管理 ContentProvider 的 authority、表名与字段名。
 * 与课程参考的 NotePad 示例保持一致，采用 ContentProvider + SQLite 的方式存储数据。
 */
public final class NotePadContract {

    private NotePadContract() {
    }

    /** ContentProvider 的授权标识，必须与 AndroidManifest.xml 中的声明一致 */
    public static final String AUTHORITY = "com.fjnu.notepad.provider";

    /** notes 表的访问 URI */
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/notes");

    /** 表名 */
    public static final String TABLE_NAME = "notes";

    public static final String COLUMN_ID = BaseColumns._ID;
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_NOTE = "note";
    /** 创建时间，毫秒时间戳 */
    public static final String COLUMN_CREATED = "created";
    /** 最后修改时间，毫秒时间戳 */
    public static final String COLUMN_MODIFIED = "modified";
    /** 笔记分类：默认 / 工作 / 学习 / 生活 / 灵感 */
    public static final String COLUMN_CATEGORY = "category";

    /** 查询时使用的默认列集合 */
    public static final String[] PROJECTION = new String[]{
            COLUMN_ID, COLUMN_TITLE, COLUMN_NOTE,
            COLUMN_CREATED, COLUMN_MODIFIED, COLUMN_CATEGORY
    };

    public static final String DEFAULT_SORT_ORDER = COLUMN_MODIFIED + " DESC";

    public static final String CONTENT_TYPE =
            "vnd.android.cursor.dir/vnd.fjnu.notepad.notes";
    public static final String CONTENT_ITEM_TYPE =
            "vnd.android.cursor.item/vnd.fjnu.notepad.note";

    /** 建表语句 */
    public static final String SQL_CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + " ("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_TITLE + " TEXT NOT NULL, "
                    + COLUMN_NOTE + " TEXT, "
                    + COLUMN_CREATED + " INTEGER NOT NULL, "
                    + COLUMN_MODIFIED + " INTEGER NOT NULL, "
                    + COLUMN_CATEGORY + " TEXT NOT NULL DEFAULT '默认'"
                    + ");";

    public static final String SQL_DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;
}
