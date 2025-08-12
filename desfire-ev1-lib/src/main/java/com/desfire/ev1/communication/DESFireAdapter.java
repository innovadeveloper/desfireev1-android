package com.desfire.ev1.communication;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

/**
 * DESFire communication adapter that handles APDU chaining and protocol details.
 */
public class DESFireAdapter {

    // Status codes
    public static final byte OPERATION_OK = (byte) 0x00;
    public static final byte ADDITIONAL_FRAME = (byte) 0xAF;
    public static final byte STATUS_OK = (byte) 0x91;

    public static final int MAX_CAPDU_SIZE = 55;
    public static final int MAX_RAPDU_SIZE = 60;

    private final CardCommunication communication;
    private boolean debug = false;

    public DESFireAdapter(CardCommunication communication) {
        this.communication = communication;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    /**
     * Send command with automatic chaining support.
     */
    public byte[] transmitChain(byte[] apdu) throws IOException {
        return receiveResponseChain(sendRequestChain(apdu));
    }

    public byte[] receiveResponseChain(byte[] response) throws IOException {
        if (response[response.length - 2] == STATUS_OK && response[response.length - 1] == OPERATION_OK) {
            return response;
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        do {
            if (response[response.length - 2] != STATUS_OK) {
                throw new IOException("Invalid response " + String.format("%02x", response[response.length - 2] & 0xff));
            }

            output.write(response, 0, response.length - 2);

            byte status = response[response.length - 1];
            if (status == OPERATION_OK) {
                output.write(response, response.length - 2, 2);
                return output.toByteArray();
            } else if (status != ADDITIONAL_FRAME) {
                throw new IOException("PICC error code while reading response: " + Integer.toHexString(status & 0xFF));
            }

            response = transmit(wrapMessage(ADDITIONAL_FRAME));
        } while (true);
    }

    public byte[] sendRequestChain(byte[] apdu) throws IOException {
        if (apdu.length <= MAX_CAPDU_SIZE) {
            return transmit(apdu);
        }

        int offset = 5;
        byte nextCommand = apdu[1];

        // Strip the last byte from apdu as it is added through the new wrapCommand
        apdu = Arrays.copyOf(apdu, (apdu.length - 1));

        while (true) {
            int nextLength = Math.min(MAX_CAPDU_SIZE - 1, apdu.length - offset);
            byte[] request = wrapMessage(nextCommand, apdu, offset, nextLength);
            byte[] response = transmit(request);
            
            if (response[response.length - 2] != STATUS_OK) {
                throw new IOException("Invalid response " + String.format("%02x", response[response.length - 2] & 0xff));
            }

            offset += nextLength;

            if (offset == apdu.length) {
                return response;
            }

            if (response.length != 2) {
                throw new IllegalArgumentException("Expected empty response payload while transmitting request");
            }
            
            byte status = response[response.length - 1];
            if (status != ADDITIONAL_FRAME) {
                throw new IOException("PICC error code: " + Integer.toHexString(status & 0xFF));
            }
            nextCommand = ADDITIONAL_FRAME;
        }
    }

    public static byte[] wrapMessage(byte command) {
        return new byte[]{(byte) 0x90, command, 0x00, 0x00, 0x00};
    }

    public static byte[] wrapMessage(byte command, byte[] parameters, int offset, int length) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();

        stream.write((byte) 0x90);
        stream.write(command);
        stream.write((byte) 0x00);
        stream.write((byte) 0x00);
        if (parameters != null && length > 0) {
            stream.write(length);
            stream.write(parameters, offset, length);
        }
        stream.write((byte) 0x00);

        return stream.toByteArray();
    }

    /**
     * Send a command to the card and return the response.
     */
    public byte[] transmit(byte[] command) throws IOException {
        if (debug) {
            System.out.println("===> " + getHexString(command, true) + " (" + command.length + ")");
        }

        byte[] response = communication.transceive(command);

        if (debug) {
            System.out.println("<=== " + getHexString(response, true) + " (" + response.length + ")");
        }

        return response;
    }

    public static String getHexString(byte[] a, boolean space) {
        StringBuilder sb = new StringBuilder();
        for (byte b : a) {
            sb.append(String.format("%02x", b & 0xff));
            if (space) {
                sb.append(' ');
            }
        }
        return sb.toString().trim().toUpperCase();
    }
}