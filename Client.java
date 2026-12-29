package trafficviolationsystem;

import java.io.*;
import java.net.*;
import java.util.Scanner;

// Create a client thread
public class Client extends Thread {

    @Override
    public void run() {

        // Connect to the server and open data streams
        try (
            Socket socket = new Socket("localhost", 5000);
            DataInputStream input = new DataInputStream(
                    socket.getInputStream());
            DataOutputStream output = new DataOutputStream(
                    socket.getOutputStream());
            Scanner keyboard = new Scanner(System.in)
        ) {

            System.out.println("================================");
            System.out.println(" Oman Traffic Violation System ");
            System.out.println("================================");
            System.out.println("Connected to the server.");

            String licenseNumber;
            String violationCode;

            // Accept and validate the license number
            while (true) {

                System.out.print("Enter License Number: ");
                licenseNumber = keyboard.nextLine().trim();

                if (licenseNumber.matches("[0-9]{1,20}")) {
                    break;
                }

                System.out.println(
                    "Invalid license number. Enter digits only.");
            }

            // Accept and validate the violation code
            while (true) {

                System.out.print("Enter Violation Code: ");
                violationCode = keyboard.nextLine()
                        .trim().toUpperCase();

                if (violationCode.matches("V[0-9]{2}")) {
                    break;
                }

                System.out.println(
                    "Invalid code. Example: V01");
            }

            // Send user information to the server
            output.writeUTF(licenseNumber);
            output.writeUTF(violationCode);
            output.flush();

            // Receive the complete result from the server
            String result = input.readUTF();

            // Display driver details and calculated results
            System.out.println("\n================================");
            System.out.println("       Violation Result");
            System.out.println("================================");

            System.out.println(result);

            System.out.println("================================");

            // Resources are closed automatically

        } catch (ConnectException e) {

            System.out.println(
                "Cannot connect to the server.");

        } catch (IOException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    // Main method to create and start the client thread
    public static void main(String[] args) {

        Client client = new Client();
        client.start();
    }
}