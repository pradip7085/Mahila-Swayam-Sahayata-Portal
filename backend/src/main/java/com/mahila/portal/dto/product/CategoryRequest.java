package com.mahila.portal.dto.product;

import jakarta.validation.constraints.NotBlank;

public class CategoryRequest {
    @NotBlank(message = "English category name is required")
    private String nameEn;

    @NotBlank(message = "Marathi category name is required")
    private String nameMr;

    private String description;
    private String iconName = "bi-tag";
    private boolean active = true;

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }
    public String getNameMr() { return nameMr; }
    public void setNameMr(String nameMr) { this.nameMr = nameMr; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
