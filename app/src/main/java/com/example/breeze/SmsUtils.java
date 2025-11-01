package com.example.breeze;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.Telephony;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmsUtils {
    public static List<Sms> readAllSms(Context context) {
        List<Sms> list = new ArrayList<>();

        Uri uri = Uri.parse("content://sms/inbox"); // inbox messages
        String[] projection = new String[]{
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE
        };

        Cursor cursor = context.getContentResolver().query(uri, projection, null, null, "date DESC");
        if (cursor != null) {
            List<Sms> sentList = new ArrayList<>();
            List<Sms> receivedList = new ArrayList<>();

            while (cursor.moveToNext()) {
                String address = cursor.getString(cursor.getColumnIndex(Telephony.Sms.ADDRESS));
                String body = cursor.getString(cursor.getColumnIndex(Telephony.Sms.BODY));
                long date = cursor.getLong(cursor.getColumnIndex(Telephony.Sms.DATE));

                // Optional: filter for specific sender
                if (!"JD-KOTAKB-S".equals(address)) continue;

                // Check the body content and categorize
                if (body != null && body.contains("SENT_KEYWORD")) {
                    // Example: if body contains some keyword, mark as sent
                    sentList.add(new Sms(null, address, body, date, 2));
                } else {
                    // Otherwise, consider it received
                    receivedList.add(new Sms(null, address, body, date, 1));
                }


            }
            cursor.close();
        }
        return list;

    }

    public static class SmsCategory {
        public final List<Sms> sent;
        public final List<Sms> received;

        public SmsCategory(List<Sms> sent, List<Sms> received) {
            this.sent = sent;
            this.received = received;
        }
    }

    public static class DateRange {
        public final long startTimestamp;
        public final long endTimestamp;

        public DateRange(long startTimestamp, long endTimestamp) {
            this.startTimestamp = startTimestamp;
            this.endTimestamp = endTimestamp;
        }
    }


    public static SmsCategory readAndCategorizeSms(Context context) {
        List<Sms> sentList = new ArrayList<>();
        List<Sms> receivedList = new ArrayList<>();

        DateRange range = getDateRange(2025, Calendar.OCTOBER, 1, 2025, Calendar.OCTOBER, 26);

        long filterStartDate = range.startTimestamp;
        long filterEndDate = range.endTimestamp;



        Uri uri = Uri.parse("content://sms");
        String[] projection = new String[]{
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE
        };
        double totalSent = 0;
        double totalReceived = 0;

        // Regular expression to find amounts in the format "Rs.XXX.XX" or "Rs. XXX"
        Pattern pattern = Pattern.compile("Rs\\.?\\s*([\\d,]+\\.?\\d*)");

        Cursor cursor = context.getContentResolver().query(uri, projection, null, null, "date DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String address = cursor.getString(cursor.getColumnIndex(Telephony.Sms.ADDRESS));
                String body = cursor.getString(cursor.getColumnIndex(Telephony.Sms.BODY));
                long date = cursor.getLong(cursor.getColumnIndex(Telephony.Sms.DATE));

                // Optional: filter by sender

                if (!bankCheck(address)) continue;

                if (!dateCheck(date,filterStartDate,filterEndDate)) continue;


                // Categorize based on body content
//                if (body != null && body.contains("Sent")) {
//                    sentList.add(new Sms(null, address, body, date, 2));
//                } else {
//                    receivedList.add(new Sms(null, address, body, date, 1));
//                }
                if ( body != null ) {

                    Matcher matcher = pattern.matcher(body);
                    if (matcher.find()) {
                        try {
                            String amountString = matcher.group(1).replaceAll(",", "");
                            double amount = Double.parseDouble(amountString);

                            if (body.toLowerCase().contains("sent") || body.toLowerCase().contains("debited")) {
                                Log.d("AMT SENT ", " Amount: " + String.valueOf(amount) + " Body: " + body + " Date: " + date );
                                totalSent += amount;
                                dateFormatter(date);

                            } else if (body.toLowerCase().contains("received") || body.toLowerCase().contains("credited")) {
                                Log.d("AMT REC ", " Amount: " + String.valueOf(amount) + " Body: " + body + " Date: " + date );
                                totalReceived += amount;
                                dateFormatter(date);

                            }
                        } catch (NumberFormatException e) {
                            System.err.println("Could not parse amount from: " + body);
                        }
                    }




                }


            }

            double closingAmount = totalReceived - totalSent;

            System.out.println("Total Amount Sent: " + totalSent);
            System.out.println("Total Amount Received: " + totalReceived);
            System.out.println("Closing Amount: " + closingAmount);

            cursor.close();
        }

        return new SmsCategory(sentList, receivedList);
    }

    private static void dateFormatter(long ts){

        Date date = new Date(ts);

        SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault());
        String formattedDate = formatter.format(date);

        Log.d("DATE", formattedDate);

    }

    private static boolean dateCheck(long date, long filterStartDate, long filterEndDate){
        return date >= filterStartDate && date <= filterEndDate;
    }


    private static Boolean bankCheck(String address){
        return "JD-KOTAKB-S".equals(address) ||
                "JM-KOTAKB-S".equals(address) ||
                "JK-KOTAKB-S".equals(address);
    }

    public static DateRange getDateRange(int startYear, int startMonth, int startDay,
                                         int endYear, int endMonth, int endDay) {
        Calendar start = Calendar.getInstance();
        start.set(startYear, startMonth, startDay, 0, 0, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar end = Calendar.getInstance();
        end.set(endYear, endMonth, endDay, 23, 59, 59);
        end.set(Calendar.MILLISECOND, 999);

        return new DateRange(start.getTimeInMillis(), end.getTimeInMillis());
    }


}

