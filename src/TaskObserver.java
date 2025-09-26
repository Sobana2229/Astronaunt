public interface TaskObserver {
    void onTaskConflict(Task newTask, Task conflictingTask);
    void onTaskAdded(Task task);
    void onTaskRemoved(Task task);
}