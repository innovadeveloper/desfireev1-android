package com.desfire.ev1.model.application;

/**
 * DESFire application identifier (3 bytes).
 */
public class ApplicationId {

    private byte[] id;

    public ApplicationId() {
        this(new byte[]{0x00, 0x00, 0x00});
    }

    public ApplicationId(byte[] id) {
        if (id.length != 3) {
            throw new IllegalArgumentException("Application ID must be 3 bytes");
        }
        this.id = id.clone();
    }

    public boolean isMaster() {
        return id[0] == 0 && id[1] == 0 && id[2] == 0;
    }

    public void setId(byte[] id) {
        if (id.length != 3) {
            throw new IllegalArgumentException("Application ID must be 3 bytes");
        }
        this.id = id.clone();
    }

    public byte[] getId() {
        return id.clone();
    }

    public int getIdInt() {
        return (id[0] << 16) + (id[1] << 8) + (id[2] << 0);
    }

    public String getIdString() {
        return toHexString(id);
    }

    /**
     * Converts the byte array to HEX string.
     * 
     * @param buffer the buffer.
     * @return the HEX string.
     */
    public static String toHexString(byte[] buffer) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < buffer.length; i++) {
            sb.append(String.format("%02x", buffer[i] & 0xff));
        }
        return sb.toString().toUpperCase();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ApplicationId that = (ApplicationId) obj;
        return java.util.Arrays.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return java.util.Arrays.hashCode(id);
    }

    @Override
    public String toString() {
        return "ApplicationId{" + getIdString() + "}";
    }
}