package com.desfire.ev1.model.file;

import com.desfire.ev1.core.CommunicationSettings;

/**
 * Base class for DESFire file settings.
 */
public abstract class FileSettings {

    protected FileType fileType;
    protected CommunicationSettings communicationSettings;
    protected byte accessRights1;
    protected byte accessRights2;

    public FileSettings(FileType fileType, CommunicationSettings communicationSettings, 
                       byte accessRights1, byte accessRights2) {
        this.fileType = fileType;
        this.communicationSettings = communicationSettings;
        this.accessRights1 = accessRights1;
        this.accessRights2 = accessRights2;
    }

    public FileType getFileType() {
        return fileType;
    }

    public CommunicationSettings getCommunicationSettings() {
        return communicationSettings;
    }

    public byte getAccessRights1() {
        return accessRights1;
    }

    public byte getAccessRights2() {
        return accessRights2;
    }

    // Access rights parsing
    public int getReadAccess() {
        return accessRights1 & 0x0F;
    }

    public int getWriteAccess() {
        return (accessRights1 & 0xF0) >> 4;
    }

    public int getReadWriteAccess() {
        return accessRights2 & 0x0F;
    }

    public int getChangeAccess() {
        return (accessRights2 & 0xF0) >> 4;
    }

    @Override
    public String toString() {
        return "FileSettings{" +
                "fileType=" + fileType +
                ", communicationSettings=" + communicationSettings +
                ", accessRights=" + String.format("0x%02X%02X", accessRights1, accessRights2) +
                '}';
    }
}