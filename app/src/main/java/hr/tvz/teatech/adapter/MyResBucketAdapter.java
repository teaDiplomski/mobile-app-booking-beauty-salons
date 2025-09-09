package hr.tvz.teatech.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import hr.tvz.teatech.R;
import hr.tvz.teatech.model.ReservationDto;
import hr.tvz.teatech.network.ApiClient;
import hr.tvz.teatech.network.ReservationService;
import hr.tvz.teatech.notifications.ReminderScheduler;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyResBucketAdapter extends RecyclerView.Adapter<MyResBucketAdapter.VH> {

    public interface OnBucketAction {
        void onCancelCompleted();
    }

    private final List<ReservationDto> data = new ArrayList<>();
    private final String bucket;
    private final OnBucketAction cb;
    private final Context appCtx;

    public MyResBucketAdapter(Context context, String bucket, OnBucketAction cb) {
        this.appCtx = context.getApplicationContext();
        this.bucket = bucket;
        this.cb = cb;
    }

    public void submit(List<ReservationDto> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_myres_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ReservationDto r = data.get(position);
        h.title.setText(r.getSalonName());
        h.subtitle.setText(r.getServiceName() + " • " + r.getEmployeeName());
        h.time.setText(r.getDate() + "  " + r.getStartTime() + "–" + r.getEndTime());
        h.status.setText(r.getStatus());

        if ("UPCOMING".equalsIgnoreCase(bucket)) {
            h.cancel.setVisibility(View.VISIBLE);
            h.cancel.setOnClickListener(v -> confirmCancel(v, r.getId()));
        } else {
            h.cancel.setVisibility(View.GONE);
            h.cancel.setOnClickListener(null);
        }
    }

    private void confirmCancel(View v, long id) {
        new AlertDialog.Builder(v.getContext())
                .setTitle("Cancel reservation?")
                .setMessage("Are you sure you want to cancel this reservation?")
                .setPositiveButton("Cancel", (d, w) -> {
                    ReservationService svc = ApiClient
                            .getRetrofit(appCtx)
                            .create(ReservationService.class);

                    svc.cancel(id).enqueue(new Callback<Void>() {
                        @Override public void onResponse(Call<Void> call, Response<Void> resp) {
                            ReminderScheduler.cancelFor(appCtx, id);

                            if (cb != null) cb.onCancelCompleted();
                        }
                        @Override public void onFailure(Call<Void> call, Throwable t) {}
                    });

                })
                .setNegativeButton("Keep", null)
                .show();
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, subtitle, time, status;
        Button cancel;
        VH(@NonNull View item) {
            super(item);
            title = item.findViewById(R.id.myres_title);
            subtitle = item.findViewById(R.id.myres_subtitle);
            time = item.findViewById(R.id.myres_time);
            status = item.findViewById(R.id.myres_status);
            cancel = item.findViewById(R.id.myres_btn_cancel);
        }
    }
}
