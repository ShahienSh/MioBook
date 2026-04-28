package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;

public class Hotel {
    public ArrayList<Customer> customers;
    public ArrayList<Room> rooms;
    public ArrayList<Booking> bookings;

    public Hotel(ArrayList<Customer> customers, ArrayList<Room> rooms, ArrayList<Booking> bookings){
        this.customers = customers;
        this.rooms = rooms;
        this.bookings = bookings;
    }

    public static Customer findCustomerById(int id, List<Customer> customers) {
        for (Customer customer : customers) {
            if (customer.getSsn() == id) {
                return customer;
            }
        }
        return null;
    }

    public static Room findRoomById(int id, List<Room> rooms) {
        for (Room room : rooms) {
            if (room.getId() == id) {
                return room;
            }
        }
        return null;
    }

    public List<Room> getRooms(int minCapacity) {
        return rooms.stream()
                .filter(room -> room.getCapacity() >= minCapacity)
                .collect(Collectors.toList());
    }

    public String getOldestCustomerName() {
        return customers.stream()
                .max(Comparator.comparingInt(Customer::getAge))
                .map(Customer::getName)
                .orElse("No customers found");
    }

    public List<String> getCustomerPhonesByRoomNumber(int roomNumber) {
        return bookings.stream()
                .filter(booking -> booking.getRoom().getId() == roomNumber)
                .map(booking -> booking.getCustomer().getPhone())
                .collect(Collectors.toList());
    }

    public static Hotel logState(String jsonFilePath) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            Map<String, Object> jsonData = objectMapper.readValue(new File(jsonFilePath),
                    new TypeReference<Map<String, Object>>() {});

            List<Map<String, Object>> customers = (List<Map<String, Object>>) jsonData.get("customers");
            ArrayList<Customer> customerList = new ArrayList<>();
            for (Map<String, Object> customerData : customers) {
                int ssn = (int) customerData.get("ssn");
                String name = (String) customerData.get("name");
                String phone = (String) customerData.get("phone");
                int age = (int) customerData.get("age");
                customerList.add(new Customer(ssn, name, phone, age));
            }

            List<Map<String, Object>> rooms = (List<Map<String, Object>>) jsonData.get("rooms");
            ArrayList<Room> roomList = new ArrayList<>();
            for (Map<String, Object> roomData : rooms) {
                int id = (int) roomData.get("id");
                int capacity = (int) roomData.get("capacity");
                roomList.add(new Room(id, capacity));
            }

            List<Map<String, Object>> bookings = (List<Map<String, Object>>) jsonData.get("bookings");
            ArrayList<Booking> bookingList = new ArrayList<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (Map<String, Object> bookingData : bookings) {
                int id = (int) bookingData.get("id");
                int room_id = (int) bookingData.get("room_id");
                int customer_id = (int) bookingData.get("customer_id");
                LocalDateTime check_in = LocalDateTime.parse((String) bookingData.get("check_in"), formatter);
                LocalDateTime check_out = LocalDateTime.parse((String) bookingData.get("check_out"), formatter);

                Room room = findRoomById(room_id, roomList);
                Customer customer = findCustomerById(customer_id, customerList);
                bookingList.add(new Booking(id, customer, room, check_in, check_out));
            }

            return new Hotel(customerList, roomList, bookingList);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // New logState method to generate the JSON string
    public String logState() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT); // To format the JSON string
        Map<String, Object> hotelState = new HashMap<>();
        hotelState.put("rooms", rooms.stream().map(room -> {
            Map<String, Object> roomMap = new HashMap<>();
            roomMap.put("room_id", room.getId());
            roomMap.put("capacity", room.getCapacity());
            roomMap.put("bookings", bookings.stream()
                    .filter(booking -> booking.getRoom().getId() == room.getId())
                    .map(booking -> {
                        Map<String, Object> bookingMap = new HashMap<>();
                        bookingMap.put("id", booking.id);
                        Map<String, Object> customerMap = new HashMap<>();
                        customerMap.put("ssn", booking.getCustomer().getSsn());
                        customerMap.put("name", booking.getCustomer().getName());
                        customerMap.put("phone", booking.getCustomer().getPhone());
                        customerMap.put("age", booking.getCustomer().getAge());
                        bookingMap.put("customer", customerMap);
                        bookingMap.put("check_in", booking.checkInDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        bookingMap.put("check_out", booking.checkOutDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        return bookingMap;
                    }).collect(Collectors.toList()));
            return roomMap;
        }).collect(Collectors.toList()));
        try {
            return objectMapper.writeValueAsString(hotelState);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
