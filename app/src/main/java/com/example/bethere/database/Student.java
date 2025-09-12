package com.example.bethere.database;
import androidx.room.Entity;
import androidx.room.PrimaryKey;


@Entity(tableName = "students")
public class Student {
    @PrimaryKey(autoGenerate = true)
    private long id;

    private String name;
    private String groupName;

    public Student(String name, String groupName) {
        this.name = name;
        this.groupName = groupName;
    }

    // Getters and setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
}
