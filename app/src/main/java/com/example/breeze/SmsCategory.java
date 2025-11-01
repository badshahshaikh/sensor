package com.example.breeze;

import java.util.List;

public class SmsCategory {
    public final List<Sms> sent;
    public final List<Sms> received;

    public SmsCategory(List<Sms> sent, List<Sms> received) {
        this.sent = sent;
        this.received = received;
    }
}

