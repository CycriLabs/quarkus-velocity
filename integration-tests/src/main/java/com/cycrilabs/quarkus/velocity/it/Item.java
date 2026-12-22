package com.cycrilabs.quarkus.velocity.it;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class Item {
    private final String name;

    public Item(final String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
