package ch.epfl.rechor.gui;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;

/**
 * a class for methods to clean up the code
 *
 * @author Adam Damou (391907)
 * @author Sacha Barnave-Gaffney (391280)
 */
public final class JavaFXUtils {
    private JavaFXUtils(){}


    /**
     * Simplifies adding a child in JavaFx
     *
     * @param parent the parent to whom the add occurs
     * @param node the child that is added
     * */
    public static <E extends Pane> void add(E parent, Node node) {
        parent.getChildren().add(node);
    }

    /**
     * Simplifies adding children in JavaFx
     *
     * @param parent the parent to whom the add occurs
     * @param nodes the children that are added
     * */
    public static <E extends Pane> void addAll(E parent, Node... nodes) {
        parent.getChildren().addAll(nodes);
    }

    /**
     * Simplifies adding an id in JavaFx
     *
     * @param node the node to whom the add occurs
     * @param id the id to add
     * @return returns the node
     * */
    public static <E extends Node> E withId(E node, String id){
        node.setId(id);
        return node;
    }

    /**
     * Simplifies adding a stylesheet in JavaFx
     *
     * @param parent the node to whom the add occurs
     * @param styleSheets the stylesheet to add
     * @return returns the parent
     * */
    public static <E extends Parent> E withSheets(E parent, String styleSheets){
        parent.getStylesheets().add(styleSheets);
        return parent;
    }

    /**
     * Simplifies adding a style class in JavaFx
     *
     * @param node the node to whom the add occurs
     * @param styleClass the style class to add
     * @return returns the node
     * */
    public static <E extends Node> E withClass(E node, String styleClass){
        node.getStyleClass().add(styleClass);
        return node;
    }

    /**
     * Simplifies adding an id and a stylesheet in JavaFx
     *
     * @param parent the node to whom the add occurs
     * @param styleSheets the stylesheet to add
     * @param id the id to add
     * @return returns the parent
     * */
    public static <E extends Parent> E withSheetsAndId(E parent, String styleSheets, String id){
        parent.getStylesheets().add(styleSheets);
        parent.setId(id);
        return parent;
    }

}
