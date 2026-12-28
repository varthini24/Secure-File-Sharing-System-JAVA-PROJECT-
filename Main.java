import java.util.*;

class User {
    private final String name;
    private final int passwordHash;
    private int failed = 0;

    User(String name, String password) {
        this.name = name;
        this.passwordHash = password.hashCode();
    }

    boolean login(String password) {
        if (isLocked()) return false;
        if (password.hashCode() == passwordHash) {
            failed = 0;
            return true;
        }
        failed++;
        return false;
    }

    boolean isLocked() { return failed >= 3; }
    String getName() { return name; }
}

class Cipher {
    private static final String KEY = "secretkey";

    static String encrypt(String text) { return shift(text, 1); }
    static String decrypt(String text) { return shift(text, -1); }

    private static String shift(String text, int direction) {
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            if (chars[i] < 32 || chars[i] > 126) continue;
            int k = KEY.charAt(i % KEY.length()) % 95;
            chars[i] = (char) (32 + (chars[i] - 32 + direction * k + 95) % 95);
        }
        return new String(chars);
    }
}

class SharedFile {
    private final String owner;
    private String data;
    private final Set<String> allowed = new HashSet<>();

    SharedFile(String owner, String content) {
        this.owner = owner;
        this.data = Cipher.encrypt(content);
        allowed.add(owner);
    }

    boolean isOwner(String user) { return owner.equals(user); }
    void share(String user) { allowed.add(user); }
    void update(String content) { data = Cipher.encrypt(content); }
    String open(String user) {
        return allowed.contains(user) ? Cipher.decrypt(data) : null;
    }
}

class FileSystem {
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, SharedFile> files = new HashMap<>();
    private final List<String> log = new ArrayList<>();
    private final Scanner in = new Scanner(System.in);
    private User current;

    private String ask(String question) {
        System.out.print(question + ": ");
        return in.nextLine().trim();
    }

    private void record(String message) {
        log.add(message);
        System.out.println(message);
    }

    void start() {
        while (true) {
            System.out.println("\n========== MENU ==========");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Upload");
            System.out.println("4. Share");
            System.out.println("5. Open");
            System.out.println("6. Log");
            System.out.println("7. Logout");
            System.out.println("8. Delete");
            System.out.println("9. Modify");
            System.out.println("0. Exit");
            System.out.println("==========================");
            String choice = ask("Choice");
            if (choice.equals("0")) return;
            if (choice.equals("1")) register();
            else if (choice.equals("2")) login();
            else if (current == null) System.out.println("Please login first");
            else if (choice.equals("3")) upload();
            else if (choice.equals("4")) share();
            else if (choice.equals("5")) open();
            else if (choice.equals("6")) log.forEach(System.out::println);
            else if (choice.equals("7")) current = null;
            else if (choice.equals("8")) delete();
            else if (choice.equals("9")) modify();
        }
    }

    private void register() {
        int count;
        try {
            count = Integer.parseInt(ask("Number of users"));
        } catch (NumberFormatException e) {
            System.out.println("Enter a valid number");
            return;
        }
        for (int i = 0; i < count; i++) registerOne();
    }

    private void registerOne() {
        String name = ask("Username");
        User user = new User(name, ask("Password"));
        if (users.putIfAbsent(name, user) == null) record(name + " registered");
        else System.out.println("Username taken");
    }

    private void login() {
        current = null;
        User user = users.get(ask("Username"));
        String password = ask("Password");
        if (user != null && user.login(password)) {
            current = user;
            record(user.getName() + " logged in");
        } else if (user != null && user.isLocked()) {
            record(user.getName() + " is locked");
        } else {
            record("Login failed");
        }
    }

    private void upload() {
        int count;
        try {
            count = Integer.parseInt(ask("Number of files"));
        } catch (NumberFormatException e) {
            System.out.println("Enter a valid number");
            return;
        }
        for (int i = 0; i < count; i++) uploadOne();
    }

    private void uploadOne() {
        String name = ask("File name");
        if (files.containsKey(name)) {
            System.out.println("File already exists");
            return;
        }
        files.put(name, new SharedFile(current.getName(), ask("Content")));
        record(current.getName() + " uploaded " + name);
    }

    private void share() {
        String name = ask("File name");
        String other = ask("Share with");
        SharedFile file = files.get(name);
        if (file != null && file.isOwner(current.getName()) && users.containsKey(other)) {
            file.share(other);
            record(name + " shared with " + other);
        } else {
            record("Share denied for " + current.getName());
        }
    }

    private void open() {
        String name = ask("File name");
        SharedFile file = files.get(name);
        String content = file == null ? null : file.open(current.getName());
        if (content == null) record("Access denied for " + current.getName());
        else {
            record(current.getName() + " opened " + name);
            System.out.println("Content: " + content);
        }
    }

    private void delete() {
        String name = ask("File name");
        SharedFile file = files.get(name);
        if (file != null && file.isOwner(current.getName())) {
            files.remove(name);
            record(current.getName() + " deleted " + name);
        } else {
            record("Delete denied for " + current.getName());
        }
    }

    private void modify() {
        String name = ask("File name");
        SharedFile file = files.get(name);
        if (file != null && file.isOwner(current.getName())) {
            file.update(ask("New content"));
            record(current.getName() + " modified " + name);
        } else {
            record("Modify denied for " + current.getName());
        }
    }
}

public class Main {
    public static void main(String[] args) {
        new FileSystem().start();
    }
}
