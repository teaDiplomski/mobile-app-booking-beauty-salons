package hr.tvz.teatech.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import hr.tvz.teatech.R;
import hr.tvz.teatech.config.OnServiceClickListener;
import hr.tvz.teatech.model.SalonDetailsResponse;

public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder> {

    private final List<SalonDetailsResponse.ServiceDto> services;
    private final OnServiceClickListener listener;

    public ServiceAdapter(List<SalonDetailsResponse.ServiceDto> services, OnServiceClickListener listener) {
        this.services = services;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        SalonDetailsResponse.ServiceDto service = services.get(position);
        holder.serviceName.setText(service.getName());
        holder.servicePrice.setText("€" + service.getPrice());
        holder.serviceDuration.setText(service.getDuration() + " min");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onServiceClick(service);
            }
        });
    }

    @Override
    public int getItemCount() {
        return services.size();
    }

    static class ServiceViewHolder extends RecyclerView.ViewHolder {
        TextView serviceName, servicePrice, serviceDuration;

        public ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            serviceName = itemView.findViewById(R.id.serviceName);
            servicePrice = itemView.findViewById(R.id.servicePrice);
            serviceDuration = itemView.findViewById(R.id.serviceDuration);
        }
    }
}

