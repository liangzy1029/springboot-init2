package ${dtoPackage};

import ${parentPackage}.common.BaseQueryRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
<#list importPackageList as importPackage>import ${importPackage};${"\n"}</#list>
${"/**"}
${" * ${classComment}查询${classComment}请求"}
${" */"}
@Data
@EqualsAndHashCode(callSuper = true)
public class ${className}QueryRequest extends BaseQueryRequest implements Serializable {

${"\tprivate static final long serialVersionUID = 1L;"}

<#list queryfieldList as field>
    ${"/**"}
    ${" * ${field.comment}"}
    ${" */"}
    private ${field.javaType} ${field.name};

</#list>
}
