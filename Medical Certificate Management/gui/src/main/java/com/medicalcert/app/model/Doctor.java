package com.medicalcert.app.model;

public class Doctor {

    private long doctorId;
    private String name;
    private String password;
    private String specialization;
    private long hospitalId;

    public Doctor() {
    }

    public Doctor(long doctorId, String name, String password, String specialization, long hospitalId) {
        this.doctorId = doctorId;
        this.name = name;
        this.password = password;
        this.specialization = specialization;
        this.hospitalId = hospitalId;
    }

    public long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(long doctorId) {
        this.doctorId = doctorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public long getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(long hospitalId) {
        this.hospitalId = hospitalId;
    }
}
