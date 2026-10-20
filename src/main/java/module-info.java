module group6.oop.bomberman {
    requires javafx.controls;
    requires javafx.fxml;


    opens group6.oop.bomberman to javafx.fxml;
    exports group6.oop.bomberman;
}