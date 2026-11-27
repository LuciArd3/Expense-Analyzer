package expenses;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transaction(
        String  type ,
        String product,
        LocalDateTime startedDate,
        String description,
        BigDecimal amount,
        BigDecimal fee,
        String currency,
        String state )
{}
