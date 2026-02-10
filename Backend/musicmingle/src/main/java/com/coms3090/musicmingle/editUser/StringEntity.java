package com.coms3090.musicmingle.editUser;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class StringEntity {
    @Id
    String string;

    public StringEntity(String string){
        this.string = string;
    }

    @Override
    public String toString() {
        return string;
    }

    public String getString(){
        return  string;
    }
}
