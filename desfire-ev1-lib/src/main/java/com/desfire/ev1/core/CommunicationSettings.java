package com.desfire.ev1.core;

/**
 * Communication settings for DESFire EV1 file operations.
 */
public enum CommunicationSettings {
    PLAIN,          // No encryption/MAC
    MACED,          // MAC protection
    ENCIPHERED      // Full encryption
}