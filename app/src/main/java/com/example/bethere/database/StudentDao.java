package com.example.bethere.database;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface StudentDao {
    @Insert
    long insert(Student student);

    @Update
    void update(Student student);

    @Query("SELECT * FROM students ORDER BY name")
    List<Student> getAllStudents();

    @Query("SELECT * FROM students WHERE groupName = :groupName ORDER BY name")
    List<Student> getStudentsByGroup(String groupName);

    @Query("SELECT * FROM students WHERE id = :studentId")
    Student getStudentById(long studentId);
}