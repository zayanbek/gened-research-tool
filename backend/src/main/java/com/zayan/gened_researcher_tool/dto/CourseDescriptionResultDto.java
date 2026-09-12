package com.zayan.gened_researcher_tool.dto;

import com.zayan.gened_researcher_tool.entity.DistinctCourse;

import java.util.List;

public class CourseDescriptionResultDto {

    private String subject;
    private Integer number;
    private String title;
    private String description;
    private String creditHours;
    private String sectionInfo;
    private String sectionTitle;
    private String sectionCreditHours;
    private List<GpaHistoryDto> gpaHistory;
    private List<TeacherInformationDto> teacherInformation;

    public CourseDescriptionResultDto() {
    }

    public CourseDescriptionResultDto(DistinctCourse course, List<GpaHistoryDto> gpaHistory, List<TeacherInformationDto> teacherInformation) {
        this.subject = course.getSubject();
        this.number = course.getNumber();
        this.title = course.getCourseTitle();
        this.description = course.getDescription();
        this.creditHours = course.getCreditHours();
        this.sectionInfo = course.getSectionInfo();
        this.sectionTitle = course.getSectionTitle();
        this.sectionCreditHours = course.getSectionCreditHours();
        this.gpaHistory = gpaHistory;
        this.teacherInformation = teacherInformation;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCreditHours() {
        return creditHours;
    }

    public void setCreditHours(String creditHours) {
        this.creditHours = creditHours;
    }

    public String getSectionInfo() {
        return sectionInfo;
    }

    public void setSectionInfo(String sectionInfo) {
        this.sectionInfo = sectionInfo;
    }

    public String getSectionTitle() {
        return sectionTitle;
    }

    public void setSectionTitle(String sectionTitle) {
        this.sectionTitle = sectionTitle;
    }

    public String getSectionCreditHours() {
        return sectionCreditHours;
    }

    public void setSectionCreditHours(String sectionCreditHours) {
        this.sectionCreditHours = sectionCreditHours;
    }

    public List<GpaHistoryDto> getGpaHistory() {
        return gpaHistory;
    }

    public void setGpaHistory(List<GpaHistoryDto> gpaHistory) {
        this.gpaHistory = gpaHistory;
    }

    public List<TeacherInformationDto> getTeacherInformation() {
        return teacherInformation;
    }

    public void setTeacherInformation(List<TeacherInformationDto> teacherInformation) {
        this.teacherInformation = teacherInformation;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
