module lk.ijse.java_socket {

    requires javafx.controls;
    requires javafx.fxml;

    opens lk.ijse.java_socket to javafx.fxml;

    exports lk.ijse.java_socket;
}