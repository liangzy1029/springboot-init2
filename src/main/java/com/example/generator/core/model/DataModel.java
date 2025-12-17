package com.example.generator.core.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataModel implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    private String tableName;

    private String className;

    private String classComment;

    private String variableName;

    private List<Field> fieldList;

    private List<Field> addFieldList;

    private List<Field> updatefieldList;

    private List<Field> queryfieldList;

    private List<Field> vofieldList;

    private Set<String> importPackageList;

    private String parentPackage;

    private String controllerPackage;

    private String servicePackage;

    private String serviceImplPackage;

    private String mapperPackage;

    private String entityPackage;

    private String dtoPackage;

    private String voPackage;

    @Override
    public DataModel clone() {
        try {
            return (DataModel) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
