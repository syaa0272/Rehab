package myRehab.RehabTrack.y2024v1;

import java.util.ArrayList;
import java.util.List;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class HeartRateRecord {
    private String heartRate;
    private String timestamp;

    public HeartRateRecord(String heartRate, String timestamp) {
        this.heartRate = heartRate;
        this.timestamp = timestamp;
    }

    public String getHeartRate() {
        return heartRate;
    }

    public String getTimestamp() {
        return timestamp;
    }

    // Static method to process CSV string into HeartRateRecord list
    public static List<HeartRateRecord> parseFromCSV(String rawData) {
        List<HeartRateRecord> heartRateList = new ArrayList<>();

        // Malaysia timezone
        ZoneId malaysiaZone = ZoneId.of("Asia/Kuala_Lumpur");
        // Formatter to output time in hh:mm:ss AM/PM format
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm:ss a");

        if (rawData != null && !rawData.isEmpty()) {
            String[] entries = rawData.split(";");
            for (String entry : entries) {
                String[] parts = entry.split(",");
                if (parts.length == 2) {
                    String heartRate = parts[0].trim();
                    String utcTimestamp = parts[1].trim();

                    try {
                        // Parse UTC timestamp (ISO 8601 format)
                        Instant instant = Instant.parse(utcTimestamp);
                        // Convert to Malaysia time zone
                        ZonedDateTime malaysiaTime = instant.atZone(malaysiaZone);
                        // Format to hh:mm:ss AM/PM and force uppercase
                        String timeOnly = malaysiaTime.format(timeFormatter).toUpperCase();

                        heartRateList.add(new HeartRateRecord(heartRate, timeOnly));
                    } catch (Exception e) {
                        // Fallback to original timestamp if parse fails
                        heartRateList.add(new HeartRateRecord(heartRate, utcTimestamp));
                    }
                }
            }
        }

        return heartRateList;
    }

}
