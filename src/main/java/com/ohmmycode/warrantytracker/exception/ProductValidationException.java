package com.ohmmycode.warrantytracker.exception;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProductValidationException extends Exception {

    private final List<String> errors;

    public ProductValidationException(String message) {
        super(message);
        this.errors = List.of(message);
    }

    public ProductValidationException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = new ArrayList<>(errors);
    }

    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }
}
