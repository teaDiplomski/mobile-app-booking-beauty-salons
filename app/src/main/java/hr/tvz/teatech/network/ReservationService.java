package hr.tvz.teatech.network;

import java.util.List;

import hr.tvz.teatech.model.ReservationDto;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ReservationService {
    @GET("/reservation/my")
    Call<List<ReservationDto>> getMyReservations(@Query("bucket") String bucket);

    @POST("/reservation/{id}/cancel")
    Call<Void> cancel(@Path("id") long id);

}
