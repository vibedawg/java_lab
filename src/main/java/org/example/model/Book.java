package org.example.model;

public class Book {
    private final int id;
    private final String title;
    private final int authorId;
    private final String authorName;
    private final int year;
    private final int copies;

    public Book(int id, String title, int authorId, String authorName, int year, int copies) {
        this.id = id; this.title = title; this.authorId = authorId;
        this.authorName = authorName; this.year = year; this.copies = copies;
    }
    public int getId() { return id; }
    public String getTitle() { return title; }
    public int getAuthorId() { return authorId; }
    public String getAuthorName() { return authorName; }
    public int getYear() { return year; }
    public int getCopies() { return copies; }
}
