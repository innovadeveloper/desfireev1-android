package com.desfire.ev1.core;

/**
 * Status and error codes for DESFire EV1 responses.
 */
public enum Response {
    OPERATION_OK                (0x00),
    NO_CHANGES                  (0x0C),
    OUT_OF_EEPROM_ERROR         (0x0E),
    ILLEGAL_COMMAND_CODE        (0x1C),
    INTEGRITY_ERROR             (0x1E),
    NO_SUCH_KEY                 (0x40),
    LENGTH_ERROR                (0x7E),
    PERMISSION_DENIED           (0x9D),
    PARAMETER_ERROR             (0x9E),
    APPLICATION_NOT_FOUND       (0xA0),
    APPLICATION_INTEGRITY_ERROR (0xA1),
    AUTHENTICATION_ERROR        (0xAE),
    ADDITIONAL_FRAME            (0xAF),
    BOUNDARY_ERROR              (0xBE),
    PICC_INTEGRITY_ERROR        (0xC1),
    COMMAND_ABORTED             (0xCA),
    PICC_DISABLED_ERROR         (0xCD),
    COUNT_ERROR                 (0xCE),
    DUPLICATE_ERROR             (0xDE),
    EEPROM_ERROR                (0xEE),
    FILE_NOT_FOUND              (0xF0),
    FILE_INTEGRITY_ERROR        (0xF1);

    private final int code;

    Response(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static Response getResponse(int code) {
        for (Response r : Response.values()) {
            if (code == r.getCode()) {
                return r;
            }
        }
        return null;
    }
}