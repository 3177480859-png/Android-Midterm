package com.fjnu.notepad.util;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import com.fjnu.notepad.data.NoteRepository;
import com.fjnu.notepad.model.Note;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 导出与分享：把笔记导出为 txt 文件，或通过系统分享面板发送。
 */
public final class ExportUtil {

    private ExportUtil() {
    }

    /** 导出结果：文件位置、文件内容、笔记条数 */
    public static class Result {
        public final String location;
        public final String content;
        public final int count;

        Result(String location, String content, int count) {
            this.location = location;
            this.content = content;
            this.count = count;
        }
    }

    /**
     * 导出全部笔记到“下载/NotePad”目录（Android 10 及以上使用 MediaStore，
     * 低版本写入应用专属外部目录），返回导出结果，失败返回 null。
     */
    public static Result exportAll(Activity activity) {
        List<Note> notes = NoteRepository.query(activity.getContentResolver(),
                null, null, Prefs.getSortOrder(activity));
        if (notes.isEmpty()) {
            return null;
        }
        String content = buildContent(notes);
        String fileName = "notes_"
                + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(new Date())
                + ".txt";
        try {
            String location;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
                values.put(MediaStore.Downloads.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS + "/NotePad");
                ContentResolver resolver = activity.getContentResolver();
                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) {
                    return null;
                }
                try (OutputStream os = resolver.openOutputStream(uri)) {
                    if (os == null) {
                        return null;
                    }
                    os.write(content.getBytes(StandardCharsets.UTF_8));
                }
                location = "下载/NotePad/" + fileName;
            } else {
                File dir = new File(activity.getExternalFilesDir(null), "NotePad");
                if (!dir.exists() && !dir.mkdirs()) {
                    return null;
                }
                File file = new File(dir, fileName);
                try (OutputStream os = new java.io.FileOutputStream(file)) {
                    os.write(content.getBytes(StandardCharsets.UTF_8));
                }
                location = file.getAbsolutePath();
            }
            return new Result(location, content, notes.size());
        } catch (IOException e) {
            return null;
        }
    }

    private static String buildContent(List<Note> notes) {
        StringBuilder sb = new StringBuilder();
        sb.append("NotePad 记事本 - 笔记导出\n");
        sb.append("导出时间：")
                .append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date()))
                .append("\n笔记数量：").append(notes.size()).append("\n");
        sb.append("========================================\n\n");
        int index = 1;
        for (Note note : notes) {
            sb.append(index++).append(". ").append(note.title).append("\n");
            sb.append("分类：").append(note.category.label)
                    .append("    修改时间：").append(TimeUtil.full(note.modified)).append("\n");
            sb.append("----------------------------------------\n");
            sb.append(note.content == null ? "" : note.content).append("\n\n");
        }
        return sb.toString();
    }

    /** 调用系统分享面板分享文本 */
    public static void shareText(Activity activity, String subject, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, text);
        activity.startActivity(Intent.createChooser(intent, "分享笔记"));
    }

    /** 分享单条笔记 */
    public static void shareNote(Activity activity, Note note) {
        String text = note.title + "\n\n"
                + (note.content == null ? "" : note.content)
                + "\n\n—— 来自 NotePad 记事本";
        shareText(activity, note.title, text);
    }
}
