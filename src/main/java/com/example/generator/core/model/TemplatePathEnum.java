package com.example.generator.core.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.nio.file.Paths;

@Getter
@AllArgsConstructor
public enum TemplatePathEnum {

    CONTROLLER(Paths.get(System.getProperty("user.dir"), "code_templates", "controller", "templateController.java.ftl").toString()),
    SERVICE(Paths.get(System.getProperty("user.dir"), "code_templates", "service", "templateService.java.ftl").toString()),
    SERVICE_IMPL(Paths.get(System.getProperty("user.dir"), "code_templates", "service", "templateServiceImpl.java.ftl").toString()),
    MAPPER(Paths.get(System.getProperty("user.dir"), "code_templates", "mapper", "templateMapper.java.ftl").toString()),
    MAPPER_XML(Paths.get(System.getProperty("user.dir"), "code_templates", "mapper", "templateMapper.xml.ftl").toString()),
    ENTITY(Paths.get(System.getProperty("user.dir"), "code_templates", "model/entity", "template.java.ftl").toString()),
    ADD_DTO(Paths.get(System.getProperty("user.dir"), "code_templates", "model/dto", "templateAddRequest.java.ftl").toString()),
    UPDATE_DTO(Paths.get(System.getProperty("user.dir"), "code_templates", "model/dto", "templateUpdateRequest.java.ftl").toString()),
    QUERY_DTO(Paths.get(System.getProperty("user.dir"), "code_templates", "model/dto", "templateQueryRequest.java.ftl").toString()),
    VO(Paths.get(System.getProperty("user.dir"), "code_templates", "model/vo", "templateVO.java.ftl").toString());

    private final String path;
}
