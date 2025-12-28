package com.example.cruddemoexample;

public class ContactModel {
    int id;
    String name, number;

    public ContactModel(int id, String name, String number) {
        this.id = id;
        this.name = name;
        this.number = number;
    }

    public ContactModel(String name, String number) {
        this.name = name;
        this.number = number;
    }
}
