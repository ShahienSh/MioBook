package org.example;

import java.time.LocalDateTime;

public class Borrow {
    private final User user;
    private final Book book;
    private final int days;
    private final LocalDateTime reserve;
    private final int price;
    private final LocalDateTime end;

    public Borrow(User user, Book book, int days) {
        this.user = user;
        this.book = book;
        this.days = days;
        this.reserve = LocalDateTime.now();
        this.price = (int)(((double)days/10.0)*book.getPrice());
        this.end = this.reserve.plusDays(this.days);
    }

    public int getDays() {
        return days;
    }

    public Book getBook() {
        return book;
    }

    public int getPrice() {
        return price;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public LocalDateTime getReserve() {
        return reserve;
    }


}