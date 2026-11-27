import expenses.CSVReader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CSVReaderTest {
    private static final String HEADER =
            "Type,Product,Started Date,Completed Date,Description,Amount,Fee,Currency,State,Balance\n";

    @TempDir
    Path tempDir;

    private CSVReader.Result readRow(String row) throws IOException {
        Path file = tempDir.resolve("test.csv");
        Files.writeString(file, HEADER + row);
        return new CSVReader().read(file.toString());
    }

    @Test
    void loadsSample() throws IOException {
        var result = new CSVReader().read("src/test/resources/sample.csv");
        assertEquals(9, result.transactions().size());
        assertEquals(1, result.errors().size());
    }

    @Test
    void keepsCommaInsideQuotes() throws IOException {
        var result = readRow("Card Payment,Current,2026-07-12 13:20:00,,\"Cafe Central, Bucharest\",-45.00,0.00,RON,COMPLETED,");
        assertEquals("Cafe Central, Bucharest", result.transactions().get(0).description());
    }
}
