package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskManagerTest {

    @Test
    void test1() {
        TaskManager manager = new TaskManager();
        Task task1 = new Task("Task1", 10, System.currentTimeMillis());
        Task task2 = new Task("Task2", 20, System.currentTimeMillis());
        manager.addTask(task1);
        manager.addTask(task2);

        var actual = manager.getMostUrgentTask();
        assertEquals(actual.name(), "Task2");
    }

    @Test
    void test2() {
        TaskManager manager = new TaskManager();
        long timestamp = System.currentTimeMillis();
        Task task1 = new Task("Task1", 10, timestamp + 10000);
        Task task2 = new Task("Task2", 10, timestamp + 5000);
        Task task3 = new Task("Task3", 10, timestamp + 15000);
        manager.addTask(task1);
        manager.addTask(task2);
        manager.addTask(task3);

        var actual = manager.getMostUrgentTask();
        assertEquals(actual.name(), "Task2");
        manager.addTask(new Task("Task4", 10, timestamp));
        actual = manager.getMostUrgentTask();
        assertEquals(actual.name(), "Task4");
    }
}