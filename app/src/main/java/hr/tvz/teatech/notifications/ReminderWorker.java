package hr.tvz.teatech.notifications;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Data;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import hr.tvz.teatech.R;
import hr.tvz.teatech.ui.LauncherActivity;

public class ReminderWorker extends Worker {

    public static final String KEY_RES_ID = "res_id";
    public static final String KEY_TITLE = "title";
    public static final String KEY_SUBTITLE = "subtitle";
    public static final String KEY_WHEN = "when_text";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            android.app.NotificationManager nm = ctx.getSystemService(android.app.NotificationManager.class);
            if (nm != null && nm.getNotificationChannel(LauncherActivity.CHANNEL_ID) == null) {
                android.app.NotificationChannel ch = new android.app.NotificationChannel(
                        LauncherActivity.CHANNEL_ID,
                        "Reservation reminders",
                        android.app.NotificationManager.IMPORTANCE_DEFAULT
                );
                ch.setDescription("Reminders for upcoming services");
                nm.createNotificationChannel(ch);
            }
        }

        Data in = getInputData();
        long resId = in.getLong(KEY_RES_ID, -1);
        String title = in.getString(KEY_TITLE);
        String subtitle = in.getString(KEY_SUBTITLE);
        String when = in.getString(KEY_WHEN);

        Intent intent = new Intent(ctx, LauncherActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(
                ctx,
                (int) resId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        int icon = R.drawable.ic_notification;
        if (icon == 0) return Result.failure();

        NotificationCompat.Builder nb = new NotificationCompat.Builder(ctx, LauncherActivity.CHANNEL_ID)
                .setSmallIcon(icon)
                .setContentTitle(title != null ? title : "Upcoming service")
                .setContentText((subtitle != null && !subtitle.isEmpty() ? (subtitle + " • ") : "") +
                        (when != null ? when : ""))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        boolean hasPermission = (android.os.Build.VERSION.SDK_INT < 33) ||
                ActivityCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED;

        if (hasPermission) {
            NotificationManagerCompat.from(ctx).notify((int) resId, nb.build());
            return Result.success();
        } else {
            return Result.success();
        }
    }
}
