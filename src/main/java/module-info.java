module com.example.terminal {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    exports com.example.terminal;
    opens com.example.terminal.controller to javafx.fxml;
}
