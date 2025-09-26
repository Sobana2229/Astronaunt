import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Task {
    private String description;
    private LocalTime startTime;
    private LocalTime endTime;
    private Priority priority;
    
    public enum Priority {
        LOW, MEDIUM, HIGH
    }
    
    public Task(String description, String startTime, String endTime, String priority) throws IllegalArgumentException {
        this.description = description;
        
        try {
            this.startTime = LocalTime.parse(startTime, DateTimeFormatter.ofPattern("HH:mm"));
            this.endTime = LocalTime.parse(endTime, DateTimeFormatter.ofPattern("HH:mm"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid time format. Use HH:mm format (e.g., 09:30)");
        }
        
        if (this.endTime.isBefore(this.startTime) || this.endTime.equals(this.startTime)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        
        try {
            this.priority = Priority.valueOf(priority.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid priority. Use LOW, MEDIUM, or HIGH");
        }
    }
    
    public boolean overlapsWith(Task other) {
        return !(this.endTime.isBefore(other.startTime) || this.startTime.isAfter(other.endTime) || 
                this.endTime.equals(other.startTime) || this.startTime.equals(other.endTime));
    }
    
    // Getters
    public String getDescription() { return description; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public Priority getPriority() { return priority; }
    
    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return String.format("%s - %s: %s [%s]", 
            startTime.format(formatter), 
            endTime.format(formatter), 
            description, 
            priority.name());
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Task task = (Task) obj;
        return description.equals(task.description) && 
               startTime.equals(task.startTime) && 
               endTime.equals(task.endTime);
    }
}