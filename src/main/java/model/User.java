package model;

public class User {
    private String username;
    private String password;
    private String email;
    private String phone;
    private String role;
    private String registeredDate;

    public User(String username, String password, String email, String phone, String role, String registeredDate) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.registeredDate = registeredDate;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public String getRegisteredDate() { return registeredDate; }

    public String toFileString() {
        return username + "|" + password + "|" + email + "|" + phone + "|" + role + "|" + registeredDate;
    }
}