package com.tomek.rentalmanager;

import java.time.LocalDate;

public class Reservation {
    private int id;
    private String guestName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Room room;

    public Reservation(int id, String guestName, LocalDate startDate, LocalDate endDate, Room room) {
        this.id = id;
        this.guestName = guestName;
        validateDates(startDate, endDate);
        this.startDate = startDate;
        this.endDate = endDate;
        this.room = room;
    }

    public int getId() {
        return id;
    }

    public String getGuestName() {
        return guestName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Room getRoom() {
        return room;
    }

    public void validateDates(LocalDate startDate, LocalDate endDate) {
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Invalid reservation dates");
        }
    }
}
