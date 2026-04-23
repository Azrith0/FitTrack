package com.example.fittrack;

import java.io.Serializable;

public class Workout implements Serializable {

    private int id;
    private String name;
    private String type;
    private int duration;   // minutes
    private int calories;
    private String date;
    private String notes;

    public Workout() {}

    public Workout(int id, String name, String type, int duration, int calories, String date, String notes) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.duration = duration;
        this.calories = calories;
        this.date = date;
        this.notes = notes;
    }

    // ---------- Getters ----------
    public int getId()          { return id; }
    public String getName()     { return name; }
    public String getType()     { return type; }
    public int getDuration()    { return duration; }
    public int getCalories()    { return calories; }
    public String getDate()     { return date; }
    public String getNotes()    { return notes; }

    // ---------- Setters ----------
    public void setId(int id)              { this.id = id; }
    public void setName(String name)       { this.name = name; }
    public void setType(String type)       { this.type = type; }
    public void setDuration(int duration)  { this.duration = duration; }
    public void setCalories(int calories)  { this.calories = calories; }
    public void setDate(String date)       { this.date = date; }
    public void setNotes(String notes)     { this.notes = notes; }
}
