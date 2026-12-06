package com.hhrzc.papaya.ppi.model;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;

import java.util.regex.Pattern;

/**
 * A real Playwright {@link Locator}, already bound to the current test's page, that also knows
 * where it came from: {@link #getName()} and {@link #getSelector()} (the same data
 * {@link LocatorSupplier#getVariableName()} and {@link LocatorSupplier#getSelectorValue()} give).
 *
 * <p>A page method returning {@code PapayaLocator} resolves the page with
 * {@code Papaya.page()} each time it is called. Everything else behaves exactly like a {@link Locator}.
 * Methods that return a {@link Locator} ({@code first()}, {@code locator(...)}, {@code filter(...)} ...)
 * return a {@code PapayaLocator} again.
 *
 * <p>Never store a {@code PapayaLocator} in a field: call the page method where you need the element.
 */
public interface PapayaLocator extends Locator {

    /** The {@code @Sensor(name)} / annotation description, else the method name. */
    String getName();

    /** The final selector, after {@code {param}} and stage resolution. */
    String getSelector();

    // ---- covariant overrides of every Locator method that returns a Locator ----

    @Override
    PapayaLocator and(Locator locator);

    @Override
    PapayaLocator describe(String description);

    @Override
    PapayaLocator filter();

    @Override
    PapayaLocator filter(FilterOptions options);

    @Override
    PapayaLocator first();

    @Override
    PapayaLocator getByAltText(String text);

    @Override
    PapayaLocator getByAltText(String text, GetByAltTextOptions options);

    @Override
    PapayaLocator getByAltText(Pattern text);

    @Override
    PapayaLocator getByAltText(Pattern text, GetByAltTextOptions options);

    @Override
    PapayaLocator getByLabel(String text);

    @Override
    PapayaLocator getByLabel(String text, GetByLabelOptions options);

    @Override
    PapayaLocator getByLabel(Pattern text);

    @Override
    PapayaLocator getByLabel(Pattern text, GetByLabelOptions options);

    @Override
    PapayaLocator getByPlaceholder(String text);

    @Override
    PapayaLocator getByPlaceholder(String text, GetByPlaceholderOptions options);

    @Override
    PapayaLocator getByPlaceholder(Pattern text);

    @Override
    PapayaLocator getByPlaceholder(Pattern text, GetByPlaceholderOptions options);

    @Override
    PapayaLocator getByRole(AriaRole role);

    @Override
    PapayaLocator getByRole(AriaRole role, GetByRoleOptions options);

    @Override
    PapayaLocator getByTestId(String testId);

    @Override
    PapayaLocator getByTestId(Pattern testId);

    @Override
    PapayaLocator getByText(String text);

    @Override
    PapayaLocator getByText(String text, GetByTextOptions options);

    @Override
    PapayaLocator getByText(Pattern text);

    @Override
    PapayaLocator getByText(Pattern text, GetByTextOptions options);

    @Override
    PapayaLocator getByTitle(String text);

    @Override
    PapayaLocator getByTitle(String text, GetByTitleOptions options);

    @Override
    PapayaLocator getByTitle(Pattern text);

    @Override
    PapayaLocator getByTitle(Pattern text, GetByTitleOptions options);

    @Override
    PapayaLocator last();

    @Override
    PapayaLocator locator(String selectorOrLocator);

    @Override
    PapayaLocator locator(String selectorOrLocator, LocatorOptions options);

    @Override
    PapayaLocator locator(Locator selectorOrLocator);

    @Override
    PapayaLocator locator(Locator selectorOrLocator, LocatorOptions options);

    @Override
    PapayaLocator nth(int index);

    @Override
    PapayaLocator or(Locator locator);
}
