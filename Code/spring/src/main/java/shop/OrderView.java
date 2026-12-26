package shop;

import java.util.UUID;

public record OrderView(UUID id, Order.Status status, long cents) {}
