module group6.oop.bomberman {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.prefs;
    requires javafx.media;

    exports group6.oop.bomberman;
    opens group6.oop.bomberman to javafx.fxml;
    opens group6.oop.bomberman.UI to javafx.fxml;
    exports group6.oop.bomberman.UI;
    exports group6.oop.bomberman.model;
    opens group6.oop.bomberman.model to javafx.fxml, org.junit.platform.commons;
    exports group6.oop.bomberman.module.map;
    opens group6.oop.bomberman.module.map to javafx.fxml, org.junit.platform.commons;
    exports group6.oop.bomberman.component;
    opens group6.oop.bomberman.component to javafx.fxml;
    exports group6.oop.bomberman.util;
    opens group6.oop.bomberman.util to javafx.fxml, org.junit.platform.commons;
}
