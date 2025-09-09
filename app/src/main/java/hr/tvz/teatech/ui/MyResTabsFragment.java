package hr.tvz.teatech.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;

import java.util.List;

import hr.tvz.teatech.R;
import hr.tvz.teatech.adapter.MyResBucketAdapter;
import hr.tvz.teatech.model.ReservationDto;
import hr.tvz.teatech.network.ApiClient;
import hr.tvz.teatech.network.ReservationService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyResTabsFragment extends Fragment implements MyResBucketAdapter.OnBucketAction {

    private TabLayout tabs;
    private RecyclerView list;
    private ProgressBar loading;
    private TextView empty;

    private MyResBucketAdapter adapter;
    private String bucket = "UPCOMING";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_myres_tabs, container, false);

        tabs = v.findViewById(R.id.myres_tab_layout);
        list = v.findViewById(R.id.myres_recycler);
        loading = v.findViewById(R.id.myres_progress);
        empty = v.findViewById(R.id.myres_empty);

        tabs.addTab(tabs.newTab().setText("Upcoming"));
        tabs.addTab(tabs.newTab().setText("Past"));
        tabs.addTab(tabs.newTab().setText("Cancelled"));

        list.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new MyResBucketAdapter(requireContext(),bucket, this);
        list.setAdapter(adapter);

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: bucket = "UPCOMING"; break;
                    case 1: bucket = "PAST"; break;
                    default: bucket = "CANCELLED"; break;
                }
                adapter = new MyResBucketAdapter(requireContext(),bucket, MyResTabsFragment.this);
                list.setAdapter(adapter);
                fetch();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { fetch(); }
        });

        fetch();
        return v;
    }

    private void setBusy(boolean b) {
        loading.setVisibility(b ? View.VISIBLE : View.GONE);
        list.setVisibility(b ? View.GONE : View.VISIBLE);
        empty.setVisibility(View.GONE);
    }

    private void showEmpty(List<ReservationDto> d) {
        boolean isEmpty = d == null || d.isEmpty();
        empty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        list.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    private void fetch() {
        setBusy(true);
        ReservationService svc = ApiClient
                .getRetrofit(requireContext())
                .create(ReservationService.class);

        svc.getMyReservations(bucket).enqueue(new Callback<List<ReservationDto>>() {
            @Override public void onResponse(Call<List<ReservationDto>> call, Response<List<ReservationDto>> resp) {
                setBusy(false);
                List<ReservationDto> body = resp.body();
                adapter.submit(body);
                showEmpty(body);
            }

            @Override public void onFailure(Call<List<ReservationDto>> call, Throwable t) {
                setBusy(false);
                adapter.submit(null);
                empty.setText("Failed to load reservations.");
                empty.setVisibility(View.VISIBLE);
                list.setVisibility(View.GONE);
            }
        });
    }


    @Override public void onCancelCompleted() { fetch(); }
}
