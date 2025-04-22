package ch.epfl.rechor.gui;

import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.util.Pair;

import java.util.ArrayList;
import java.util.List;

/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */
public final class GridPaneUpdate extends GridPane {
    private final List<Pair<Circle, Circle>> connections = new ArrayList<>();

    public GridPaneUpdate() {}

    public void addConnection(Circle start, Circle end) {
        connections.add(new Pair<>(start, end));
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        getChildren().removeIf(node -> node instanceof Line);
        for (Pair<Circle, Circle> connection : connections) {
            Circle startCircle = connection.getKey();
            Circle endCircle = connection.getValue();

            double startX = startCircle.getBoundsInParent().getMinX() + startCircle.getRadius();
            double startY = startCircle.getBoundsInParent().getMinY()+startCircle.getRadius();
            double endX = endCircle.getBoundsInParent().getMinX()+endCircle.getRadius();
            double endY = endCircle.getBoundsInParent().getMinY() + endCircle.getRadius();

            Line line = new Line(startX, startY, endX, endY);
            line.setStroke(Color.RED);
            line.setStrokeWidth(2);

            getChildren().add(line);
        }

    }
}
