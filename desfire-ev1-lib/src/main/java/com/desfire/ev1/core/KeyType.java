package com.desfire.ev1.core;

/**
 * Key types supported by DESFire EV1.
 */
public enum KeyType {
    DES,        // Single DES (56-bit effective)
    TDES,       // Triple DES 2-key (112-bit effective)
    TKTDES,     // Triple DES 3-key (168-bit effective)
    AES         // AES-128 (128-bit)
}