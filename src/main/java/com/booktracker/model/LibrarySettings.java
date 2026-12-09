package com.booktracker.model;

public class LibrarySettings {
    private String libraryName = "My Personal Library";
    private int defaultLoanDays = 21;

    public String getLibraryName() { return libraryName; }
    public void setLibraryName(String libraryName) { this.libraryName = libraryName; }

    public int getDefaultLoanDays() { return defaultLoanDays; }
    public void setDefaultLoanDays(int defaultLoanDays) { this.defaultLoanDays = defaultLoanDays; }
}
