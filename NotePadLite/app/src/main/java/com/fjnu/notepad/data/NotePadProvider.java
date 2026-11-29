package com.fjnu.notepad.data;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.net.Uri;

/**
 * 笔记数据的 ContentProvider 实现，内部使用 SQLite 数据库保存笔记。
 * 参考课程资料中的 NotePadProvider 结构：URI 匹配、增删改查、通知数据变化。
 */
public class NotePadProvider extends ContentProvider {

    private static final String DB_NAME = "notepad.db";
    private static final int DB_VERSION = 1;

    private static final int NOTES = 1;
    private static final int NOTE_ID = 2;

    private static final UriMatcher sUriMatcher = buildUriMatcher();

    private DatabaseHelper mOpenHelper;

    private static UriMatcher buildUriMatcher() {
        UriMatcher matcher = new UriMatcher(UriMatcher.NO_MATCH);
        matcher.addURI(NotePadContract.AUTHORITY, "notes", NOTES);
        matcher.addURI(NotePadContract.AUTHORITY, "notes/#", NOTE_ID);
        return matcher;
    }

    private static class DatabaseHelper extends SQLiteOpenHelper {
        DatabaseHelper(Context context) {
            super(context, DB_NAME, null, DB_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(NotePadContract.SQL_CREATE_TABLE);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // 实验阶段直接重建表，正式项目应做数据迁移
            db.execSQL(NotePadContract.SQL_DROP_TABLE);
            onCreate(db);
        }
    }

    @Override
    public boolean onCreate() {
        mOpenHelper = new DatabaseHelper(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        SQLiteDatabase db = mOpenHelper.getReadableDatabase();
        Cursor cursor;
        switch (sUriMatcher.match(uri)) {
            case NOTES:
                cursor = db.query(NotePadContract.TABLE_NAME, projection, selection,
                        selectionArgs, null, null,
                        sortOrder == null ? NotePadContract.DEFAULT_SORT_ORDER : sortOrder);
                break;
            case NOTE_ID:
                String id = uri.getPathSegments().get(1);
                cursor = db.query(NotePadContract.TABLE_NAME, projection,
                        NotePadContract.COLUMN_ID + "=" + id
                                + (!android.text.TextUtils.isEmpty(selection) ? " AND (" + selection + ')' : ""),
                        selectionArgs, null, null,
                        sortOrder == null ? NotePadContract.DEFAULT_SORT_ORDER : sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI " + uri);
        }
        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    @Override
    public String getType(Uri uri) {
        switch (sUriMatcher.match(uri)) {
            case NOTES:
                return NotePadContract.CONTENT_TYPE;
            case NOTE_ID:
                return NotePadContract.CONTENT_ITEM_TYPE;
            default:
                throw new IllegalArgumentException("Unknown URI " + uri);
        }
    }

    @Override
    public Uri insert(Uri uri, ContentValues initialValues) {
        if (sUriMatcher.match(uri) != NOTES) {
            throw new IllegalArgumentException("Unknown URI " + uri);
        }
        ContentValues values = initialValues != null
                ? new ContentValues(initialValues) : new ContentValues();
        Long now = System.currentTimeMillis();
        if (!values.containsKey(NotePadContract.COLUMN_TITLE)) {
            values.put(NotePadContract.COLUMN_TITLE, "无标题笔记");
        }
        if (!values.containsKey(NotePadContract.COLUMN_CREATED)) {
            values.put(NotePadContract.COLUMN_CREATED, now);
        }
        if (!values.containsKey(NotePadContract.COLUMN_MODIFIED)) {
            values.put(NotePadContract.COLUMN_MODIFIED, now);
        }
        if (!values.containsKey(NotePadContract.COLUMN_NOTE)) {
            values.put(NotePadContract.COLUMN_NOTE, "");
        }
        if (!values.containsKey(NotePadContract.COLUMN_CATEGORY)) {
            values.put(NotePadContract.COLUMN_CATEGORY, "默认");
        }
        SQLiteDatabase db = mOpenHelper.getWritableDatabase();
        long rowId = db.insert(NotePadContract.TABLE_NAME, null, values);
        if (rowId > 0) {
            Uri noteUri = ContentUris.withAppendedId(NotePadContract.CONTENT_URI, rowId);
            if (getContext() != null) {
                getContext().getContentResolver().notifyChange(noteUri, null);
                getContext().getContentResolver().notifyChange(NotePadContract.CONTENT_URI, null);
            }
            return noteUri;
        }
        throw new SQLException("Failed to insert row into " + uri);
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        SQLiteDatabase db = mOpenHelper.getWritableDatabase();
        int count;
        if (!values.containsKey(NotePadContract.COLUMN_MODIFIED)) {
            values.put(NotePadContract.COLUMN_MODIFIED, System.currentTimeMillis());
        }
        switch (sUriMatcher.match(uri)) {
            case NOTES:
                count = db.update(NotePadContract.TABLE_NAME, values, selection, selectionArgs);
                break;
            case NOTE_ID:
                String id = uri.getPathSegments().get(1);
                count = db.update(NotePadContract.TABLE_NAME, values,
                        NotePadContract.COLUMN_ID + "=" + id
                                + (!android.text.TextUtils.isEmpty(selection) ? " AND (" + selection + ')' : ""),
                        selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI " + uri);
        }
        if (getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
            getContext().getContentResolver().notifyChange(NotePadContract.CONTENT_URI, null);
        }
        return count;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        SQLiteDatabase db = mOpenHelper.getWritableDatabase();
        int count;
        switch (sUriMatcher.match(uri)) {
            case NOTES:
                count = db.delete(NotePadContract.TABLE_NAME, selection, selectionArgs);
                break;
            case NOTE_ID:
                String id = uri.getPathSegments().get(1);
                count = db.delete(NotePadContract.TABLE_NAME,
                        NotePadContract.COLUMN_ID + "=" + id
                                + (!android.text.TextUtils.isEmpty(selection) ? " AND (" + selection + ')' : ""),
                        selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI " + uri);
        }
        if (getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
            getContext().getContentResolver().notifyChange(NotePadContract.CONTENT_URI, null);
        }
        return count;
    }
}
