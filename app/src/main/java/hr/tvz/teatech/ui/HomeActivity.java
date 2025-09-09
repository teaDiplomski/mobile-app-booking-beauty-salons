package hr.tvz.teatech.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

import hr.tvz.teatech.R;
import hr.tvz.teatech.adapter.SalonAdapter;
import hr.tvz.teatech.model.Salon;
import hr.tvz.teatech.network.ApiClient;
import hr.tvz.teatech.network.SalonService;
import hr.tvz.teatech.ui.widgets.FireworksView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SalonService salonService;
    private TextInputEditText searchBar;
    private FireworksView fireworks;
    private MaterialButton btnHair, btnNails, btnMakeup, btnOther;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        btnHair = findViewById(R.id.btnHair);
        btnNails = findViewById(R.id.btnNails);
        btnMakeup = findViewById(R.id.btnMakeup);
        btnOther = findViewById(R.id.btnOther);

        btnHair.setOnClickListener(v -> handleCategoryClick("HAIR"));
        btnNails.setOnClickListener(v -> handleCategoryClick("NAIL"));
        btnMakeup.setOnClickListener(v -> handleCategoryClick("MAKEUP"));
        btnOther.setOnClickListener(v -> handleCategoryClick("OTHER"));


        searchBar = findViewById(R.id.searchBar);
        searchBar.setOnEditorActionListener((TextView v, int actionId, android.view.KeyEvent event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = searchBar.getText().toString().trim();
                if (!query.isEmpty()) {
                    searchSalons(query);
                } else {
                    fetchSalons();
                }
                return true;
            }
            return false;
        });
        ImageView profileIcon = findViewById(R.id.profileIcon);
        profileIcon.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
        });


        salonService = ApiClient.getRetrofit(this).create(SalonService.class);
        fetchSalons();

        fireworks = findViewById(R.id.fireworks);
        fireworks.bringToFront();
        fireworks.setElevation(100f);
        fireworks.setTranslationZ(100f);
        fireworks.setTouchToPopEnabled(false);
        fireworks.postInvalidateOnAnimation();

        boolean booked = getIntent().getBooleanExtra("BOOKED_SUCCESS", false);
        String msg = getIntent().getStringExtra("BOOKED_MSG");

        if (booked) {
            View root = findViewById(android.R.id.content);

            Snackbar sb = Snackbar.make(
                    root,
                    "✓ " + (msg != null ? msg : "Reservation booked!"),
                    Snackbar.LENGTH_LONG
            );
            sb.setBackgroundTint(ContextCompat.getColor(this, R.color.teal_700));
            sb.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            sb.show();

            fireworks.setVisibility(View.VISIBLE);

            fireworks.post(() -> {
                fireworks.popCenter();
                fireworks.postDelayed(() ->
                        fireworks.pop(fireworks.getWidth() * 0.25f,
                                fireworks.getHeight() * 0.35f), 180);
                fireworks.postDelayed(() ->
                        fireworks.pop(fireworks.getWidth() * 0.75f,
                                fireworks.getHeight() * 0.40f), 330);

                fireworks.postDelayed(() -> fireworks.setVisibility(View.GONE), 1600);
            });

            getIntent().removeExtra("BOOKED_SUCCESS");
            getIntent().removeExtra("BOOKED_MSG");
        }


    }

    private void fetchSalons() {
        salonService.getAllSalons().enqueue(new Callback<List<Salon>>() {
            @Override
            public void onResponse(Call<List<Salon>> call, Response<List<Salon>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    recyclerView.setAdapter(new SalonAdapter(HomeActivity.this, response.body()));
                } else {
                    Toast.makeText(HomeActivity.this, "Failed to load salons", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Salon>> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void searchSalons(String query) {
        salonService.searchSalons(query).enqueue(new Callback<List<Salon>>() {
            @Override
            public void onResponse(Call<List<Salon>> call, Response<List<Salon>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    recyclerView.setAdapter(new SalonAdapter(HomeActivity.this, response.body()));
                } else {
                    Toast.makeText(HomeActivity.this, "No salons found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Salon>> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Search failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchSalonsByCategory(String category) {
        salonService.getSalonsByCategory(category).enqueue(new Callback<List<Salon>>() {
            @Override
            public void onResponse(Call<List<Salon>> call, Response<List<Salon>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    recyclerView.setAdapter(new SalonAdapter(HomeActivity.this, response.body()));
                } else {
                    Toast.makeText(HomeActivity.this, "No salons found for " + category, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Salon>> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String selectedCategory = null;

    private void handleCategoryClick(String category) {
        if (category.equals(selectedCategory)) {
            selectedCategory = null;
            fetchSalons();
        } else {
            selectedCategory = category;
            fetchSalonsByCategory(category);
        }
    }


}