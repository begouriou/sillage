package com.cideco.monitoring.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DeviceIdUtils {
    
	private static final Pattern SERIAL_RE = Pattern.compile("^[0-9]{10}$");
	private static final Pattern FULL_SERIAl_RE = Pattern.compile("^([0-9]{10})-([0-9]{4})$");
	private static final String PADDED_DEVICEID = "0000000000";

    private static final int[][] DAMM_MATRIX = {
        {0, 3, 1, 7, 5, 9, 8, 6, 4, 2},
        {7, 0, 9, 2, 1, 5, 4, 8, 6, 3},
        {4, 2, 0, 6, 8, 7, 1, 3, 5, 9},
        {1, 7, 5, 0, 9, 8, 3, 4, 2, 6},
        {6, 1, 2, 3, 0, 4, 5, 9, 7, 8},
        {3, 6, 7, 4, 2, 0, 9, 5, 8, 1},
        {5, 8, 6, 9, 7, 2, 0, 1, 3, 4},
        {8, 9, 4, 5, 3, 6, 2, 0, 1, 7},
        {9, 4, 3, 8, 6, 1, 7, 2, 0, 5},
        {2, 5, 8, 1, 4, 3, 6, 7, 9, 0},
    };
    
    public String formatDeviceIdWithPadding(String deviceId) {
    	return (PADDED_DEVICEID.substring(deviceId.length())+deviceId);
    }

	public boolean checkFullDeviceId(String deviceId) {
		return checkFullDeviceId(deviceId, false);
	}
	
	public boolean checkFullDeviceId(String deviceId, boolean withCheckSum) {
		Matcher matcher = FULL_SERIAl_RE.matcher(deviceId);
		return (matcher.matches() && (!withCheckSum || computeChecksum(matcher.group(1))));
	}
	
	public boolean checkDeviceId(String deviceId) {
		return checkDeviceId(deviceId, false);
	}
	
	public boolean checkDeviceId(String deviceId, boolean withCheckSum) {
		return (SERIAL_RE.matcher(deviceId).matches() && (!withCheckSum || computeChecksum(deviceId)));
	}

	public String[] checkAndSplitFullDeviceId(String deviceId) {
		return checkAndSplitFullDeviceId(deviceId, false);
	}
	
	public String[] checkAndSplitFullDeviceId(String deviceId, boolean withCheckSum) {
		Matcher matcher = FULL_SERIAl_RE.matcher(deviceId);
		if (matcher.matches() && (!withCheckSum || computeChecksum(matcher.group(1)))) {
			return new String[]{matcher.group(1),matcher.group(2)};
		}
		return null;
	}
	
	public boolean computeChecksum(Long deviceId) {
		return checkDigits(deviceId);
	}

	public boolean computeChecksum(String serial) {
        // Check all checksum digits
        return checkDigits(Long.parseLong(serial));
	}
	
	private boolean checkDigits(long serial) {
		int checksum = 0;
		// Sanity check
        if (serial > 9999999999l)
            return false;

        checksum = DAMM_MATRIX[checksum][(int)(serial / 1000000000l) % 10];
        checksum = DAMM_MATRIX[checksum][(int)(serial / 100000000l) % 10];
        checksum = DAMM_MATRIX[checksum][(int)(serial / 10000000l) % 10];
        checksum = DAMM_MATRIX[checksum][(int)(serial / 1000000l) % 10];
        checksum = DAMM_MATRIX[checksum][(int)(serial / 100000l) % 10];
        checksum = DAMM_MATRIX[checksum][(int)(serial / 10000l) % 10];
        checksum = DAMM_MATRIX[checksum][(int)(serial / 1000l) % 10];
        checksum = DAMM_MATRIX[checksum][(int)(serial / 100l) % 10];
        checksum = DAMM_MATRIX[checksum][(int)(serial / 10l) % 10];
        int serialCheck = DAMM_MATRIX[checksum][(int)(serial) % 10];

        // Check all checksums
        return serialCheck == 0;
    }

}
