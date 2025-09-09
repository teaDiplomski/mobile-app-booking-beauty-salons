package hr.tvz.teatech.network;

import hr.tvz.teatech.model.User;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PUT;

public interface UserService {
    @GET("/customers/me")
    Call<User> getMyProfile();

    @PUT("/customers/me")
    Call<Void> updateProfile(@Body User user);
}

