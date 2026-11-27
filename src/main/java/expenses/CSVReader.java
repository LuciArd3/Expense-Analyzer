package expenses;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class CSVReader {
    public record  Result(List<Transaction> transactions , List<String> errors){}
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Result read(String  filename) throws IOException {
        List<Transaction> transactions = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int lineNumber = 1;

        try(BufferedReader br = new BufferedReader(new FileReader(filename))){
            br.readLine();
            String line ;
            while ((line = br.readLine()) != null){
                lineNumber ++;
                String[] parts = splitLine(line);
                if (parts.length != 10 ){
                    errors.add("Line " + lineNumber + ": expected 10 fields, got " + parts.length);
                    continue;
                }
                try {
                    String type = parts[0];
                    String product = parts[1];
                    LocalDateTime startedDate = LocalDateTime.parse(parts[2] , FORMAT);
                    String description = parts[4];
                    BigDecimal amount =new BigDecimal(parts[5]);
                    BigDecimal fee = new BigDecimal(parts[6]);
                    String  currency = parts[7];
                    String  state = parts[8];

                    Transaction transaction = new Transaction(type, product , startedDate ,
                            description , amount, fee , currency , state);
                    transactions.add(transaction);


                }catch (DateTimeParseException | NumberFormatException e ){
                    errors.add("Line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return  new Result(transactions , errors);
    }

    private String[] splitLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}
