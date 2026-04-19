package com.example.flashcardapp4;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
import java.util.ArrayList;
import java.util.List;

import java.util.Optional;
import java.util.ResourceBundle;

// Controller class for the homeMenu - provides the functionality for the menu that the user is taken to after login
// All the other menus can be accessed from the home menu - clicking on the respective button takes the user to that menu
public class homeMenuController implements Initializable {
    // JavaFX GUI Components
    @FXML
    private Button backButton;

    @FXML
    private Button btnClassStats;

    @FXML
    private Button btnEditQuestions;

    @FXML
    private Button btnEditUsers;

    @FXML
    private Button btnGenerate;

    @FXML
    private Button btnMyStats;

    @FXML
    private Label label;

    @FXML
    private ChoiceBox<String> topicDropdown;

    private List<Question> questions;

    // Method to populate dropdown menu with unique topics from the questions table in database
    private void populateTopicDropdown() {
        // Initialise new ArrayList uniqueTopics, with type String: This will store the different topics that are found
        // in the questions table in the database, in order to fill the dropdown menu to allow the user to choose the topic
        // they want to generate questions of
        List<String> uniqueTopics = new ArrayList<>();
        uniqueTopics.add("All topics");
        // Establish database connection
        try(Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
            // Declare query to select all data from the questionsreview table of the current user, with the condition
            // that 5 or more records exist
            PreparedStatement pst = con.prepareStatement(
                        "SELECT * " +
                            "FROM questionsreview " +
                            "WHERE userID = ? " +
                            "GROUP BY userID " +
                            "HAVING COUNT(*) >=5")) {
            pst.setInt(1, CurrentUser.getInstance().getUserID());
            // Add the "Set to Review" option in the dropdown, if there are at least 5 records in the
            // questionsreview table, of the current userID
            // Since the quiz is always 5 questions long, it should not allow user to generate from questions
            // set to review if there is not enough for a working quiz
            try (ResultSet rst = pst.executeQuery()) {
                // If rst.next() is true, it means there was a result meeting the criteria that 5 or more questions
                // are marked for/set to review
                if (rst.next()) {
                    uniqueTopics.add("Set to Review");
                }
            }
            // Declare the database query for topics with at least 5 records in the questions table
            try(PreparedStatement pst2 = con.prepareStatement("SELECT topic " +
                    "FROM questions " +
                    "GROUP BY topic " +
                    "HAVING COUNT(*) >=5")) {
                // Execute the query
                try (ResultSet rst2 = pst2.executeQuery()) {
                    // Repeat while the resultSet has further records
                    while (rst2.next()) {
                        // Add the value from the topic column into the uniqueTopics ArrayList
                        String topic = rst2.getString("topic");
                        uniqueTopics.add(topic);
                    }
                    // Convert ArrayList into observable list of type string
                    // As the JavaFX ChoiceBox's .setItems() method requires an ObservableList input parameter
                    ObservableList<String> observableTopics = FXCollections.observableArrayList(uniqueTopics);
                    // Set the ObservableList items as options in the topic selection dropdown
                    topicDropdown.setItems(observableTopics);
                    // By default, select the first option in the dropdown, which will be All Topics
                    topicDropdown.getSelectionModel().selectFirst();
                }
            }
        }
        // Catch error with the database connection and display error popup
        catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    // Method when the Edit Questions button is pressed - takes user to the questionEditMenu
    @FXML
    void editQuestions(ActionEvent btnEditQuestionsClicked) throws IOException {
        // Loads and shows the question edit menu scene
        Stage stage = (Stage) btnEditQuestions.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("questionEditMenu.fxml"));
        Parent root = fxmlLoader.load();
        Scene scene = new Scene(root);
        stage.setTitle("Question Edit Screen");
        stage.setScene(scene);
        stage.show();
    }

    // Method when the Generate button is pressed - takes user to the quizScreen that will show questions from
    // the topics selected in the dropdown
    @FXML
    void generateQuestions(ActionEvent btnGenerateClicked) {
        Stage stage = (Stage) btnGenerate.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("quizScreen.fxml"));
        try {
            Parent root = fxmlLoader.load();
            // access the controller class of the next scene to be shown (quiz screen)
            quizScreenController controller = fxmlLoader.getController();
            // Get currently selected topic in the dropdown menu and store in a string variable named topic
            String topic = topicDropdown.getSelectionModel().getSelectedItem();
            // Provide the quizScreenController with the chosen topic
            // This allows the quizScreenController to generate only from that topic
            controller.setTopic(topic);
            Scene scene = new Scene(root);
            stage.setTitle("Quiz Screen - " + topic);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Method when the Edit Users button is clicked - takes user to accountEditMenu
    @FXML
    void editUsers(ActionEvent btnEditClicked) throws IOException {
        // Load and show the accountEditMenu scene
        Stage stage = (Stage) btnEditUsers.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("accountEditMenu.fxml"));
        Parent root = null;
        root = fxmlLoader.load();
        Scene scene = new Scene(root);
        stage.setTitle("Users Edit Screen");
        stage.setScene(scene);
        stage.show();
    }

    // Method when Class Stats is clicked - takes user to the studentStatsMenu
    @FXML
    void viewClassStats(ActionEvent btnClassStatsClicked) throws IOException {
        // Load and show the studentStatsMenu scene
        Stage stage = (Stage) btnClassStats.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("studentStatsMenu.fxml"));
        Parent root = null;
        root = fxmlLoader.load();
        Scene scene = new Scene(root);
        stage.setTitle("Class Stats Screen");
        stage.setScene(scene);
        stage.show();
    }

    // Method when My Stats button is clicked - takes user to the myStatsMenu
    @FXML
    void viewMyStats(ActionEvent btnMyStatsClicked) throws IOException {
        // Load and show the myStatsMenu scene
        Stage stage = (Stage) btnMyStats.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("myStatsMenu.fxml"));
        Parent root = null;
        root = fxmlLoader.load();
        Scene scene = new Scene(root);
        stage.setTitle("My Stats Screen");
        stage.setScene(scene);
        stage.show();
    }

    // Method when Back button is clicked - takes user back to login screen
    @FXML
    void goBack(ActionEvent btnBackClicked) throws IOException {
        // Provide a confirmation dialog menu instead of immediately switching to the loginScreen scene
        Alert alertGoBack = new Alert(Alert.AlertType.CONFIRMATION);
        alertGoBack.setTitle("Returning to login screen");
        // As the user whether they actually meant to return to the login screen so that a mis-click will
        // have minimal impact
        alertGoBack.setContentText("Are you sure you want to go to the login screen? You will have to login again.");

        Optional<ButtonType> result = alertGoBack.showAndWait();
        // Check if the user clicks OK, i.e. confirm that they do wish to return to the login screen
        if (result.get() == ButtonType.OK) {
            // Load and show the loginScreen scene
            Stage stage = (Stage) btnEditQuestions.getScene().getWindow();
            FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("loginScreen.fxml"));
            Parent root = null;
            root = fxmlLoader.load();
            Scene scene = new Scene(root);
            stage.setTitle("Question Edit Screen");
            stage.setScene(scene);
            stage.show();
        }
    }

    // Method executed immediately when the scene is loaded before anything else
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        populateTopicDropdown();
        // Get the currently logged-in user's information
        // CurrentUser class has userId, name and boolAdmin properties
        // so that the application knows the current user's userId, name and whether to provide them
        // with admin-exclusive features
        CurrentUser currentUser = CurrentUser.getInstance();
        // Test if the currently logged-in user is not an admin
        if (currentUser.getBoolAdmin() != true) {
            // If user is not an admin, i.e. student, this will hide and disable the EditUsers, EditQuestions and ClassStats
            // buttons since those are only for admins(teachers) to use and should not be accessible to students
            btnEditUsers.setDisable(true);
            btnEditUsers.setVisible(false);
            btnEditQuestions.setDisable(true);
            btnEditQuestions.setVisible(false);
            btnClassStats.setDisable(true);
            btnClassStats.setVisible(false);
        }
        // Set the text on the screen to display their name
        label.setText("Welcome " + currentUser.getName());
    }
}
