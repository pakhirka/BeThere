package com.example.bethere.database;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface SubjectDao {
    @Insert
    long insert(Subject subject);

    @Update
    void update(Subject subject);

    @Query("SELECT * FROM subjects ORDER BY name")
    List<Subject> getAllSubjects();

    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    Subject getSubjectById(long subjectId);
}
