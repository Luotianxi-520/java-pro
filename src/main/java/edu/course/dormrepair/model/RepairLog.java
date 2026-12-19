package edu.course.dormrepair.model;

import java.time.LocalDateTime;

public record RepairLog(Long id, Long orderId, Long operatorId, OrderStatus oldStatus,
                        OrderStatus newStatus, LocalDateTime operatedAt) {
}
