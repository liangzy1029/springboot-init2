package com.example.generator.core.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.nio.file.Paths;

@Getter
@AllArgsConstructor
public enum TemplatePathEnum {

    CONTROLLER(Paths.get(System.getProperty("user.dir"), "code-generator-templates", "controller", "templateController.java.txt").toString()),
    SERVICE(Paths.get(System.getProperty("user.dir"), "code-generator-templates", "service", "templateService.java.txt").toString()),
    SERVICE_IMPL(Paths.get(System.getProperty("user.dir"), "code-generator-templates", "service", "templateServiceImpl.java.txt").toString()),
    MAPPER(Paths.get(System.getProperty("user.dir"), "code-generator-templates", "mapper", "templateMapper.java.txt").toString()),
    MAPPER_XML(Paths.get(System.getProperty("user.dir"), "code-generator-templates", "mapper", "templateMapper.xml.txt").toString()),
    ENTITY(Paths.get(System.getProperty("user.dir"), "code-generator-templates", "model/entity", "template.java.txt").toString()),
    ADD_DTO(Paths.get(System.getProperty("user.dir"), "code-generator-templates", "model/dto", "templateAddRequest.java.txt").toString()),
    UPDATE_DTO(Paths.get(System.getProperty("user.dir"), "code-generator-templates", "model/dto", "templateUpdateRequest.java.txt").toString()),
    QUERY_DTO(Paths.get(System.getProperty("user.dir"), "code-generator-templates", "model/dto", "templateQueryRequest.java.txt").toString()),
    VO(Paths.get(System.getProperty("user.dir"), "code-generator-templates", "model/vo", "templateVO.java.txt").toString());

    private final String path;
}
