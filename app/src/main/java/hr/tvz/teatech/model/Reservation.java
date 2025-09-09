package hr.tvz.teatech.model;

import com.google.gson.annotations.SerializedName;

public class Reservation {

    private Long id;

    @SerializedName("salonName")
    private String salonName;

    @SerializedName("serviceName")
    private String serviceName;

    @SerializedName("employeeName")
    private String employeeName;

    @SerializedName("dateTime")
    private String dateTime;

    public Long getId() {
        return id;
    }

    public String getSalonName() {
        return salonName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String getFormattedDateTime() {
        try {
            java.time.LocalDateTime dt = java.time.LocalDateTime.parse(dateTime);
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy - HH:mm");
            return dt.format(formatter);
        } catch (Exception e) {
            return dateTime; // fallback
        }
    }
}
