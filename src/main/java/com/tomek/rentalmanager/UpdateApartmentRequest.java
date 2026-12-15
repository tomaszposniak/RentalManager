package com.tomek.rentalmanager;

public class UpdateApartmentRequest {
    private String name;
    private String floor;

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getFloor() {
        return floor;
    }
    public void setFloor(String floor) {
        this.floor = floor;
    }
}
