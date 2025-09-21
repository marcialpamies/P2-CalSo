package com.formandera.pr1.domain.model;

import java.util.Objects;

public final class Teacher {
	private final String id;
    private final String name;

    public Teacher(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String id() { return id; }
    public String name() { return name; }


    @Override public boolean equals(Object o){
        if (this == o) return true;
        if(!(o instanceof Teacher t)) return false;
        return Objects.equals(name, t.name);
    }
    @Override public int hashCode(){ return Objects.hash(name); }
}
