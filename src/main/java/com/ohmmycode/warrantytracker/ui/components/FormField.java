package com.ohmmycode.warrantytracker.ui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class FormField extends VBox {

    private final TextField textField;

    public FormField(String labelText) {
        this(labelText, false);
    }

    public FormField(String labelText, boolean required) {
        super(6);
        getStyleClass().add("form-field");
        setPadding(new Insets(0, 0, 8, 0));

        Label label = new Label(required ? labelText + " *" : labelText);
        label.getStyleClass().add("form-label");
        textField = new TextField();
        textField.getStyleClass().add("form-input");
        textField.setMaxWidth(Double.MAX_VALUE);

        getChildren().addAll(label, textField);
    }

    public TextField getTextField() {
        return textField;
    }

    public String getText() {
        return textField.getText();
    }

    public void setText(String value) {
        textField.setText(value != null ? value : "");
    }

    public void setPrompt(String prompt) {
        textField.setPromptText(prompt);
    }
}
