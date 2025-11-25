module org.example.a4 {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.a4 to javafx.fxml;
    exports org.example.a4;
}