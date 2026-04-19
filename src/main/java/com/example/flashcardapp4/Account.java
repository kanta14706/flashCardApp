package com.example.flashcardapp4;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

// Account class with properties: userID, name, username, password, isAdmin
public class Account {
    private final StringProperty userID;
    private final StringProperty name;
    private final StringProperty username;
    private final StringProperty password;
    private final BooleanProperty isAdmin;

    // Constructor method
    public Account() {
        userID = new SimpleStringProperty(this, "userID");
        name = new SimpleStringProperty(this, "name");
        username = new SimpleStringProperty(this, "username");
        password = new SimpleStringProperty(this, "password");
        isAdmin = new SimpleBooleanProperty(this, "isAdmin");
    }
    //    Getter and setter methods
    public StringProperty userIDProperty() { return userID; }
    public String getUserID() { return userID.get(); }
    public void setUserID(String newUserID) { userID.set(newUserID); }
    public StringProperty nameProperty() { return name; }
    public String getName() { return name.get(); }
    public void setName(String newName) { name.set(newName); }
    public StringProperty usernameProperty() { return username; }
    public String getUsername() { return username.get(); }
    public void setUsername(String newUsername) { username.set(newUsername); }
    public StringProperty passwordProperty() { return password; }
    public String getPassword() { return password.get(); }
    public void setPassword(String newPassword) { password.set(newPassword); }

    public BooleanProperty isAdminProperty() { return isAdmin; }
    public Boolean getIsAdmin() { return isAdmin.get(); }
    public void setIsAdmin(Boolean newIsAdmin) { isAdmin.set(newIsAdmin); }
}