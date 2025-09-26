public class TaskFactory {
    
    public static Task createTask(String description, String startTime, String endTime, String priority) {
        try {
            return new Task(description, startTime, endTime, priority);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Error creating task: " + e.getMessage());
        }
    }
    
    public static Task createHighPriorityTask(String description, String startTime, String endTime) {
        return createTask(description, startTime, endTime, "HIGH");
    }
    
    public static Task createMediumPriorityTask(String description, String startTime, String endTime) {
        return createTask(description, startTime, endTime, "MEDIUM");
    }
    
    public static Task createLowPriorityTask(String description, String startTime, String endTime) {
        return createTask(description, startTime, endTime, "LOW");
    }
}