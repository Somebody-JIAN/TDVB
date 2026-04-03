package cn.tdvb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class UserPermission extends BaseEntity {

    @Column(nullable = false, unique = true, length = 16)
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}

