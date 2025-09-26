import java.util.*;
import java.util.logging.*;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ScheduleManager scheduleManager = ScheduleManager.getInstance();
    private static final Logger logger = Logger.getLogger(Main.class.getName());
    private static boolean running = true;
    
    public static void main(String[] args) {
        System.out.println("🚀 Astronaut Daily Schedule Organizer");
        System.out.println("=====================================");
        
        // Add observer for conflict notifications
        scheduleManager.addObserver(new ConflictNotifier());
        
        setupLogger();
        logger.info("Application started");
        
        while (running) {
            try {
                displayMenu();
                int choice = getMenuChoice();
                handleMenuChoice(choice);
            } catch (Exception e) {
                System.out.println("❌ An error occurred: " + e.getMessage());
                logger.severe("Unexpected error: " + e.getMessage());
            }
        }
        
        logger.info("Application terminated");
        System.out.println("👋 Thank you for using Astronaut Schedule Organizer!");
    }
    
    private static void setupLogger() {
        try {
            Handler consoleHandler = new ConsoleHandler();
            consoleHandler.setLevel(Level.WARNING);
            logger.addHandler(consoleHandler);
            logger.setLevel(Level.INFO);
            logger.setUseParentHandlers(false);
        } catch (Exception e) {
            System.err.println("Failed to setup logger: " + e.getMessage());
        }
    }
    
    private static void displayMenu() {
        System.out.println("\n🎯 Menu Options:");
        System.out.println("1. Add new task");
        System.out.println("2. Remove task");
        System.out.println("3. View all tasks");
        System.out.println("4. View tasks by priority");
        System.out.println("5. Exit");
        System.out.print("Enter your choice (1-5): ");
    }
    
    private static int getMenuChoice() {
        try {
            String input = scanner.nextLine().trim();
            int choice = Integer.parseInt(input);
            if (choice < 1 || choice > 5) {
                throw new NumberFormatException("Choice out of range");
            }
            return choice;
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter a number between 1-5.");
            return getMenuChoice();
        }
    }
    
    private static void handleMenuChoice(int choice) {
        switch (choice) {
            case 1:
                addNewTask();
                break;
            case 2:
                removeTask();
                break;
            case 3:
                viewAllTasks();
                break;
            case 4:
                viewTasksByPriority();
                break;
            case 5:
                running = false;
                break;
            default:
                System.out.println("❌ Invalid choice. Please try again.");
        }
    }
    
    private static void addNewTask() {
        try {
            System.out.println("\n➕ Add New Task");
            System.out.println("==============");
            
            System.out.print("Task description: ");
            String description = scanner.nextLine().trim();
            if (description.isEmpty()) {
                System.out.println("❌ Description cannot be empty.");
                return;
            }
            
            System.out.print("Start time (HH:mm): ");
            String startTime = scanner.nextLine().trim();
            
            System.out.print("End time (HH:mm): ");
            String endTime = scanner.nextLine().trim();
            
            System.out.print("Priority (LOW/MEDIUM/HIGH): ");
            String priority = scanner.nextLine().trim();
            
            Task task = TaskFactory.createTask(description, startTime, endTime, priority);
            
            if (scheduleManager.addTask(task)) {
                System.out.println("✅ Task added successfully. No conflicts.");
            } else {
                System.out.println("❌ Task could not be added due to conflicts.");
            }
            
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Error: " + e.getMessage());
            logger.warning("Invalid task input: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Unexpected error while adding task: " + e.getMessage());
            logger.severe("Error adding task: " + e.getMessage());
        }
    }
    
    private static void removeTask() {
        try {
            System.out.println("\n🗑️  Remove Task");
            System.out.println("=============");
            
            if (scheduleManager.getTaskCount() == 0) {
                System.out.println("No tasks to remove.");
                return;
            }
            
            System.out.print("Enter task description to remove: ");
            String description = scanner.nextLine().trim();
            
            if (description.isEmpty()) {
                System.out.println("❌ Description cannot be empty.");
                return;
            }
            
            if (scheduleManager.removeTask(description)) {
                System.out.println("✅ Task removed successfully.");
            } else {
                System.out.println("❌ Error: Task not found.");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error removing task: " + e.getMessage());
            logger.severe("Error removing task: " + e.getMessage());
        }
    }
    
    private static void viewAllTasks() {
        System.out.println("\n📋 View All Tasks");
        System.out.println("================");
        scheduleManager.displayAllTasks();
    }
    
    private static void viewTasksByPriority() {
        try {
            System.out.println("\n🎯 View Tasks by Priority");
            System.out.println("========================");
            
            System.out.print("Enter priority (LOW/MEDIUM/HIGH): ");
            String priorityInput = scanner.nextLine().trim().toUpperCase();
            
            Task.Priority priority = Task.Priority.valueOf(priorityInput);
            List<Task> filteredTasks = scheduleManager.getTasksByPriority(priority);
            
            if (filteredTasks.isEmpty()) {
                System.out.println("No tasks found with " + priority + " priority.");
            } else {
                System.out.println("\n" + priority + " Priority Tasks:");
                System.out.println("=".repeat(priority.name().length() + 16));
                for (Task task : filteredTasks) {
                    System.out.println(task);
                }
            }
            
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Invalid priority. Please enter LOW, MEDIUM, or HIGH.");
        } catch (Exception e) {
            System.out.println("❌ Error filtering tasks: " + e.getMessage());
            logger.severe("Error filtering tasks: " + e.getMessage());
        }
    }
}