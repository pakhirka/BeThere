package com.example.bethere;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.LiveData;

import android.content.Intent;
import android.net.wifi.WifiManager;
import android.text.format.Formatter;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bethere.webserver.WebServerService;
import com.example.bethere.database.*;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private TextView statusTextView;
    private TextView ipAddressTextView;

    // DataBase
    private static final String TAG = "AttendanceDB";
    private AppDatabase database;
    private StudentDao studentDao;
    private SubjectDao subjectDao;
    private AttendanceDao attendanceDao;

    // Executor для выполнения операций с базой данных в фоновом потоке
    private final Executor databaseExecutor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Инициализация базы данных
        database = AppDatabase.getDatabase(this);
        studentDao = database.studentDao();
        subjectDao = database.subjectDao();
        attendanceDao = database.attendanceDao();
        // Добавление тестовых данных
        addTestData();

        // Вывод всех данных в Logcat
        logAllData();



        statusTextView = findViewById(R.id.status_text);
        ipAddressTextView = findViewById(R.id.ip_address_text);

        // Получаем IP-адрес устройства в локальной сети
        WifiManager wm = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        String ipAddress = Formatter.formatIpAddress(wm.getConnectionInfo().getIpAddress());


        ipAddressTextView.setText("IP-адрес: " + ipAddress);
        statusTextView.setText("Статус: Сервер не запущен");

        // Запуск сервера
        findViewById(R.id.start_button).setOnClickListener(v -> startServer());

        // Остановка сервера
        findViewById(R.id.stop_button).setOnClickListener(v -> stopServer());
    }

    private void startServer() {
        try {
            Intent serviceIntent = new Intent(this, WebServerService.class);
            startService(serviceIntent);
            statusTextView.setText("Статус: Сервер запущен");
            Toast.makeText(this, "Сервер запущен", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            statusTextView.setText("Ошибка запуска: " + e.getMessage());
        }
    }

    private void stopServer() {
        try {
            Intent serviceIntent = new Intent(this, WebServerService.class);
            stopService(serviceIntent);
            statusTextView.setText("Статус: Сервер остановлен");
            Toast.makeText(this, "Сервер остановлен", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            statusTextView.setText("Ошибка остановки: " + e.getMessage());
        }
    }
    private void addTestData() {
        databaseExecutor.execute(() -> {
            Log.d(TAG, "Добавление тестовых данных...");

            // Добавление студентов
            Student student1 = new Student("Иван Иванов", "Группа 1");
            Student student2 = new Student("Петр Петров", "Группа 1");
            Student student3 = new Student("Мария Сидорова", "Группа 2");

            long studentId1 = studentDao.insert(student1);
            long studentId2 = studentDao.insert(student2);
            long studentId3 = studentDao.insert(student3);

            // Добавление предметов
            Subject subject1 = new Subject("Математика");
            Subject subject2 = new Subject("Физика");

            long subjectId1 = subjectDao.insert(subject1);
            long subjectId2 = subjectDao.insert(subject2);

            // Добавление посещаемости
            long currentDate = System.currentTimeMillis();
            long yesterday = currentDate - 24 * 60 * 60 * 1000;

            // Посещаемость на математике сегодня
            Attendance attendance1 = new Attendance(studentId1, subjectId1, currentDate, true);
            Attendance attendance2 = new Attendance(studentId2, subjectId1, currentDate, false);
            Attendance attendance3 = new Attendance(studentId3, subjectId1, currentDate, true);

            // Посещаемость на физике вчера
            Attendance attendance4 = new Attendance(studentId1, subjectId2, yesterday, true);
            Attendance attendance5 = new Attendance(studentId2, subjectId2, yesterday, true);
            Attendance attendance6 = new Attendance(studentId3, subjectId2, yesterday, false);

            attendanceDao.insert(attendance1);
            attendanceDao.insert(attendance2);
            attendanceDao.insert(attendance3);
            attendanceDao.insert(attendance4);
            attendanceDao.insert(attendance5);
            attendanceDao.insert(attendance6);

            Log.d(TAG, "Тестовые данные добавлены");
        });
    }

    private void logAllData() {
        databaseExecutor.execute(() -> {
            try {
                // Даем время для добавления данных
                Thread.sleep(1000);

                Log.d(TAG, "=== ВЫВОД ДАННЫХ ИЗ БАЗЫ ===");

                // Вывод всех студентов
                Log.d(TAG, "СПИСОК СТУДЕНТОВ:");
                List<Student> students = studentDao.getAllStudents();
                for (Student student : students) {
                    Log.d(TAG, student.toString());
                }

                // Вывод всех предметов
                Log.d(TAG, "СПИСОК ПРЕДМЕТОВ:");
                List<Subject> subjects = subjectDao.getAllSubjects();
                for (Subject subject : subjects) {
                    Log.d(TAG, subject.toString());
                }

                // Вывод посещаемости по математике за сегодня
                long currentDate = System.currentTimeMillis();
                List<Subject> mathSubjects = subjectDao.getAllSubjects();
                long mathSubjectId = -1;

                for (Subject subject : mathSubjects) {
                    if ("Математика".equals(subject.getName())) {
                        mathSubjectId = subject.getId();
                        break;
                    }
                }

                if (mathSubjectId != -1) {
                    Log.d(TAG, "ПОСЕЩАЕМОСТЬ ПО МАТЕМАТИКЕ ЗА СЕГОДНЯ:");
                    List<AttendanceDao.AttendanceWithStudent> mathAttendance =
                            attendanceDao.getAttendanceWithStudents(mathSubjectId, currentDate);

                    for (AttendanceDao.AttendanceWithStudent attendance : mathAttendance) {
                        Log.d(TAG, attendance.toString());
                    }

                    // Статистика посещаемости для каждого студента
                    Log.d(TAG, "СТАТИСТИКА ПОСЕЩАЕМОСТИ ПО МАТЕМАТИКЕ:");
                    for (Student student : students) {
                        int totalClasses = attendanceDao.getTotalClassesCount(student.getId(), mathSubjectId);
                        int attendedClasses = attendanceDao.getAttendanceCount(student.getId(), mathSubjectId);

                        double attendanceRate = totalClasses > 0 ? (double) attendedClasses / totalClasses * 100 : 0;

                        Log.d(TAG, String.format("%s: посещено %d из %d занятий (%.1f%%)",
                                student.getName(),
                                attendedClasses, totalClasses, attendanceRate));
                    }
                }

                // Вывод всей посещаемости
                Log.d(TAG, "ВСЯ ПОСЕЩАЕМОСТЬ:");
                for (Student student : students) {
                    for (Subject subject : subjects) {
                        List<Attendance> studentAttendance =
                                attendanceDao.getAttendanceForStudentAndSubject(student.getId(), subject.getId());

                        for (Attendance attendance : studentAttendance) {
                            Log.d(TAG, String.format("%s на %s: %s",
                                    student.getName(),
                                    subject.getName(),
                                    attendance.isPresent() ? "присутствовал" : "отсутствовал"));
                        }
                    }
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
    }

    // Методы для работы с базой данных
    private void addStudent(Student student) {
        databaseExecutor.execute(() -> {
            long id = studentDao.insert(student);
            Log.d(TAG, "Добавлен студент с ID: " + id);
        });
    }

    private void addSubject(Subject subject) {
        databaseExecutor.execute(() -> {
            long id = subjectDao.insert(subject);
            Log.d(TAG, "Добавлен предмет с ID: " + id);
        });
    }

    private void addAttendance(Attendance attendance) {
        databaseExecutor.execute(() -> {
            long id = attendanceDao.insert(attendance);
            Log.d(TAG, "Добавлена запись о посещаемости с ID: " + id);
        });
    }

    private void updateStudent(Student student) {
        databaseExecutor.execute(() -> {
            studentDao.update(student);
            Log.d(TAG, "Обновлен студент с ID: " + student.getId());
        });
    }

    private void updateSubject(Subject subject) {
        databaseExecutor.execute(() -> {
            subjectDao.update(subject);
            Log.d(TAG, "Обновлен предмет с ID: " + subject.getId());
        });
    }

    private void updateAttendance(Attendance attendance) {
        databaseExecutor.execute(() -> {
            attendanceDao.update(attendance);
            Log.d(TAG, "Обновлена запись о посещаемости с ID: " + attendance.getId());
        });
    }
}