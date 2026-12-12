package iscot.utils;

import iscot.enums.Areas;
import iscot.enums.Type;

public class Utils {
	
	public static boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
	
	public static boolean isDouble(String str) {
        try {
        	Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
	
	public static boolean isValidPort(String value) {
		if(!isNumeric(value)) return false;
		return (Integer.parseInt(value) <= 65535 && Integer.parseInt(value) > 1024); 
	}
	
	public static boolean isValidPercentage(String value) {
		if(!isDouble(value)) return false;
		double percentage = Double.parseDouble(value);
		if(!Double.isFinite(percentage)) return false;
		return (percentage <= 100 && percentage >= 0); 
	}
	
	public static boolean isValidHumidity(String value) {
		return isValidPercentage(value);
	}
	
	public static boolean containsArea(String value) {
	    try {
	        Areas.valueOf(value);
	        return true;
	    } catch (IllegalArgumentException | NullPointerException e) {
	        return false;
	    }
	}
	
	public static boolean containsType(String value) {
	    try {
	        Type.valueOf(value);
	        return true;
	    } catch (IllegalArgumentException | NullPointerException e) {
	        return false;
	    }
	}
	
	public static boolean isValidLight(String value) {
	    if(!isDouble(value)) return false;
	    double light = Double.parseDouble(value);
	    if(!Double.isFinite(light)) return false;
	    return (light <= 1000 && light >= 0);
	}
	
	public static boolean isValidZone(String value) {
	    if(!isNumeric(value)) return false;
	    int zone = Integer.parseInt(value);
	    return (zone >= 1 && zone <= 3);
	}
	
	public static boolean isValidDuration(String value) {
	    if(!isNumeric(value)) return false;
	    int duration = Integer.parseInt(value);
	    return duration > 0;
	}
	
	public static boolean isValidTemperature(String value) {
		if(!isDouble(value))return false;
		double temperature = Double.parseDouble(value);
		if(!Double.isFinite(temperature)) return false;
		return temperature <= 30 && temperature >= 16 && temperature % 0.5 == 0;
	}

	public static boolean isValidTemperature(double target) {
		return Double.isFinite(target) && target >= 16 || target <= 30;
	}
	
}
