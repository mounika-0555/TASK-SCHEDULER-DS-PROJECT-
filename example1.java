package p1;

import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;

class Node {
    String name;
    String deadline;
    Node next;

    Node(String n, String d) {
        name = n;
        deadline = d;
        next = null;
    }
}

class TaskManager {

    int maxTasks, CC = 0;
    int taskIds[];
    Node head = null;

    String undoTasks[] = new String[7];
    String undoDeadline[] = new String[7];
    int top = -1;

    String completedTasks[] = new String[7];
    int ctop = -1;

    String createdTasks[] = new String[7];
    int crtop = -1;

    String searchedTasks[] = new String[7];
    int stop = -1;

    public TaskManager(int size) {
        maxTasks = size;
        taskIds = new int[size];
        for (int i = 0; i < size; i++) {
            taskIds[i] = i + 1;
        }
    }

    public void updateFile() {
        try (FileWriter writer = new FileWriter("Tasks.txt")) {

            writer.write("--- TASK RECORDS ---\n");

            writer.write("\n--- CREATED TASKS ---\n");
            if (crtop == -1) writer.write("No Created Tasks\n");
            else for (int j = 0; j <= crtop; j++) writer.write(createdTasks[j] + "\n");

            writer.write("\n--- ACTIVE TASKS ---\n");
            Node temp = head;
            int i = 0;
            if (temp == null) writer.write("No Active Tasks\n");
            else {
                while (temp != null) {
                    writer.write("Task ID: " + taskIds[i] +
                            " | Name: " + temp.name +
                            " | Deadline: " + temp.deadline + "\n");
                    temp = temp.next;
                    i++;
                }
            }

            writer.write("\n--- COMPLETED TASKS ---\n");
            if (ctop == -1) writer.write("No Completed Tasks\n");
            else for (int j = 0; j <= ctop; j++) writer.write(completedTasks[j] + "\n");

            writer.write("\n--- SEARCHED TASKS ---\n");
            if (stop == -1) writer.write("No Searched Tasks\n");
            else for (int j = 0; j <= stop; j++) writer.write(searchedTasks[j] + "\n");

            writer.write("\n--- UNDO TASKS ---\n");
            if (top == -1) writer.write("No Undo Tasks\n");
            else for (int j = 0; j <= top; j++)
                writer.write(undoTasks[j] + " | " + undoDeadline[j] + "\n");

            System.out.println("File updated successfully");

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void addTask(String name, String deadline) {
        Node newNode = new Node(name, deadline);
        if (head == null) head = newNode;
        else {
            Node temp = head;
            while (temp.next != null) temp = temp.next;
            temp.next = newNode;
        }
        CC++;
    }

    public void removeTask(String name) {
        Node temp = head, prev = null;
        while (temp != null) {
            if (temp.name.equalsIgnoreCase(name)) {
                if (prev == null) head = temp.next;
                else prev.next = temp.next;
                CC--;
                return;
            }
            prev = temp;
            temp = temp.next;
        }
    }

    void push(String name, String deadline) {
        undoTasks[++top] = name;
        undoDeadline[top] = deadline;
    }

    String popName() {
        if (top == -1) return null;
        return undoTasks[top];
    }

    String popDeadline() {
        if (top == -1) return null;
        return undoDeadline[top--];
    }

    public void createTask(String name, String deadline) {
        if (CC < maxTasks) {
            addTask(name, deadline);
            createdTasks[++crtop] = name + " | " + deadline;
            System.out.println("Task created: " + name + " | Task ID: " + taskIds[CC - 1]);
            updateFile();
        } else System.out.println("Task list full");
    }

    public void completeTask(String name) {
        Node temp = head;
        boolean found = false;

        while (temp != null) {
            if (temp.name.equalsIgnoreCase(name)) {
                found = true;
                push(temp.name, temp.deadline);
                completedTasks[++ctop] = temp.name + " | " + temp.deadline;
                break;
            }
            temp = temp.next;
        }

        if (!found) {
            System.out.println("Task not found");
            return;
        }

        removeTask(name);
        System.out.println("Task completed: " + name);
        updateFile();
    }

    public void viewTasks() {
        if (head == null) {
            System.out.println("No active tasks");
            return;
        }

        Node temp = head;
        int i = 0;

        while (temp != null) {
            System.out.println("Task " + taskIds[i] + " - " + temp.name + " | Deadline: " + temp.deadline);
            temp = temp.next;
            i++;
        }
    }

    public void undoTask() {
        String name = popName();
        String deadline = popDeadline();

        if (name == null) {
            System.out.println("No completion to undo");
            return;
        }

        if (CC < maxTasks) {
            addTask(name, deadline);

            if (ctop != -1) {
                completedTasks[ctop] = null;
                ctop--;
            }

            System.out.println("Undo successful: " + name);
            updateFile();
        } else System.out.println("Task list full");
    }

    public void searchTask(String name) {
        Node temp = head;
        int i = 0;

        while (temp != null) {
            if (temp.name.equalsIgnoreCase(name)) {
                searchedTasks[++stop] = temp.name + " | " + temp.deadline;
                System.out.println("Task found with ID: " + taskIds[i]);
                updateFile();
                return;
            }
            temp = temp.next;
            i++;
        }

        System.out.println("Task not found");
    }

    // ✅ SORT BY ALPHABETICAL ORDER
    public void sortTasks() {
        if (head == null || head.next == null) {
            System.out.println("Not enough tasks to sort");
            return;
        }

        Node i = head;

        while (i != null) {
            Node j = i.next;

            while (j != null) {

                if (i.name.compareToIgnoreCase(j.name) > 0) {

                    String tempName = i.name;
                    i.name = j.name;
                    j.name = tempName;

                    String tempDeadline = i.deadline;
                    i.deadline = j.deadline;
                    j.deadline = tempDeadline;
                }

                j = j.next;
            }
            i = i.next;
        }

        System.out.println("Tasks sorted alphabetically");
        viewTasks();
        updateFile();
    }
}

public class example1 {

    public static void main(String[] args) {
        TaskManager T = new TaskManager(7);
        Scanner SC = new Scanner(System.in);
        char choice;

        do {
            System.out.println("\n----TASK SCHEDULER SYSTEM-----");
            System.out.println("1. Create Task");
            System.out.println("2. Complete Task");
            System.out.println("3. View Tasks");
            System.out.println("4. Undo Completion");
            System.out.println("5. Search Task");
            System.out.println("6. Sort Tasks");
            System.out.println("7. Exit");

            System.out.println("Enter your option:");
            int opt = SC.nextInt();
            SC.nextLine();

            switch (opt) {
                case 1:
                    System.out.println("Enter Task Name:");
                    String name = SC.nextLine();

                    System.out.println("Enter Deadline:");
                    String deadline = SC.nextLine();

                    T.createTask(name, deadline);
                    break;

                case 2:
                    System.out.println("Enter Task Name:");
                    T.completeTask(SC.nextLine());
                    break;

                case 3:
                    T.viewTasks();
                    break;

                case 4:
                    T.undoTask();
                    break;

                case 5:
                    System.out.println("Enter Task Name:");
                    T.searchTask(SC.nextLine());
                    break;

                case 6:
                    T.sortTasks();
                    break;

                case 7:
                    System.out.println("Thank You");
                    System.exit(0);

                default:
                    System.out.println("Invalid choice");
            }

            System.out.println("Enter y/Y to continue:");
            choice = SC.next().charAt(0);
            SC.nextLine();

        } while (choice == 'y' || choice == 'Y');
    }
}