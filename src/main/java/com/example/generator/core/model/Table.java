package com.example.generator.core.model;

import lombok.Data;

import java.util.List;


@Data
public class Table {

    private String name;

    private String comment;

    private List<Column> columnList;

}
