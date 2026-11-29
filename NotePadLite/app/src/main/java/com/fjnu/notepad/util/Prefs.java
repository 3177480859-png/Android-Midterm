package com.fjnu.notepad.util;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.fjnu.notepad.R;
import com.fjnu.notepad.data.NotePadContract;

/**
 * 偏好设置：保存排序方式、主题配色、深色模式等。
 */
public final class Prefs {

    private static final String FILE_NAME = "notepad_prefs";

    public static final String KEY_SORT_FIELD = "sort_field";
    public static final String KEY_SORT_ASC = "sort_asc";
    public static final String KEY_THEME = "theme_index";
    public static final String KEY_DARK = "dark_mode";

    public static final String SORT_MODIFIED = "modified";
    public static final String SORT_CREATED = "created";
    public static final String SORT_TITLE = "title";

    private Prefs() {
    }

    public static SharedPreferences get(Context context) {
        return context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    public static String getSortField(Context context) {
        return get(context).getString(KEY_SORT_FIELD, SORT_MODIFIED);
    }

    public static void setSortField(Context context, String field) {
        get(context).edit().putString(KEY_SORT_FIELD, field).apply();
    }

    public static boolean isSortAscending(Context context) {
        return get(context).getBoolean(KEY_SORT_ASC, false);
    }

    public static void setSortAscending(Context context, boolean asc) {
        get(context).edit().putBoolean(KEY_SORT_ASC, asc).apply();
    }

    public static String getSortOrder(Context context) {
        String field = getSortField(context);
        String column;
        switch (field) {
            case SORT_CREATED:
                column = NotePadContract.COLUMN_CREATED;
                break;
            case SORT_TITLE:
                column = NotePadContract.COLUMN_TITLE + " COLLATE LOCALIZED";
                break;
            case SORT_MODIFIED:
            default:
                column = NotePadContract.COLUMN_MODIFIED;
                break;
        }
        return column + (isSortAscending(context) ? " ASC" : " DESC");
    }

    public static int getThemeIndex(Context context) {
        return get(context).getInt(KEY_THEME, 0);
    }

    public static void setThemeIndex(Context context, int index) {
        get(context).edit().putInt(KEY_THEME, index).apply();
    }

    public static boolean isDark(Context context) {
        return get(context).getBoolean(KEY_DARK, false);
    }

    public static void setDark(Context context, boolean dark) {
        get(context).edit().putBoolean(KEY_DARK, dark).apply();
    }

    /** 在 setContentView 之前调用，切换整体配色 */
    public static void applyTheme(Activity activity) {
        activity.setTheme(getThemeRes(activity));
    }

    public static int getThemeRes(Context context) {
        switch (getThemeIndex(context)) {
            case 1:
                return R.style.Theme_NotePad_Teal;
            case 2:
                return R.style.Theme_NotePad_Orange;
            case 3:
                return R.style.Theme_NotePad_Rose;
            case 0:
            default:
                return R.style.Theme_NotePad_Indigo;
        }
    }

    /** 应用深色模式 */
    public static void applyNightMode(Context context) {
        AppCompatDelegate.setDefaultNightMode(isDark(context)
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
