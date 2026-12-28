
import java.util.Scanner;

class User {
    String name;
    String password;
    int failed;
    boolean locked;

    User(String name, String password) {
        this.name = name;
        this.password = password;
        failed = 0;
        locked = false;
    }
}

class SharedFile {
    String name;
    String owner;
    String content;
    String[] allowed = new String[100];
    int allowedCount = 0;

    SharedFile(String name, String owner, String content) {
        this.name = name;
        this.owner = owner;
        this.content = encode(content);

        allowed[allowedCount] = owner;
        allowedCount++;
    }

    String encode(String text) {
        String result = "";

        for (int i = 0; i < text.length(); i++) {
            result += (char)(text.charAt(i) + 3);
        }

        return result;
    }

    String decode(String text) {
        String result = "";

        for (int i = 0; i < text.length(); i++) {
            result += (char)(text.charAt(i) - 3);
        }

        return result;
    }

    boolean hasAccess(String username) {
        for (int i = 0; i < allowedCount; i++) {
            if (allowed[i].equals(username)) {
                return true;
            }
        }

        return false;
    }
}

public class Main {
    static Scanner sc = new Scanner(System.in);

    static User[] users = new User[100];
    static SharedFile[] files = new SharedFile[100];
    static String[] logs = new String[500];

    static int userCount = 0;
    static int fileCount = 0;
    static int logCount = 0;

    static User current = null;

    static void addLog(String message) {
        if (logCount < logs.length) {
            logs[logCount] = message;
            logCount++;
        }
    }

    static int findUser(String name) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].name.equals(name)) {
                return i;
            }
        }
        return -1;
    }

    static int findFile(String name) {
        for (int i = 0; i < fileCount; i++) {
            if (files[i].name.equals(name)) {
                return i;
            }
        }
        return -1;
    }

    static void register() {
        System.out.print("Enter username: ");
        String name = sc.nextLine();

        if (findUser(name) != -1) {
            System.out.println("Username already exists!");
            return;
        }

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        if (userCount < users.length) {
            users[userCount] = new User(name, password);
            userCount++;

            addLog(name + " registered");
            System.out.println("Registration successful!");
        } else {
            System.out.println("User limit reached!");
        }
    }

    static void login() {
        System.out.print("Enter username: ");
        String name = sc.nextLine();

        int index = findUser(name);

        if (index == -1) {
            System.out.println("User not found!");
            addLog("Failed login: " + name);
            return;
        }

        User u = users[index];

        if (u.locked) {
            System.out.println("Account is locked!");
            return;
        }

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        if (u.password.equals(password)) {
            u.failed = 0;
            current = u;

            System.out.println("Login successful!");
            addLog(name + " logged in");
        } else {
            u.failed++;

            System.out.println("Incorrect password!");

            addLog("Failed login: " + name);

            if (u.failed >= 3) {
                u.locked = true;
                System.out.println("Account locked after 3 failed attempts!");
            } else {
                System.out.println("Attempts left: " + (3 - u.failed));
            }
        }
    }

    static void upload() {
        System.out.print("Enter file name: ");
        String name = sc.nextLine();

        if (findFile(name) != -1) {
            System.out.println("File already exists!");
            return;
        }

        System.out.print("Enter file content: ");
        String content = sc.nextLine();

        if (fileCount < files.length) {
            files[fileCount] = new SharedFile(name, current.name, content);
            fileCount++;

            addLog(current.name + " uploaded " + name);
            System.out.println("File uploaded successfully!");
        } else {
            System.out.println("File storage limit reached!");
        }
    }

    static void share() {
        System.out.print("Enter file name: ");
        String name = sc.nextLine();

        int index = findFile(name);

        if (index == -1) {
            System.out.println("File not found!");
            return;
        }

        SharedFile f = files[index];

        if (!f.owner.equals(current.name)) {
            System.out.println("Only the owner can share this file!");
            return;
        }

        System.out.print("Enter username to share with: ");
        String username = sc.nextLine();

        if (findUser(username) == -1) {
            System.out.println("User does not exist!");
            return;
        }

        if (f.hasAccess(username)) {
            System.out.println("User already has access!");
            return;
        }

        if (f.allowedCount < f.allowed.length) {
            f.allowed[f.allowedCount] = username;
            f.allowedCount++;

            addLog(current.name + " shared " + name + " with " + username);
            System.out.println("File shared successfully!");
        } else {
            System.out.println("Sharing limit reached!");
        }
    }

    static void openFile() {
        System.out.print("Enter file name: ");
        String name = sc.nextLine();

        int index = findFile(name);

        if (index == -1) {
            System.out.println("File not found!");
            return;
        }

        SharedFile f = files[index];

        if (f.hasAccess(current.name)) {
            System.out.println("File Content:");
            System.out.println(f.decode(f.content));

            addLog(current.name + " opened " + name);
        } else {
            System.out.println("Access denied!");
            addLog(current.name + " tried unauthorized access to " + name);
        }
    }

    static void showLogs() {
        System.out.println("\n--- ACTIVITY LOG ---");

        for (int i = 0; i < logCount; i++) {
            System.out.println(logs[i]);
        }
    }

    static void modifyFile() {
        System.out.print("Enter file name: ");
        String name = sc.nextLine();

        int index = findFile(name);

        if (index == -1) {
            System.out.println("File not found!");
            return;
        }

        SharedFile f = files[index];

        if (!f.owner.equals(current.name)) {
            System.out.println("Only the owner can modify this file!");
            return;
        }

        System.out.print("Enter new content: ");
        String content = sc.nextLine();

        f.content = f.encode(content);

        addLog(current.name + " modified " + name);
        System.out.println("File modified successfully!");
    }

    static void deleteFile() {
        System.out.print("Enter file name: ");
        String name = sc.nextLine();

        int index = findFile(name);

        if (index == -1) {
            System.out.println("File not found!");
            return;
        }

        SharedFile f = files[index];

        if (!f.owner.equals(current.name)) {
            System.out.println("Only the owner can delete this file!");
            return;
        }

        for (int i = index; i < fileCount - 1; i++) {
            files[i] = files[i + 1];
        }

        files[fileCount - 1] = null;
        fileCount--;

        addLog(current.name + " deleted " + name);
        System.out.println("File deleted successfully!");
    }

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n===== SECURE FILE SHARING SYSTEM =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Upload File");
            System.out.println("4. Share File");
            System.out.println("5. Open File");
            System.out.println("6. Activity Log");
            System.out.println("7. Logout");
            System.out.println("8. Delete File");
            System.out.println("9. Modify File");
            System.out.println("0. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    register();
                    break;

                case 2:
                    if (current == null) {
                        login();
                    } else {
                        System.out.println("Already logged in!");
                    }
                    break;

                case 3:
                    if (current != null)
                        upload();
                    else
                        System.out.println("Please login first!");
                    break;

                case 4:
                    if (current != null)
                        share();
                    else
                        System.out.println("Please login first!");
                    break;

                case 5:
                    if (current != null)
                        openFile();
                    else
                        System.out.println("Please login first!");
                    break;

                case 6:
                    showLogs();
                    break;

                case 7:
                    if (current != null) {
                        addLog(current.name + " logged out");
                        System.out.println("Logged out successfully!");
                        current = null;
                    } else {
                        System.out.println("No user is logged in!");
                    }
                    break;

                case 8:
                    if (current != null)
                        deleteFile();
                    else
                        System.out.println("Please login first!");
                    break;

                case 9:
                    if (current != null)
                        modifyFile();
                    else
                        System.out.println("Please login first!");
                    break;

                case 0:
                    System.out.println("Thank you for using the system!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 0);

        sc.close();
    }
}
