package ${voPackage};

import lombok.Data;

import java.io.Serializable;
<#list importPackageList as importPackage>import ${importPackage};${"\n"}</#list>
${"/**"}
${" * ${classComment}视图"}
${" */"}
@Data
public class ${className}VO implements Serializable {

${"\tprivate static final long serialVersionUID = 1L;"}

<#list vofieldList as field>
    ${"/**"}
    ${" * ${field.comment}"}
    ${" */"}
    private ${field.javaType} ${field.name};

</#list>
}
