package hr.tvz.teatech.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import hr.tvz.teatech.R;
import hr.tvz.teatech.model.TimeSlotDto;

public class SlotAdapter extends RecyclerView.Adapter<SlotAdapter.SlotViewHolder> {

    public interface OnSlotClickListener {
        void onSlotClick(TimeSlotDto slot);
    }
      private final List<TimeSlotDto> slots = new ArrayList<>();
    private final OnSlotClickListener listener;

    public SlotAdapter(OnSlotClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<TimeSlotDto> newSlots) {
        slots.clear();
        if (newSlots != null) slots.addAll(newSlots);
        notifyDataSetChanged();
    }

    @NonNull @Override
    public SlotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_slot, parent, false);
        return new SlotViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SlotViewHolder holder, int position) {
        TimeSlotDto s = slots.get(position);
        holder.timeText.setText(s.getStart() + " - " + s.getEnd());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onSlotClick(s);
        });
    }

    @Override public int getItemCount() { return slots.size(); }

    static class SlotViewHolder extends RecyclerView.ViewHolder {
        TextView timeText;
        SlotViewHolder(@NonNull View itemView) {
            super(itemView);
            timeText = itemView.findViewById(R.id.textSlotTime);
        }
    }
}
