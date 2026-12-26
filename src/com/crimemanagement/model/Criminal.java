package com.crimemanagement.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Criminal implements Serializable {
    private static final long serialVersionUID = 1L;

    private String criminalId;
    private String name;
    private String nickname;
    private String fatherName;
    private int age;
    private Date birthDate;
    private Gender gender;
    private String address;
    private String occupation;
    private String birthMark;
    private boolean mostWanted;
    private Date arrestDate;

    public Criminal() {}

    public Criminal(String criminalId, String name, String nickname, String fatherName, int age,
                    Gender gender, String address, String occupation, String birthMark,
                    boolean mostWanted, Date arrestDate) {
        this.criminalId = criminalId;
        this.name = name;
        this.nickname = nickname;
        this.fatherName = fatherName;
        this.age = age;
        this.gender = gender;
        this.address = address;
        this.occupation = occupation;
        this.birthMark = birthMark;
        this.mostWanted = mostWanted;
        this.arrestDate = arrestDate;
    }

    public String getCriminalId() { return criminalId; }
    public void setCriminalId(String criminalId) { this.criminalId = criminalId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public Date getBirthDate() { return birthDate; }
    public void setBirthDate(Date birthDate) {
        if (birthDate != null && LocalDate.of(birthDate.getYear(),
                birthDate.getMonth(), birthDate.getDay()).isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Birth date cannot be in the future.");
        }
        this.birthDate = birthDate;
    }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public String getBirthMark() { return birthMark; }
    public void setBirthMark(String birthMark) { this.birthMark = birthMark; }
    public boolean isMostWanted() { return mostWanted; }
    public void setMostWanted(boolean mostWanted) { this.mostWanted = mostWanted; }
    public Date getArrestDate() { return arrestDate; }
    public void setArrestDate(Date arrestDate) { this.arrestDate = arrestDate; }

}
