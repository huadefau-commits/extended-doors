package com.github.modelextension.client;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TrainNameExtension {
    private static final Pattern SUFFIX = Pattern.compile(
        "(?:^|\\s)([+-](?:\\d+(?:\\.\\d*)?|\\.\\d+))(?:\\s*,\\s*([+-](?:\\d+(?:\\.\\d*)?|\\.\\d+)))?\\s*$"
    );

    private TrainNameExtension() {}

    public static Extension parse(String trainName) {
        if (trainName == null) {
            return Extension.NONE;
        }

        Matcher matcher = SUFFIX.matcher(trainName);
        if (!matcher.find()) {
            return Extension.NONE;
        }

        double first = Double.parseDouble(matcher.group(1));
        if (!Double.isFinite(first)) {
            return Extension.NONE;
        }

        String secondValue = matcher.group(2);
        if (secondValue == null) {
            return fromSignedValues(first, null);
        }

        double second = Double.parseDouble(secondValue);
        return Double.isFinite(second) ? fromSignedValues(first, second) : Extension.NONE;
    }

    private static Extension fromSignedValues(double first, Double second) {
        if (second == null) {
            return first < 0.0 ? new Extension(-first, 0.0) : new Extension(0.0, first);
        }
        if ((first < 0.0 && second < 0.0) || (first > 0.0 && second > 0.0)) {
            return Extension.NONE;
        }

        double below = first < 0.0 ? -first : second < 0.0 ? -second : 0.0;
        double above = first > 0.0 ? first : second > 0.0 ? second : 0.0;
        return new Extension(below, above);
    }

    public record Extension(double below, double above) {
        public static final Extension NONE = new Extension(0.0, 0.0);

        public Extension {
            if (!Double.isFinite(below) || below < 0.0 || !Double.isFinite(above) || above < 0.0) {
                throw new IllegalArgumentException("Door extensions must be finite and non-negative");
            }
        }

        public boolean isZero() {
            return below == 0.0 && above == 0.0;
        }
    }
}
