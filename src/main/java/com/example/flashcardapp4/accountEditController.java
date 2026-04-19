package com.example.flashcardapp4;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class accountEditController implements Initializable {
    // JavaFX GUI Component
    @FXML
    private Button btnAdd;

    @FXML
    private Button btnBack;

    @FXML
    private Button btnDelete;

    @FXML
    private Button btnUpdate;

    @FXML
    private Button btnUpload;

    @FXML
    private TableColumn<Account, Boolean> columnAdmin;

    @FXML
    private TableColumn<Account, String> columnName;

    @FXML
    private TableColumn<Account, String> columnPassword;

    @FXML
    private TableColumn<Account, String> columnAccountID;

    @FXML
    private TableColumn<Account, String> columnUsername;

    @FXML
    private Label isAdmin;

    @FXML
    private TableView<Account> accountTableView;

    @FXML
    private ToggleButton toggleAdmin;

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtPassword;

    @FXML
    private TextField txtUsername;
    private String unselectedToggleStyle = "-fx-background-color: gainsboro; -fx-text-fill: #0000007f";
    private String selectedToggleStyle = "-fx-background-color: royalblue; -fx-text-fill: white";

    private int myIndex;
    private int userID;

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

    // Method for adding a new account, executed when the Add button is pressed
    @FXML
    void Add(ActionEvent btnAddClicked) {
        String name,username,password;
        boolean boolAdmin;
        // Get the inputted values from the text fields and the selection on the toggle button
        name = txtName.getText().trim(); //Trim removes extra spaces before or after the text
        username = txtUsername.getText().trim();
        password = txtPassword.getText().trim();
        boolAdmin = toggleAdmin.isSelected();
        if (name.isEmpty() || username.isEmpty()|| password.isEmpty()) {
            //Display error message if any fields are left blank
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error adding new user");
            alert.setContentText("You have left the name, username or password field blank. Please make sure they are all filled in");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }
        // Input validation to give an error message if entered name, username or password values exceed 50 characters
        else if (name.length() > 50 || username.length() > 50 || password.length() > 50) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Exceeded character limit");
            alert.setContentText("The name, username and/or password are longer than 50 characters long. " +
                    "The maximum is 50 characters.");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }

        // Check if the new user to be added has the same name as an existing user
        String query = "SELECT realName FROM login_info WHERE realName = ?";
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
            PreparedStatement pst = con.prepareStatement(query)) {
                pst.setString(1, name);
                try (ResultSet rst = pst.executeQuery()) {
                    if (rst.next()) {
                        //Display error message if the new user has same name as an existing user
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("Error adding new user");
                        alert.setContentText("A user with the same name already exists, please choose a different name for the user.");
                        alert.setHeaderText(null);
                        alert.showAndWait();
                        return;
                    }
                }
        }
        catch (SQLException e) {
            // Display error dialog in case of issue with database connection
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
        // Check if new user to be added has matching logins(username and password) as an existing user
        String queryMatchingLogin = "SELECT username AND password FROM login_info WHERE username = ? AND password = ?";
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
        PreparedStatement pst = con.prepareStatement(queryMatchingLogin)) {
            pst.setString(1, username);
            pst.setString(2, password);
            try (ResultSet rst = pst.executeQuery()) {
                if (rst.next()) {
                    // Display error message if there is an existing account with the same
                    // username and password combination
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error adding new user");
                    alert.setContentText("A user with the same username and password already exists, " +
                            "please choose a different username or password for the user.");
                    alert.setHeaderText(null);
                    alert.showAndWait();
                    return;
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

        // Add the new user into the login_info table in the mySQL database
        try(Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
            PreparedStatement pst = con.prepareStatement("INSERT INTO login_info(realName,username,password, isAdmin) VALUES(?,?,?,?)")) {
            // Declare the connection to MySQL database
            pst.setString(1, name);
            pst.setString(2, username);
            pst.setString(3, password);
            pst.setBoolean(4, boolAdmin);
            pst.executeUpdate();
            updateAccountTableView();

            // Display success message dialog when database operation has been successful
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("User Edit");

            alert.setHeaderText("User Edit");
            alert.setContentText("User Added");
            alert.showAndWait();

            txtName.setText("");
            txtUsername.setText("");
            txtPassword.setText("");
            toggleAdmin.setSelected(false);
            txtName.requestFocus();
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

    // Method for the information from the login_info table on mySQL to be displayed in the javaFX table
    public void updateAccountTableView()
    {
        ObservableList<Account> accounts = FXCollections.observableArrayList();
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement("select userID,realName,username,password,isAdmin from login_info")) {
            // Execute query to get all entries in the login_info database
            // The userID, realName, username, password and isAdmin values of each entry is stored in
            try (ResultSet accountsResultSet = pst.executeQuery()) {
                while (accountsResultSet.next()) {
                    // Create new instance of Account named ac
                    Account ac = new Account();
                    // Get the String/Boolean data from each column of the query result set and set it to the
                    // corresponding attribute of ac
                    ac.setUserID(accountsResultSet.getString("userID"));
                    ac.setName(accountsResultSet.getString("realName"));
                    ac.setUsername(accountsResultSet.getString("username"));
                    ac.setPassword(accountsResultSet.getString("password"));
                    ac.setIsAdmin(accountsResultSet.getBoolean("isAdmin"));
                    // Add instance ac to the array list accounts
                    accounts.add(ac);
                }
                accountTableView.setItems(accounts);
                //Set the value in each cell as what the ___Property method returns
                columnAccountID.setCellValueFactory(f -> f.getValue().userIDProperty());
                columnName.setCellValueFactory(f -> f.getValue().nameProperty());
                columnUsername.setCellValueFactory(f -> f.getValue().usernameProperty());
                columnPassword.setCellValueFactory(f -> f.getValue().passwordProperty());
                columnAdmin.setCellValueFactory(f -> f.getValue().isAdminProperty());
            }
        }

        // Error window shown in case of error with database connection (SQLException)
        catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
        accountTableView.setRowFactory(tv -> {
            TableRow<Account> myRow = new TableRow<>();
            // Event handler: fill in the text fields and toggle button with corresponding data when row in the
            // tableView is clicked
            myRow.setOnMouseClicked (event ->
            {
                if (event.getClickCount() == 1 && (!myRow.isEmpty()))
                {
                    myIndex =  accountTableView.getSelectionModel().getSelectedIndex();

                    userID = Integer.parseInt(String.valueOf(accountTableView.getItems().get(myIndex).getUserID()));
                    // Set the text in the text fields as the data in the tableview
                    txtName.setText(accountTableView.getItems().get(myIndex).getName());
                    txtUsername.setText(accountTableView.getItems().get(myIndex).getUsername());
                    txtPassword.setText(accountTableView.getItems().get(myIndex).getPassword());
                    toggleAdmin.setSelected(accountTableView.getItems().get(myIndex).getIsAdmin());
                    toggleState(toggleAdmin);
                }
            });
            return myRow;
        });
    }

    // Method to delete a user, executed when delete button is pressed
    @FXML
    void Delete(ActionEvent btnDeleteClicked) {
        // Get contents of each text field and the toggle button and store them in variables
        String name,username,password;
        boolean boolAdmin;
        name = txtName.getText().trim();
        username = txtUsername.getText().trim();
        password = txtPassword.getText().trim();
        boolAdmin = toggleAdmin.isSelected();

        // Input validation if some text fields are not filled in - will show error message
        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error deleting user");
            alert.setContentText("You have left the name, username or password field blank. Please make sure they are all filled in");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }
        myIndex = accountTableView.getSelectionModel().getSelectedIndex();

        try {
            userID = Integer.parseInt(String.valueOf(accountTableView.getItems().get(myIndex).getUserID()));
        }
        catch (RuntimeException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error deleting user");
            alert.setContentText("Please click the row you wish to delete in the table, before pressing delete");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement("DELETE FROM login_info WHERE userID = ? ")) {
            pst.setInt(1, userID);
            pst.executeUpdate();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("User Edit");

            updateAccountTableView();
            alert.setHeaderText("User Edit");
            alert.setContentText("Deleted");
            alert.showAndWait();
        }
        catch (SQLException ee) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    @FXML
    void Update(ActionEvent btnUpdateClicked) {
        myIndex = accountTableView.getSelectionModel().getSelectedIndex();
        try {
            userID = Integer.parseInt(String.valueOf(accountTableView.getItems().get(myIndex).getUserID()));
        }
        catch (RuntimeException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error updating user");
            alert.setContentText("Please click the row you wish to update in the table, before pressing update");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }
        // Get contents of each text field and toggle button and store them in variables
        String name,username,password;
        //Trim to get rid of leading/trailing spaces
        name = txtName.getText().trim();
        username = txtUsername.getText().trim();
        password = txtPassword.getText().trim();
        boolean boolAdmin = toggleAdmin.isSelected();
        // Input validation to give an error dialog pop-up if any of the text fields are left blank
        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error updating user");
            alert.setContentText("You have left the name, username or password field blank. Please make sure they are all filled in");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }

        // Input validation to give an error message if entered name, username or password values exceeds 50 characters
        else if (name.length() > 50 || username.length() > 50 || password.length() > 50) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Exceeded character limit");
            alert.setContentText("The name, username and/or password are longer than 50 characters long. " +
                    "The maximum is 50 characters.");
            alert.setHeaderText(null);
            alert.showAndWait();
            return;
        }

        // Check if the updated user details has the same name as an existing user
        String query = "SELECT realName FROM login_info WHERE realName = ? AND userID != ?";
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement(query)) {
            pst.setString(1, name);
            pst.setInt(2, userID);
            try (ResultSet rst = pst.executeQuery()) {
                if (rst.next()) {
                    //Display error message if the new user has same name as another existing user
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error updating user");
                    alert.setContentText("A user with the same name already exists, please choose a different name for the user.");
                    alert.setHeaderText(null);
                    alert.showAndWait();
                    return;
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
        // Check if updated user details has matching logins(username and password) as another existing user
        String queryMatchingLogin = "SELECT username AND password FROM login_info WHERE username = ? AND password = ? AND userID != ?";
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement(queryMatchingLogin)) {
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setInt(3, userID);
            try (ResultSet rst = pst.executeQuery()) {
                if (rst.next()) {
                    //Display error message if any fields are left blank
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error updating user");
                    alert.setContentText("A user with the same username and password already exists, " +
                            "please choose a different username or password for the user.");
                    alert.setHeaderText(null);
                    alert.showAndWait();
                    return;
                }
            }
        }
        catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
             PreparedStatement pst = con.prepareStatement("UPDATE login_info set realName = ?,username = ?,password = ?, isAdmin = ? where userID = ? ")) {
            pst.setString(1, name);
            pst.setString(2, username);
            pst.setString(3, password);
            pst.setBoolean(4, boolAdmin);
            pst.setInt(5, userID);
            pst.executeUpdate();
            updateAccountTableView();
            CurrentUser currentUser = CurrentUser.getInstance();
            if (currentUser.getUserID() == userID) {
                currentUser.setBoolAdmin(boolAdmin);
            }
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("User Edit");

            alert.setHeaderText("User Edit");
            alert.setContentText("Updated");
            alert.showAndWait();
        }
        catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setContentText("Error with database connection. Please try again");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }

    // Method called when upload button is clicked, will add the data from a CSV file to the database
    // Essentially bulk-adding login details to the database
    // The user may choose to either completely replace the existing accounts with the data from the CSV
    // or simply add to the existing set
    @FXML
    void Upload(ActionEvent btnUploadClicked) {
        System.out.println("Upload process");
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        Stage stage = (Stage) btnUpload.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if(selectedFile != null) {
            String line;
            try(Connection con = DriverManager.getConnection("jdbc:mysql://localhost/flashcardsdb", "root", "");
                PreparedStatement insertStatement = con.prepareStatement("INSERT INTO login_info (realName, username, password, isAdmin) VALUES(?, ?, ?, ?)");
                BufferedReader br = new BufferedReader(new FileReader(selectedFile))) {

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("File Upload Option");
                alert.setContentText("Do you wish to add to the existing users, or completely replace them?");
                alert.setHeaderText("Confirmation for upload option");
                alert.setHeaderText("Confirmation for upload option");

                ButtonType buttonTypeAdd = new ButtonType("Add");
                ButtonType buttonTypeReplace = new ButtonType("Replace");
                ButtonType buttonTypeCancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

                alert.getButtonTypes().setAll(buttonTypeAdd, buttonTypeReplace, buttonTypeCancel);
                Optional<ButtonType> result = alert.showAndWait();
                if (result.get() == buttonTypeAdd) {
                    System.out.println("Add");
                    boolean isFirstLine = true;
                    while ((line = br.readLine()) != null) {
                        if (isFirstLine) {
                            isFirstLine = false;
                            continue;
                        }

                        // Splitting csv row with commas as delimiter. But don't split if comma is inside double-quotes
                        String[] data = line.split(",(?=([^\"]|\"[^\"]*\")*$)");
                        for (int i = 0; i < data.length; i++) {
                            data[i] = data[i].replaceAll("^\"|\"$", ""); // Remove leading and trailing double quotes, for csv data with comma inside
                            data[i] = data[i].replace("\"\"", "\""); // Replace double double-quotes with a single double-quote, for csv data with double quotes inside
                        }

                        // Check if there are exactly 4 columns(Name, Username, Password, isAdmin) in CSV file
                        // if there isn't, the provided CSV file is not in the correct format so error message is displayed
                        if (data.length !=4) {
                            Alert alertColumnNum = new Alert(Alert.AlertType.ERROR);
                            alertColumnNum.setTitle("File upload error");
                            alertColumnNum.setContentText("Uploaded file does not match required format. " +
                                    "Make sure CSV file has 4 columns: Name, Username, Password, isAdmin");
                            alertColumnNum.setHeaderText(null);
                            alertColumnNum.showAndWait();
                            return;
                        }

                        else if (!data[3].equalsIgnoreCase("true") && !data[3].equalsIgnoreCase("false")
                         && !data[3].equalsIgnoreCase("t") && !data[3].equalsIgnoreCase("f")
                         && !data[3].equalsIgnoreCase("y") && !data[3].equalsIgnoreCase("n")) {
                            Alert alertColumnFormat = new Alert(Alert.AlertType.ERROR);
                            alertColumnFormat.setTitle("File upload error");
                            alertColumnFormat.setContentText("The uploaded file does not match the required format. " +
                                    "Make sure the isAdmin column(4th column) " +
                                    "only says 'y' or 'n', 'true' or 'false', 't' or 'f'");
                            alertColumnFormat.setHeaderText(null);
                            alertColumnFormat.showAndWait();
                            return;
                        }

                        else if (data[3].equalsIgnoreCase("t") || data[3].equalsIgnoreCase("y")) {
                            data[3] = "true";
                        }

                        insertStatement.setString(1, data[0]);
                        insertStatement.setString(2, data[1]);
                        insertStatement.setString(3, data[2]);
                        //If isAdmin column in the uploaded CSV has 'y' in it, the boolean isAdmin is passed to the database as true
                        insertStatement.setBoolean(4, data[3].equalsIgnoreCase("true"));

                        try {
                            insertStatement.executeUpdate();
                            updateAccountTableView();
                        } catch (SQLException e) {
                            Alert alert2 = new Alert(Alert.AlertType.ERROR);
                            alert2.setTitle("Database connection error");
                            alert2.setContentText("Error with database connection. Please try again");
                            alert2.setHeaderText(null);
                            alert2.showAndWait();
                        }

                    }
                    Alert alert3 = new Alert(Alert.AlertType.INFORMATION);
                    alert3.setTitle("Upload file");
                    alert3.setHeaderText(null);
                    alert3.setContentText("Successful upload");
                    alert3.showAndWait();
                }
                else if (result.get() == buttonTypeReplace) {

                    System.out.println("Replace");
                    Alert alertReplace = new Alert(Alert.AlertType.CONFIRMATION);
                    alertReplace.setTitle("Deleting previous data confirmation");
                    alertReplace.setContentText("Are you sure you want to delete all previously stored user before uploading the new set of users?");

                    Optional <ButtonType> result2 = alertReplace.showAndWait();
                    if (result2.get() == ButtonType.OK) {
                        System.out.println("OK");
                        int newSeedValue;
                        try (PreparedStatement pst = con.prepareStatement("SELECT MAX(userID) FROM login_info"); ResultSet rst = pst.executeQuery()) {
                            if (rst.next()) {
                                newSeedValue = rst.getInt(1)+1;
                            } else {
                                newSeedValue = 0;
                            }
                            // Remove all data from mySQL table questions
                            //v From: https://stackoverflow.com/questions/58362869/efficient-way-to-concatenate-multi-lines-of-sql-statements-in-java

                            try (Statement statement = con.createStatement()) {
                                //Disable foreign_key_checks temporarily so that truncate(deletion of all row in table) can take place
                                statement.executeUpdate("SET FOREIGN_KEY_CHECKS = 0");
                                statement.executeUpdate("TRUNCATE TABLE questions");
                                //Re-enable foreign_key_checks to prevent issues with foreign key
                                statement.executeUpdate("SET FOREIGN_KEY_CHECKS = 1");
                                //Set the next auto_increment to value after the previous highest id value. Prevents issues with foreign keys
                                try (PreparedStatement resetStatement = con.prepareStatement("ALTER TABLE login_info AUTO_INCREMENT = ?")) {
                                    resetStatement.setInt(1, newSeedValue);
                                    resetStatement.executeUpdate();
                                }
                            }

                            boolean isFirstLine = true;
                            while ((line = br.readLine()) != null) {
                                if (isFirstLine) {
                                    isFirstLine = false;
                                    continue;
                                }
                                String[] data = line.split(",(?=([^\"]|\"[^\"]*\")*$)");
                                for (int i = 0; i < data.length; i++) {
                                    data[i] = data[i].replaceAll("^\"|\"$", ""); // Remove leading and trailing double quotes, for csv data with comma inside
                                    data[i] = data[i].replace("\"\"", "\""); // Replace double double-quotes with a single double-quote, for csv data with double quotes inside
                                }

                                insertStatement.setString(1, data[0]);
                                insertStatement.setString(2, data[1]);
                                insertStatement.setString(3, data[2]);
                                //If isAdmin column in the uploaded CSV has 'y' in it, the boolean isAdmin is passed to the database as true
                                insertStatement.setBoolean(4, data[3].equalsIgnoreCase("y"));

                                try {
                                    insertStatement.executeUpdate();
                                } catch (SQLException e) {
                                    Alert alert2 = new Alert(Alert.AlertType.ERROR);
                                    alert2.setTitle("Database connection error");
                                    alert2.setContentText("Error with database connection. Please try again");
                                    alert2.setHeaderText(null);
                                    alert2.showAndWait();
                                    return;
                                }

                            }
                            updateAccountTableView();
                            Alert alertSuccess = new Alert(Alert.AlertType.INFORMATION);
                            alertSuccess.setTitle("Upload file");
                            alertSuccess.setHeaderText(null);
                            alertSuccess.setContentText("Successful upload");
                            alertSuccess.showAndWait();
                        }
                        // Remove all data from mySQL table questions
                        //v From: https://stackoverflow.com/questions/58362869/efficient-way-to-concatenate-multi-lines-of-sql-statements-in-java
                    }
                }
                else {
                    System.out.println("Cancel");
                }
            } catch (SQLException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Database connection error");
                alert.setContentText("Error with database connection. Please try again");
                alert.setHeaderText(null);
                alert.showAndWait();
            } catch (IOException e) {}
        }
        else {
            System.out.println("No file selected");
        }
    }

    @FXML
    void goBack(ActionEvent btnBackClicked) throws IOException {
        System.out.println("Went back");
        Stage stage = (Stage) btnBack.getScene().getWindow();;
        FXMLLoader fxmlLoader = new FXMLLoader(GUILauncher.class.getResource("homeMenu.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Question Edit Screen");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    void Toggle(ActionEvent toggleAdminClicked) {
        if (toggleAdmin.isSelected()) {
            toggleAdmin.setStyle(selectedToggleStyle);
            toggleAdmin.setFont(Font.font("System", FontWeight.BOLD, 12));
        }
        else {
            toggleAdmin.setStyle(unselectedToggleStyle);
            toggleAdmin.setFont(Font.font("System", FontWeight.NORMAL, 12));
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        updateAccountTableView();
        columnName.setReorderable(false);
        columnUsername.setReorderable(false);
        columnPassword.setReorderable(false);
        columnAdmin.setReorderable(false);
        // Hide question ID column
        columnAccountID.setVisible(false);
        columnAccountID.setMinWidth(0);
        columnAccountID.setPrefWidth(0);
        columnAccountID.setMaxWidth(0);
    }
}
