package com.example.attendancemanagementsystem.models;

import com.google.gson.annotations.SerializedName;

public class ClassModel {
    @SerializedName("id")
    private String id;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("section")
    private String section;

    public ClassModel(String id, String name, String section) {
        this.id = id;
        this.name = name;
        this.section = section;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
    
    @Override
    public String toString() {
        return name + " (" + section + ")";
    }
}
