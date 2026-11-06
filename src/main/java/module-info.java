module group6.oop.bomberman {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.prefs;

    exports group6.oop.bomberman;
    opens group6.oop.bomberman to javafx.fxml;
}
