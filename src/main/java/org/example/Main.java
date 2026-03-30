package org.example;

import org.example.service.CustomerService;
import org.example.service.RentalService;
import org.example.service.FilmService;

public class Main {
    public static void main(String[] args) {

        // create customer
        new CustomerService().createCustomer();

        // return film
        new RentalService().returnFilm();

        // rent film
        new RentalService().rentFilm();

        // create new film
        new FilmService().createFilm();

        System.out.println("DONE");
    }
}