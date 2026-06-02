package com.ohmmycode.warrantytracker.ui.components;

import com.ohmmycode.warrantytracker.i18n.I18n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class Sidebar extends VBox {

    public enum NavItem {
        DASHBOARD("Dashboard"),
        PRODUCTS("Products"),
        ADD_PRODUCT("Add Product"),
        EXPIRING("Expiring Soon"),
        REPORTS("Reports"),
        SETTINGS("Settings");

        private final String label;

        NavItem(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public Sidebar(Consumer<NavItem> onNavigate) {
        getStyleClass().add("sidebar");
        setSpacing(8);
        setPadding(new Insets(24, 16, 24, 16));
        setPrefWidth(220);
        setMinWidth(220);

        Label title = new Label(I18n.t("app.sidebar.title"));
        title.getStyleClass().add("sidebar-title");

        Label subtitle = new Label(I18n.t("app.sidebar.subtitle"));
        subtitle.getStyleClass().add("sidebar-subtitle");

        getChildren().addAll(title, subtitle);

        for (NavItem item : NavItem.values()) {
            Button button = new Button(I18n.t("nav." + item.name()));
            button.getStyleClass().add("nav-button");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setOnAction(e -> onNavigate.accept(item));
            getChildren().add(button);
        }
    }

    public void setActive(NavItem item) {
        for (var node : getChildren()) {
            if (node instanceof Button button) {
                button.getStyleClass().remove("nav-button-active");
            }
        }
        int index = item.ordinal() + 2;
        if (index < getChildren().size() && getChildren().get(index) instanceof Button active) {
            active.getStyleClass().add("nav-button-active");
        }
    }
}
