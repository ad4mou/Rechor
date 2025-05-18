package ch.epfl.rechor.gui;


/*
 *	@author:      Adam Damou (391907)
 *  @author: Sacha Barnave-Gaffney (391280)
 */

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;

/**
 * a class for methods to clean up the code
 */
public final class JavaFXUtils {
    private JavaFXUtils(){}


    public static <E extends Pane> void add(E parent, Node node) {
        parent.getChildren().add(node);
    }

    public static <E extends Pane> void addAll(E parent, Node... nodes) {
        parent.getChildren().addAll(nodes);
    }
    public static <E extends Node> E withId(E node, String id){
        node.setId(id);
        return node;
    }

    public static <E extends Parent> E withSheets(E parent, String styleSheets){
        parent.getStylesheets().add(styleSheets);
        return parent;
    }

    public static <E extends Node> E withClass(E node, String styleClass){
        node.getStyleClass().add(styleClass);
        return node;
    }

    public static <E extends Parent> E withSheetsAndId(E parent, String styleSheets, String id){
        parent.getStylesheets().add(styleSheets);
        parent.setId(id);
        return parent;
    }

}
