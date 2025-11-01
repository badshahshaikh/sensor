package com.example.breeze;

public class Sms {
    public final String id;
    public final String address;
    public final String body;
    public final long date;
    public final int type;

    public Sms(String id, String address, String body, long date, int type) {
        this.id = id;
        this.address = address;
        this.body = body;
        this.date = date;
        this.type = type;
    }
}

