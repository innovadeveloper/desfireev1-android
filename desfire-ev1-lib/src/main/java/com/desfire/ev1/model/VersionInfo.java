package com.desfire.ev1.model;

/**
 * DESFire version information.
 */
public class VersionInfo {

    private byte hardwareType;
    private byte hardwareSubType;
    private byte hardwareMajorVersion;
    private byte hardwareMinorVersion;
    private byte hardwareStorageSize;
    private byte hardwareProtocol;

    private byte softwareType;
    private byte softwareSubType;
    private byte softwareMajorVersion;
    private byte softwareMinorVersion;
    private byte softwareStorageSize;
    private byte softwareProtocol;

    private byte[] uid;
    private byte[] batchNumber;
    private byte productionWeek;
    private byte productionYear;

    public VersionInfo() {
        // Default constructor
    }

    // Hardware version getters/setters
    public byte getHardwareType() {
        return hardwareType;
    }

    public void setHardwareType(byte hardwareType) {
        this.hardwareType = hardwareType;
    }

    public byte getHardwareSubType() {
        return hardwareSubType;
    }

    public void setHardwareSubType(byte hardwareSubType) {
        this.hardwareSubType = hardwareSubType;
    }

    public byte getHardwareMajorVersion() {
        return hardwareMajorVersion;
    }

    public void setHardwareMajorVersion(byte hardwareMajorVersion) {
        this.hardwareMajorVersion = hardwareMajorVersion;
    }

    public byte getHardwareMinorVersion() {
        return hardwareMinorVersion;
    }

    public void setHardwareMinorVersion(byte hardwareMinorVersion) {
        this.hardwareMinorVersion = hardwareMinorVersion;
    }

    public byte getHardwareStorageSize() {
        return hardwareStorageSize;
    }

    public void setHardwareStorageSize(byte hardwareStorageSize) {
        this.hardwareStorageSize = hardwareStorageSize;
    }

    public byte getHardwareProtocol() {
        return hardwareProtocol;
    }

    public void setHardwareProtocol(byte hardwareProtocol) {
        this.hardwareProtocol = hardwareProtocol;
    }

    // Software version getters/setters
    public byte getSoftwareType() {
        return softwareType;
    }

    public void setSoftwareType(byte softwareType) {
        this.softwareType = softwareType;
    }

    public byte getSoftwareSubType() {
        return softwareSubType;
    }

    public void setSoftwareSubType(byte softwareSubType) {
        this.softwareSubType = softwareSubType;
    }

    public byte getSoftwareMajorVersion() {
        return softwareMajorVersion;
    }

    public void setSoftwareMajorVersion(byte softwareMajorVersion) {
        this.softwareMajorVersion = softwareMajorVersion;
    }

    public byte getSoftwareMinorVersion() {
        return softwareMinorVersion;
    }

    public void setSoftwareMinorVersion(byte softwareMinorVersion) {
        this.softwareMinorVersion = softwareMinorVersion;
    }

    public byte getSoftwareStorageSize() {
        return softwareStorageSize;
    }

    public void setSoftwareStorageSize(byte softwareStorageSize) {
        this.softwareStorageSize = softwareStorageSize;
    }

    public byte getSoftwareProtocol() {
        return softwareProtocol;
    }

    public void setSoftwareProtocol(byte softwareProtocol) {
        this.softwareProtocol = softwareProtocol;
    }

    // Production info getters/setters
    public byte[] getUid() {
        return uid != null ? uid.clone() : null;
    }

    public void setUid(byte[] uid) {
        this.uid = uid != null ? uid.clone() : null;
    }

    public byte[] getBatchNumber() {
        return batchNumber != null ? batchNumber.clone() : null;
    }

    public void setBatchNumber(byte[] batchNumber) {
        this.batchNumber = batchNumber != null ? batchNumber.clone() : null;
    }

    public byte getProductionWeek() {
        return productionWeek;
    }

    public void setProductionWeek(byte productionWeek) {
        this.productionWeek = productionWeek;
    }

    public byte getProductionYear() {
        return productionYear;
    }

    public void setProductionYear(byte productionYear) {
        this.productionYear = productionYear;
    }

    @Override
    public String toString() {
        return "VersionInfo{" +
                "hw=" + hardwareType + "." + hardwareSubType + "." + hardwareMajorVersion + "." + hardwareMinorVersion +
                ", sw=" + softwareType + "." + softwareSubType + "." + softwareMajorVersion + "." + softwareMinorVersion +
                ", uid=" + (uid != null ? bytesToHex(uid) : "null") +
                '}';
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}