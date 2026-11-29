package com.fjnu.notepad.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fjnu.notepad.R;
import com.fjnu.notepad.data.NoteRepository;
import com.fjnu.notepad.model.Category;
import com.fjnu.notepad.model.Note;
import com.fjnu.notepad.util.ExportUtil;
import com.fjnu.notepad.util.Prefs;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * 主界面：笔记列表。
 * 基础功能：每条笔记显示时间戳；按标题或内容实时搜索。
 * 扩展功能：分类筛选、排序、导出、主题配色、深色模式。
 */
public class MainActivity extends AppCompatActivity implements NoteAdapter.Listener {

    private static final String STATE_SEARCH = "state_search";

    private Toolbar toolbar;
    private TextInputEditText searchInput;
    private ChipGroup categoryGroup;
    private RecyclerView recyclerView;
    private View emptyView;
    private TextView emptyTitle;
    private TextView emptyHint;
    private NoteAdapter adapter;

    /** 当前分类筛选，null 表示全部 */
    private String selectedCategory = null;
    private String restoringSearch = "";
    private int appliedTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        appliedTheme = Prefs.getThemeRes(this);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(true);
        }

        searchInput = findViewById(R.id.search_input);
        categoryGroup = findViewById(R.id.category_group);
        recyclerView = findViewById(R.id.recycler_notes);
        emptyView = findViewById(R.id.empty_view);
        emptyTitle = findViewById(R.id.empty_title);
        emptyHint = findViewById(R.id.empty_hint);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(this);
        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(true);

        buildCategoryChips();

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> openEditor(0));

        if (savedInstanceState != null) {
            restoringSearch = savedInstanceState.getString(STATE_SEARCH, "");
        }
        if (!restoringSearch.isEmpty()) {
            searchInput.setText(restoringSearch);
            searchInput.setSelection(restoringSearch.length());
        }
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                reload();
            }
        });
    }

    /** 根据分类枚举动态生成筛选 Chip */
    private void buildCategoryChips() {
        categoryGroup.removeAllViews();
        List<Chip> chips = new ArrayList<>();

        Chip all = CategoryChips.create(this, "全部", CategoryChips.primaryColor(this));
        all.setId(View.generateViewId());
        all.setTag(R.id.tag_category, "");
        all.setChecked(true);
        categoryGroup.addView(all);
        chips.add(all);

        for (Category category : Category.values()) {
            Chip chip = CategoryChips.create(this, category.label,
                    ContextCompat.getColor(this, category.colorRes));
            chip.setId(View.generateViewId());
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
                    Object tag = chip.getTag(R.id.tag_category);
                    selectedCategory = tag == null || ((String) tag).isEmpty()
                            ? null : (String) tag;
                    break;
                }
            }
            reload();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 在设置页更换主题后，返回列表时重建界面以应用新配色
        if (Prefs.getThemeRes(this) != appliedTheme) {
            recreate();
            return;
        }
        reload();
    }

    /** 按当前搜索关键字、分类、排序方式重新加载列表 */
    private void reload() {
        String keyword = searchInput == null ? "" : searchInput.getText().toString().trim();
        List<Note> notes = NoteRepository.query(getContentResolver(), keyword,
                selectedCategory, Prefs.getSortOrder(this));
        adapter.submit(notes);

        boolean empty = notes.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (empty) {
            if (!keyword.isEmpty()) {
                emptyTitle.setText("没有找到匹配的笔记");
                emptyHint.setText("换个关键词，或选择其他分类试试");
            } else if (selectedCategory != null) {
                emptyTitle.setText("该分类下还没有笔记");
                emptyHint.setText("点击右下角的 + 新建一条");
            } else {
                emptyTitle.setText("还没有笔记");
                emptyHint.setText("点击右下角的 + 记录第一条笔记");
            }
        }

        String subtitle = "共 " + notes.size() + " 条笔记";
        if (!keyword.isEmpty() || selectedCategory != null) {
            subtitle = "筛选出 " + notes.size() + " 条笔记";
        }
        toolbar.setSubtitle(subtitle);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        String field = Prefs.getSortField(this);
        int id = R.id.sort_modified;
        if (Prefs.SORT_CREATED.equals(field)) {
            id = R.id.sort_created;
        } else if (Prefs.SORT_TITLE.equals(field)) {
            id = R.id.sort_title;
        }
        MenuItem item = menu.findItem(id);
        if (item != null) {
            item.setChecked(true);
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.sort_modified) {
            Prefs.setSortField(this, Prefs.SORT_MODIFIED);
            invalidateOptionsMenu();
            reload();
            return true;
        } else if (id == R.id.sort_created) {
            Prefs.setSortField(this, Prefs.SORT_CREATED);
            invalidateOptionsMenu();
            reload();
            return true;
        } else if (id == R.id.sort_title) {
            Prefs.setSortField(this, Prefs.SORT_TITLE);
            invalidateOptionsMenu();
            reload();
            return true;
        } else if (id == R.id.action_export) {
            exportAllNotes();
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** 导出全部笔记（后台线程写文件） */
    private void exportAllNotes() {
        Toast.makeText(this, "正在导出…", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            final ExportUtil.Result result = ExportUtil.exportAll(MainActivity.this);
            runOnUiThread(() -> {
                if (isFinishing()) {
                    return;
                }
                if (result == null) {
                    new MaterialAlertDialogBuilder(MainActivity.this)
                            .setTitle("导出失败")
                            .setMessage("没有可导出的笔记，或文件写入失败。")
                            .setPositiveButton("知道了", null)
                            .show();
                    return;
                }
                new MaterialAlertDialogBuilder(MainActivity.this)
                        .setTitle("导出成功")
                        .setMessage("已导出 " + result.count + " 条笔记\n保存位置：" + result.location)
                        .setPositiveButton("分享文本", (dialog, which) ->
                                ExportUtil.shareText(MainActivity.this, "我的笔记", result.content))
                        .setNegativeButton("关闭", null)
                        .show();
            });
        }).start();
    }

    private void openEditor(long noteId) {
        Intent intent = new Intent(this, NoteEditorActivity.class);
        intent.putExtra(NoteEditorActivity.EXTRA_NOTE_ID, noteId);
        if (noteId == 0 && selectedCategory != null) {
            intent.putExtra(NoteEditorActivity.EXTRA_CATEGORY, selectedCategory);
        }
        startActivity(intent);
    }

    @Override
    public void onNoteClick(Note note) {
        openEditor(note.id);
    }

    @Override
    public void onNoteLongClick(Note note) {
        String[] actions = new String[]{"分享笔记", "删除笔记"};
        new MaterialAlertDialogBuilder(this)
                .setTitle(note.title)
                .setItems(actions, (dialog, which) -> {
                    if (which == 0) {
                        ExportUtil.shareNote(this, note);
                    } else {
                        confirmDelete(note);
                    }
                })
                .show();
    }

    private void confirmDelete(Note note) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("删除笔记")
                .setMessage("确定要删除“" + note.title + "”吗？删除后无法恢复。")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> {
                    NoteRepository.delete(getContentResolver(), note.id);
                    Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                    reload();
                })
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_SEARCH, searchInput.getText().toString());
    }
}
