package iscot.utils;

import java.util.Arrays;

import iscot.enums.Areas;

public class Utils {
	
	public static boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
	
	public static boolean containsArea(String value) {
	    try {
	        Areas.valueOf(value);
	        return true;
	    } catch (IllegalArgumentException | NullPointerException e) {
	        return false;
	    }
	}
}
