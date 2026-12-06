package com.hhrzc.papaya.ppi.exceptions;

/** No page provider is set: {@code Papaya.setPageProvider(...)} was not called, or was given {@code null}. */
public class PageProviderMissingException extends RuntimeException {
    public PageProviderMissingException(String message) {
        super(message);
    }
}
