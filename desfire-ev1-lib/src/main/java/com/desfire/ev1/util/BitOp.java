package com.desfire.ev1.util;

import java.util.Arrays;

/**
 * Bit operations utility class.
 * 
 * @author Daniel Andrade
 */
public class BitOp {

    /**
     * XOR two byte arrays.
     * 
     * @param a first array
     * @param b second array
     * @return XOR result
     */
    public static byte[] xor(byte[] a, byte[] b) {
        if (a.length != b.length) {
            throw new IllegalArgumentException("Arrays must have same length");
        }
        
        byte[] result = new byte[a.length];
        for (int i = 0; i < a.length; i++) {
            result[i] = (byte) (a[i] ^ b[i]);
        }
        return result;
    }

    /**
     * Left shift byte array by one bit.
     * 
     * @param data input data
     * @return shifted data
     */
    public static byte[] shiftLeft(byte[] data) {
        byte[] result = new byte[data.length];
        boolean carry = false;
        
        for (int i = data.length - 1; i >= 0; i--) {
            boolean nextCarry = (data[i] & 0x80) != 0;
            result[i] = (byte) (data[i] << 1);
            if (carry) {
                result[i] |= 0x01;
            }
            carry = nextCarry;
        }
        
        return result;
    }

    /**
     * Concatenate byte arrays.
     * 
     * @param arrays arrays to concatenate
     * @return concatenated array
     */
    public static byte[] concatenate(byte[]... arrays) {
        int totalLength = 0;
        for (byte[] array : arrays) {
            totalLength += array.length;
        }
        
        byte[] result = new byte[totalLength];
        int offset = 0;
        for (byte[] array : arrays) {
            System.arraycopy(array, 0, result, offset, array.length);
            offset += array.length;
        }
        
        return result;
    }

    /**
     * Convert byte array to hex string.
     * 
     * @param data byte array
     * @param space add spaces between bytes
     * @return hex string
     */
    public static String toHexString(byte[] data, boolean space) {
        StringBuilder sb = new StringBuilder();
        for (byte b : data) {
            sb.append(String.format("%02x", b & 0xff));
            if (space) {
                sb.append(' ');
            }
        }
        return sb.toString().trim().toUpperCase();
    }

    /**
     * Convert hex string to byte array.
     * 
     * @param hex hex string
     * @return byte array
     */
    public static byte[] fromHexString(String hex) {
        hex = hex.replaceAll("\\s+", ""); // Remove spaces
        if (hex.length() % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have even length");
        }
        
        byte[] result = new byte[hex.length() / 2];
        for (int i = 0; i < result.length; i++) {
            result[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        }
        return result;
    }

    /**
     * Pad data to block size.
     * 
     * @param data input data
     * @param blockSize block size
     * @return padded data
     */
    public static byte[] pad(byte[] data, int blockSize) {
        int paddingLength = blockSize - (data.length % blockSize);
        byte[] result = Arrays.copyOf(data, data.length + paddingLength);
        
        // ISO/IEC 9797-1 padding method 2
        result[data.length] = (byte) 0x80;
        // Rest are zeros (already filled by Arrays.copyOf)
        
        return result;
    }
}