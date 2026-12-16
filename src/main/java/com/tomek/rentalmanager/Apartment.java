package com.tomek.rentalmanager;

import jakarta.persistence.Entity;
import java.util.List;
import java.util.ArrayList;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.FetchType;


@Entity
public class Apartment {
    @Id
    private int id;
    private String name;
    private String floor;
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Room> rooms = new ArrayList<>();

    public Apartment() {

    }


    public Apartment(int id, String name, String floor) {
        this.id = id;
        this.name = name;
        this.floor = floor;
    }

    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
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

    public void setName(String name) {
        this.name = name;
    }

    public void setFloor(String floor) {
        this.floor = floor;
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public int calculateBedsCount() {
        int totalBeds = 0;
        for (Room room : rooms) {
            totalBeds +=  room.getBedsCount();
        }
        return totalBeds;
    }

    public int calculateRoomsCount() {
        return rooms.size();
    }
    public Room findRoomById(int id) {
        for (Room room : rooms) {
            if (room.getId() == id) {
                return room;
            }
        }
        return null;
    }

    public void setId(int id) {
        this.id = id;
    }
}
