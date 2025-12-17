<?xml version="1.0" encoding="UTF-8"?>
${"<!DOCTYPE mapper"}
PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
"http://mybatis.org/dtd/mybatis-3-mapper.dtd">
${"<mapper namespace="}"${mapperPackage}.${className}Mapper"${">"}

${'<resultMap id="BaseResultMap" type="'}${entityPackage}.${className}"${">"}
<#list fieldList as field>
    <#if field.primaryKey!false>
        ${'<id property="'}${field.name}${'"'} column="${field.columnName}" jdbcType="${field.xmlDbType}"${'/>'}
    <#else>
        ${'<result property="'}${field.name}${'"'} column="${field.columnName}" jdbcType="${field.xmlDbType}"${'/>'}
    </#if>
</#list>
${'</resultMap>'}

${'<sql id="Base_Column_List">'}
<#list fieldList as field>${field.columnName}<#if field_has_next>,</#if></#list>
${'</sql>'}
${'</mapper>'}
