package org.example.model;

public class Author {
    private final int id;
    private final String fullName;

    public Author(int id, String fullName) { this.id = id; this.fullName = fullName; }
    public int getId() { return id; }
    public String getFullName() { return fullName; }

    @Override public String toString() { return fullName; }   // для выпадающего списка
}