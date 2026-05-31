package com.example;

import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * Описание задачи
 * Нужно реализовать систему управления приоритетными задачами, которая позволяет добавлять задачи, извлекать самую важную и
 * выбирать «задачу дня» случайным образом.
 * Требования к решению
 * 1. Реализуйте класс TaskManager, который работает со списком объектов Task. Каждый объект Task содержит текст (название задачи) и уровень приоритета (целое число).
 * 2. Реализуйте метод addTask(Task task), который добавляет новую задачу в список.
 * 3. Реализуйте метод getMostUrgentTask(), который возвращает и удаляет из списка задачу с самым высоким приоритетом (наибольшее число). Если приоритеты равны, удаляется та, что была добавлена раньше.
 * 4. Реализуйте метод getRandomTask(), который возвращает случайную задачу из текущего списка, не удаляя её.
 * */
public class TaskManager {
    private final PriorityQueue<Task> tasks = new PriorityQueue<>();
    private final Random rnd = new Random();

    public synchronized void addTask(Task task) {
        if (task == null) throw new IllegalArgumentException("Wrong task");
        tasks.add(task);
    }

    public synchronized Task getMostUrgentTask() {
        if (tasks.isEmpty()) return null;
        return tasks.poll();
    }

    public synchronized Task getRandomTask() {
        if (tasks.isEmpty()) return null;
        var size = tasks.size();
        var idx = rnd.nextInt(size);
        Task[] arr = tasks.toArray(new Task[size]);
        return arr[idx];
    }

    public List<Task> getTasks() {
        return tasks.stream().toList();
    }
}
