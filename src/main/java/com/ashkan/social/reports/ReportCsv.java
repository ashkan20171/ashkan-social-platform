package com.ashkan.social.reports;

/** Safe CSV formatting for spreadsheet applications. */
public final class ReportCsv {
    private ReportCsv() { }

    public static String cell(Object value) {
        String text = value == null ? "" : value.toString();
        // Prevent spreadsheet formula injection for user-controlled post content.
        if (!text.isEmpty() && "=+-@".indexOf(text.charAt(0)) >= 0) text = "'" + text;
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    public static String row(Object... values) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) result.append(',');
            result.append(cell(values[i]));
        }
        return result.append("\r\n").toString();
    }
}
