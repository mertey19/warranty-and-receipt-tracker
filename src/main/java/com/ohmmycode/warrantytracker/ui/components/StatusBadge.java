package com.ohmmycode.warrantytracker.ui.components;

import com.ohmmycode.warrantytracker.i18n.I18n;
import com.ohmmycode.warrantytracker.model.WarrantyStatus;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class StatusBadge extends HBox {

    public StatusBadge(WarrantyStatus status) {
        super();
        getStyleClass().add("status-badge");
        setAlignment(Pos.CENTER);
        setPadding(new Insets(4, 10, 4, 10));

        Label label = new Label(I18n.status(status));
        getChildren().add(label);

        switch (status) {
            case ACTIVE -> getStyleClass().add("badge-active");
            case EXPIRING_SOON -> getStyleClass().add("badge-expiring");
            case EXPIRED -> getStyleClass().add("badge-expired");
        }
    }
}
