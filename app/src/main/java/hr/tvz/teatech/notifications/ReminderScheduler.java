package hr.tvz.teatech.notifications;

import android.content.Context;
import android.util.Log;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.TimeUnit;

import hr.tvz.teatech.model.ReservationDto;

public class ReminderScheduler {

    private static final String TAG = "REMINDER";

    public static void scheduleFor(Context ctx, ReservationDto r, ZoneId zone) {
        try {
            if (r == null || r.getDate() == null || r.getStartTime() == null) return;

            LocalDate date = LocalDate.parse(r.getDate());
            LocalTime start = LocalTime.parse(r.getStartTime());

            ZonedDateTime now = ZonedDateTime.now(zone);
            ZonedDateTime startZdt = ZonedDateTime.of(date, start, zone);
            ZonedDateTime remindAt = startZdt.minusDays(1);

            if (startZdt.isBefore(now)) {
                Log.d(TAG, "Skip scheduling (reservation in the past): id=" + r.getId());
                return;
            }

            long delayMs = Duration.between(now, remindAt).toMillis();

            Data data = new Data.Builder()
                    .putLong(ReminderWorker.KEY_RES_ID, r.getId())
                    .putString(ReminderWorker.KEY_TITLE, r.getServiceName() != null ? r.getServiceName() : "Upcoming service")
                    .putString(ReminderWorker.KEY_SUBTITLE, r.getSalonName() != null ? r.getSalonName() : "")
                    .putString(ReminderWorker.KEY_WHEN, r.getDate() + " • " + r.getStartTime())
                    .build();

            OneTimeWorkRequest.Builder builder = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                    .setInputData(data);

            if (delayMs <= 0) {
                builder.setInitialDelay(0, TimeUnit.MILLISECONDS);
                Log.d(TAG, "Scheduling immediate reminder (lead <24h): id=" + r.getId());
            } else {
                builder.setInitialDelay(delayMs, TimeUnit.MILLISECONDS);
            }


            OneTimeWorkRequest work = builder.build();
            String uniqueName = "reservation_reminder_" + r.getId();

            WorkManager.getInstance(ctx)
                    .enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, work);

        } catch (Exception e) {
            Log.e(TAG, "Failed to schedule id=" + (r != null ? r.getId() : -1) + " : " + e.getMessage(), e);
        }
    }

    public static void cancelFor(Context ctx, long reservationId) {
        String uniqueName = "reservation_reminder_" + reservationId;
        WorkManager.getInstance(ctx).cancelUniqueWork(uniqueName);
    }
}
