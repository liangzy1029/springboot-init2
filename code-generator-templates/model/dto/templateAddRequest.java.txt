package ${dtoPackage};

import lombok.Data;

import java.io.Serializable;
<#list importPackageList as importPackage>import ${importPackage};${"\n"}</#list>
${"/**"}
${" * 创建${classComment}请求"}
${" */"}
@Data
public class ${className}AddRequest implements Serializable {

${"\tprivate static final long serialVersionUID = 1L;"}

<#list addFieldList as field>
    ${"/**"}
    ${" * ${field.comment}"}
    ${" */"}
    private ${field.javaType} ${field.name};

</#list>
}
