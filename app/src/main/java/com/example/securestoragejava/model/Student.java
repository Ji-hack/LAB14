package com.example.securestoragejava.model;

public class Student {
    public final int    id;
    public final String name;
    public final int    age;

    private Student(int id, String name, int age) {
        this.id   = id;
        this.name = name;
        this.age  = age;
    }

    /** Factory method — preferred over direct constructor. */
    public static Student build(int id, String name, int age) {
        return new Student(id, name, age);
    }

    @Override
    public String toString() {
        return "Student[id=" + id + ", name=" + name + ", age=" + age + "]";
    }
}
