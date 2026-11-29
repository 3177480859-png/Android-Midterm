package com.fjnu.notepad.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.fjnu.notepad.R;
import com.fjnu.notepad.data.NoteRepository;
import com.fjnu.notepad.model.Category;
import com.fjnu.notepad.model.Note;
import com.fjnu.notepad.util.ExportUtil;
import com.fjnu.notepad.util.Prefs;
import com.fjnu.notepad.util.TimeUtil;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * 笔记编辑界面：标题、正文、分类、时间信息。
 * 返回或失去焦点时自动保存，支持分享与删除。
 */
public class NoteEditorActivity extends AppCompatActivity {

    public static final String EXTRA_NOTE_ID = "extra_note_id";
    public static final String EXTRA_CATEGORY = "extra_category";

    private EditText titleInput;
    private EditText contentInput;
    private TextView timeText;
    private ChipGroup categoryGroup;
    private final List<Chip> chips = new ArrayList<>();

    private Note note;
    private long noteId;
    private Category currentCategory = Category.DEFAULT;
    private boolean dirty;
    private boolean binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editor);

        Toolbar toolbar = findViewById(R.id.editor_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> saveAndFinish());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                saveAndFinish();
            }
        });

        titleInput = findViewById(R.id.title_input);
        contentInput = findViewById(R.id.content_input);
        timeText = findViewById(R.id.time_text);
        categoryGroup = findViewById(R.id.category_group_editor);

        buildCategoryChips();

        noteId = getIntent().getLongExtra(EXTRA_NOTE_ID, 0);
        if (noteId > 0) {
            note = NoteRepository.get(getContentResolver(), noteId);
            if (note == null) {
                Toast.makeText(this, "笔记不存在", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            setTitle("编辑笔记");
        } else {
            note = new Note();
            note.created = System.currentTimeMillis();
            setTitle("新建笔记");
            String category = getIntent().getStringExtra(EXTRA_CATEGORY);
            if (category != null) {
                note.category = Category.fromLabel(category);
            }
        }

        binding = true;
        titleInput.setText(note.title == null ? "" : note.title);
        contentInput.setText(note.content == null ? "" : note.content);
        selectCategory(note.category);
        updateTimeText();
        binding = false;
        dirty = false;

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!binding) {
                    dirty = true;
                }
            }
        };
        titleInput.addTextChangedListener(watcher);
        contentInput.addTextChangedListener(watcher);
    }

    private void buildCategoryChips() {
        categoryGroup.removeAllViews();
        chips.clear();
        for (Category category : Category.values()) {
            Chip chip = CategoryChips.create(this, category.label,
                    ContextCompat.getColor(this, category.colorRes));
            chip.setId(android.view.View.generateViewId());
            chip.setTag(R.id.tag_category, category.label);
            categoryGroup.addView(chip);
            chips.add(chip);
        }
        categoryGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            int checkedId = checkedIds.get(0);
            for (Chip chip : chips) {
                if (chip.getId() == checkedId) {
                    currentCategory = Category.fromLabel((String) chip.getTag(R.id.tag_category));
                    if (!binding) {
                        dirty = true;
                    }
                    break;
                }
            }
        });
    }

    private void selectCategory(Category category) {
        for (Chip chip : chips) {
            Object tag = chip.getTag(R.id.tag_category);
            if (category.label.equals(tag)) {
                chip.setChecked(true);
                return;
            }
        }
    }

    private void updateTimeText() {
        if (note.id > 0) {
            timeText.setText("创建于 " + TimeUtil.full(note.created)
                    + "   ·   修改于 " + TimeUtil.full(note.modified));
        } else {
            timeText.setText("创建于 " + TimeUtil.full(note.created));
        }
    }

    private String currentTitle() {
        return titleInput.getText() == null ? "" : titleInput.getText().toString().trim();
    }

    private String currentContent() {
        return contentInput.getText() == null ? "" : contentInput.getText().toString();
    }

    private void saveAndFinish() {
        save(true);
    }

    /**
     * 保存笔记。finish 为 true 时保存后关闭界面。
     */
    private void save(boolean finish) {
        if (note == null) {
            return;
        }
        String title = currentTitle();
        String content = currentContent();
        boolean empty = title.isEmpty() && content.trim().isEmpty();

        if (empty) {
            if (note.id > 0 && dirty) {
                NoteRepository.delete(getContentResolver(), note.id);
            }
            dirty = false;
            if (finish) {
                finish();
            }
            return;
        }

        if (!dirty && note.id > 0) {
            if (finish) {
                finish();
            }
            return;
        }

        if (title.isEmpty()) {
            title = "无标题笔记";
        }
        long now = System.currentTimeMillis();
        note.title = title;
        note.content = content;
        note.category = currentCategory;
        note.modified = now;
        if (note.id > 0) {
            NoteRepository.update(getContentResolver(), note);
        } else {
            note.created = now;
            note.id = NoteRepository.insert(getContentResolver(), note);
        }
        dirty = false;
        updateTimeText();

        if (finish) {
            Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (dirty) {
            save(false);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_editor, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_save) {
            save(true);
            return true;
        } else if (id == R.id.action_share) {
            shareCurrent();
            return true;
        } else if (id == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void shareCurrent() {
        String title = currentTitle();
        String content = currentContent();
        if (title.isEmpty() && content.trim().isEmpty()) {
            Toast.makeText(this, "没有可分享的内容", Toast.LENGTH_SHORT).show();
            return;
        }
        Note temp = new Note();
        temp.title = title.isEmpty() ? "无标题笔记" : title;
        temp.content = content;
        temp.category = currentCategory;
        ExportUtil.shareNote(this, temp);
    }

    private void confirmDelete() {
        if (note == null || note.id <= 0) {
            finish();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("删除笔记")
                .setMessage("删除后无法恢复，确定继续吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> {
                    NoteRepository.delete(getContentResolver(), note.id);
                    dirty = false;
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }
}
