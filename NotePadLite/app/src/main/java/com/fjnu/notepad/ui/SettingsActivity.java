package com.fjnu.notepad.ui;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.fjnu.notepad.R;
import com.fjnu.notepad.util.Prefs;
import com.google.android.material.materialswitch.MaterialSwitch;

/**
 * 设置界面：排序方式、主题配色、深色模式。
 */
public class SettingsActivity extends AppCompatActivity {

    private static final int[] THEME_COLORS = new int[]{
            R.color.brand_indigo, R.color.brand_teal,
            R.color.brand_orange, R.color.brand_rose
    };

    private ImageView[] dots;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Prefs.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.settings_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("设置");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        setupSort();
        setupTheme();
        setupDarkMode();
        findViewById(R.id.btn_about).setOnClickListener(v ->
                Toast.makeText(this, "NotePad 记事本 v1.0\n移动软件开发期中实验",
                        Toast.LENGTH_LONG).show());
    }

    private void setupSort() {
        RadioGroup group = findViewById(R.id.sort_group);
        String field = Prefs.getSortField(this);
        int checked = R.id.radio_modified;
        if (Prefs.SORT_CREATED.equals(field)) {
            checked = R.id.radio_created;
        } else if (Prefs.SORT_TITLE.equals(field)) {
            checked = R.id.radio_title;
        }
        group.check(checked);
        group.setOnCheckedChangeListener((radioGroup, id) -> {
            if (id == R.id.radio_created) {
                Prefs.setSortField(this, Prefs.SORT_CREATED);
            } else if (id == R.id.radio_title) {
                Prefs.setSortField(this, Prefs.SORT_TITLE);
            } else {
                Prefs.setSortField(this, Prefs.SORT_MODIFIED);
            }
        });

        MaterialSwitch asc = findViewById(R.id.switch_asc);
        asc.setChecked(Prefs.isSortAscending(this));
        asc.setOnCheckedChangeListener((buttonView, isChecked) ->
                Prefs.setSortAscending(this, isChecked));
    }

    private void setupTheme() {
        dots = new ImageView[]{
                findViewById(R.id.theme_0),
                findViewById(R.id.theme_1),
                findViewById(R.id.theme_2),
                findViewById(R.id.theme_3)
        };
        for (int i = 0; i < dots.length; i++) {
            final int index = i;
            dots[i].setImageResource(R.drawable.ic_check);
            dots[i].setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, THEME_COLORS[i])));
            dots[i].setOnClickListener(v -> {
                if (Prefs.getThemeIndex(this) != index) {
                    Prefs.setThemeIndex(this, index);
                    recreate();
                }
            });
        }
        updateDots();
    }

    private void updateDots() {
        int current = Prefs.getThemeIndex(this);
        for (int i = 0; i < dots.length; i++) {
            dots[i].setImageAlpha(i == current ? 255 : 0);
        }
    }

    private void setupDarkMode() {
        MaterialSwitch dark = findViewById(R.id.switch_dark);
        dark.setChecked(Prefs.isDark(this));
        dark.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Prefs.setDark(this, isChecked);
            AppCompatDelegate.setDefaultNightMode(isChecked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
        });
    }
}
