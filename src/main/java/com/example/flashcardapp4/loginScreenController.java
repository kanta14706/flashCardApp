package com.example.flashcardapp4;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class loginScreenController implements Initializable {
    // JavaFX GUI Elements
    @FXML
    private Button btnLogin;

    @FXML
    private Label labelWrongLogin;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private TextField txtUsername;

    // Method executed when the Login button is clicked
    // Checks the information entered in the text field to determine whether the user can be taken to the home/main menu
    @FXML
    void Login(ActionEvent btnLoginClicked) {
        // Retrieve the text entered into the username text field
        String username = txtUsername.getText();
        // Retrieve the text entered into the password text field
        String password = txtPassword.getText();
        // Input validation: check if either the username or password text field is empty
        // .trim() removes lead and trailing whitespace, meaning even if the user enters all whitespace,
        // it will be detected as essentially being empty
        if (username.trim().isEmpty() || password.trim().isEmpty()) {
            // Make the previously hidden label visible
            labelWrongLogin.setVisible(true);
            // Display error message in the label so that the user knows the issue with their input
            labelWrongLogin.setText("Make sure username and password fields are filled in");
        }
        // Input validation: provide message if input text goes over the 50 characters limit
        // since the username and password have sizes of 50 in the MySQL database for this application
        else if (username.length() > 50 || password.length() > 50) {
            // Make the previously hidden label visible
            labelWrongLogin.setVisible(true);
            // Display error message in the label so that the user knows the issue with their input
            labelWrongLogin.setText("Username and password must not exceed 50 characters");
        }
        else {
            // Query for row in login_info table where the username and password match the inputted username and password
            try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
                 PreparedStatement pst = con.prepareStatement("SELECT * FROM login_info WHERE username = ? AND password = ? ")) {
                pst.setString(1, username);
                pst.setString(2, password);
                try (ResultSet rs = pst.executeQuery()) {
                    // Check if result set has any data: if it does, the username and password combination exists
                    // since non-unique usernames and passwords give an error in the accountEditMenu,
                    // the query with the username and password combination would not return multiple possible users
                    if (rs.next()) {
                        // Instantiate CurrentUser singleton class and set the userID, name and isAdmin to the
                        // corresponding data queried using the inputted username and password
                        CurrentUser currentUser = CurrentUser.getInstance();
                        currentUser.setUserID(rs.getInt("userID"));
                        currentUser.setName(rs.getString("realName"));
                        currentUser.setBoolAdmin(rs.getBoolean("isAdmin"));

                        // Change scene to the home/main menu
                        // Load and show the homeMenu scene
                        System.out.println("Send to topic selection menu");
                        Stage stage = (Stage) btnLogin.getScene().getWindow();
                        FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("homeMenu.fxml"));
                        Parent root = fxmlLoader.load();
                        Scene scene = new Scene(root);
                        stage.setTitle("Topic Selection Screen");
                        stage.setScene(scene);
                        stage.show();
                    } else {
                        // If the query with the entered username and password combination is not found
                        // Make the previously hidden label visible
                        labelWrongLogin.setVisible(true);
                        // Display on the label that the user got their username or password incorrect
                        labelWrongLogin.setText("Incorrect username or password. Please try again");
                    }
                }
            } catch (SQLException e) {
                // Display error dialog in case of issue with database connection (SQLException)
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Database connection error");
                alert.setContentText("Error with database connection. Please try again");
                alert.setHeaderText(null);
                alert.showAndWait();
                e.printStackTrace();
            } catch (IOException e) {e.printStackTrace();}
        }
    }

    // Method executed when the scene is loaded, before all other methods
    // This means that when use would not see the process of the incorrect password label being visible at first and
    // then disappearing. It would already have been made invisible when the user sees this scene.
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Keep label showing incorrect password message hidden when this scene is first initialised
        // It is only made visible after the user has entered incorrect login details and pressed the Login button
        labelWrongLogin.setVisible(false);
    }
}
