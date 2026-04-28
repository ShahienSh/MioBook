package org.example;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Booking {
    public int id;
    public Customer booker;
    public Room room;
    public LocalDateTime checkInDate;
    public LocalDateTime checkOutDate;

    public Booking(int id, Customer booker, Room room, LocalDateTime checkInDate, LocalDateTime checkOutDate){


        if (booker == null) {
            throw new IllegalArgumentException("Booker cannot be null");
        }
        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null");
        }
        if (checkOutDate.isBefore(checkInDate)) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }
        this.id = id;
        this.booker = booker;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }

    public long getStayDurationInDays() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    public Room getRoom() {
        return room;
    }
    public Customer getCustomer() {
        return booker;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", booker=" + booker +  // حذف ''
                ", room=" + room +
                ", checkInDate=" + checkInDate +
                ", checkOutDate=" + checkOutDate +
                '}';
    }

}
