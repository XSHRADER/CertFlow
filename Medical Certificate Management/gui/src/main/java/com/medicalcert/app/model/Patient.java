package com.medicalcert.app.model;

public class Patient {

    private long patientId;
    private String name;
    private String password;
    private int age;
    private String gender;
    private Long createdByDoctorId;

    public Patient() {
    }

    public Patient(long patientId, String name, String password, int age, String gender) {
        this.patientId = patientId;
        this.name = name;
        this.password = password;
        this.age = age;
        this.gender = gender;
    }

    public long getPatientId() {
        return patientId;
    }

    public void setPatientId(long patientId) {
        this.patientId = patientId;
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

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Long getCreatedByDoctorId() {
        return createdByDoctorId;
    }

    public void setCreatedByDoctorId(Long createdByDoctorId) {
        this.createdByDoctorId = createdByDoctorId;
    }

    @Override
    public String toString() {
        return patientId + " - " + name;
    }
}
