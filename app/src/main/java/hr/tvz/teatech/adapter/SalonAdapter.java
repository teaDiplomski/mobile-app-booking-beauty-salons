package hr.tvz.teatech.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import hr.tvz.teatech.R;
import hr.tvz.teatech.model.Salon;
import hr.tvz.teatech.ui.SalonDetailsActivity;

public class SalonAdapter extends RecyclerView.Adapter<SalonAdapter.SalonViewHolder> {

    private final Context context;
    private final List<Salon> salonList;

    public SalonAdapter(Context context, List<Salon> salonList) {
        this.context = context;
        this.salonList = salonList;
    }

    @NonNull
    @Override
    public SalonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_salon_card, parent, false);
        return new SalonViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SalonViewHolder holder, int position) {
        Salon salon = salonList.get(position);
        holder.tvName.setText(salon.getName());
        holder.tvLocation.setText(salon.getLocation());
        holder.tvPhone.setText(salon.getPhoneNumber());

        Glide.with(context)
                .load("https://diplomski-production.up.railway.app" + salon.getImageUrl())
                .placeholder(R.drawable.icon)
                .into(holder.imgSalon);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, SalonDetailsActivity.class);
            intent.putExtra("SALON_ID", salon.getId());
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return salonList.size();
    }

    static class SalonViewHolder extends RecyclerView.ViewHolder {
        ImageView imgSalon;
        TextView tvName, tvLocation, tvPhone;

        public SalonViewHolder(@NonNull View itemView) {
            super(itemView);
            imgSalon = itemView.findViewById(R.id.imgSalon);
            tvName = itemView.findViewById(R.id.tvSalonName);
            tvLocation = itemView.findViewById(R.id.tvSalonLocation);
            tvPhone = itemView.findViewById(R.id.tvSalonPhone);
        }
    }
}
