package com.unicorn.unicornmcpserver;

public class Unicorn {
    private String id;
    private String name;
    private String age;
    private String type;
    private String size;

    public Unicorn () {}

    public Unicorn(String id, String name, String age, String type, String size) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.type = type;
        this.size = size;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }
}
