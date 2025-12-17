package com.example.generator.core.model;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder
public class Column implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;

    private String comment;

    private String dbType;

    private Integer primaryKey;

}
