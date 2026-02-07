package service;

import data.DataStore;
import model.*;
import java.util.List;

public class UserService {
    private DataStore dataStore;

    public UserService() {
        this.dataStore = DataStore.getInstance();
    }

    public User login(String email, String role) {
        User existingUser = dataStore.getUserByEmail(email);
        if (existingUser != null && existingUser.getRole().equalsIgnoreCase(role)) {
            dataStore.setCurrentUser(existingUser);
            return existingUser;
        }
        return null;
    }

    public User createAndLogin(String name, String email, String role) {
        User existingUser = dataStore.getUserByEmail(email);
        if (existingUser != null) {
            if (existingUser.getRole().equalsIgnoreCase(role)) {
                dataStore.setCurrentUser(existingUser);
                return existingUser;
            }
            return null;
        }

        User newUser;
        switch (role.toLowerCase()) {
            case "student":
                newUser = new Student(name, email);
                break;
            case "evaluator":
                newUser = new Evaluator(name, email);
                break;
            case "coordinator":
                newUser = new Coordinator(name, email);
                break;
            default:
                return null;
        }

        dataStore.addUser(newUser);
        dataStore.setCurrentUser(newUser);
        return newUser;
    }

    public void logout() {
        dataStore.logout();
    }

    public User getCurrentUser() {
        return dataStore.getCurrentUser();
    }

    public User getUserById(String id) {
        return dataStore.getUser(id);
    }

    public User getUserByEmail(String email) {
        return dataStore.getUserByEmail(email);
    }

    public List<User> getAllUsers() {
        return dataStore.getAllUsers();
    }

    public List<User> getUsersByRole(String role) {
        return dataStore.getUsersByRole(role);
    }

    public List<User> getStudents() {
        return dataStore.getUsersByRole("Student");
    }

    public List<User> getEvaluators() {
        return dataStore.getUsersByRole("Evaluator");
    }

    public List<User> getCoordinators() {
        return dataStore.getUsersByRole("Coordinator");
    }

    public void updateUser(User user) {
        dataStore.addUser(user);
    }

    public void deleteUser(String id) {
        dataStore.removeUser(id);
    }
}
