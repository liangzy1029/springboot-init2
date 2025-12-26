package com.example.excel.annotation;

import com.example.springbootinit.model.enums.DictIntEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelDictIntEnum {

    Class<? extends DictIntEnum> value();

}
