package ott;

import java.sql.*;
import java.util.Scanner;

public class OTTApp {

    static Scanner sc = new Scanner(System.in);
    static int loggedInUserId = -1;

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===== MINI OTT PLATFORM =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");
            int ch = sc.nextInt();

            switch (ch) {
                case 1: register(); break;
                case 2: login(); break;
                case 3: System.exit(0);
                default: System.out.println("Invalid choice!");
            }
        }
    }

    static void register() {
        try {
            Connection con = DBConnection.getConnection();
            System.out.print("Enter username: ");
            String user = sc.next();
            System.out.print("Enter password: ");
            String pass = sc.next();

            String sql = "INSERT INTO users(username, password) VALUES(?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, user);
            ps.setString(2, pass);
            ps.executeUpdate();

            System.out.println("Registration successful!");
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void login() {
        try {
            Connection con = DBConnection.getConnection();
            System.out.print("Enter username: ");
            String user = sc.next();
            System.out.print("Enter password: ");
            String pass = sc.next();

            String sql = "SELECT * FROM users WHERE username=? AND password=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                loggedInUserId = rs.getInt("id");
                System.out.println("Login successful!");
                userMenu();
            } else {
                System.out.println("Invalid login!");
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void userMenu() {
        while (true) {
            System.out.println("\n===== USER MENU =====");
            System.out.println("1. View Content");
            System.out.println("2. Subscribe Plan");
            System.out.println("3. Watch Content");
            System.out.println("4. Logout");
            System.out.print("Choose: ");
            int ch = sc.nextInt();

            switch (ch) {
                case 1: viewContent(); break;
                case 2: subscribePlan(); break;
                case 3: watchContent(); break;
                case 4: loggedInUserId = -1; return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    static void viewContent() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM content");

            System.out.println("\nID\tTitle\tGenre\tType");
            while (rs.next()) {
                System.out.println(
                    rs.getInt("id") + "\t" +
                    rs.getString("title") + "\t" +
                    rs.getString("genre") + "\t" +
                    rs.getString("type")
                );
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void subscribePlan() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM plans");

            System.out.println("\nID\tPlan\tPrice");
            while (rs.next()) {
                System.out.println(rs.getInt(1) + "\t" + rs.getString(2) + "\t" + rs.getDouble(3));
            }

            System.out.print("Enter Plan ID: ");
            int pid = sc.nextInt();

            String sql = "INSERT INTO subscriptions(user_id, plan_id, sub_date) VALUES(?,?,CURDATE())";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, loggedInUserId);
            ps.setInt(2, pid);
            ps.executeUpdate();

            System.out.println("Subscription successful!");
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void watchContent() {
        try {
            viewContent();
            System.out.print("Enter Content ID to watch: ");
            int cid = sc.nextInt();

            System.out.print("Give rating (1 to 5): ");
            int rating = sc.nextInt();

            Connection con = DBConnection.getConnection();
            String sql = "INSERT INTO watch_history(user_id, content_id, watch_date, rating) VALUES(?,?,CURDATE(),?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, loggedInUserId);
            ps.setInt(2, cid);
            ps.setInt(3, rating);
            ps.executeUpdate();

            System.out.println("Enjoy watching! ");
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

