package com.example.dynamic.job;

/**
 * 职位信息 DTO，映射 H2 表 jobs。
 */
public class JobRecord {
    private Long id;
    private String cityCode;
    private String cityName;
    private String title;
    private String company;

    public JobRecord() {
    }

    public JobRecord(Long id, String cityCode, String cityName, String title, String company) {
        this.id = id;
        this.cityCode = cityCode;
        this.cityName = cityName;
        this.title = title;
        this.company = company;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCityCode() {
        return cityCode;
    }

    public void setCityCode(String cityCode) {
        this.cityCode = cityCode;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }
}
