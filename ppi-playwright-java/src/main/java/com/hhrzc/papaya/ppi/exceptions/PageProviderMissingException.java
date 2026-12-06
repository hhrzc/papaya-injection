package com.hhrzc.papaya.ppi.exceptions;

/** No page provider is set: {@code PAPAYA.setPageProvider(...)} was not called, or was given {@code null}. */
public class PageProviderMissingException extends IllegalStateException {
    public PageProviderMissingException(String message) {
        super(message);
    }
}
