package studyzone.model;

import java.time.LocalDateTime;
import java.time.Duration;

public class BookingModel {
    private String bookingId;
    private String studentName;
    private String resourceName; 
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    
    private static final double LATE_PENALTY_RATE_PER_MIN = 0.50;

    public BookingModel(String bookingId, String studentName, String resourceName, 
                        LocalDateTime startTime, LocalDateTime endTime, String status) {
        this.bookingId = bookingId;
        this.studentName = studentName;
        this.resourceName = resourceName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status; 
    }

    public long calculateTotalHours() {
        Duration duration = Duration.between(startTime, endTime);
        return Math.max(1, duration.toHours()); 
    }

    public double calculateLatePenalty(int minutesLate) {
        if (minutesLate <= 0) return 0.0;
        return minutesLate * LATE_PENALTY_RATE_PER_MIN;
    }

        public String getBookingId() { return bookingId; }
    public String getStudentName() { return studentName; }
    public String getResourceName() { return resourceName; }
    public String getStatus() { return status; }
    public void performSoftDelete() {
        this.status = "CANCELLED";
    }

	public void performSoftDelete1() {
		
		
	}
		
	}