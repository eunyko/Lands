package com.nyko.lands.core.backend.database;

public interface Database {

    void load();

    void unload();

    boolean isAvailable();
}
