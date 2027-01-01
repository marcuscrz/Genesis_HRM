package com.genesis.hrm.client.common;

import java.util.function.Function;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.Node;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;

/** Sets up a {@link TableView} styled as a {@code data-table}: full height, fixed column shares, no selection. */
public final class Tables {

    private static final double HEADER_HEIGHT = 38;

    private Tables() {
    }

    /**
     * Makes the table exactly as tall as its rows, so it never scrolls on its own, and gives each column a fixed
     * share of the width. Fill the table with {@code getItems().setAll(...)}, not {@code setItems}, or its height
     * stops following the rows.
     *
     * @param rowHeight row height in pixels, bottom border included
     * @param shares one fraction of the width per column, adding up to 1
     */
    public static void setUp(TableView<?> table, double rowHeight, double... shares) {
        table.setFixedCellSize(rowHeight);
        table.setFocusTraversable(false);
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        table.prefHeightProperty().bind(Bindings.createDoubleBinding(
                () -> HEADER_HEIGHT + Math.max(1, table.getItems().size()) * rowHeight,
                Bindings.size(table.getItems())));
        table.setMinHeight(Region.USE_PREF_SIZE);
        table.setMaxHeight(Region.USE_PREF_SIZE);
        for (int i = 0; i < shares.length; i++) {
            TableColumn<?, ?> column = table.getColumns().get(i);
            column.setResizable(false);
            column.setReorderable(false);
            // A little under the full width, so rounding never brings up a horizontal scroll bar
            column.prefWidthProperty().bind(table.widthProperty().subtract(4).multiply(shares[i]));
        }
    }

    /** Cell values read from the row item, e.g. {@code values(nameColumn, Person::name)}. */
    public static <S, T> void values(TableColumn<S, T> column, Function<S, T> value) {
        column.setCellValueFactory(features -> new ReadOnlyObjectWrapper<>(value.apply(features.getValue())));
    }

    /** Cell values are the row items themselves; cells then pick what to show. */
    public static <S> void showRow(TableColumn<S, S> column) {
        values(column, Function.identity());
    }

    /** Cells showing text worked out from the cell value. */
    public static <S, T> void textCells(TableColumn<S, T> column, Function<T, String> text) {
        column.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : text.apply(item));
                setGraphic(null);
            }
        });
    }

    /** Cells showing a node built from the cell value, such as a badge or buttons. */
    public static <S, T> void graphicCells(TableColumn<S, T> column, Function<T, Node> graphic) {
        column.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                setGraphic(empty || item == null ? null : graphic.apply(item));
            }
        });
    }
}
