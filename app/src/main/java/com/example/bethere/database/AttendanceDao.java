package com.example.bethere.database;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface AttendanceDao {
    @Insert
    long insert(Attendance attendance);

    @Update
    void update(Attendance attendance);

    @Query("SELECT * FROM attendance WHERE studentId = :studentId AND subjectId = :subjectId AND date = :date")
    Attendance getAttendance(long studentId, long subjectId, long date);

    @Query("SELECT * FROM attendance WHERE studentId = :studentId AND subjectId = :subjectId ORDER BY date DESC")
    List<Attendance> getAttendanceForStudentAndSubject(long studentId, long subjectId);

    @Query("SELECT * FROM attendance WHERE subjectId = :subjectId AND date = :date")
    List<Attendance> getAttendanceForSubjectAndDate(long subjectId, long date);

    @Query("SELECT COUNT(*) FROM attendance WHERE studentId = :studentId AND subjectId = :subjectId AND present = 1")
    Integer getAttendanceCount(long studentId, long subjectId);

    @Query("SELECT COUNT(*) FROM attendance WHERE studentId = :studentId AND subjectId = :subjectId")
    Integer getTotalClassesCount(long studentId, long subjectId);

    @Query("SELECT a.*, s.name FROM attendance a " +
            "INNER JOIN students s ON a.studentId = s.id " +
            "WHERE a.subjectId = :subjectId AND a.date = :date " +
            "ORDER BY s.name")
    List<AttendanceWithStudent> getAttendanceWithStudents(long subjectId, long date);

    static class AttendanceWithStudent {
        public long id;
        public long studentId;
        public long subjectId;
        public long date;
        public boolean present;
        public String notes;
        public String name;

    }
}
