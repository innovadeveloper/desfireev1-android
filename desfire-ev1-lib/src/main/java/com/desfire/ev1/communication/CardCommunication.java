package com.desfire.ev1.communication;

import java.io.IOException;

/**
 * Abstract interface for card communication.
 * Implementations should handle the actual card connection (NFC, PCSC, etc.).
 */
public interface CardCommunication {
    
    /**
     * Send APDU to the card and receive response.
     * 
     * @param command the APDU command to send
     * @return the response from the card
     * @throws IOException if communication fails
     */
    byte[] transceive(byte[] command) throws IOException;
    
    /**
     * Check if the card is connected.
     * 
     * @return true if card is connected
     */
    boolean isConnected();
    
    /**
     * Get maximum command APDU size.
     * 
     * @return maximum command size in bytes
     */
    int getMaxCommandSize();
    
    /**
     * Get maximum response APDU size.
     * 
     * @return maximum response size in bytes
     */
    int getMaxResponseSize();
}