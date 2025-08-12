package com.desfire.ev1.model.file;

import com.desfire.ev1.core.CommunicationSettings;

/**
 * Settings for standard data files.
 */
public class StandardDataFileSettings extends FileSettings {

    private int fileSize;

    public StandardDataFileSettings(CommunicationSettings communicationSettings, 
                                   byte accessRights1, byte accessRights2, int fileSize) {
        super(FileType.STANDARD_DATA_FILE, communicationSettings, accessRights1, accessRights2);
        this.fileSize = fileSize;
    }

    public int getFileSize() {
        return fileSize;
    }

    public void setFileSize(int fileSize) {
        this.fileSize = fileSize;
    }

    @Override
    public String toString() {
        return "StandardDataFileSettings{" +
                "fileType=" + fileType +
                ", communicationSettings=" + communicationSettings +
                ", accessRights=" + String.format("0x%02X%02X", accessRights1, accessRights2) +
                ", fileSize=" + fileSize +
                '}';
    }
}