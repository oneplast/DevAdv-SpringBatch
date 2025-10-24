package org.example.batchdemo.C03.mapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.extern.slf4j.Slf4j;
import org.example.batchdemo.C03.model.OrderData;
import org.springframework.batch.item.file.LineMapper;

@Slf4j
public class TextOrderDataMapper implements LineMapper<OrderData> {

    @Override
    public OrderData mapLine(String line, int lineNumber) throws Exception {
        String[] lineParts = line.split(",");

        return new OrderData(
                lineParts[0],
                lineParts[1],
                Long.parseLong(lineParts[2]),
                Long.parseLong(lineParts[3]),
                convertStringToLocalDateTime(lineParts[4]));
    }

    private LocalDateTime convertStringToLocalDateTime(String dateStr) {
        return LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
