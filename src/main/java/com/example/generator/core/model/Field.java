package com.example.generator.core.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Field implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;

    private String comment;

    private String javaType;

    private String columnName;

    private String dbType;

    private String xmlDbType;

    private Boolean primaryKey;

    private Boolean logic;

    private String upperName;

    private String lowerName;

}
