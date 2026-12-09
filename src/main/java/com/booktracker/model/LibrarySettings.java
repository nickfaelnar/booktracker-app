package com.booktracker.model;

public class LibrarySettings {
    private String libraryName = "My Personal Library";
    private int defaultLoanDays = 21;
    private boolean darkMode = false;
    private boolean compactView = false;

    public String getLibraryName() { return libraryName; }
    public void setLibraryName(String libraryName) { this.libraryName = libraryName; }

    public int getDefaultLoanDays() { return defaultLoanDays; }
    public void setDefaultLoanDays(int defaultLoanDays) { this.defaultLoanDays = defaultLoanDays; }

    public boolean isDarkMode() { return darkMode; }
    public void setDarkMode(boolean darkMode) { this.darkMode = darkMode; }

    public boolean isCompactView() { return compactView; }
    public void setCompactView(boolean compactView) { this.compactView = compactView; }
}
