package com.tomek.rentalmanager;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        Apartment apartment1 = new Apartment(1, "Mieszkanie 1", "Parter", 1, 4);
        Apartment apartment2 = new Apartment(2, "Mieszkanie 2", "Parter", 2, 6);
        Apartment apartment3 = new Apartment(3, "Mieszkanie 3", "Piętro", 2, 7);
        Apartment apartment4 = new Apartment(4, "Mieszkanie 4", "Poddasze", 1, 4);

        List<Apartment> apartments = new ArrayList<>();
        apartments.add(apartment1);
        apartments.add(apartment2);
        apartments.add(apartment3);
        apartments.add(apartment4);

        System.out.println("Total beds: " + calculateTotalBeds(apartments));
    }

    public static int calculateTotalBeds(List<Apartment> apartments) {
        int totalBeds = 0;
        for (Apartment apartment : apartments) {
           totalBeds += apartment.getBedsCount();
        }
        return(totalBeds);
    }
    }

