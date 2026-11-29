package com.fjnu.notepad.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;

import com.google.android.material.chip.Chip;
import com.google.android.material.color.MaterialColors;

/** 创建统一风格的分类筛选 Chip */
public final class CategoryChips {

    private CategoryChips() {
    }

    public static Chip create(Context context, String label, int color) {
        Chip chip = new Chip(context);
        chip.setText(label);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        chip.setChipStrokeWidth(0f);
        chip.setTextSize(12.5f);
        chip.setEnsureMinTouchTargetSize(false);
        float density = context.getResources().getDisplayMetrics().density;
        chip.setChipStartPadding(10 * density);
        chip.setChipEndPadding(10 * density);

        int uncheckedBg = MaterialColors.getColor(context,
                com.google.android.material.R.attr.colorSurfaceVariant, 0xFFEEEEEE);
        int uncheckedText = MaterialColors.getColor(context,
                com.google.android.material.R.attr.colorOnSurfaceVariant, 0xFF555555);

        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{}
        };
        chip.setChipBackgroundColor(new ColorStateList(states,
                new int[]{color, uncheckedBg}));
        chip.setTextColor(new ColorStateList(states,
                new int[]{Color.WHITE, uncheckedText}));
        return chip;
    }

    public static int primaryColor(Context context) {
        return MaterialColors.getColor(context,
                com.google.android.material.R.attr.colorPrimary, 0xFF3F51B5);
    }
}
