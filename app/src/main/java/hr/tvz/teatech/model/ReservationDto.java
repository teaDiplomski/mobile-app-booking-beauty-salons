package hr.tvz.teatech.model;

public class ReservationDto {
    private long id;
    private String status;
    private String date;
    private String startTime;
    private String endTime;
    private String salonName;
    private String serviceName;
    private String employeeName;

    public long getId() { return id; }
    public String getStatus() { return status; }
    public String getDate() { return date; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public String getSalonName() { return salonName; }
    public String getServiceName() { return serviceName; }
    public String getEmployeeName() { return employeeName; }

    public void setId(long id) { this.id = id; }
    public void setStatus(String status) { this.status = status; }
    public void setDate(String date) { this.date = date; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public void setSalonName(String salonName) { this.salonName = salonName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
}
