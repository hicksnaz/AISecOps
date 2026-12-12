package aisecops;

/**
 * Base class for everyone who can log in to the system.
 * Admin, SecurityManager, Analyst and ModelOwner all extend this class.
 */
public abstract class Person {
    private int id;
    private String name;
    private String email;
    private String username;
    private String password;

    public Person(int id, String name, String email, String username, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.username = username;
        this.password = password;
    }

    // each subclass returns its own role name
    public abstract String getRole();

    // each subclass writes its own line for the data file
    public abstract String toFileString();

    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    public void displayProfile() {
        System.out.println("ID       : " + id);
        System.out.println("Name     : " + name);
        System.out.println("Email    : " + email);
        System.out.println("Role     : " + getRole());
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getUsername() { return username; }
    protected String getPassword() { return password; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return String.format("%-5d %-20s %-12s %s", id, name, getRole(), email);
    }
}
