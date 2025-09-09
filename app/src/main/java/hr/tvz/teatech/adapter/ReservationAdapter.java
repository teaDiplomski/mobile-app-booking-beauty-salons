package hr.tvz.teatech.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import hr.tvz.teatech.R;
import hr.tvz.teatech.model.Reservation;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {

    private final List<Reservation> reservations;

    public ReservationAdapter(List<Reservation> reservations) {
        this.reservations = reservations;
    }

    @NonNull
    @Override
    public ReservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reservation, parent, false);
        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReservationViewHolder holder, int position) {
        Reservation reservation = reservations.get(position);
        holder.salonName.setText(reservation.getSalonName());
        holder.serviceName.setText(reservation.getServiceName());
        holder.dateTime.setText(reservation.getFormattedDateTime());
    }

    @Override
    public int getItemCount() {
        return reservations.size();
    }

    static class ReservationViewHolder extends RecyclerView.ViewHolder {
        TextView salonName, serviceName, dateTime;

        public ReservationViewHolder(@NonNull View itemView) {
            super(itemView);
            salonName = itemView.findViewById(R.id.textSalonName);
            serviceName = itemView.findViewById(R.id.textServiceName);
            dateTime = itemView.findViewById(R.id.textDateTime);
        }
    }
}
