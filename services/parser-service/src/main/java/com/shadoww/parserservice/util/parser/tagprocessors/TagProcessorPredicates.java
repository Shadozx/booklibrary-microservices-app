package com.shadoww.parserservice.util.parser.tagprocessors;

import org.jsoup.nodes.Element;

import java.util.Arrays;
import java.util.function.Predicate;

public final class TagProcessorPredicates {
    public static Predicate<Element> tag(String tagName) {
        return element -> element.tagName().equalsIgnoreCase(tagName);
    }

    public static Predicate<Element> className(String className) {
        return element -> element.classNames().contains(className);
    }

    public static Predicate<Element> tagWithClass(String tagName, String className) {
        return element -> element.tagName().equalsIgnoreCase(tagName) && element.hasClass(className);
    }

    public static Predicate<Element> tagWithAttribute(String tagName, String attribute, String value) {
        return element -> element.tagName().equalsIgnoreCase(tagName) &&
                element.hasAttr(attribute) &&
                element.attr(attribute).equals(value);
    }

    public static Predicate<Element> combine(Predicate<Element>... predicates) {
        return element -> Arrays.stream(predicates).allMatch(p -> p.test(element));
    }

    public static Predicate<Element> or(Predicate<Element>... predicates) {
        return element -> Arrays.stream(predicates).anyMatch(p -> p.test(element));
    }
}
