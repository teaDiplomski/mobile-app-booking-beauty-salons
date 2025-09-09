package hr.tvz.teatech.network;

import java.util.List;

import hr.tvz.teatech.model.BookReservationRequest;
import hr.tvz.teatech.model.ReservationResponse;
import hr.tvz.teatech.model.Salon;
import hr.tvz.teatech.model.SalonDetailsResponse;
import hr.tvz.teatech.model.TimeSlotDto;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface SalonService {

    @GET("salon/all")
    Call<List<Salon>> getAllSalons();

    @GET("salon/by-category")
    Call<List<Salon>> getSalonsByCategory(@Query("category") String category);

    @GET("salon/search")
    Call<List<Salon>> searchSalons(@Query("query") String query);

    @GET("salon/{id}")
    Call<SalonDetailsResponse> getSalonDetails(@Path("id") Long salonId);
    @GET("/reservation/{salonId}/available-slots")
    Call<List<TimeSlotDto>> getAvailableSlots(
            @Path("salonId") long salonId,
            @Query("serviceId") long serviceId,
            @Query("date") String date
    );

    @POST("reservation/book")
    Call<ReservationResponse> book(@Body BookReservationRequest body);
}
