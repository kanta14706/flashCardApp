package com.example.flashcardapp4;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

import static java.lang.Math.round;

public class studentStatsController implements Initializable {
    @FXML
    private Button btnBack;

    @FXML
    private PieChart pieAccuracy;

    @FXML
    private LineChart<Number, Number> chartPerformanceHistory;

    @FXML
    private NumberAxis xPerformance;

    @FXML
    private NumberAxis yPerformance;

    @FXML
    private ChoiceBox<String> dropdownStudent;

    @FXML
    private ChoiceBox<String> dropdownTimeframe;

    @FXML
    private Text txtHardTopics;

    @FXML
    private Label lblPraise;

    @FXML
    private Label lblQuestionsAttempted;

    @FXML
    private Label lblStudyStreak;

    private int days;

    private Map<String, Integer> studentMap = new HashMap<>();

    private int currentUserID;

    // Method to load selectionTopic scene when the button Back is pressed
    @FXML
    void goBack(ActionEvent btnBackClicked) throws IOException {
        Stage stage = (Stage) btnBack.getScene().getWindow();
        FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("homeMenu.fxml"));
        Parent root = null;
        root = fxmlLoader.load();
        Scene scene = new Scene(root);
        stage.setTitle("Topic Selection Screen");
        stage.setScene(scene);
        stage.show();
    }

    private void questionsAttempted(int days, int userID) {
        LocalDate date = LocalDate.now();
        java.sql.Date sqlDate = java.sql.Date.valueOf(date);
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement("SELECT * FROM performancehistory WHERE userID = ? AND DATEDIFF(?, date) <= ?")) {
            pst.setInt(1, userID);
            pst.setDate(2, sqlDate);
            pst.setInt(3, days);
            try (ResultSet rst = pst.executeQuery()) {
                System.out.println("Query executed");
                int questionsCount = 0;
                while (rst.next()) {
                    int historyID = rst.getInt("historyID");
                    int isCorrect = rst.getInt("isCorrect");
                    Date dateis = rst.getDate("date");
                    System.out.println(historyID + ": " + isCorrect);
                    System.out.println(dateis);
                    questionsCount++;
                }
                lblQuestionsAttempted.setText(String.valueOf(questionsCount));
            }
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    // Method to populate the pie chart and line chart
    // Input parameter days, of type integer, used to determine the timeframe of the data that will be queried for the charts.
    private void populateCharts(int days, int userID) {
        XYChart.Series series = new XYChart.Series();
        // Get current date when populateCharts is called
        LocalDate date = LocalDate.now();
        // Convert date into sql.Date format, so that it can be used to query the mySQL database
        java.sql.Date sqlDate = java.sql.Date.valueOf(date);
        int batchSize = 5;
        int xAxisValue = 0;
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "")) {
            String query = "SELECT isCorrect FROM performancehistory WHERE userID = ? AND DATEDIFF(?, date) <= ?";
            try (PreparedStatement pst = con.prepareStatement(query)) {
                pst.setInt(1, currentUserID);
                pst.setDate(2, sqlDate);
                pst.setInt(3, days);
                try (ResultSet rst = pst.executeQuery()) {
                    int countBatch = 0;         // Counter for number of records processed in current batch
                    int batchCorrect = 0;       // Counter for number of correct answers in current batch
                    int totalCorrect = 0;       // Counter for total corectAnswers across all batches
                    int total = 0;
                    while (rst.next()) {
                        if (rst.getBoolean("isCorrect") == true) {
                            batchCorrect++;
                        }

                        countBatch++;
                        total++;

                        if (countBatch == batchSize) {
                            System.out.println(batchCorrect + "/" + batchSize);
                            series.getData().add(new XYChart.Data(xAxisValue, batchCorrect));
                            totalCorrect+=batchCorrect;
                            countBatch = 0;
                            batchCorrect = 0;
                            xAxisValue++;
                        }
                    }
                    System.out.println(totalCorrect + " out of " + total + " correct");
                    chartPerformanceHistory.getData().add(series);

                    ObservableList<PieChart.Data> pieAccuracyData
                            = FXCollections.observableArrayList(
                            new PieChart.Data("Correct", totalCorrect),
                            new PieChart.Data("Incorrect", total - totalCorrect)
                    );
                    pieAccuracy.getData().addAll(pieAccuracyData);
                    int finalTotalCorrect = totalCorrect;
                }
            }
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    // Method to add the timeframe options into the Choicebox (dropdown menu)
    private void populateDropdownTimeframe() {
        // Initialise new ArrayList of type String, called monthSelection
        List<String> timeSelection = new ArrayList<>();
        // Add different timeframe options as Strings into ArrayList
        timeSelection.add("1 day");
        timeSelection.add("1 week");
        timeSelection.add("1 month");
        timeSelection.add("3 months");
        timeSelection.add("6 months");
        timeSelection.add("1 year");
        // Create ObservableList of type String, from the data inside the timeSelection ArrayList
        ObservableList<String> observableTimeframe = FXCollections.observableArrayList(timeSelection);
        // Set the options in the dropdown as the Strings in the ObservableList observableTimeframe
        dropdownTimeframe.setItems(observableTimeframe);
        dropdownTimeframe.getSelectionModel().select(2);
    }

    // Method to populate the topics user struggled with, based on percentage accuracy for each topic
    // Input parameter days specifies the timeframe
    private void populateHardTopics(int days, int userID) {
        // Get current date when populateCharts is called
        LocalDate date = LocalDate.now();
        // Convert date into sql.Date format, so that it can be used to query the mySQL database
        java.sql.Date sqlDate = java.sql.Date.valueOf(date);
        // Prepare query to get
        String query = "SELECT ph.isCorrect, q.topic FROM performancehistory ph " +
                "INNER JOIN questions q ON ph.questionID = q.questionID " +
                "WHERE ph.userID = ? AND DATEDIFF(?, ph.date) <= ?";
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement(query)) {
            pst.setInt(1, currentUserID);
            pst.setDate(2, sqlDate);
            pst.setInt(3, days);

            // Execute query and store results in ResultSet named rst
            try (ResultSet rst = pst.executeQuery()) {
                // Initialise hashmap to store topic (String) and accuracy percentage (Double)
                Map<String, Double> topicAccuracyMap = new HashMap<>();
                // Initialise hashmap to store topic (String) and total number of questions attempted for that topic (Integer)
                Map<String, Integer> topicTotal = new HashMap<>();
                // Initialise hashmap to store topic (String) and number of correct answers for that topic (Integer)
                Map<String, Integer> topicCorrect = new HashMap<>();
                // Repeat while further records exist in ResultSet - Iterate through the entire ResultSet
                while (rst.next()) {
                    // get value of the column isCorrect from the ResultSet and store in boolean variable named isCorrect
                    boolean isCorrect = rst.getBoolean("isCorrect");
                    // get value of the column topic from the ResultSet and store in String variable named topic
                    String topic = rst.getString("topic");

                    // Increment the number of topics in the topicTotal hashmap
                    // If no records exist yet of the topic, it is given the default value of 0 and then incremented by 1
                    topicTotal.put(topic, topicTotal.getOrDefault(topic, 0) + 1);
                    // If isCorrect is true, increment the number of correct answers in the topicCorrect hashmap
                    // If no records exist yet of the topic, it is given the default value of 0 and then incremented by 1
                    if (isCorrect) {
                        topicCorrect.put(topic, topicCorrect.getOrDefault(topic, 0) + 1);
                    }
                }

                // Calculate accuracy for each topic and store it in the hashmap
                // For-each loop to loop through all records in hashmap
                for (String topic : topicTotal.keySet()) {
                    int total = topicTotal.get(topic);
                    int correct = topicCorrect.getOrDefault(topic, 0);
                    // Calculate accuracy as a percentage by dividing number of questions correct by number of questions
                    // attempted, multiplied by 100
                    double accuracy = (double) correct / total * 100;
                    // Add the topic and calculated accuracy percentage into the topicAccuracyMap hashmap
                    topicAccuracyMap.put(topic, accuracy);
                    System.out.println(topic + " : " + accuracy);
                }
                // Declare StringProperty to store the String to be displayed in the label lblHardTopics
                StringProperty hardTopicsProperty = new SimpleStringProperty();
                // Sort topics by accuracy in ascending order - lowest accuracy comes first
                topicAccuracyMap.entrySet()
                        .stream()
                        .sorted(Map.Entry.comparingByValue())
                        // Limits results to 5, only 5 topics with the lowest accuracy are output
                        .limit(5)
                        .forEach(entry -> {
                            // Only display topic if accuracy less than 50%
                            if (entry.getValue() <= 50) {
                                System.out.println("Topic: " + entry.getKey() + ", Accuracy: " + entry.getValue() + "%");
                                if (hardTopicsProperty.get() == null) {
                                    hardTopicsProperty.setValue(entry.getKey() + ", Accuracy: " + round(entry.getValue()) + "%");
                                } else {
                                    hardTopicsProperty.set(hardTopicsProperty.get() + "\n" + entry.getKey() + ", Accuracy: " + round(entry.getValue()) + "%");
                                }
                            }
                        });
                txtHardTopics.setText(hardTopicsProperty.getValue());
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
    }

    // Method to get current streak (number of days in a row that the user has done the quiz)
    private void questionsStreak() {
        int streak = 0;
        boolean inStreak = false;
        // Get current date and convert to java.sql.Date format
        LocalDate date = LocalDate.now();
        Date sqlDate = Date.valueOf(date);
        // Declare the String to query database
        // Obtains unique records of the current userID, ordered with the latest dates first
        String query = "SELECT DISTINCT date FROM performancehistory WHERE userID = ? ORDER BY date DESC";
        // Establish database connection to mySQL table flashcardsdb
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement(query)) {
            pst.setInt(1, currentUserID);
            // Repeat while there are further entries in the query result set
            try (ResultSet historyResultSet = pst.executeQuery()) {
                while (historyResultSet.next()) {
                    // If the date of the query entry is the same as the current date(sqlDate)
                    // Decrement the sqlDate
                    // By repeating the code will continue if there are database entries of consecutive days from
                    // the current day and back
                    if (historyResultSet.getDate(1).equals(sqlDate)) {
                        // Increment the streak counter
                        streak++;
                        // Decrement the date
                        date = date.minusDays(1);
                        sqlDate = Date.valueOf(date);
                    }
                }
                if (streak < 3) {
                    lblPraise.setText("Try more questions!");
                }
                else {
                    lblPraise.setText("Well done! Keep it up!");
                }
                lblPraise.setVisible(true);
                lblStudyStreak.setText(String.valueOf(streak));
            }
        }
        // Display error dialog when encountering issue with database connection
        catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    // Update days variable every time the user interacts with the dropdown
    private void getTimeframe() {
        String timeframe = dropdownTimeframe.getValue();
        switch (timeframe) {
            case "1 day":
                days = 1;
                break;
            case "1 week":
                days = 7;
                break;
            case "1 month":
                days = 30;
                break;
            case "3 months":
                days = 91;
                break;
            case "6 months":
                days = 183;
                break;
            case "1 year":
                days = 365;
                break;
        }
        // Clear the pie chart and line chart data, so that data with the new timeframe can be added
        pieAccuracy.getData().clear();
        chartPerformanceHistory.getData().clear();
        // repopulate all the charts and display with data within the new timeframe
        questionsAttempted(days, currentUserID);
        populateCharts(days, currentUserID);
        populateHardTopics(days, currentUserID);
        questionsStreak();
    }
    // Method to add the student options into the ChoiceBox (dropdown menu)
    private void populateDropdownStudent() {
        // Query for all users that is not an admin, - this essentially retrieves all students
        String query = "SElECT realName, userID FROM login_info WHERE isAdmin = ? ";
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
            PreparedStatement pst = con.prepareStatement(query)) {
            pst.setBoolean(1, false);
            try (ResultSet rst = pst.executeQuery()) {
                while (rst.next()) {
                    // Store realName and userID in the studentMap hashmap
                    studentMap.put(rst.getString(1), rst.getInt(2));
                }
                // Convert the hashmap keys (realName) into an observable array list
                // The ChoiceBox requires an ObservableList as its input parameter so this conversion from hashmap
                // to observable array list is done
                ObservableList<String> observableStudent = FXCollections.observableArrayList(studentMap.keySet());
                // Set the options in the dropdown as the Strings in the ObservableList observableStudent
                dropdownStudent.setItems(observableStudent);
                // By default, select the student at the top of the list
                dropdownStudent.getSelectionModel().select(0);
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
    }

    // Method to get the currently selected student from dropdownStudent
    private void getStudent() {
        String student = dropdownStudent.getValue();
        studentMap.get(student);
        currentUserID = studentMap.get(student);
        // Clear the charts so that it can be updated with a different user's performance metrics
        pieAccuracy.getData().clear();
        chartPerformanceHistory.getData().clear();
        // Repopulate all the questions attempted, charts, hard topics and question streaks with the new
        // student selected
        questionsAttempted(days, currentUserID);
        populateCharts(days, currentUserID);
        populateHardTopics(days, currentUserID);
        questionsStreak();
    }

    // When the dropdownStudent is clicked, execute getStudent() to get which student has been selected and to
    // update all the charts and other performance metrics accordingly
    private void dropdownStudentAction (ActionEvent dropdownStudentClicked) {
        getStudent();
    }
    // When dropdownTimeframe is clicked, execute getTimeframe()
    private void dropdownTimeframeAction (ActionEvent dropdownTimeframeClicked) {
        getTimeframe();
    }

    // Initialize method - executed when the studentStatsMenu is first loaded
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Populate the dropdowns
        populateDropdownTimeframe();
        populateDropdownStudent();
        // Link the clicking of the dropdown (ChoiceBox) to the dropdownTimeframeAction and dropdownStudentAction
        // methods defined above
        dropdownTimeframe.setOnAction(this::dropdownTimeframeAction);
        dropdownStudent.setOnAction(this::dropdownStudentAction);
        // Get the timeframe when scene is first loaded
        getTimeframe();
        // Get the default student this JavaFX scene loads with
        getStudent();
        chartPerformanceHistory.setTitle("Performance History");
        // Prevents y-axis from auto-adjusting, since the maximum possible score in a session is always 5
        yPerformance.setAutoRanging(false);
        // Ensures the pie chart starts at 90 degrees - which is vertical with the JavaFX PieChart
        pieAccuracy.setStartAngle(90);
        // Provide a title to the accuracy pie chart
        pieAccuracy.setTitle("Accuracy");
        // Hide the legend from the pie chart
        pieAccuracy.setLegendVisible(false);
    }
}
