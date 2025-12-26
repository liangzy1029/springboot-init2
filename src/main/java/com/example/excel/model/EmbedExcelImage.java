package com.example.excel.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class EmbedExcelImage implements Serializable, Cloneable {

    private static final long serialVersionUID = 1L;

    private List<Cell> cellList;

    private String dispimgId;

    private String rEmbed;

    private String imagePath;

    @Override
    public EmbedExcelImage clone() {
        try {
            return (EmbedExcelImage) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

}
