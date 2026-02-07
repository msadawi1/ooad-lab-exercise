package model;

public class Coordinator extends User {

    public Coordinator(String name, String email) {
        super(name, email, "Coordinator");
    }

    public Coordinator(String id, String name, String email) {
        super(id, name, email, "Coordinator");
    }
}
