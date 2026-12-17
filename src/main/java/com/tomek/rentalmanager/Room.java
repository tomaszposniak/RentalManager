package com.tomek.rentalmanager;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Room {
    @Id
    private int id;
    private String name;
    private int bedsCount;

    public Room() {
    }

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
        if (bedsCount < 1) {
            throw new IllegalArgumentException(
                    "Liczba łóżek musi wynosić co najmniej 1"
            );
        }
        this.bedsCount = bedsCount;
    }
    }

