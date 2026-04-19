package com.example.flashcardapp4;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.util.Optional;
import java.util.ResourceBundle;

public class quizScreenController implements Initializable {
    @FXML
    private BorderPane borderPane;

    @FXML
    private Button btnBack;

    @FXML
    private Button btnFinish;

    @FXML
    private Label resultsLabel;

    @FXML
    private ToggleButton toggleReview1;

    @FXML
    private ToggleButton toggleReview2;

    @FXML
    private ToggleButton toggleReview3;

    @FXML
    private ToggleButton toggleReview4;

    @FXML
    private ToggleButton toggleReview5;

    @FXML
    private TextField txtAnswer1;

    @FXML
    private TextField txtAnswer2;

    @FXML
    private TextField txtAnswer3;

    @FXML
    private TextField txtAnswer4;

    @FXML
    private TextField txtAnswer5;

    @FXML
    private Text txtQuestion1;

    @FXML
    private Text txtQuestion2;

    @FXML
    private Text txtQuestion3;

    @FXML
    private Text txtQuestion4;

    @FXML
    private Text txtQuestion5;

    @FXML
    private Text txtRevealAnswer1;

    @FXML
    private Text txtRevealAnswer2;

    @FXML
    private Text txtRevealAnswer3;

    @FXML
    private Text txtRevealAnswer4;

    @FXML
    private Text txtRevealAnswer5;

    @FXML
    private VBox vBox1;

    @FXML
    private VBox vBox2;

    @FXML
    private VBox vBox3;

    @FXML
    private VBox vBox4;

    @FXML
    private VBox vBox5;

    private int[] questionIds = new int[5];
    private String[] questions = new String[5];
    private String[] answers = new String[5];
    private boolean[] correctQuestions = new boolean[5];
    private boolean[] reviewQuestions = new boolean[5];

    private ToggleButton[] toggleButtons = {toggleReview1, toggleReview2, toggleReview3, toggleReview4, toggleReview5};

    // Counter for number of questions correct out of 5, initialised at 0
    private int correctCount = 0;

    private boolean quizFinished = false;



    // Strings for styles of buttons and textfields to be reused
    private String incorrectAnswerStyle = "-fx-background-color: white; -fx-border-color: red; -fx-border-width: 2; -fx-text-fill: red";
    private String correctAnswerStyle = "-fx-background-color: white; -fx-border-color: green; -fx-border-width: 2; -fx-text-fill: green";
    private String unselectedToggleStyle = "-fx-background-color: gainsboro; -fx-text-fill: #0000007f";
    private String selectedToggleStyle = "-fx-background-color: royalblue; -fx-text-fill: white";

    // Method to compare inputted answer to actual answer and change the style of the textfield depending on if the user
    // got the question right or not
    private void compareAnswer(String userAnswer, TextField txtAnswer, Text txtRevealAnswer, int index) {
        if (userAnswer.equalsIgnoreCase(answers[index])) {
            txtAnswer.setStyle(correctAnswerStyle);
            // Increment correctCount
            correctCount++;
            correctQuestions[index] = true;
        } else {
            txtAnswer.setStyle(incorrectAnswerStyle);
            // Displays the actual correct answer in green below the user's answer
            txtRevealAnswer.setVisible(true);
            txtRevealAnswer.setStyle("-fx-fill: green");
            txtRevealAnswer.setText("   " + answers[index]);
            correctQuestions[index] = false;
        }
    }

    // Query 5 questions from selected topic and apply them to the text fields of the quiz screen
    public void setTopic(String topic) {
        String query;
        //Set up connection to the mySQL database
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "")) {
            switch (topic) {
                // Declare the prepared statement to query for and get 5 questionIDs from
                // the questionsreview table, only searching from records where the userID matches the
                // currently logged-in user.
                case "Set to Review" -> {
                    try (PreparedStatement pst = con.prepareStatement("SELECT questionID FROM questionsreview WHERE userID = ? ORDER BY RAND() LIMIT 5")) {
                        // Set value of userID in the prepared statement to the currently logged-in user's userID
                        pst.setInt(1, CurrentUser.getInstance().getUserID());
                        // Execute query
                        try (ResultSet rst = pst.executeQuery()) {
                            int rowIndex = 0;
                            // Iterate while result set has another record
                            while (rst.next()) {
                                // set the value of the ids array at rowIndex to be the queried questionID
                                questionIds[rowIndex] = rst.getInt(1);
                                rowIndex++;
                            }
                            // Declare prepared statement to query for the corresponding question data to the
                            // questionID gotten from questionsreview table, now from the questions table.
                            query = "SELECT * FROM questions WHERE questionID in (?,?,?,?,?) ORDER BY RAND() LIMIT 5";
                        }
                    }
                }
                // Declare prepared statement to query for and get any 5 question data from the questions table
                case "All topics" -> query = "SELECT * FROM questions ORDER BY RAND() LIMIT 5";
                // If above cases are not met (the user has selected neither 'Set to Review' or 'All topics', instead
                // specified a particular topic in the dropdown in the main screen), execute the following
                // Declare prepared statement to query for 5 questions from the questions table, but with the questions
                // matching the chosen topic by the user
                default -> query = "SELECT * FROM questions WHERE topic = ? ORDER BY RAND() LIMIT 5";
            }

            try (PreparedStatement pst = con.prepareStatement(query)) {
                if (!topic.equals("All topics") && !topic.equals("Set to Review")) {
                    pst.setString(1, topic);
                }
                else if (topic.equals("Set to Review")) {
                    for (int i = 0; i < 5; i++) {
                        pst.setInt(i+1, questionIds[i]);
                    }
                }

                int id;
                String question;
                String answer;
                try (ResultSet resultSet = pst.executeQuery()) {
                    int rowIndex = 0;
                    while (resultSet.next()) {
                        id = resultSet.getInt("questionID");
                        question = resultSet.getString("question");
                        answer = resultSet.getString("answer");
                        questionIds[rowIndex] = id;
                        questions[rowIndex] = question;
                        answers[rowIndex] = answer;
                        // Query from questions marked for review by the particular user, to see if the
                        // randomly chosen questions are marked for review or not
                        // This is used to set the toggle buttons to reflect whether the question has previously been
                        // marked for review or not
                        try (PreparedStatement pst2 = con.prepareStatement("SELECT * FROM questionsreview WHERE userID = ? AND questionID = ?")) {
                            pst2.setInt(1, CurrentUser.getInstance().getUserID());
                            pst2.setInt(2, id);
                            try (ResultSet resultSet2 = pst2.executeQuery()) {
                                // Set the toggle button to selected if the particular question is found in the
                                // questions review database
                                if (resultSet2.next()) {
                                    switch (rowIndex) {
                                        case 0 -> {
                                            toggleReview1.setSelected(true);
                                            toggleState(toggleReview1);
                                        }
                                        case 1 -> {
                                            toggleReview2.setSelected(true);
                                            toggleState(toggleReview2);
                                        }
                                        case 2 -> {
                                            toggleReview3.setSelected(true);
                                            toggleState(toggleReview3);
                                        }
                                        case 3 -> {
                                            toggleReview4.setSelected(true);
                                            toggleState(toggleReview4);
                                        }
                                        case 4 -> {
                                            toggleReview5.setSelected(true);
                                            toggleState(toggleReview5);
                                        }
                                    }
                                }
                            }
                            // Display error dialog in case of an issue with the database connection
                            catch (SQLException e) {
                                Alert alert = new Alert(Alert.AlertType.ERROR);
                                alert.setTitle("Database connection error");
                                alert.setContentText("Error with database connection. Please try again");
                                alert.setHeaderText(null);
                                alert.showAndWait();
                            }
                        }
                        // Increment the row index so that the algorithm now checks for the next question out of 5
                        rowIndex++;
                    }
                }
            }
        }
        // Display error dialog in case of issue with database connection
        catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
        // Set the text in the text field as the obtained questions from the query
        txtQuestion1.setText(questions[0]);
        txtQuestion2.setText(questions[1]);
        txtQuestion3.setText(questions[2]);
        txtQuestion4.setText(questions[3]);
        txtQuestion5.setText(questions[4]);
    }

    // Executed when finish quiz button at the bottom of the quiz screen is pressed
    // Has 2 different features: one to go from the quiz screen to results, one to save the results and go back to
    // main menu.
    @FXML
    void finishQuiz(ActionEvent btnFinishClicked) throws IOException {
        // Executed when quiz finished is pressed for the first time: for answer checking
        if (!quizFinished) {
            // Setting quizFinished to true means that the next time the Finish Quiz button is clicked,
            // it will execute the other function to save results and return to main menu
            quizFinished = true;
            // Changes the text on the Finish button so that the user knows clicking it again would have a different
            // function
            btnFinish.setText("Save result and exit");
            // Make all text fields uneditable so user cannot make further changes to their answers
            txtAnswer1.setEditable(false);
            txtAnswer2.setEditable(false);
            txtAnswer3.setEditable(false);
            txtAnswer4.setEditable(false);
            txtAnswer5.setEditable(false);

            // Get the string entered into each of the text fields
            // trim() removes leading and trailing spaces
            String userAnswer1 = txtAnswer1.getText().trim();
            String userAnswer2 = txtAnswer2.getText().trim();
            String userAnswer3 = txtAnswer3.getText().trim();
            String userAnswer4 = txtAnswer4.getText().trim();
            String userAnswer5 = txtAnswer5.getText().trim();

            // Compare each inputted answer with actual answer
            compareAnswer(userAnswer1, txtAnswer1, txtRevealAnswer1, 0);
            compareAnswer(userAnswer2, txtAnswer2, txtRevealAnswer2, 1);
            compareAnswer(userAnswer3, txtAnswer3, txtRevealAnswer3, 2);
            compareAnswer(userAnswer4, txtAnswer4, txtRevealAnswer4, 3);
            compareAnswer(userAnswer5, txtAnswer5, txtRevealAnswer5, 4);

            // Display how many questions user got correct out of 5
            String correct = Integer.toString(correctCount);
            resultsLabel.setText(correct + "/5 Correct");
        }
        // Executed when the Save result and exit button is pressed, which only appears after Finish button is pressed
        // Will update database with the user's results and store questions marked for Review
        else {
            // Check whether the review toggle is selected for each question and store this result in an array
            reviewQuestions[0] = toggleReview1.isSelected();
            reviewQuestions[1] = toggleReview2.isSelected();
            reviewQuestions[2] = toggleReview3.isSelected();
            reviewQuestions[3] = toggleReview4.isSelected();
            reviewQuestions[4] = toggleReview5.isSelected();
            // Get current date
            LocalDate date = LocalDate.now();
            // Convert the current date to SQL date format, so it can be used in the following database insertion
            java.sql.Date sqlDate = java.sql.Date.valueOf(date);

            CurrentUser currentUser = CurrentUser.getInstance();
            // Repeat for all 5 questions attempted.
            for (int i = 0; i < 5; i++) {
                try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "")) {
                    // Inserting the user's results for each question in the performancehistory table
                    try (PreparedStatement pst = con.prepareStatement("INSERT INTO performancehistory (questionID, userID, isCorrect, date) VALUES (?, ?, ?, ?)")) {
                        pst.setInt(1, questionIds[i]);
                        pst.setInt(2, currentUser.getUserID());
                        pst.setBoolean(3, correctQuestions[i]);
                        pst.setDate(4, sqlDate);
                        pst.executeUpdate();
                    }
                    // If the Review toggle button is set to true on the (i+1)th question
                    if (reviewQuestions[i] == true) {
                        // Query for existing record in questionsreview database with the matching questionID, and same userID
                        try (PreparedStatement pst = con.prepareStatement("SELECT * FROM questionsreview WHERE questionID = ? AND userID = ? ")) {
                            pst.setInt(1, questionIds[i]);
                            pst.setInt(2, currentUser.getUserID());
                            try (ResultSet rst = pst.executeQuery()) {
                                // If record does not already exist in database, insert new record
                                if (!rst.next()) {
                                    try (PreparedStatement pst2 = con.prepareStatement("INSERT INTO questionsreview (questionID, userID) VALUES (?,?)")) {
                                        pst2.setInt(1, questionIds[i]);
                                        pst2.setInt(2, currentUser.getUserID());
                                        pst2.executeUpdate();
                                    }
                                }
                            }
                        }
                    }
                    else {
                        try (PreparedStatement pst = con.prepareStatement("SELECT * FROM questionsreview WHERE questionID = ? AND userID = ? ")) {
                            pst.setInt(1, questionIds[i]);
                            pst.setInt(2, currentUser.getUserID());
                            try (ResultSet rst = pst.executeQuery()) {
                                // If record already exists in database, delete record
                                if (rst.next()) {
                                    int reviewID = rst.getInt(1);
                                    try (PreparedStatement pst2 = con.prepareStatement("DELETE FROM questionsreview where reviewID = ?")) {
                                        pst2.setInt(1, reviewID);
                                        pst2.executeUpdate();
                                    }
                                }
                            }
                        }
                    }
                }
                // Display error dialog in case of an issue with database connection
                catch (SQLException e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Database connection error");
                    alert.setContentText("Error with database connection. Please try again");
                    alert.setHeaderText(null);
                    alert.showAndWait();
                }
            }

            // Load and display the main/home menu
            Stage stage = (Stage) btnBack.getScene().getWindow();;
            FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("homeMenu.fxml"));
            Parent root = null;
            try {
                root = fxmlLoader.load();
                Scene scene = new Scene(root);
                stage.setTitle("Topic Selection Screen");
                stage.setScene(scene);
                stage.show();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        }
    }
    //Reusable method for changing toggle button appearance on click
    private void toggleState(ToggleButton toggle) {
        if (toggle.isSelected()) {
            toggle.setStyle(selectedToggleStyle);
            toggle.setFont(Font.font("System", FontWeight.BOLD, 12));
        }
        else {
            toggle.setStyle(unselectedToggleStyle);
            toggle.setFont(Font.font("System", FontWeight.NORMAL, 12));
        }
    }
    // Methods executed when review toggle buttons are clicked.
    // Each method corresponds to one of the 5 review toggle buttons
    // Will execute the toggleState method and passing in the particular toggle button that was clicked
    @FXML
    void Review1(ActionEvent toggleReview1Clicked) { toggleState(toggleReview1); }

    @FXML
    void Review2(ActionEvent toggleReview2Clicked) { toggleState(toggleReview2); }

    @FXML
    void Review3(ActionEvent toggleReview3Clicked) { toggleState(toggleReview3); }

    @FXML
    void Review4(ActionEvent toggleReview4Clicked) { toggleState(toggleReview4); }

    @FXML
    void Review5(ActionEvent toggleReview5Clicked) { toggleState(toggleReview5); }

    // Method to go back to main screen, executed when 'Back' button is pressed
    @FXML
    void goBack(ActionEvent btnBackClicked) {
        System.out.println("Back");
        // Display a pop-up alert: Asks user for confirmation on exiting the quiz menu
        // Prevents accidentally exiting a quiz because of a single mis-click
        Alert alertReplace = new Alert(Alert.AlertType.CONFIRMATION);
        alertReplace.setTitle("Exiting quiz confirmation");
        alertReplace.setContentText("Are you sure you want to exit the quiz? Your progress will not be saved");

        Optional<ButtonType> result2 = alertReplace.showAndWait();
        // Execute if user pressed OK on the confirmation alert
        // Will take user back to the home menu
        if (result2.get() == ButtonType.OK) {
            System.out.println("OK");
            Stage stage = (Stage) btnBack.getScene().getWindow();;
            FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("homeMenu.fxml"));
            Parent root = null;
            try {
                root = fxmlLoader.load();
                Scene scene = new Scene(root);
                stage.setTitle("Topic Selection Screen");
                stage.setScene(scene);
                stage.show();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        // Execute if user has chosen cancel on the pop-up alert
        // They will just remain in the quiz screen
        else {
            System.out.println("Go back cancelled");
        }
    }

    // Method ran when this scene is initialised
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Bind the visibility of the text that shows correct answer to whether the parent manages that text node
        // Prevents the text from taking up space in the layout when set to invisible
        // So correct answers are not visible when first entering the quiz screen.
        // Only appears once user clicks finish to have answers corrected (See finishQuiz() method above)
        txtRevealAnswer1.managedProperty().bind(txtRevealAnswer1.visibleProperty());
        txtRevealAnswer2.managedProperty().bind(txtRevealAnswer2.visibleProperty());
        txtRevealAnswer3.managedProperty().bind(txtRevealAnswer3.visibleProperty());
        txtRevealAnswer4.managedProperty().bind(txtRevealAnswer4.visibleProperty());
        txtRevealAnswer5.managedProperty().bind(txtRevealAnswer5.visibleProperty());


        Platform.runLater(() -> {
            // Initialize the wrapping width to the preferred width
            // This means long questions don't continue off-screen, they would wrap around to the next line
            txtQuestion1.setWrappingWidth(txtAnswer1.getPrefWidth());
            txtQuestion2.setWrappingWidth(txtAnswer2.getPrefWidth());
            txtQuestion3.setWrappingWidth(txtAnswer3.getPrefWidth());
            txtQuestion4.setWrappingWidth(txtAnswer4.getPrefWidth());
            txtQuestion5.setWrappingWidth(txtAnswer5.getPrefWidth());
            txtRevealAnswer1.setWrappingWidth(txtAnswer1.getPrefWidth());
            txtRevealAnswer2.setWrappingWidth(txtAnswer1.getPrefWidth());
            txtRevealAnswer3.setWrappingWidth(txtAnswer1.getPrefWidth());
            txtRevealAnswer4.setWrappingWidth(txtAnswer1.getPrefWidth());
            txtRevealAnswer5.setWrappingWidth(txtAnswer1.getPrefWidth());
        });
    }
}

