module org.example.a4 {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.a4 to javafx.fxml;
    exports org.example.a4;
    exports org.example.a4.Command;
    opens org.example.a4.Command to javafx.fxml;
}