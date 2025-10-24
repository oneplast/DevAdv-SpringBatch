package org.example.batchdemo.C04.model;

import java.time.LocalDateTime;

public record OrderData(
        String orderCode,
        String productName,
        Long quantity,
        Long price,
        LocalDateTime orderDate
) {
}
