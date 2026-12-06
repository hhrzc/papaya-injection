package com.hhrzc.papaya.ppi.exceptions;

/** The page provider returned {@code null}: the {@code Page} was not created yet, or already removed. */
public class PageMissingException extends IllegalStateException {
    public PageMissingException(String message) {
        super(message);
    }
}
