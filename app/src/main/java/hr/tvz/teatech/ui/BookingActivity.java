package hr.tvz.teatech.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import hr.tvz.teatech.R;
import hr.tvz.teatech.adapter.SlotAdapter;
import hr.tvz.teatech.model.BookReservationRequest;
import hr.tvz.teatech.model.ReservationDto;
import hr.tvz.teatech.model.ReservationResponse;
import hr.tvz.teatech.model.TimeSlotDto;
import hr.tvz.teatech.network.ApiClient;
import hr.tvz.teatech.network.SalonService;
import hr.tvz.teatech.notifications.ReminderScheduler;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingActivity extends AppCompatActivity {

    private long salonId;
    private long serviceId;

    private SalonService salonService;
    private TextView selectedDateText;
    private TextInputLayout dateInputLayout;
    private TextInputEditText dateInput;
    private RecyclerView slotRecyclerView;
    private ProgressBar progress;
    private TextView emptyView;

    private LocalDate selectedDate;
    private SlotAdapter slotAdapter;

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;

    private MaterialDatePicker<Long> datePicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        salonId = getIntent().getLongExtra("SALON_ID", -1);
        serviceId = getIntent().getLongExtra("SERVICE_ID", -1);

        salonService = ApiClient.getRetrofit(this).create(SalonService.class);

        selectedDateText  = findViewById(R.id.selectedDateText);
        dateInputLayout   = findViewById(R.id.dateInputLayout);
        dateInput         = findViewById(R.id.dateInput);
        slotRecyclerView  = findViewById(R.id.slotRecyclerView);
        progress          = findViewById(R.id.progress);
        emptyView         = findViewById(R.id.emptyView);

        slotRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        slotAdapter = new SlotAdapter(this::bookSlot);
        slotRecyclerView.setAdapter(slotAdapter);

        selectedDate = LocalDate.now();
        selectedDateText.setText(selectedDate.toString());
        dateInput.setText(selectedDate.toString());

        CalendarConstraints constraints = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointForward.now())
                .build();

        datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Pick a date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .setCalendarConstraints(constraints)
                .build();

        View.OnClickListener openPicker = v -> {
            if (getSupportFragmentManager().findFragmentByTag("DATE_PICKER") == null) {
                datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
            }
        };
        dateInputLayout.setOnClickListener(openPicker);
        dateInput.setOnClickListener(openPicker);

        datePicker.addOnPositiveButtonClickListener(utcMillis -> {
            selectedDate = Instant.ofEpochMilli(utcMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            String formatted = ISO.format(selectedDate);
            dateInput.setText(formatted);
            selectedDateText.setText(formatted);
            fetchAvailableSlots();
        });

        fetchAvailableSlots();
    }

    private void fetchAvailableSlots() {
        showLoading(true);
        salonService.getAvailableSlots(salonId, serviceId, ISO.format(selectedDate))
                .enqueue(new Callback<List<TimeSlotDto>>() {
                    @Override
                    public void onResponse(Call<List<TimeSlotDto>> call, Response<List<TimeSlotDto>> response) {
                        showLoading(false);
                        if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                            emptyView.setVisibility(View.GONE);
                            slotRecyclerView.setVisibility(View.VISIBLE);
                            slotAdapter.submit(response.body());
                        } else {
                            slotAdapter.submit(null);
                            slotRecyclerView.setVisibility(View.GONE);
                            emptyView.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<TimeSlotDto>> call, Throwable t) {
                        showLoading(false);
                        slotAdapter.submit(null);
                        slotRecyclerView.setVisibility(View.GONE);
                        emptyView.setVisibility(View.VISIBLE);
                        Toast.makeText(BookingActivity.this, "Error loading slots", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void bookSlot(TimeSlotDto slot) {
        showLoading(true);

        BookReservationRequest body = new BookReservationRequest();
        body.salonId   = salonId;
        body.serviceId = serviceId;
        body.employeeId = null;
        body.date      = selectedDate.toString();
        body.startTime = slot.getStart();

        salonService.book(body).enqueue(new Callback<ReservationResponse>() {
            @Override
            public void onResponse(Call<ReservationResponse> call, Response<ReservationResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        ReservationResponse rr = response.body();
                        ReservationDto r = new ReservationDto();

                        r.setId(rr.id);
                        r.setDate(selectedDate.toString());
                        r.setStartTime(rr.start);
                        r.setServiceName(rr.serviceName);

                        String salonName = getIntent().getStringExtra("SALON_NAME");
                        if (salonName != null) {
                            r.setSalonName(salonName);
                        } else {
                            r.setSalonName("");
                        }

                        ReminderScheduler.scheduleFor(
                                BookingActivity.this,
                                r,
                                ZoneId.systemDefault()
                        );
                    } catch (Exception ignored) {
                    }

                    Intent i = new Intent(BookingActivity.this, HomeActivity.class);
                    i.putExtra("BOOKED_SUCCESS", true);
                    i.putExtra("BOOKED_MSG", "Congrats! You booked your reservation.");
                    i.putExtra("BOOKED_TIME", response.body().start + " - " + response.body().end);
                    i.putExtra("BOOKED_SERVICE", response.body().serviceName);
                    i.putExtra("BOOKED_EMPLOYEE", response.body().employeeName);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(BookingActivity.this, "Booking failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ReservationResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(BookingActivity.this, "Network error while booking", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean show) {
        progress.setVisibility(show ? View.VISIBLE : View.GONE);
        slotRecyclerView.setAlpha(show ? 0.4f : 1f);
        slotRecyclerView.setEnabled(!show);
    }
}