package group6.oop.bomberman;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.stage.Stage;

public class BombermanGame extends Application {
    private Map map;

    @Override
    public void start(Stage stage) {
        map = new Map();
        map.loadMap("/levels/level1.txt");

        Canvas canvas = new Canvas(map.getWidth(), map.getHeight());
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Scene scene = new Scene(new Group(canvas));
        stage.setTitle("Bomberman");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        // Vòng lặp game: chạy khoảng 60 lần mỗi giây
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                map.update();
                map.render(gc);
            }
        };
        gameLoop.start();
    }
}
