package trafficviolationsystem;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;

public class ViolationManager {

    public static void main(String[] args) {

        // Create an ArrayList to store traffic violations
        ArrayList<String> violations = new ArrayList<>();

        // Create a Scanner to accept keyboard input
        Scanner input = new Scanner(System.in);

        int choice = 0;

        // Repeat the menu until the user selects Exit
        do {

            System.out.println("\n================================");
            System.out.println(" Traffic Violation Manager ");
            System.out.println("================================");

            System.out.println("1. Add Violation");
            System.out.println("2. Display a Violation");
            System.out.println("3. Remove Violation");
            System.out.println("4. Display All Violations");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");

            // Validate the menu input
            try {
                choice = Integer.parseInt(
                        input.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid input. Enter a number.");
                continue;
            }

            switch (choice) {

                case 1:

                    // Add a violation using keyboard input
                    System.out.print("Enter violation name: ");

                    String name = input.nextLine().trim();

                    if (name.isEmpty()) {

                        System.out.println(
                                "Violation name cannot be empty.");

                    } else {

                        violations.add(name);

                        System.out.println(
                                "Violation added successfully.");
                    }

                    break;

                case 2:

                    // Display a specific violation
                    if (violations.isEmpty()) {

                        System.out.println(
                                "No violations available.");
                        break;
                    }

                    System.out.print(
                            "Enter violation number: ");

                    try {

                        int number = Integer.parseInt(
                                input.nextLine().trim());

                        // Check that the number is valid
                        if (number >= 1 &&
                                number <= violations.size()) {

                            System.out.println(
                                    "Violation: " +
                                    violations.get(number - 1));

                        } else {

                            System.out.println(
                                    "Invalid violation number.");
                        }

                    } catch (NumberFormatException e) {

                        System.out.println(
                                "Please enter a valid number.");
                    }

                    break;

                case 3:

                    // Remove a violation from the ArrayList
                    if (violations.isEmpty()) {

                        System.out.println(
                                "No violations to remove.");
                        break;
                    }

                    System.out.print(
                            "Enter violation name to remove: ");

                    String removeName =
                            input.nextLine().trim();

                    if (violations.remove(removeName)) {

                        System.out.println(
                                "Violation removed successfully.");

                    } else {

                        System.out.println(
                                "Violation not found.");
                    }

                    break;

                case 4:

                    // Display all violations using Iterator
                    System.out.println("\nList of Violations:");

                    if (violations.isEmpty()) {

                        System.out.println(
                                "No violations available.");

                    } else {

                        Iterator<String> iterator =
                                violations.iterator();

                        int count = 1;

                        // Iterate through every element
                        while (iterator.hasNext()) {

                            System.out.println(
                                    count + ". " +
                                    iterator.next());

                            count++;
                        }
                    }

                    break;

                case 5:

                    // Exit the program
                    System.out.println(
                            "Program closed successfully.");

                    break;

                default:

                    System.out.println(
                            "Invalid choice. Select 1 to 5.");
            }

        } while (choice != 5);

        // Close the Scanner
        input.close();
    }
}