package com.example;

import java.sql.*;
import java.util.Arrays;
import java.util.Scanner;

public class Main {

    static void main(String[] args) {
        if (isDevMode(args)) {
            DevDatabaseInitializer.start();
        }
        new Main().run();
    }

    public void run() {
        // Resolve DB settings with precedence: System properties -> Environment variables
        String jdbcUrl = resolveConfig("APP_JDBC_URL", "APP_JDBC_URL");
        String dbUser = resolveConfig("APP_DB_USER", "APP_DB_USER");
        String dbPass = resolveConfig("APP_DB_PASS", "APP_DB_PASS");

        if (jdbcUrl == null || dbUser == null || dbPass == null) {
            throw new IllegalStateException(
                    "Missing DB configuration. Provide APP_JDBC_URL, APP_DB_USER, APP_DB_PASS " +
                            "as system properties (-Dkey=value) or environment variables.");
        }

        try (Connection connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPass)) {
            runCli(connection);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        //Todo: Starting point for your code
    }

    private void runCli(Connection connection) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Username: ");
        String username = scanner.nextLine();

        System.out.println("Password: ");
        String password = scanner.nextLine();

        if (!isValidLogin(connection, username, password)) {
            System.out.println("Invalid username or password");
            return;
        }

        System.out.println("Login successful!\n");
        listMoonMissions(connection);
        showMenu(scanner, connection);

        scanner.close();
    }

    private void listMoonMissions(Connection connection) {
        String sql = "SELECT spacecraft FROM moon_mission";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println(rs.getString("spacecraft"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private boolean isValidLogin(Connection connection, String username, String password) {
        try {
            String sql = "SELECT COUNT(*) FROM account WHERE name = ? AND password = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void showMenu(Scanner scanner, Connection connection) {
        while (true) {
            System.out.println("\n1) List moon missions");
            System.out.println("2) Get a moon mission by id");
            System.out.println("3) Count missions for a given year");
            System.out.println("4) Create an account");
            System.out.println("5) Update an account password");
            System.out.println("6) Delete an account");
            System.out.println("0) Exit");
            System.out.print("Choose an option: ");

        String choice = scanner.nextLine();
        // Här kan vi implementera varje menyval senare
            switch (choice) {
            case "1":
                    listMoonMissions(connection);
                    break;
            case "2":
                    getMoonMissionById(scanner, connection);
                    break;
            case "3":
                    countMissionsForYear(scanner, connection);
                    break;
            case "4":
                    createAccount(scanner, connection);
                    break;
            case "5":
                    updateAccountPassword(scanner, connection);
                    break;
            case "6":
                    deleteAccount(scanner, connection);
                    break;
            case "0":
                    System.out.println("Exiting...");
                    return;
            default:
                    System.out.println("Invalid choice, try again.");
            }
        }
    }

    private void deleteAccount(Scanner scanner, Connection connection) {
        System.out.println("user_id");
        String input =  scanner.nextLine();
        int userId;

        try {
            userId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid user_id. Must be a number.");
            return;
        }

        String sql = "DELETE FROM account WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);

            int rowsDeleted = stmt.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("Account deleted!");
            } else {
                System.out.println("No account found with user_id" + userId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateAccountPassword(Scanner scanner, Connection connection) {
        System.out.println("user_id: ");
        String input = scanner.nextLine();
        int userId;

        try {
            userId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid user_id. Must be a number.");
            return;
        }
        System.out.println("new password: ");
        String newPassword = scanner.nextLine();

        String sql = "UPDATE account SET password = ? WHERE user_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, newPassword);
            stmt.setInt(2, userId);

            int rowsUpdated = stmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("Password updated!");
            } else {
                System.out.println("No accuont found with user_id" + userId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createAccount(Scanner scanner, Connection connection) {
        System.out.println("first name: ");
        String firstName = scanner.nextLine();

        System.out.println("last name: ");
        String lastName = scanner.nextLine();

        System.out.println("ssn: ");
        String ssn = scanner.nextLine();

        System.out.println("password: ");
        String password = scanner.nextLine();

        String sql = "INSERT INTO account (first_name, last_name, ssn, password) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, ssn);
            stmt.setString(4, password);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Account created!");
            } else {
                System.out.println("Failed to create account.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void countMissionsForYear(Scanner scanner, Connection connection) {
        System.out.println("year: ");
        String input = scanner.nextLine();
        int year;

        try {
            year = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid year. Must be a number.");
            return;
        }

        String sql = "SELECT COUNT(*) FROM moon_mission WHERE launch_year = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, year);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void getMoonMissionById(Scanner scanner, Connection connection) {
        System.out.println("Enter mission id: ");
        String input = scanner.nextLine();

        int missionId;
        try {
            missionId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID. Must be a number.");
            return;
        }
        String sql = "SELECT * FROM moon_mission WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, missionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("Mission ID: " + rs.getInt("id"));
                System.out.println("Spacecraft" + rs.getString("spacecraft"));
                System.out.println("Launch Year: " + rs.getInt("launch_year"));
                System.out.println("Description: " + rs.getString("description"));
            } else {
                System.out.println("No mission found with ID " + missionId);
            }
        } catch (SQLException e) {
            e.printStackTrace();

        }
    }

    /**
     * Determines if the application is running in development mode based on system properties,
     * environment variables, or command-line arguments.
     *
     * @param args an array of command-line arguments
     * @return {@code true} if the application is in development mode; {@code false} otherwise
     */
    private static boolean isDevMode(String[] args) {
        if (Boolean.getBoolean("devMode"))  //Add VM option -DdevMode=true
            return true;
        if ("true".equalsIgnoreCase(System.getenv("DEV_MODE")))  //Environment variable DEV_MODE=true
            return true;
        return Arrays.asList(args).contains("--dev"); //Argument --dev
    }

    /**
     * Reads configuration with precedence: Java system property first, then environment variable.
     * Returns trimmed value or null if neither source provides a non-empty value.
     */
    private static String resolveConfig(String propertyKey, String envKey) {
        String v = System.getProperty(propertyKey);
        if (v == null || v.trim().isEmpty()) {
            v = System.getenv(envKey);
        }
        return (v == null || v.trim().isEmpty()) ? null : v.trim();
    }
}
