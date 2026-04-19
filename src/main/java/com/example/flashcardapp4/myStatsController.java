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
import javafx.scene.control.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

import static java.lang.Math.round;

public class myStatsController implements Initializable {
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

    // Method to load and show homeMenu scene when the button Back is pressed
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

    // Method to display the number of questions attempted within specified time period
    // Input parameter of days (int) specifies the time period
    private void questionsAttempted(int days) {
        LocalDate date = LocalDate.now();
        java.sql.Date sqlDate = java.sql.Date.valueOf(date);
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement("SELECT * FROM performancehistory WHERE userID = ? AND DATEDIFF(?, date) <= ?")) {
            pst.setInt(1, CurrentUser.getInstance().getUserID());
            pst.setDate(2, sqlDate);
            pst.setInt(3, days);
            try (ResultSet rst = pst.executeQuery()) {
                // Initialise a counter variable for the number of questions attempted at 0
                int questionsCount = 0;
                // Iterate through result set, incrementing question count each time to find the total questions attempted
                while (rst.next()) {
                    questionsCount++;
                }
                // Set JavaFX label to display the total question count
                lblQuestionsAttempted.setText(String.valueOf(questionsCount));
            }
        } catch (SQLException e) {
            // Display error dialog in case of issue with database connection
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    // Method to populate the pie chart and line chart
    // Input parameter days, of type integer, used to determine the timeframe of the data that will be queried for the charts.
    private void populateCharts(int days) {
        XYChart.Series series = new XYChart.Series();
        // Get current date when populateCharts is called
        LocalDate date = LocalDate.now();
        // Convert date into sql.Date format, so that it can be used to query the mySQL database
        java.sql.Date sqlDate = java.sql.Date.valueOf(date);
        // Each quiz has 5 questions, so the batchsize is used to group the list of questions into 'batches' of 5
        // so that questions attempted in the same session are counted together
        int batchSize = 5;
        int xAxisValue = 0;
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "")) {
            // Query for data of the isCorrect column from the performancehistory database table,
            // with the condition that userID matches the currently logged-in user and that the database entry is within
            // the selected timeframe
            // DATEDIFF() calculates the difference between the current date and the date of the database entry
            // If that difference is <= timeframe, then it returned in the query
            // Entries before the limit of the timeframe are not returned in the query
            String query = "SELECT isCorrect FROM performancehistory WHERE userID = ? AND DATEDIFF(?, date) <= ?";
            try (PreparedStatement pst = con.prepareStatement(query)) {
                pst.setInt(1, CurrentUser.getInstance().getUserID());
                pst.setDate(2, sqlDate);
                pst.setInt(3, days);
                try (ResultSet rst = pst.executeQuery()) {
                    // Counter for number of records processed in current batch
                    int countBatch = 0;
                    // Counter for number of correct answers in current batch
                    int batchCorrect = 0;
                    // Counter for total correct Answers across all batches
                    int totalCorrect = 0;
                    // Counter for all questions attempted in the timeframe
                    int total = 0;
                    while (rst.next()) {
                        // Increment the batchCorrect counter if the database entry has isCorrect as true
                        if (rst.getBoolean("isCorrect") == true) {
                            batchCorrect++;
                        }
                        // Increment the number of records processed in current batch
                        countBatch++;
                        // Increment total questions attempted
                        total++;
                        // When the record being processed meets the batch size, it is the final entry of the batch
                        if (countBatch == batchSize) {
                            // Add new data to the series with the number of questions correct out of 5
                            series.getData().add(new XYChart.Data(xAxisValue, batchCorrect));
                            totalCorrect+=batchCorrect;
                            // Reset coutBatch and batchCorrect
                            countBatch = 0;
                            batchCorrect = 0;
                            // Increment x-axis value so that the next entry will be one unit to the right on the graph
                            xAxisValue++;
                        }
                    }
                    // Add the data from series to plot the actual performance history chart
                    chartPerformanceHistory.getData().add(series);
                    // Plot a pie-chart using the total and totalCorrect variable values
                    ObservableList<PieChart.Data> pieAccuracyData
                            = FXCollections.observableArrayList(
                                    new PieChart.Data("Correct", totalCorrect),
                                    new PieChart.Data("Incorrect", total - totalCorrect)
                    );
                    pieAccuracy.getData().addAll(pieAccuracyData);
                }
            }
        } catch (SQLException e) {
            // Display error dialog for database connection issues
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
            throw new RuntimeException(e);
        }
    }

    // Method to add the timeframe options into the ChoiceBox (dropdown menu)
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
    private void populateHardTopics(int days) {
        // Get current date when populateCharts is called
        LocalDate date = LocalDate.now();
        // Convert date into sql.Date format, so that it can be used to query the mySQL database
        java.sql.Date sqlDate = java.sql.Date.valueOf(date);
        // Prepare query to get isCorrect and topic values from performancehistory and questions tables
        // of a specific user, within a specified timeframe
        String query = "SELECT ph.isCorrect, q.topic FROM performancehistory ph " +
                        "INNER JOIN questions q ON ph.questionID = q.questionID " +
                        "WHERE ph.userID = ? AND DATEDIFF(?, ph.date) <= ?";
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
            PreparedStatement pst = con.prepareStatement(query)) {
            // Provide the values for the parameters of the query
            pst.setInt(1, CurrentUser.getInstance().getUserID());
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
        // Display an error dialog if there is an issue with database connection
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
        // Establish database connection to mySQL flashcardsdb database
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
            PreparedStatement pst = con.prepareStatement(query)) {
            pst.setInt(1, CurrentUser.getInstance().getUserID());
            try (ResultSet historyResultSet = pst.executeQuery()) {
                // Repeat while there are further entries in the query result set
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
            case "1 day" -> days = 1;
            case "1 week" -> days = 7;
            case "1 month" -> days = 30;
            case "3 months" -> days = 91;
            case "6 months" -> days = 183;
            case "1 year" -> days = 365;
        }
        // Clear the pie chart and line chart data, so that data with the new timeframe can be added
        pieAccuracy.getData().clear();
        chartPerformanceHistory.getData().clear();
        // repopulate all the charts and display with data within the new timeframe
        questionsAttempted(days);
        populateCharts(days);
        populateHardTopics(days);
        questionsStreak();
    }

    // Method when user clicks on the dropdown menu to change their timeframe
    private void dropdownTimeframeAction(ActionEvent dropdownTimeframeClicked) {
        getTimeframe();
    }

    // Initialize method - when the myStatsMenu is first shown
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        populateDropdownTimeframe();
        // links the dropdownTimeframeAction method to the dropdownTimeframe getting clicked
        dropdownTimeframe.setOnAction(this::dropdownTimeframeAction);
        // Get the timeframe when scene is first loaded
        getTimeframe();
        // Provide a title to the performance history line chart
        chartPerformanceHistory.setTitle("Performance History");
        // Prevents y-axis from auto-adjusting, since the maximum possible score in a session is always 5
        yPerformance.setAutoRanging(false);
        // Ensures the pie chart starts at 90 degrees - which is vertical with the JavaFX PieChart
        pieAccuracy.setStartAngle(90);
        // Provide a title to the accuracy pie chart
        pieAccuracy.setTitle("Accuracy");
        // Hide the legend from the pie chart
        pieAccuracy.setLegendVisible(false);
        // Get the question streak so that it can be displayed on the GUI
        questionsStreak();
    }
}
