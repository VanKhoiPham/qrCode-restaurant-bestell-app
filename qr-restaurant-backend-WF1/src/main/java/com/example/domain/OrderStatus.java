package com.example.domain;

public enum OrderStatus {
    NEW, IN_PROGRESS, DONE, PAID, CANCELED;

    public boolean canTransitTo(OrderStatus to) {
        return switch (this) {
            case NEW          -> (to == IN_PROGRESS || to == CANCELED);
            case IN_PROGRESS  -> (to == DONE || to == CANCELED);
            case DONE         -> (to == PAID);
            default           -> false; // PAID, CANCELED => no further transitions
        };
    }
}
