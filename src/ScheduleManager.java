import java.util.*;
import java.util.logging.*;

public class ScheduleManager {
    private static ScheduleManager instance;
    private List<Task> tasks;
    private List<TaskObserver> observers;
    private static final Logger logger = Logger.getLogger(ScheduleManager.class.getName());
    
    private ScheduleManager() {
        tasks = new ArrayList<>();
        observers = new ArrayList<>();
        setupLogger();
    }
    
    private void setupLogger() {
        try {
            Handler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.INFO);
            logger.addHandler(consoleHandler);
            logger.setLevel(Level.INFO);
            logger.setUseParentHandlers(false);
        } catch (Exception e) {
            System.err.println("Failed to setup logger: " + e.getMessage());
        }
    }
    
    public static synchronized ScheduleManager getInstance() {
        if (instance == null) {
            instance = new ScheduleManager();
        }
        return instance;
    }
    
    public void addObserver(TaskObserver observer) {
        observers.add(observer);
    }
    
    public void removeObserver(TaskObserver observer) {
        observers.remove(observer);
    }
    
    private void notifyTaskConflict(Task newTask, Task conflictingTask) {
        for (TaskObserver observer : observers) {
            observer.onTaskConflict(newTask, conflictingTask);
        }
    }
    
    private void notifyTaskAdded(Task task) {
        for (TaskObserver observer : observers) {
            observer.onTaskAdded(task);
        }
    }
    
    private void notifyTaskRemoved(Task task) {
        for (TaskObserver observer : observers) {
            observer.onTaskRemoved(task);
        }
    }
    
    public boolean addTask(Task task) {
        try {
            Task conflictingTask = findConflictingTask(task);
            if (conflictingTask != null) {
                notifyTaskConflict(task, conflictingTask);
                logger.warning("Task conflict detected: " + task.getDescription());
                return false;
            }
            
            tasks.add(task);
            tasks.sort(Comparator.comparing(Task::getStartTime));
            notifyTaskAdded(task);
            logger.info("Task added: " + task.getDescription());
            return true;
        } catch (Exception e) {
            logger.severe("Error adding task: " + e.getMessage());
            return false;
        }
    }
    
    public boolean removeTask(String description) {
        try {
            Task taskToRemove = tasks.stream()
                .filter(task -> task.getDescription().equalsIgnoreCase(description))
                .findFirst()
                .orElse(null);
                
            if (taskToRemove != null) {
                tasks.remove(taskToRemove);
                notifyTaskRemoved(taskToRemove);
                logger.info("Task removed: " + description);
                return true;
            } else {
                logger.warning("Task not found for removal: " + description);
                return false;
            }
        } catch (Exception e) {
            logger.severe("Error removing task: " + e.getMessage());
            return false;
        }
    }
    
    private Task findConflictingTask(Task newTask) {
        return tasks.stream()
            .filter(task -> task.overlapsWith(newTask))
            .findFirst()
            .orElse(null);
    }
    
    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }
    
    public List<Task> getTasksByPriority(Task.Priority priority) {
        return tasks.stream()
            .filter(task -> task.getPriority() == priority)
            .sorted(Comparator.comparing(Task::getStartTime))
            .collect(ArrayList::new, (list, task) -> list.add(task), (list1, list2) -> list1.addAll(list2));
    }
    
    public void displayAllTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks scheduled for the day.");
            return;
        }
        
        System.out.println("\n📅 Current Schedule:");
        System.out.println("==================");
        for (Task task : tasks) {
            System.out.println(task);
        }
        System.out.println();
    }
    
    public int getTaskCount() {
        return tasks.size();
    }
}