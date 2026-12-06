package com.hhrzc.papaya.ppi.core;

import com.hhrzc.papaya.ppi.model.PapayaLocator;
import com.hhrzc.papaya.ppi.utils.LocatorExtractor;
import com.microsoft.playwright.Locator;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Builds {@link PapayaLocator}s: a proxy over a real {@link Locator} that adds a name and a selector.
 * Every {@link Locator} method goes to the real locator; a {@link Locator} result is wrapped again.
 * {@link PapayaLocator} arguments are unwrapped, because Playwright accepts only its own locators there.
 */
final class PapayaLocators {

    /** PapayaLocator / Locator method -> the same method on Locator (callable on the real delegate). */
    private static final Map<Method, Method> LOCATOR_METHODS = new ConcurrentHashMap<>();

    private PapayaLocators() {
    }

    @SuppressWarnings("PMD.UseProperClassLoader")
    static PapayaLocator wrap(Locator delegate, String name, String selector) {
        return (PapayaLocator) Proxy.newProxyInstance(
                PapayaLocator.class.getClassLoader(),
                new Class<?>[]{PapayaLocator.class},
                new Handler(delegate, name, selector));
    }

    /** The real Playwright locator behind a PapayaLocator; any other object is returned as is. */
    static Object unwrap(Object value) {
        if (value instanceof PapayaLocator && Proxy.isProxyClass(value.getClass())
                && Proxy.getInvocationHandler(value) instanceof Handler handler) {
            return handler.delegate;
        }
        return value;
    }

    private record Handler(Locator delegate, String name, String selector) implements InvocationHandler {

        @Override
        @SuppressWarnings("PMD.AvoidReassigningParameters")
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            switch (method.getName()) {
                case "getName":
                    if (method.getParameterCount() == 0) return name;
                    break;
                case "getSelector":
                    if (method.getParameterCount() == 0) return selector;
                    break;
                case "toString":
                    if (method.getParameterCount() == 0) return name + " [" + selector + "]";
                    break;
                case "hashCode":
                    if (method.getParameterCount() == 0) return System.identityHashCode(proxy);
                    break;
                case "equals":
                    if (method.getParameterCount() == 1 && method.getParameterTypes()[0] == Object.class) {
                        return proxy == args[0];
                    }
                    break;
                default:
                    break;
            }

            Object[] realArgs = unwrapArgs(args);
            Object result;
            try {
                result = locatorMethod(method).invoke(delegate, realArgs);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }

            if (result instanceof Locator locator) {
                return wrap(locator, name + "." + method.getName(),
                        selector + " >> " + method.getName() + "(" + LocatorExtractor.formatArgs(args) + ")");
            }
            return result;
        }

        private static Method locatorMethod(Method method) {
            return LOCATOR_METHODS.computeIfAbsent(method, m -> {
                try {
                    return Locator.class.getMethod(m.getName(), m.getParameterTypes());
                } catch (NoSuchMethodException e) {
                    throw new IllegalStateException("PPI Fault: Locator has no method " + m, e);
                }
            });
        }

        private static Object[] unwrapArgs(Object[] args) {
            if (args == null) {
                return null;
            }
            Object[] result = args.clone();
            for (int i = 0; i < result.length; i++) {
                Object arg = result[i];
                if (arg instanceof Locator.FilterOptions options) {
                    options.has = (Locator) unwrap(options.has);
                    options.hasNot = (Locator) unwrap(options.hasNot);
                } else if (arg instanceof Locator.LocatorOptions options) {
                    options.has = (Locator) unwrap(options.has);
                    options.hasNot = (Locator) unwrap(options.hasNot);
                } else {
                    result[i] = unwrap(arg);
                }
            }
            return result;
        }
    }
}
