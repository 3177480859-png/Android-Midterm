package com.fjnu.notepad.model;

import androidx.annotation.ColorRes;

import com.fjnu.notepad.R;

/** 笔记分类，每个分类对应一种主题色，用于列表左侧色条与分类标签 */
public enum Category {

    DEFAULT("默认", R.color.cat_default),
    WORK("工作", R.color.cat_work),
    STUDY("学习", R.color.cat_study),
    LIFE("生活", R.color.cat_life),
    IDEA("灵感", R.color.cat_idea);

    public final String label;
    @ColorRes
    public final int colorRes;

    Category(String label, @ColorRes int colorRes) {
        this.label = label;
        this.colorRes = colorRes;
    }

    public static Category fromLabel(String label) {
        if (label != null) {
            for (Category c : values()) {
                if (c.label.equals(label)) {
                    return c;
                }
            }
        }
        return DEFAULT;
    }
}
