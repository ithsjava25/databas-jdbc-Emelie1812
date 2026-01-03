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

        showMenu(scanner, connection);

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
        System.out.println("User id: ");
        String userId =  scanner.nextLine();

        String sql = "DELETE FROM account WHERE user_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, userId);

            int rowsDeleted = stmt.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("deleted");
            } else {
                System.out.println("No account found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateAccountPassword(Scanner scanner, Connection connection) {
        System.out.println("User id: ");
        String username = scanner.nextLine();


        System.out.println("new password: ");
        String newPassword = scanner.nextLine();

        String sql = "UPDATE account SET password = ? WHERE user_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, newPassword);
            stmt.setString(2, username);

            int rowsUpdated = stmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("updated");
            } else {
                System.out.println("No account found");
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

        String name = firstName.substring(0, 3) + lastName.substring(0, 3);

        String sql = "INSERT INTO account (name, first_name, last_name, ssn, password) VALUES (?, ?, ?, ?, ?)";


        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, firstName);
            stmt.setString(3, lastName);
            stmt.setString(4, ssn);
            stmt.setString(5, password);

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

        int year = Integer.parseInt(scanner.nextLine());

        String sql = "SELECT COUNT(*) FROM moon_mission WHERE year(launch_date) = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, year);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println(year + ": " + rs.getInt(1));            }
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
        String sql = "SELECT * FROM moon_mission WHERE mission_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, missionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("Spacecraft: " + rs.getString("spacecraft"));
                System.out.println("Launch date: " + rs.getDate("launch_date"));
                System.out.println("Outcome: " + rs.getString("outcome"));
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
