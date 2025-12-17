package com.example.springbootinit.annotation;

import com.example.springbootinit.model.enums.DictStrEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelDictStrEnum {

    Class<? extends DictStrEnum> value();

}
