package ${dtoPackage};

import lombok.Data;

import java.io.Serializable;
<#list importPackageList as importPackage>import ${importPackage};${"\n"}</#list>
${"/**"}
${" * 更新${classComment}请求"}
${" */"}
@Data
public class ${className}UpdateRequest implements Serializable {

${"\tprivate static final long serialVersionUID = 1L;"}

<#list updatefieldList as field>
    ${"/**"}
    ${" * ${field.comment}"}
    ${" */"}
    private ${field.javaType} ${field.name};

</#list>
}
