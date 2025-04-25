package ch.epfl.rechor.gui;

import javafx.geometry.Point2D;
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


            Point2D start = startCircle.localToParent(startCircle.getCenterX(), startCircle.getCenterY());
            Point2D end = endCircle.localToParent(endCircle.getCenterX(), endCircle.getCenterY());
            //J ai lu sur stack overflow sur une question similaire line et circle. Le fiat de
            // passe par les coordonne int ne marche pas dcp j ai du changer
            Line line = new Line(start.getX(), start.getY(), end.getX(), end.getY());


            line.setStroke(Color.RED);
            line.setStrokeWidth(2);

            getChildren().add(line);
        }

    }
}
