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
	
	public static boolean isValidPort(String value) {
		if(!isNumeric(value)) return false;
		return (Integer.parseInt(value) <= 65535 && Integer.parseInt(value) > 1024); 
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
}
