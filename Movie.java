package com.example.demo4;

public class Movie {
    private int id;
    private String title;
    private int releaseYear;
    private String language;
    private double price;
    private boolean isAvailable;

    public Movie(int id, String title, int releaseYear, String language, double price, boolean isAvailable) {
        this.id = id;
        this.title = title;
        this.releaseYear = releaseYear;
        this.language = language;
        this.price = price;
        this.isAvailable = isAvailable;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    // For TableView compatibility
    public String getIsAvailable() { return isAvailable ? "Yes" : "No"; }

    @Override
    public String toString() {
        return String.format("Movie[id=%d, title=%s, year=%d, lang=%s, price=%.2f, available=%s]",
                id, title, releaseYear, language, price, isAvailable ? "Y" : "N");
    }
}