package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskManagerTest {

    @Test
    void addUrgentTaskHappyPath() {
        TaskManager manager = new TaskManager();
        Task task1 = new Task("Task1", 10, System.currentTimeMillis());
        Task task2 = new Task("Task2", 20, System.currentTimeMillis());
        manager.addTask(task1);
        manager.addTask(task2);

        var actual = manager.getMostUrgentTask();
        assertEquals(actual.name(), "Task2");
    }
}