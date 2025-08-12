package com.desfire.ev1.model.application;

import com.desfire.ev1.core.KeyType;

/**
 * DESFire application key settings.
 */
public class ApplicationKeySettings {

    private byte settings;
    private KeyType keyType;
    private int numberOfKeys;

    public ApplicationKeySettings(byte settings, KeyType keyType, int numberOfKeys) {
        this.settings = settings;
        this.keyType = keyType;
        this.numberOfKeys = numberOfKeys;
    }

    public byte getSettings() {
        return settings;
    }

    public void setSettings(byte settings) {
        this.settings = settings;
    }

    public KeyType getKeyType() {
        return keyType;
    }

    public void setKeyType(KeyType keyType) {
        this.keyType = keyType;
    }

    public int getNumberOfKeys() {
        return numberOfKeys;
    }

    public void setNumberOfKeys(int numberOfKeys) {
        this.numberOfKeys = numberOfKeys;
    }

    // Key settings flags
    public boolean isMasterKeyChangeable() {
        return (settings & 0x01) == 0x01;
    }

    public boolean isFileListAccessible() {
        return (settings & 0x02) == 0x00;
    }

    public boolean isCreateDeleteAccessible() {
        return (settings & 0x04) == 0x00;
    }

    public boolean isConfigurationChangeable() {
        return (settings & 0x08) == 0x00;
    }

    public int getChangeKeyAccessRights() {
        return (settings & 0xF0) >> 4;
    }

    @Override
    public String toString() {
        return "ApplicationKeySettings{" +
                "settings=0x" + String.format("%02X", settings) +
                ", keyType=" + keyType +
                ", numberOfKeys=" + numberOfKeys +
                '}';
    }
}