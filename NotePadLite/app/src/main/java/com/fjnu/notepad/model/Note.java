package com.fjnu.notepad.model;

import android.content.ContentValues;
import android.database.Cursor;

import com.fjnu.notepad.data.NotePadContract;

/** 一条笔记的实体类 */
public class Note {

    public long id;
    public String title;
    public String content;
    public long created;
    public long modified;
    public Category category = Category.DEFAULT;

    public Note() {
    }

    public static Note fromCursor(Cursor c) {
        Note n = new Note();
        n.id = c.getLong(c.getColumnIndexOrThrow(NotePadContract.COLUMN_ID));
        n.title = c.getString(c.getColumnIndexOrThrow(NotePadContract.COLUMN_TITLE));
        n.content = c.getString(c.getColumnIndexOrThrow(NotePadContract.COLUMN_NOTE));
        n.created = c.getLong(c.getColumnIndexOrThrow(NotePadContract.COLUMN_CREATED));
        n.modified = c.getLong(c.getColumnIndexOrThrow(NotePadContract.COLUMN_MODIFIED));
        n.category = Category.fromLabel(
                c.getString(c.getColumnIndexOrThrow(NotePadContract.COLUMN_CATEGORY)));
        return n;
    }

    public ContentValues toValues() {
        ContentValues values = new ContentValues();
        values.put(NotePadContract.COLUMN_TITLE, title);
        values.put(NotePadContract.COLUMN_NOTE, content);
        values.put(NotePadContract.COLUMN_CREATED, created);
        values.put(NotePadContract.COLUMN_MODIFIED, modified);
        values.put(NotePadContract.COLUMN_CATEGORY, category.label);
        return values;
    }
}
