package com.example.todoapp;

public class Task {
    private String desc;
    private boolean done;

    public Task(){}
    public Task(String description) {
        this.desc = description;
        this.done = false;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public boolean isDone() {
        return done;
    }
    public void setDone(boolean done){
        this.done = done;
    }

    public void toggleDone() {
        this.done = !this.done;
    }
}
