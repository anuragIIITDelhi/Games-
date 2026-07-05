module com.example.newsnakegame {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.newsnakegame to javafx.fxml;
    exports com.example.newsnakegame;
}