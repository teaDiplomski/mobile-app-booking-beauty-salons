package hr.tvz.teatech.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import hr.tvz.teatech.R;
import hr.tvz.teatech.model.User;
import hr.tvz.teatech.network.ApiClient;
import hr.tvz.teatech.network.UserService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private EditText etFullName, etEmail, etUsername, etPassword;
    private Button btnSave;
    private UserService userService;
    private String originalUsername;
    private Button btnLogout;

    public ProfileFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        btnLogout = view.findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to log out?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        SharedPreferences prefs = requireActivity().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE);
                        prefs.edit().remove("jwt_token").apply();

                        Intent intent = new Intent(requireActivity(), LandingActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });


        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        etFullName = view.findViewById(R.id.etFullName);
        etEmail = view.findViewById(R.id.etEmail);
        etUsername = view.findViewById(R.id.etUsername);
        etPassword = view.findViewById(R.id.etPassword);
        btnSave = view.findViewById(R.id.btnSave);

        userService = ApiClient.getRetrofit(getContext()).create(UserService.class);

        fetchProfile();

        btnSave.setOnClickListener(v -> attemptSave());
    }

    private void fetchProfile() {
        userService.getMyProfile().enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    etFullName.setText(user.getFullName());
                    etEmail.setText(user.getEmail());
                    etUsername.setText(user.getUsername());
                    originalUsername = user.getUsername();
                } else {
                    Toast.makeText(getContext(), "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void attemptSave() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        boolean usernameChanged = !username.equals(originalUsername);
        boolean passwordEntered = !password.isEmpty();

        if (usernameChanged || passwordEntered) {
            showLogoutWarning(fullName, email, username, password);
        } else {
            updateProfile(fullName, email, username, null);
        }
    }

    private void showLogoutWarning(String fullName, String email, String username, String password) {
        new AlertDialog.Builder(getContext())
                .setTitle("Update Warning")
                .setMessage("Changing your username or password will log you out. Proceed?")
                .setPositiveButton("Yes", (dialog, which) -> updateProfile(fullName, email, username, password))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateProfile(String fullName, String email, String username, String password) {
        User updated = new User(fullName, email, username, password);

        userService.updateProfile(updated).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                    if (!password.isEmpty() || !username.equals(originalUsername)) {
                        logoutUser();
                    }
                } else {
                    Toast.makeText(getContext(), "Update failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void logoutUser() {
        SharedPreferences prefs = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        prefs.edit().remove("jwt_token").apply();
        Intent intent = new Intent(getContext(), LandingActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }


}
