package com.example.demo.iso;

import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;

public class IsoMessageUtils {
	
    public static String dump(ISOMsg msg) {
        if (msg == null) return "ISOMsg is null";
        StringBuilder sb = new StringBuilder();
        try {
            sb.append("MTI: ").append(msg.getMTI()).append("\n");
            for (int i = 1; i <= msg.getMaxField(); i++) {
                if (msg.hasField(i)) {
                    sb.append(String.format("  Field %d = %s%n", i, msg.getString(i)));
                }
            }
        } catch (ISOException e) {
            sb.append("Error reading ISO message: ").append(e.getMessage());
        }
        return sb.toString();
    }

}
