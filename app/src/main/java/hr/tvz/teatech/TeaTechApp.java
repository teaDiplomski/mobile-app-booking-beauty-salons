package hr.tvz.teatech;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import hr.tvz.teatech.ui.LauncherActivity;

public class TeaTechApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            String name = "Reservation reminders";
            String desc = "Reminders for upcoming services";
            int importance = android.app.NotificationManager.IMPORTANCE_DEFAULT;
            android.app.NotificationChannel channel =
                    new android.app.NotificationChannel(LauncherActivity.CHANNEL_ID, name, importance);
            channel.setDescription(desc);
            android.app.NotificationManager nm = getSystemService(android.app.NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }
}
