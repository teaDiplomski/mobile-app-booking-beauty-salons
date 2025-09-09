package hr.tvz.teatech.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import hr.tvz.teatech.R;
import hr.tvz.teatech.adapter.ServiceAdapter;
import hr.tvz.teatech.model.SalonDetailsResponse;
import hr.tvz.teatech.network.ApiClient;
import hr.tvz.teatech.network.SalonService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SalonDetailsActivity extends AppCompatActivity {

    private TextView salonNameText;
    private RecyclerView servicesRecycler;
    private SalonService salonService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_salon_details);

        salonNameText = findViewById(R.id.salonNameText);
        servicesRecycler = findViewById(R.id.servicesRecycler);
        servicesRecycler.setLayoutManager(new LinearLayoutManager(this));

        salonService = ApiClient.getRetrofit(this).create(SalonService.class);

        long salonId = getIntent().getLongExtra("SALON_ID", -1);
        if (salonId != -1) {
            fetchSalonDetails(salonId);
        }


    }

    private void fetchSalonDetails(long salonId) {
        salonService.getSalonDetails(salonId).enqueue(new Callback<SalonDetailsResponse>() {
            @Override
            public void onResponse(Call<SalonDetailsResponse> call, Response<SalonDetailsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SalonDetailsResponse salon = response.body();
                    salonNameText.setText(salon.getName());

                    ServiceAdapter adapter = new ServiceAdapter(salon.getServices(), service -> {
                        Intent intent = new Intent(SalonDetailsActivity.this, BookingActivity.class);
                        intent.putExtra("SALON_ID", salon.getId());
                        intent.putExtra("SALON_NAME", salon.getName());
                        intent.putExtra("SERVICE_ID", service.getId());
                        startActivity(intent);
                    });

                    servicesRecycler.setAdapter(adapter);
                } else {
                    Toast.makeText(SalonDetailsActivity.this, "Error loading salon", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SalonDetailsResponse> call, Throwable t) {
                Toast.makeText(SalonDetailsActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

}
