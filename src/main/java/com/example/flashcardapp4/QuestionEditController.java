package com.example.flashcardapp4;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class QuestionEditController implements Initializable {
    // JavaFX GUI Components
    @FXML
    private Button btnAdd;

    @FXML
    private Button btnDelete;

    @FXML
    private Button btnUpdate;

    @FXML
    private Button btnUpload;

    @FXML
    private Button btnBack;

    @FXML
    private TableColumn<Question, String> columnQuestionID;
    @FXML
    private TableColumn<Question, String> columnAnswer;

    @FXML
    private TableColumn<Question, String> columnQuestion;

    @FXML
    private TableColumn<Question, String> columnTopic;

    @FXML
    private TableView<Question> questionTableView;

    @FXML
    private TextField txtAnswer;

    @FXML
    private TextField txtQuestion;

    @FXML
    private TextField txtTopic;

    // Method when Add button is clicked
    @FXML
    void Add(ActionEvent btnAddClicked) {
        // Initialise topic, question and answer variables of type String
        String topic,question,answer;
        // Get contents of each text field and store them in variables
        // Trim removes extra spaces before or after the text
        topic = txtTopic.getText().trim();
        question = txtQuestion.getText().trim();
        answer = txtAnswer.getText().trim();
        // If statements to check if any fields are left empty
        if (topic.isEmpty() || question.isEmpty()|| answer.isEmpty()) {
            //Provide an error message in case topic, question or answer fields have not been filled in
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error adding data");
            alert.setContentText("You have left the topic, question or answer field blank. Please make sure they are all filled in");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }
        // Input validation to give an error dialog if entered name, username or password values exceed 200 characters
        else if (topic.length() > 100 || question.length() > 200 || answer.length() > 200) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Exceeded character limit");
            alert.setContentText("Topic, question and/or answer exceed character limit. \n" +
                    "Max: 100 characters for topic and 200 for question/answer.");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }
        try(Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
            PreparedStatement pst = con.prepareStatement("INSERT INTO questions(topic,question,answer) VALUES(?,?,?)")) {
            pst.setString(1, topic);
            pst.setString(2, question);
            pst.setString(3, answer);
            pst.executeUpdate();
            updateQuestionTableView();
            // Display success dialog if database operation is done
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Question Edit");

            alert.setHeaderText("Question Edit");
            alert.setContentText("Question Added");
            alert.showAndWait();
            // Clear all the text fields
            txtTopic.setText("");
            txtQuestion.setText("");
            txtAnswer.setText("");
            txtTopic.requestFocus();
        }
        // Display error dialog in case of issue with database connection
        catch (SQLException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    // Method to fill tableView with data from query
    public void updateQuestionTableView()
    {
        // The ObservableList is used here as the TableView.setItems() requires an ObservableList as its input parameter
        ObservableList<Question> questions = FXCollections.observableArrayList();
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement("SELECT questionID,topic,question,answer FROM questions")) {
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    // Store query results of each field as attributes of an instance of the Question class
                    Question qs = new Question();
                    qs.setQuestionID(rs.getString("questionID"));
                    qs.setTopic(rs.getString("topic"));
                    qs.setQuestion(rs.getString("question"));
                    qs.setAnswer(rs.getString("answer"));
                    // Add the Question class instance to the ArrayList.
                    questions.add(qs);
                }
                questionTableView.setItems(questions);
                // Set the value in each cell as what the ___Property method returns
                // This specifies which attribute of the Question class is supposed to be displayed in each column
                // of tableView
                columnQuestionID.setCellValueFactory(f -> f.getValue().questionIDProperty());
                columnTopic.setCellValueFactory(f -> f.getValue().topicProperty());
                columnQuestion.setCellValueFactory(f -> f.getValue().questionProperty());
                columnAnswer.setCellValueFactory(f -> f.getValue().answerProperty());
            }
        }
        // Display error dialog in case of issue with database connection
        catch (SQLException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
        questionTableView.setRowFactory(tv -> {
            TableRow<Question> myRow = new TableRow<>();
            // Event handler: fill in the text fields and toggle button with corresponding data when row in the
            // tableView is clicked
            myRow.setOnMouseClicked (event ->
            {
                if (event.getClickCount() == 1 && (!myRow.isEmpty()))
                {
                    myIndex =  questionTableView.getSelectionModel().getSelectedIndex();
                    // Set the text in the text fields as the data in the tableview
                    questionID = Integer.parseInt(String.valueOf(questionTableView.getItems().get(myIndex).getQuestionID()));
                    txtTopic.setText(questionTableView.getItems().get(myIndex).getTopic());
                    txtQuestion.setText(questionTableView.getItems().get(myIndex).getQuestion());
                    txtAnswer.setText(questionTableView.getItems().get(myIndex).getAnswer());
                }
            });
            return myRow;
        });
    }

    // Method when Delete button is clicked - deletes a question from the database
    @FXML
    void Delete(ActionEvent btnDeleteClicked) {
        // Get contents of each text field and store them in variables
        String topic,question,answer;
        // .trim() removes leading and trailing whitespace
        // so only inputting whitespace in the text fields is also detected as not entering anything in the fields
        topic = txtTopic.getText().trim();
        question = txtQuestion.getText().trim();
        answer = txtAnswer.getText().trim();
        // Display error dialog if any of the text fields are empty
        if (topic.isEmpty() || question.isEmpty() || answer.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error deleting data");
            alert.setContentText("You have left the topic, question or answer field blank. " +
                    "Please make sure they are all filled in");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }
        myIndex = questionTableView.getSelectionModel().getSelectedIndex();

        try {
            questionID = Integer.parseInt(String.valueOf(questionTableView.getItems().get(myIndex).getQuestionID()));
        }
        catch (RuntimeException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error deleting data");
            alert.setContentText("Please click the row you wish to delete in the table, before pressing delete");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }
        // Execute the database operation to delete the particular database entry with the selected questionID
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement("DELETE FROM questions where questionID = ? ")) {
            pst.setInt(1, questionID);
            pst.executeUpdate();
            // Display success dialog when database operation is executed
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Question Edit");

            updateQuestionTableView();
            alert.setHeaderText("Question Edit");
            alert.setContentText("Deleted");
            alert.showAndWait();
        }
        // Display error dialogue in case of issue with database connection
        catch (SQLException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    // Method when Update button is clicked, changes details of an existing question
    @FXML
    void Update(ActionEvent btnUpdateClicked) {
        myIndex = questionTableView.getSelectionModel().getSelectedIndex();
        try {
            questionID = Integer.parseInt(String.valueOf(questionTableView.getItems().get(myIndex).getQuestionID()));
        }
        catch (RuntimeException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error updating data");
            alert.setContentText("Please click the row you wish to update in the table, before pressing update");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }

        String topic,question,answer;
        // Trim to get rid of leading/trailing spaces
        topic = txtTopic.getText().trim();
        question = txtQuestion.getText().trim();
        answer = txtAnswer.getText().trim();
        // Display error dialog if any of the text fields are left empty
        if (topic.isEmpty() || question.isEmpty() || answer.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error updating data");
            alert.setContentText("You have left the topic, question or answer field blank. " +
                    "Please make sure they are all filled in");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }
        // Execute query to update database entry of the selected questionID's topic, question and answer details
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement("UPDATE questions set topic = ?,question = ? ,answer = ? " +
                     "WHERE questionID = ? ")) {
            pst.setString(1, topic);
            pst.setString(2, question);
            pst.setString(3, answer);
            pst.setInt(4, questionID);
            pst.executeUpdate();
            updateQuestionTableView();
            // Show success dialog when updating database entry is successfully achieved
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Question Edit");
            alert.setHeaderText("Question Edit");
            alert.setContentText("Updated");
            alert.showAndWait();
        }
        // Display error dialog if there is an issue with the database connection
        catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    // Method called when upload button is clicked, will add the data from a CSV file to the database
    // Essentially bulk-adding questions to the database
    // The user may choose to either completely replace the existing question set with the data from the CSV
    // or simply add to the existing set
    @FXML
    void Upload(ActionEvent btnUploadClicked) {
        // Create new file chooser dialog to provide menu to select files
        FileChooser fileChooser = new FileChooser();
        // Limit files shown in the file chooser dialog to CSV files, i.e. files ending with .csv
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        // Get current javafx stage
        Stage stage = (Stage) btnUpload.getScene().getWindow();
        // Show the dialog window in the current stage
        File selectedFile = fileChooser.showOpenDialog(stage);

        // Execute following if user selects file
        if(selectedFile != null) {
            // Declare String variable to store a line of data from the CSV file
            String line;
            // Declare database connection and prepare query
            // Declare new BufferedReader that reads from the selected CSV file
            try(Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
                PreparedStatement insertStatement = con.prepareStatement("INSERT INTO questions (topic, question, answer) VALUES(?, ?, ?)");
                BufferedReader br = new BufferedReader(new FileReader(selectedFile))) {

                // Create alert to ask the user whether they wish to add to existing data or replace it
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("File Upload Option");
                alert.setContentText("Do you wish to add to the existing questions, or completely replace them?");
                alert.setHeaderText("Confirmation for upload option");

                // Declare and initialise the buttons that the user can select in response to the alert
                ButtonType buttonTypeAdd = new ButtonType("Add");
                ButtonType buttonTypeReplace = new ButtonType("Replace");
                ButtonType buttonTypeCancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
                alert.getButtonTypes().setAll(buttonTypeAdd, buttonTypeReplace, buttonTypeCancel);
                // Display the alert
                Optional <ButtonType> result = alert.showAndWait();
                // If user chooses the Add option rather than replace existing entries
                if (result.get() == buttonTypeAdd) {
                    System.out.println("Add");
                    boolean isFirstLine = true;
                    // Execute while further rows exist in uploaded CSV, i.e. run until data from all rows is obtained
                    while ((line = br.readLine()) != null) {
                        // Skips first line in CSV file as it is the header
                        if (isFirstLine) {
                            isFirstLine = false;
                            continue;
                        }
                        // Splitting csv row with commas as delimiter. But don't split if comma is inside double-quotes
                        // so that commas present within a piece of data in the CSV are not mistaken for a delimiter
                        // comma
                        String[] data = line.split(",(?=([^\"]|\"[^\"]*\")*$)");
                        for (int i = 0; i < data.length; i++) {
                            // Remove leading and trailing double quotes, for csv data with comma inside
                            data[i] = data[i].replaceAll("^\"|\"$", "");
                            // Replace double double-quotes with a single double-quote, for csv data with double quotes inside
                            data[i] = data[i].replace("\"\"", "\"");
                        }
                        // Check if there are exactly 3 columns(topic, question, asnwer) in CSV file
                        // if there isn't, the provided CSV file is not in the correct format so error message is displayed
                        if (data.length !=3) {
                            Alert alertColumnNum = new Alert(Alert.AlertType.ERROR);
                            alertColumnNum.setTitle("File upload error");
                            alertColumnNum.setContentText("Uploaded file does not match required format. " +
                                    "Make sure CSV file has 3 columns: Topic, Question, Answer");
                            alertColumnNum.setHeaderText(null);
                            alertColumnNum.showAndWait();
                            return;
                        }

                        // Set values into the insertStatement query
                        insertStatement.setString(1, data[0]);
                        insertStatement.setString(2, data[1]);
                        insertStatement.setString(3, data[2]);

                        try {
                            // Execute the query
                            insertStatement.executeUpdate();
                            // Update tableView displayed in the question edit screen with the newly uploaded data
                            updateQuestionTableView();
                        }
                        // Catch error with database connection and display error dialog
                        catch (SQLException e) {
                            Alert alert2 = new Alert(Alert.AlertType.ERROR);
                            alert.setTitle("Database connection error");
                            alert.setContentText("Error with database connection. Please try again");
                            alert.setHeaderText(null);
                            alert.showAndWait();
                            return;
                        }
                    }
                    // Show upload success message
                    Alert alert3 = new Alert(Alert.AlertType.INFORMATION);
                    alert3.setTitle("Upload file");
                    alert3.setHeaderText(null);
                    alert3.setContentText("Successful upload");
                    alert3.showAndWait();
                }
                // Execute if user chooses to replace existing data with the new data
                else if (result.get() == buttonTypeReplace) {
                    // Display confirmation dialog so that deletion process is not executed immediately
                    Alert alertReplace = new Alert(Alert.AlertType.CONFIRMATION);
                    alertReplace.setTitle("Deleting previous data confirmation");
                    alertReplace.setContentText("Are you sure you want to delete all previously stored questions before uploading the new set of questions?");

                    Optional <ButtonType> result2 = alertReplace.showAndWait();
                    // If user selects OK to deleting previous data
                    if (result2.get() == ButtonType.OK) {
                        // Declare int variable newSeedValue to store next auto increment value of the database after data deletion
                        int newSeedValue;
                        // Get highest questionID from questions table
                        try (PreparedStatement pst = con.prepareStatement("SELECT MAX(questionID) FROM questions"); ResultSet rst = pst.executeQuery()) {
                            if (rst.next()) {
                                // New seed value is set 1 greater than the current highest question ID
                                newSeedValue = rst.getInt(1)+1;
                            } else {
                                // if there is no existing data, the new seed value is set as 1.
                                newSeedValue = 1;
                            }
                            // Remove all data from mySQL table questions
                            //v From: https://stackoverflow.com/questions/58362869/efficient-way-to-concatenate-multi-lines-of-sql-statements-in-java
                            //https://stackoverflow.com/questions/15501673/how-can-i-temporarily-disable-a-foreign-key-constraint-in-mysql/15501754#15501754
                            try (Statement statement = con.createStatement()) {
                                // Temporarily disable foreign key checks so data deletion can take place
                                statement.executeUpdate("SET FOREIGN_KEY_CHECKS = 0");
                                statement.executeUpdate("TRUNCATE TABLE questions");
                                statement.executeUpdate("SET FOREIGN_KEY_CHECKS = 1");

                                // Set newSeedValue as the new auto increment value
                                try (PreparedStatement resetStatement = con.prepareStatement("ALTER TABLE questions AUTO_INCREMENT = ?")) {
                                    resetStatement.setInt(1, newSeedValue);
                                    resetStatement.executeUpdate();
                                }
                            }

                            boolean isFirstLine = true;
                            while ((line = br.readLine()) != null) {
                                // Skip first line of csv file as it is the header, not actual data
                                if (isFirstLine) {
                                    isFirstLine = false;
                                    continue;
                                }

                                // Split CSV row with commas as delimiter but handle double quotes
                                String[] data = line.split(",(?=([^\"]|\"[^\"]*\")*$)");
                                for (int i = 0; i < data.length; i++) {
                                    // Remove leading and trailing double quotes, for csv data with comma inside
                                    data[i] = data[i].replaceAll("^\"|\"$", "");
                                    // Replace double double-quotes with a single double-quote, for csv data with double quotes inside
                                    data[i] = data[i].replace("\"\"", "\"");
                                }

                                // Set values for database insertion and execute the insert statement
                                insertStatement.setString(1, data[0]);
                                insertStatement.setString(2, data[1]);
                                insertStatement.setString(3, data[2]);

                                try {
                                    insertStatement.executeUpdate();
                                } catch (SQLException e) {
                                    // Handle database connection error with an error dialog
                                    Alert alert2 = new Alert(Alert.AlertType.ERROR);
                                    alert2.setTitle("Database connection error");
                                    alert2.setContentText("Error with database connection. Please try again");
                                    alert2.setHeaderText(null);
                                    alert2.showAndWait();
                                    return;
                                }

                            }
                            // Update tableView
                            updateQuestionTableView();
                            // Show success dialog
                            Alert alert3 = new Alert(Alert.AlertType.INFORMATION);
                            alert3.setTitle("Upload file");
                            alert3.setHeaderText(null);
                            alert3.setContentText("Successful upload");
                            alert3.showAndWait();
                        }
                        // Remove all data from mySQL table questions
                        //v From: https://stackoverflow.com/questions/58362869/efficient-way-to-concatenate-multi-lines-of-sql-statements-in-java
                    }
                }
                else {
                    System.out.println("Cancel");
                }
            } catch (SQLException e) {
                // Show error dialogue in case of SQLException
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Database connection error");
                alert.setContentText("Error with database connection. Please try again");
                alert.setHeaderText(null);
                alert.showAndWait();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        else {
            System.out.println("No file selected");
        }
    }

    // Method executed when Back button is clicked - returns user to the main/home menu
    @FXML
    void goBack(ActionEvent btnBackClicked) throws IOException {
        Stage stage = (Stage) btnBack.getScene().getWindow();
        // Loads and displays the home menu scene
        FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("homeMenu.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Question Edit Screen");
        stage.setScene(scene);
        stage.show();
    }

    // Initialise myIndex and questionID variables
    // used to store currently selected index in JavaFx TableView and the questionID at that index
    private int myIndex;
    private int questionID;

    // Code executed when this class is loaded, before it is displayed to the user
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        updateQuestionTableView();
        // Make the columns fixed in order so that their positions cannot be changed by the user dragging the columns
        columnQuestionID.setReorderable(false);
        columnTopic.setReorderable(false);
        columnQuestion.setReorderable(false);
        columnAnswer.setReorderable(false);
        // Hide question ID column as the information is not required by the user - abstraction
        columnQuestionID.setVisible(false);
        columnQuestionID.setMinWidth(0);
        columnQuestionID.setPrefWidth(0);
        columnQuestionID.setMaxWidth(0);
    }
}
