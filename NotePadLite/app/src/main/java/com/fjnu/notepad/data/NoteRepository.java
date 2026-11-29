package com.fjnu.notepad.data;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

import com.fjnu.notepad.model.Note;

import java.util.ArrayList;
import java.util.List;

/**
 * 笔记仓库：对 ContentProvider 的查询、插入、更新、删除做一层封装，
 * 让界面层不必直接拼接 SQL 或 URI。
 */
public final class NoteRepository {

    private NoteRepository() {
    }

    /**
     * 查询笔记列表。
     *
     * @param keyword  搜索关键字，匹配标题或内容，为空表示不过滤
     * @param category 分类过滤，null 表示全部分类
     * @param sortOrder SQLite 排序语句
     */
    public static List<Note> query(ContentResolver resolver, String keyword,
                                   String category, String sortOrder) {
        StringBuilder selection = new StringBuilder();
        List<String> args = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            selection.append("(")
                    .append(NotePadContract.COLUMN_TITLE).append(" LIKE ? OR ")
                    .append(NotePadContract.COLUMN_NOTE).append(" LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (category != null && !category.isEmpty()) {
            if (selection.length() > 0) {
                selection.append(" AND ");
            }
            selection.append(NotePadContract.COLUMN_CATEGORY).append(" = ?");
            args.add(category);
        }

        String selectionArgs[] = args.isEmpty() ? null : args.toArray(new String[0]);
        List<Note> notes = new ArrayList<>();
        Cursor cursor = resolver.query(NotePadContract.CONTENT_URI,
                NotePadContract.PROJECTION,
                selection.length() == 0 ? null : selection.toString(),
                selectionArgs,
                sortOrder);
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    notes.add(Note.fromCursor(cursor));
                }
            } finally {
                cursor.close();
            }
        }
        return notes;
    }

    /** 按 id 读取一条笔记，不存在时返回 null */
    public static Note get(ContentResolver resolver, long id) {
        Uri uri = ContentUris.withAppendedId(NotePadContract.CONTENT_URI, id);
        Cursor cursor = resolver.query(uri, NotePadContract.PROJECTION,
                null, null, null);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    return Note.fromCursor(cursor);
                }
            } finally {
                cursor.close();
            }
        }
        return null;
    }

    /** 插入笔记，返回新记录的 id */
    public static long insert(ContentResolver resolver, Note note) {
        Uri uri = resolver.insert(NotePadContract.CONTENT_URI, note.toValues());
        return uri == null ? -1 : ContentUris.parseId(uri);
    }

    /** 更新笔记 */
    public static int update(ContentResolver resolver, Note note) {
        Uri uri = ContentUris.withAppendedId(NotePadContract.CONTENT_URI, note.id);
        return resolver.update(uri, note.toValues(), null, null);
    }

    /** 删除笔记 */
    public static int delete(ContentResolver resolver, long id) {
        Uri uri = ContentUris.withAppendedId(NotePadContract.CONTENT_URI, id);
        return resolver.delete(uri, null, null);
    }

    /** 统计笔记数量，用于列表副标题 */
    public static int count(ContentResolver resolver) {
        Cursor cursor = resolver.query(NotePadContract.CONTENT_URI,
                new String[]{NotePadContract.COLUMN_ID}, null, null, null);
        int count = 0;
        if (cursor != null) {
            count = cursor.getCount();
            cursor.close();
        }
        return count;
    }
}
