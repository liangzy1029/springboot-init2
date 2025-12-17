package ${entityPackage};

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
<#list importPackageList as importPackage>import ${importPackage};${"\n"}</#list>
${"/**"}
${" * ${classComment}视图"}
${" */"}
@Data
@TableName(value = "${tableName}")
public class ${className} implements Serializable {

${"\t@TableField(exist = false)"}
${"\tprivate static final long serialVersionUID = 1L;"}

<#list fieldList as field>
    ${"/**"}
    ${" * ${field.comment}"}
    ${" */"}
    <#if field.primaryKey!false>
        @TableId(value = "${field.columnName}", type = IdType.ASSIGN_ID)
    </#if>
    <#if field.logic!false>
        @TableLogic
    </#if>
    private ${field.javaType} ${field.name};

</#list>
}
