import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        EventDAO.createTable();


        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Crisis Management System ---");
            System.out.println("1. Add Event");
            System.out.println("2. View Events");
            System.out.println("3. Exit");

            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                System.out.print("Enter Event Type: ");
                String type = sc.nextLine();

                System.out.print("Enter Location: ");
                String location = sc.nextLine();

                System.out.print("Enter Severity (1-10): ");
                int severity = sc.nextInt();

                Event event = new Event(type, location, severity);
                EventDAO.addEvent(event);

                // Simple Alert Logic
                if (severity > 8) {
                    System.out.println("🚨 HIGH ALERT! Dangerous situation!");
                }

            } else if (choice == 2) {
                List<String> events = EventDAO.getEvents();

                for (String e : events) {
                    System.out.println(e);
                }

            } else {
                break;
            }
        }
    }
}