package com.churchkoncho.app;

import android.app.Application;
import com.churchkoncho.app.data.PrefsManager;

public class ChurchKonchoApp extends Application {
    private static ChurchKonchoApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static ChurchKonchoApp getInstance() {
        return instance;
    }

    public static void applyTheme(android.app.Activity activity) {
        String theme = PrefsManager.getTheme(activity);
        switch (theme) {
            case "dark":
                activity.setTheme(R.style.Theme_ChurchKonchoAI_Dark);
                break;
            case "light":
                activity.setTheme(R.style.Theme_ChurchKonchoAI_Light);
                break;
            default:
                break;
        }
    }
}
