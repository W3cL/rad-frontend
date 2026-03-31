package com.simats.radisafe.api;

public class HospitalSetupRequest {
    private String hospital;
    private String department;
    private String hospital_address;
    private String aerb_license;
    private int ct_units;
    private int xray_units;
    private String admin_contact;

    public HospitalSetupRequest(String hospital, String department, String hospital_address, 
                               String aerb_license, int ct_units, int xray_units, String admin_contact) {
        this.hospital = hospital;
        this.department = department;
        this.hospital_address = hospital_address;
        this.aerb_license = aerb_license;
        this.ct_units = ct_units;
        this.xray_units = xray_units;
        this.admin_contact = admin_contact;
    }

    // Getters and Setters
    public String getHospital() { return hospital; }
    public void setHospital(String hospital) { this.hospital = hospital; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getHospitalAddress() { return hospital_address; }
    public void setHospitalAddress(String hospital_address) { this.hospital_address = hospital_address; }
    public String getAerbLicense() { return aerb_license; }
    public void setAerbLicense(String aerb_license) { this.aerb_license = aerb_license; }
    public int getCtUnits() { return ct_units; }
    public void setCtUnits(int ct_units) { this.ct_units = ct_units; }
    public int getXrayUnits() { return xray_units; }
    public void setXrayUnits(int xray_units) { this.xray_units = xray_units; }
    public String getAdminContact() { return admin_contact; }
    public void setAdminContact(String admin_contact) { this.admin_contact = admin_contact; }
}
