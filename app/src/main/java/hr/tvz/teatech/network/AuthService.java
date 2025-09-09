package hr.tvz.teatech.network;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthService {
    @POST("api/auth/login")
    Call<JwtResponse> login(@Body LoginRequest request);

    @POST("customers/register")
    Call<Void> registerCustomer(@Body CustomerRegisterRequest request);

}