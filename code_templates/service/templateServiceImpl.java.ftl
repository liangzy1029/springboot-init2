package ${serviceImplPackage};

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import ${parentPackage}.constant.CommonConstant;
import ${parentPackage}.exception.ErrorCode;
import ${parentPackage}.exception.ThrowUtils;
import ${mapperPackage}.${className}Mapper;
import ${dtoPackage}.${className}QueryRequest;
import ${entityPackage}.${className};
import ${voPackage}.${className}VO;
import ${servicePackage}.${className}Service;
import ${servicePackage}.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

<#list importPackageList as importPackage>
    import ${importPackage};
</#list>
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

${"/**"}
${" * ${classComment}服务实现"}
${" */"}
@Slf4j
@Service
public class ${className}ServiceImpl extends ServiceImpl
<${className}Mapper, ${className}> implements ${className}Service {

@Override
public ${className}VO to${className}VO(${className} ${variableName}, HttpServletRequest request) {
if (${variableName} == null) {
return null;
}
${className}VO ${variableName}VO = new ${className}VO();
BeanUtils.copyProperties(${variableName}, ${variableName}VO);
return ${variableName}VO;
}

@Override
public List
<${className}VO> to${className}VOList(List<${className}> ${variableName}List, HttpServletRequest request) {
    if (CollUtil.isEmpty(${variableName}List)) {
    return new ArrayList<>();
    }
    return ${variableName}List.stream().map(${variableName} -> this.to${className}VO(${variableName},
    request)).collect(Collectors.toList());
    }

    @Override
    public void valid${className}(${className} ${variableName}, boolean add) {
    ThrowUtils.throwIf(${variableName} == null, ErrorCode.PARAMS_ERROR);
    <#list fieldList as field>
        <#if field.javaType != "Boolean">
            ${field.javaType} ${field.name} = ${variableName}.get${field.upperName}();
        </#if>
        <#if field.javaType == "Boolean">
            ${field.javaType} ${field.name} = ${variableName}.is${field.upperName}();
        </#if>
    </#list>

    // 1. 添加时，参数的非空校验
    if (add) {
    <#list fieldList as field>
        <#if field.javaType == "String">
            ThrowUtils.throwIf(StrUtil.isBlank(${field.name}), ErrorCode.PARAMS_ERROR, "${field.name}${" 不能为空"}");
        </#if>
        <#if field.javaType == "LocalDateTime">
            ThrowUtils.throwIf(${field.name} == null, ErrorCode.PARAMS_ERROR, "${field.name}${" 不能为空"}");
        </#if>
        <#if field.javaType == "Long" || field.javaType == "Integer">
            ThrowUtils.throwIf(${field.name} == null, ErrorCode.PARAMS_ERROR, "${field.name}${" 不能为空"}");
        </#if>
    </#list>
    }
    // 2. 添加、更新，都会校验

    }

    @Override
    public QueryWrapper<${className}> buildQueryWrapper(${className}QueryRequest ${variableName}QueryRequest) {
    ThrowUtils.throwIf(${variableName}QueryRequest == null, ErrorCode.PARAMS_ERROR, "请求参数为空");
    <#list queryfieldList as field>
        <#if field.javaType != "Boolean">
            ${field.javaType} ${field.name} = ${variableName}QueryRequest.get${field.upperName}();
        </#if>
        <#if field.javaType == "Boolean">
            ${field.javaType} ${field.name} = ${variableName}QueryRequest.is${field.upperName}();
        </#if>
    </#list>
    String sortField = ${variableName}QueryRequest.getSortField();
    String sortOrder = ${variableName}QueryRequest.getSortOrder();
    // 1. 参数校验
    <#list queryfieldList as field>
        <#if field.primaryKey!false>
            ThrowUtils.throwIf(${field.name} != null && ${field.name} <= 0, ErrorCode.PARAMS_ERROR, "参数非法");
        </#if>
    </#list>
    // 2. 封装条件
    return Wrappers.query(${className}.class)
    <#list queryfieldList as field>
        <#if field.javaType == "Long" || field.javaType == "Integer" || field.javaType == "Double" || field.javaType == "BigDecimal">
            .eq(${field.name} != null, "${field.columnName}", ${field.name})
        </#if>
        <#if field.javaType == "String">
            .like(StrUtil.isNotBlank(${field.name}), "${field.columnName}", ${field.name})
        </#if>
    </#list>
    .orderBy(StrUtil.isNotBlank(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC), sortField);
    }

    }
