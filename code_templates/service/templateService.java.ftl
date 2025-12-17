package ${servicePackage};

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import ${dtoPackage}.${className}QueryRequest;
import ${entityPackage}.${className};
import ${voPackage}.${className}VO;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

${"/**"}
${" * ${classComment}服务"}
${" */"}
public interface ${className}Service extends IService<${className}> {

${"/**"}
${" * 获取${classComment} VO"}
${" *"}
${" * @param ${variableName}"}
${" * @param request"}
${" * @return"}
${" */"}
${className}VO to${className}VO(${className} ${variableName}, HttpServletRequest request);


${"/**"}
${" * 分页获取${classComment} VO"}
${" *"}
${" * @param ${variableName}List"}
${" * @return"}
${" */"}
List
<${className}VO> to${className}VOList(List<${className}> ${variableName}List, HttpServletRequest request);

    ${"/**"}
    ${" * 校验数据"}
    ${" *"}
    ${" * @param ${variableName}"}
    ${" * @param add 对创建的数据进行校验"}
    ${" */"}
    void valid${className}(${className} ${variableName}, boolean add);

    ${"/**"}
    ${" * 获取查询条件"}
    ${" *"}
    ${" * @param ${variableName}QueryRequest"}
    ${" * @return"}
    ${" */"}
    QueryWrapper<${className}> buildQueryWrapper(${className}QueryRequest ${variableName}QueryRequest);

    }
