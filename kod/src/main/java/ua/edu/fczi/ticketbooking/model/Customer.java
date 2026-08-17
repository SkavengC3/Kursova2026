package ua.edu.fczi.ticketbooking.model;

import java.io.Serializable;
import java.util.Objects;

/** Користувач системи бронювання. */
public final class Customer implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String fullName;
    private final String email;

    public Customer(String id, String fullName, String email) {
        this.id = Objects.requireNonNull(id, "id");
        this.fullName = Objects.requireNonNull(fullName, "fullName");
        this.email = Objects.requireNonNull(email, "email");
    }

    public String id() {
        return id;
    }

    public String fullName() {
        return fullName;
    }

    public String email() {
        return email;
    }

    @Override
    public String toString() {
        return fullName + " <" + email + ">";
    }
}
