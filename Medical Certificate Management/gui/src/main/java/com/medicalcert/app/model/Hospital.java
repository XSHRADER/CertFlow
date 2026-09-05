package com.medicalcert.app.model;

public class Hospital {

    private long hospitalId;
    private String hospitalName;
    private String address;

    public Hospital() {
    }

    public Hospital(long hospitalId, String hospitalName, String address) {
        this.hospitalId = hospitalId;
        this.hospitalName = hospitalName;
        this.address = address;
    }

    public long getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(long hospitalId) {
        this.hospitalId = hospitalId;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
