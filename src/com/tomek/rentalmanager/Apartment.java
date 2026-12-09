package com.tomek.rentalmanager;

public class Apartment {
    private int id;
    private String name;
    private String floor;
    private int roomsCount;
    private int bedsCount;

    public Apartment(int id, String name, String floor, int roomsCount, int bedsCount) {
        this.id = id;
        this.name = name;
        this.floor = floor;
        this.setBedsCount(bedsCount);
        this.setRoomsCount(roomsCount);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getFloor() {
        return floor;
    }

    public int getRoomsCount() {
        return roomsCount;
    }

    public int getBedsCount() {
        return bedsCount;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public void setBedsCount(int bedsCount) {
        if (bedsCount < 0) {
            throw new IllegalArgumentException("Beds count cannot be negative");
        }
        this.bedsCount = bedsCount;
    }

    public void setRoomsCount(int roomsCount) {
        if (roomsCount < 0) {
            throw new IllegalArgumentException("Rooms count cannot be negative");
        }
        this.roomsCount = roomsCount;
    }
}
