package org.example;

import java.io.File;
import java.io.IOException;

public class Room {
    public int id;
    public int capacity;

    public Room(){

    }

    public Room(int id, int capacity) {
        this.id = id;
        this.capacity = capacity;
    }

    public int getId() {
        return id;
    }
    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return "Room{" +
                "id=" + id +
                ", capacity=" + capacity +  // حذف نقل قول اضافی
                '}';
    }



}
