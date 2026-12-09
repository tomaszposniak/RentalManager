package com.tomek.rentalmanager;

public class Room {
    private int id;
    private String name;
    private int bedsCount;

    public Room(int id, String name, int bedsCount) {
        this.id = id;
        this.name = name;
        this.setBedsCount(bedsCount);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBedsCount() {
        return bedsCount;
    }

    public void setBedsCount(int bedsCount) {
        if (bedsCount < 0) {
            throw new IllegalArgumentException("Beds count cannot be negative");
        }
        this.bedsCount = bedsCount;
    }
    }

