package Libary;
import java.sql.*;
import java.util.Scanner;

public class LibraryApp {

    static final String URL =
    "jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    static final String USER = "root";
    static final String PASS = "";

    static Scanner sc = new Scanner(System.in);
    static Connection conn;
    static String loggedUser;

    public static void main(String[] args) {

        try {
            conn = DriverManager.getConnection(URL, USER, PASS);

            if (login())
                menu();

        } catch (Exception e) {
            System.out.println("Connection Error: " + e.getMessage());
        }
    }

    // ------------------ LOGIN ------------------
    public static boolean login() throws Exception {

        System.out.print("Enter username: ");
        String user = sc.nextLine();

        System.out.print("Enter password: ");
        String pass = sc.nextLine();

        String sql = "SELECT * FROM users3 WHERE username=? AND password=?";
        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setString(1, user);
        ps.setString(2, pass);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            loggedUser = user;
            System.out.println("\nLogin successful! Welcome " + loggedUser);
            return true;
        } else {
            System.out.println("Invalid credentials.");
            return false;
        }
    }

    // ------------------ MENU ------------------
    public static void menu() throws Exception {

        while (true) {
            System.out.println("\n===== LIBRARY MENU =====");
            System.out.println("1. Add Book");
            System.out.println("2. Issue Book");
            System.out.println("3. Return Book");
            System.out.println("4. Delete Book");
            System.out.println("5. Search Book");
            System.out.println("6. View All Books");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: addBook(); break;
                case 2: issueBook(); break;
                case 3: returnBook(); break;
                case 4: deleteBook(); break;
                case 5: searchBook(); break;
                case 6: viewAll(); break;
                case 7: System.out.println("Thank you!"); return;
                default: System.out.println("Invalid option!");
            }
        }
    }

    // ------------------ ADD BOOK ------------------
    public static void addBook() throws Exception {

        System.out.print("Enter Book ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Book Title: ");
        String title = sc.nextLine();

        System.out.print("Enter Author Name: ");
        String author = sc.nextLine();

        String sql = "INSERT INTO books VALUES(?,?,?,?)";
        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setInt(1, id);
        ps.setString(2, title);
        ps.setString(3, author);
        ps.setString(4, "Available");

        ps.executeUpdate();
        System.out.println("Book added successfully!");
    }

    // ------------------ ISSUE BOOK ------------------
    public static void issueBook() throws Exception {

        System.out.print("Enter Book ID to Issue: ");
        int id = sc.nextInt();

        String sql = "UPDATE books SET status='Issued' WHERE book_id=? AND status='Available'";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        if (rows > 0)
            System.out.println("Book Issued!");
        else
            System.out.println("Book not available or already issued.");
    }

    // ------------------ RETURN BOOK ------------------
    public static void returnBook() throws Exception {

        System.out.print("Enter Book ID to Return: ");
        int id = sc.nextInt();

        String sql = "UPDATE books SET status='Available' WHERE book_id=? AND status='Issued'";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        if (rows > 0)
            System.out.println("Book Returned!");
        else
            System.out.println("Invalid book ID or it was not issued.");
    }

    // ------------------ DELETE BOOK ------------------
    public static void deleteBook() throws Exception {

        System.out.print("Enter Book ID to Delete: ");
        int id = sc.nextInt();

        String sql = "DELETE FROM books WHERE book_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        if (rows > 0)
            System.out.println("Book deleted!");
        else
            System.out.println("Book not found.");
    }

    // ------------------ SEARCH BOOK ------------------
    public static void searchBook() throws Exception {

        System.out.print("Enter Book ID to Search: ");
        int id = sc.nextInt();

        String sql = "SELECT * FROM books WHERE book_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, id);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            System.out.println("\n---- BOOK FOUND ----");
            System.out.println("ID     : " + rs.getInt("book_id"));
            System.out.println("Title  : " + rs.getString("title"));
            System.out.println("Author : " + rs.getString("author"));
            System.out.println("Status : " + rs.getString("status"));
        } else {
            System.out.println("Book not found.");
        }
    }

    // ------------------ VIEW ALL ------------------
    public static void viewAll() throws Exception {

        String sql = "SELECT * FROM books";
        PreparedStatement ps = conn.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        System.out.println("\n---- ALL BOOKS ----");

        while (rs.next()) {
            System.out.println(
                rs.getInt("book_id") + " | " +
                rs.getString("title") + " | " +
                rs.getString("author") + " | " +
                rs.getString("status")
            );
        }
    }
}


