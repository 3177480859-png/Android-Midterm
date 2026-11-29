package com.fjnu.notepad.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.fjnu.notepad.R;
import com.fjnu.notepad.model.Note;
import com.fjnu.notepad.util.TimeUtil;

import java.util.ArrayList;
import java.util.List;

/** 笔记列表适配器：标题、内容摘要、分类标签、时间戳 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteHolder> {

    public interface Listener {
        void onNoteClick(Note note);

        void onNoteLongClick(Note note);
    }

    private final List<Note> notes = new ArrayList<>();
    private final Listener listener;

    public NoteAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Note> newNotes) {
        notes.clear();
        notes.addAll(newNotes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteHolder holder, int position) {
        holder.bind(notes.get(position));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    class NoteHolder extends RecyclerView.ViewHolder {
        private final View categoryBar;
        private final TextView title;
        private final TextView snippet;
        private final TextView time;
        private final TextView badge;

        NoteHolder(@NonNull View itemView) {
            super(itemView);
            categoryBar = itemView.findViewById(R.id.category_bar);
            title = itemView.findViewById(R.id.note_title);
            snippet = itemView.findViewById(R.id.note_snippet);
            time = itemView.findViewById(R.id.note_time);
            badge = itemView.findViewById(R.id.note_badge);
        }

        void bind(final Note note) {
            title.setText(TextUtils.isEmpty(note.title) ? "无标题笔记" : note.title);

            String text = note.content == null ? "" : note.content.replace('\n', ' ').trim();
            if (TextUtils.isEmpty(text)) {
                snippet.setText("暂无内容");
                snippet.setAlpha(0.6f);
            } else {
                snippet.setText(text);
                snippet.setAlpha(1f);
            }

            time.setText(TimeUtil.relative(note.modified));

            int color = ContextCompat.getColor(itemView.getContext(), note.category.colorRes);
            badge.setText(note.category.label);
            badge.setTextColor(color);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setCornerRadius(dp(8));
            badgeBg.setColor(Color.argb(0x26, Color.red(color), Color.green(color), Color.blue(color)));
            badge.setBackground(badgeBg);
            categoryBar.setBackgroundColor(color);

            itemView.setOnClickListener(v -> listener.onNoteClick(note));
            itemView.setOnLongClickListener(v -> {
                listener.onNoteLongClick(note);
                return true;
            });
        }

        private float dp(int value) {
            return value * itemView.getResources().getDisplayMetrics().density;
        }
    }
}
