package com.healthylife.model.applicationRuner;

import org.springframework.stereotype.Component;

@Component
public class MyUtilis {
	public static String getAmPm(String hora) {
        String[] parts = hora.split(":");
        int hour = Integer.parseInt(parts[0]);
        if (hour >= 0 && hour <= 11) {
            return "a.m";
        } else {
            return "p.m";
        }
    }

}
