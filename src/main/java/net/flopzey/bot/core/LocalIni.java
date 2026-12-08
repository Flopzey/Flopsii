package net.flopzey.bot.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

// Only the section/key syntax used by config.ini. Values are literal: no includes or expansion.
final class LocalIni {

    private LocalIni() {}

    static Map<String, Map<String, String>> read(BufferedReader reader) throws IOException {
        Map<String, Map<String, String>> sections = new HashMap<>();
        Map<String, String> current = null;
        int lineNumber = 0;
        for (String line; (line = reader.readLine()) != null; ) {
            ++lineNumber;
            if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                line = line.substring(1);
            }
            line = line.strip();
            if (line.isEmpty() || line.startsWith("#") || line.startsWith(";")) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                String section = line.substring(1, line.length() - 1).strip();
                current = new HashMap<>();
                if (section.isEmpty() || sections.putIfAbsent(section, current) != null) {
                    throw invalidLine(lineNumber);
                }
                continue;
            }
            int equals = line.indexOf('=');
            if (current == null || equals < 1) {
                throw invalidLine(lineNumber);
            }
            String key = line.substring(0, equals).strip();
            String value = line.substring(equals + 1).strip();
            if (key.isEmpty() || current.putIfAbsent(key, value) != null) {
                throw invalidLine(lineNumber);
            }
        }
        return sections;
    }

    private static IllegalArgumentException invalidLine(int lineNumber) {
        return new IllegalArgumentException("Invalid entry in config.ini at line " + lineNumber + ".");
    }
}
