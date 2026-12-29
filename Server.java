package trafficviolationsystem;

import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.Scanner;
import java.math.BigDecimal;
import java.math.RoundingMode;

// Create a server thread
public class Server extends Thread {

    // Database connection information
    private static final String URL =
            "jdbc:derby://localhost:1527/TrafficDB";

    private static final String USER = "Mohammed";
    private static String password;

    private final Socket socket;

    // Constructor
    public Server(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        // Open input and output streams
        try (
            Socket client = socket;
            DataInputStream input =
                new DataInputStream(client.getInputStream());
            DataOutputStream output =
                new DataOutputStream(client.getOutputStream())
        ) {

            // Receive data from the client
            String licenseNumber = input.readUTF();
            String violationCode = input.readUTF();

            System.out.println("License: " + licenseNumber);
            System.out.println("Violation: " + violationCode);

            String result;

            // Connect to the database using JDBC
            try (Connection con =
                    DriverManager.getConnection(
                            URL, USER, password)) {

                result = calculateFine(
                        con, licenseNumber, violationCode);

            } catch (SQLException e) {

                System.out.println(
                        "Database Error: " + e.getMessage());

                result = "Database connection or query error.";
            }

            // Send the result to the client
            output.writeUTF(result);
            output.flush();

            System.out.println("Result sent successfully.");

        } catch (IOException e) {

            System.out.println(
                    "Communication Error: " + e.getMessage());
        }
    }

    // Retrieve information and calculate the fine
    private String calculateFine(Connection con,
            String licenseNumber, String violationCode)
            throws SQLException {

        // Retrieve driver information
        String driverSQL =
                "SELECT * FROM Driver WHERE LicenseNumber = ?";

        String driverName;
        int age;
        String licenseType;
        int violationCount;

        try (PreparedStatement ps =
                con.prepareStatement(driverSQL)) {

            ps.setString(1, licenseNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return "Error: Driver not found.";
                }

                driverName = rs.getString("DriverName");
                age = rs.getInt("Age");
                licenseType = rs.getString("LicenseType");
                violationCount = rs.getInt("ViolationCount");
            }
        }

        // Retrieve violation information
        String violationSQL =
                "SELECT * FROM Violation WHERE ViolationCode = ?";

        String description;
        BigDecimal baseFine;
        int basePoints;

        try (PreparedStatement ps =
                con.prepareStatement(violationSQL)) {

            ps.setString(1, violationCode);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return "Error: Violation code not found.";
                }

                description =
                        rs.getString("ViolationDescription");

                baseFine = rs.getBigDecimal("BaseFine");

                basePoints =
                        rs.getInt("BasePenaltyPoints");
            }
        }

        // Calculate additional penalty points
        int additionalPoints;

        if (violationCount == 0) {
            additionalPoints = 0;

        } else if (violationCount <= 2) {
            additionalPoints = 1;

        } else if (violationCount <= 4) {
            additionalPoints = 2;

        } else {
            additionalPoints = 3;
        }

        // Calculate total penalty points
        int totalPoints = basePoints + additionalPoints;

        int percentage;
        String status;
        String recommendation;

        // Determine fine adjustment and safety status
        if (totalPoints <= 2) {

            percentage = 0;
            status = "Safe";
            recommendation =
                    "No Further Action Required";

        } else if (totalPoints <= 5) {

            percentage = 10;
            status = "Caution";
            recommendation =
                    "Mandatory Meeting for one hour counselling";

        } else if (totalPoints <= 8) {

            percentage = 20;
            status = "High Risk";
            recommendation =
                    "Mandatory Road Safety Training Recommended";

        } else {

            percentage = 30;
            status = "Critical";
            recommendation =
                    "Refer for Legal Review (One-Day Jail Detention)";
        }

        // Calculate fine adjustment
        BigDecimal adjustment = baseFine
                .multiply(BigDecimal.valueOf(percentage))
                .movePointLeft(2)
                .setScale(3, RoundingMode.HALF_UP);

        // Calculate final fine
        BigDecimal finalFine = baseFine.add(adjustment);

        // Return the complete result
        return "Driver Name: " + driverName
                + "\nLicense Number: " + licenseNumber
                + "\nAge: " + age
                + "\nLicense Type: " + licenseType
                + "\nPrevious Violations: " + violationCount
                + "\nViolation Code: " + violationCode
                + "\nViolation Description: " + description
                + "\nBase Fine: " + baseFine + " OMR"
                + "\nBase Penalty Points: " + basePoints
                + "\nAdditional Penalty Points: " + additionalPoints
                + "\nTotal Penalty Points: " + totalPoints
                + "\nFine Adjustment: " + adjustment + " OMR"
                + "\nFinal Fine Amount: " + finalFine + " OMR"
                + "\nDriver Safety Status: " + status
                + "\nRecommendation: " + recommendation;
    }

    // Main method to start the server
    public static void main(String[] args) {

        Scanner keyboard = new Scanner(System.in);

        System.out.print("Enter Database Password: ");
        password = keyboard.nextLine();

        try (ServerSocket serverSocket =
                new ServerSocket(5000, 50,
                        InetAddress.getLoopbackAddress())) {

            System.out.println("Server started successfully.");
            System.out.println("Waiting for clients...");

            while (true) {

                // Accept client connection
                Socket client = serverSocket.accept();

                System.out.println("Client connected.");

                // Create and start a new thread
                Server thread = new Server(client);
                thread.start();
            }

        } catch (IOException e) {

            System.out.println(
                    "Server Error: " + e.getMessage());
        }
    }
}