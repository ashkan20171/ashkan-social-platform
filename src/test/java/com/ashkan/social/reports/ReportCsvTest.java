package com.ashkan.social.reports;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ReportCsvTest {
 @Test void quotesCommasAndNewlines(){assertEquals("\"a, b\"\r\n",ReportCsv.row("a, b"));assertEquals("\"line1\nline2\"\r\n",ReportCsv.row("line1\nline2"));}
 @Test void escapesQuotesAndNeutralizesSpreadsheetFormulas(){assertEquals("\"\"\"quoted\"\"\"\r\n",ReportCsv.row("\"quoted\""));assertEquals("\"'=1+1\"\r\n",ReportCsv.row("=1+1"));assertEquals("\"'@SUM(A1:A2)\"\r\n",ReportCsv.row("@SUM(A1:A2)"));}
}
