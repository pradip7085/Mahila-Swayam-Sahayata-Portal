package com.mahila.portal.dto.shg;

import java.time.LocalDate;

public class ShgMemberDto {
    private Long id;
    private Long shgGroupId;
    private String fullName;
    private String roleInGroup;
    private String phone;
    private Integer age;
    private String aadhaarLastFour;
    private String skillArea;
    private boolean active;
    private LocalDate joinedDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getShgGroupId() { return shgGroupId; }
    public void setShgGroupId(Long shgGroupId) { this.shgGroupId = shgGroupId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRoleInGroup() { return roleInGroup; }
    public void setRoleInGroup(String roleInGroup) { this.roleInGroup = roleInGroup; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getAadhaarLastFour() { return aadhaarLastFour; }
    public void setAadhaarLastFour(String aadhaarLastFour) { this.aadhaarLastFour = aadhaarLastFour; }
    public String getSkillArea() { return skillArea; }
    public void setSkillArea(String skillArea) { this.skillArea = skillArea; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDate getJoinedDate() { return joinedDate; }
    public void setJoinedDate(LocalDate joinedDate) { this.joinedDate = joinedDate; }
}
