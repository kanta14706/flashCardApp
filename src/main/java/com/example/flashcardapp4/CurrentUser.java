package com.example.flashcardapp4;

// Adapted from: https://www.youtube.com/watch?v=MsgiJdf5njc&t=126s
// Singleton class: Only one instance exists
// Can be accessed by other scenes to get currently logged-in user's userID and name
public class CurrentUser {
    // Define variable instance of type CurrentUser
    // Creates the single instance of CurrentUser
    private static final CurrentUser instance = new CurrentUser();

    // Initialise the private variables to be stored in the singleton class
    private int userID;
    private String name;
    private boolean boolAdmin;

    // Private constructor method: Prevents class from being instantiated from outside the class,
    // as singleton classes always only has 1 instance
    private CurrentUser() {}

    // Below are public getter and setter(accesor and mutator) methods so other classes can access the variables above

    // Allow other classes to get the single instance of CurrentUser
    // CurrentUser is the return type
    public static CurrentUser getInstance() {
        return instance;
    }
    // Set the userID of the currently logged-in user
    public void setUserID(int userID) {
        this.userID = userID;
    }
    // Set name of currently logged-in user
    public void setName(String name) {
        this.name = name;
    }
    // Set boolean for whether the currently logged-in user is an admin or not
    public void setBoolAdmin(boolean boolAdmin) {
        this.boolAdmin = boolAdmin;
    }

    // Get userID of currently logged-in user
    public int getUserID() {
        return userID;
    }
    // Get name of currently logged in user
    public String getName()  {
        return name;
    }
    // Get boolean for whether the currently logged-in user is an admin or not
    public boolean getBoolAdmin() {
        return boolAdmin;
    }
}
