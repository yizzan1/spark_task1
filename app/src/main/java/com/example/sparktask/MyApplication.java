// File: MyApplication.java
package com.example.sparktask;

import android.app.Application;
import com.cloudinary.android.MediaManager;
import java.util.HashMap;
import java.util.Map;

/**
 * An application class to initialize Cloudinary's MediaManager.
 * By using an upload preset, we no longer need to store the API Secret in the app,
 * making it more secure.
 */
public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // Create a configuration map for Cloudinary
        Map<String, String> config = new HashMap<>();

        // ▼▼▼ YOUR CLOUD NAME IS SET HERE (API KEY & SECRET ARE REMOVED) ▼▼▼
        config.put("cloud_name", "dwkr3pogp");
        // No api_key or api_secret is needed for unsigned uploads.
        // ▲▲▲ ▲▲▲

        // Initialize the MediaManager with the application context and config
        MediaManager.init(this, config);
    }
}
