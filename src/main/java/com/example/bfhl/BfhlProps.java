package com.example.bfhl;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bfh")
public class BfhlProps {
    private String name;
    private String regNo;
    private String email;
    private String solutionOdd;
    private String solutionEven;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSolutionOdd() { return solutionOdd; }
    public void setSolutionOdd(String solutionOdd) { this.solutionOdd = solutionOdd; }

    public String getSolutionEven() { return solutionEven; }
    public void setSolutionEven(String solutionEven) { this.solutionEven = solutionEven; }
}
