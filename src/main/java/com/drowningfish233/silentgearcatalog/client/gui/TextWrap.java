package com.drowningfish233.silentgearcatalog.client.gui;

import net.minecraft.client.gui.Font;

import java.util.ArrayList;
import java.util.List;

public final class TextWrap {

    private TextWrap() {}

    public static List<String> wrap(Font font, String text, int maxWidth, int maxLines) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty() || maxWidth <= 0 || maxLines <= 0) {
            return lines;
        }

        boolean truncated = false;
        for (String paragraph : text.split("\n", -1)) {
            String current = paragraph.endsWith("\r")
                    ? paragraph.substring(0, paragraph.length() - 1)
                    : paragraph;
            if (current.isEmpty()) {
                if (lines.size() < maxLines) {
                    lines.add("");
                } else {
                    truncated = true;
                }
                continue;
            }
            if (wrapParagraph(font, current, maxWidth, maxLines, lines)) {
                truncated = true;
                break;
            }
        }

        if (truncated && !lines.isEmpty()) {
            int last = lines.size() - 1;
            String value = lines.get(last);
            while (!value.isEmpty() && font.width(value + "…") > maxWidth) {
                value = value.substring(0, value.length() - 1);
                if (value.endsWith("§")) {
                    value = value.substring(0, value.length() - 1);
                }
            }
            lines.set(last, value + "…");
        }
        return lines;
    }

    private static boolean wrapParagraph(Font font, String paragraph, int maxWidth, int maxLines, List<String> lines) {
        StringBuilder line = new StringBuilder();
        int lastSpace = -1;

        for (int i = 0; i < paragraph.length(); ) {
            if (lines.size() >= maxLines) {
                return true;
            }
            char c = paragraph.charAt(i);
            if (c == '§') {
                int end = Math.min(paragraph.length(), i + 2);
                line.append(paragraph, i, end);
                i = end;
                continue;
            }
            if (line.length() > 0 && font.width(line + String.valueOf(c)) > maxWidth) {
                if (lastSpace > 0) {
                    String carry = line.substring(lastSpace + 1);
                    String head = line.substring(0, lastSpace);
                    if (!head.isEmpty()) {
                        lines.add(head);
                    }
                    line.setLength(0);
                    line.append(carry);
                    lastSpace = -1;
                } else {
                    lines.add(line.toString());
                    line.setLength(0);
                    lastSpace = -1;
                }
                if (lines.size() >= maxLines) {
                    return true;
                }
                continue;
            }
            line.append(c);
            if (c == ' ') {
                lastSpace = line.length() - 1;
            }
            i++;
        }

        if (line.length() > 0) {
            if (lines.size() >= maxLines) {
                return true;
            }
            lines.add(line.toString());
        }
        return false;
    }
}
