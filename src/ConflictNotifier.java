public class ConflictNotifier implements TaskObserver {
    
    @Override
    public void onTaskConflict(Task newTask, Task conflictingTask) {
        System.out.println("\n⚠️  CONFLICT ALERT: Task '" + newTask.getDescription() + 
                          "' conflicts with existing task '" + conflictingTask.getDescription() + "'");
        System.out.println("Existing task time: " + conflictingTask.getStartTime() + " - " + conflictingTask.getEndTime());
        System.out.println("New task time: " + newTask.getStartTime() + " - " + newTask.getEndTime());
    }
    
    @Override
    public void onTaskAdded(Task task) {
        System.out.println("✅ Task added successfully: " + task.getDescription());
    }
    
    @Override
    public void onTaskRemoved(Task task) {
        System.out.println("🗑️  Task removed successfully: " + task.getDescription());
    }
}