package com.example;

record Task(String name, int weight, long timestamp) implements Comparable<Task> {
    @Override
    public int compareTo(Task o) {
        // TODO: implement timestamp
        var weightCompareResult = Integer.compare(o.weight, this.weight);
        return weightCompareResult == 0 ? Long.compare(this.timestamp, o.timestamp) : weightCompareResult;
    }
}
