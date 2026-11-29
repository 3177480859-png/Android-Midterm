package com.fjnu.notepad;

import android.app.Application;

import com.fjnu.notepad.util.Prefs;

/** 应用入口：启动时恢复深色模式设置 */
public class NotePadApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Prefs.applyNightMode(this);
    }
}
