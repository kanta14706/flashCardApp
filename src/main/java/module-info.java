module com.example.flashcardapp4 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;


    opens com.example.flashcardapp4 to javafx.fxml;
    exports com.example.flashcardapp4;
}