package com.desfire.ev1.model.file;

/**
 * DESFire file types.
 */
public enum FileType {
    STANDARD_DATA_FILE      (0x00),
    BACKUP_DATA_FILE        (0x01),
    VALUE_FILE              (0x02),
    LINEAR_RECORD_FILE      (0x03),
    CYCLIC_RECORD_FILE      (0x04);

    private final int code;

    FileType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static FileType fromCode(int code) {
        for (FileType type : FileType.values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown file type code: " + code);
    }
}