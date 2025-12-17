package ${controllerPackage};

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import ${parentPackage}.common.BaseResponse;
import ${parentPackage}.common.DeleteRequest;
import ${parentPackage}.common.PageResponse;
import ${parentPackage}.common.ResultUtils;
import ${parentPackage}.constant.CommonConstant;
import ${parentPackage}.exception.BusinessException;
import ${parentPackage}.exception.ErrorCode;
import ${parentPackage}.exception.ThrowUtils;
import ${dtoPackage}.${className}AddRequest;
import ${dtoPackage}.${className}QueryRequest;
import ${dtoPackage}.${className}UpdateRequest;
import ${entityPackage}.${className};
import ${entityPackage}.User;
import ${voPackage}.${className}VO;
import ${servicePackage}.${className}Service;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

${"/**"}
${" * ${classComment}接口"}
${" */"}
@Slf4j
@RestController
@RequestMapping("/${variableName}")
public class ${className}Controller {

@Resource
private ${className}Service ${variableName}Service;

// region 增删改查

/**
* 创建${classComment}
*
* @param ${variableName}AddRequest
* @return
*/
@PostMapping("/add")
public BaseResponse${"<Long>"} add${className}(@RequestBody ${className}AddRequest ${variableName}AddRequest) {
ThrowUtils.throwIf(${variableName}AddRequest == null, ErrorCode.PARAMS_ERROR);
${className} ${variableName} = new ${className}();
BeanUtils.copyProperties(${variableName}AddRequest, ${variableName});
// 1.数据校验
${variableName}Service.valid${className}(${variableName}, true);
boolean result = ${variableName}Service.save(${variableName});
ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
return ResultUtils.success(${variableName}.getId());
}

/**
* 删除${classComment}
*
* @param deleteRequest
* @param request
* @return
*/
@PostMapping("/delete")
public BaseResponse${"<Boolean>"} delete${className}(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
if (deleteRequest == null || deleteRequest.getId() == null || deleteRequest.getId() <= 0) {
throw new BusinessException(ErrorCode.PARAMS_ERROR);
}
long id = deleteRequest.getId();
boolean result = ${variableName}Service.removeById(id);
ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
return ResultUtils.success(true);
}

/**
* 更新${classComment}
*
* @param ${variableName}UpdateRequest
* @return
*/
@PostMapping("/update")
public BaseResponse${"<Boolean>"} update${className}(@RequestBody ${className}UpdateRequest ${variableName}UpdateRequest) {
if (${variableName}UpdateRequest == null || ${variableName}UpdateRequest.getId() == null || ${variableName}UpdateRequest.getId() <= 0) {
throw new BusinessException(ErrorCode.PARAMS_ERROR);
}
${className} ${variableName} = new ${className}();
BeanUtils.copyProperties(${variableName}UpdateRequest, ${variableName});
// 1. 校验参数
${variableName}Service.valid${className}(${variableName}, false);
// 2. 判断是否存在
long id = ${variableName}UpdateRequest.getId();
${className} old${className} = ${variableName}Service.getById(id);
ThrowUtils.throwIf(old${className} == null, ErrorCode.NOT_FOUND_ERROR);
boolean result = ${variableName}Service.updateById(${variableName});
ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
return ResultUtils.success(true);
}

/**
* 根据 id 获取${classComment}
*
* @param id
* @param request
* @return
*/
@GetMapping("/get/vo")
public BaseResponse${"<"}${className}VO${">"} get${className}VO(long id, HttpServletRequest request) {
ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
${className} ${variableName} = ${variableName}Service.getById(id);
ThrowUtils.throwIf(${variableName} == null, ErrorCode.NOT_FOUND_ERROR);
return ResultUtils.success(${variableName}Service.to${className}VO(${variableName}, request));
}

/**
* 获取${classComment}列表
*
* @param ${variableName}QueryRequest
* @param request
* @return
*/
@PostMapping("/list/vo")
public BaseResponse${"<List<"}${className}VO${">>"} list${className}VO(@RequestBody ${className}QueryRequest ${variableName}QueryRequest, HttpServletRequest request) {
ThrowUtils.throwIf(${variableName}QueryRequest == null, ErrorCode.PARAMS_ERROR);
Long size = ${variableName}QueryRequest.getSize();
QueryWrapper<${className}> queryWrapper = ${variableName}Service.buildQueryWrapper(${variableName}QueryRequest);
if (size != null && size > 0) {
queryWrapper.lambda().last(String.format(" limit %d ", size));
}
List<${className}> ${variableName}List = ${variableName}Service.list(queryWrapper);
return ResultUtils.success(${variableName}Service.to${className}VOList(${variableName}List, request));
}

/**
* 分页获取${classComment}
*
* @param ${variableName}QueryRequest
* @param request
* @return
*/
@PostMapping("/page/vo")
public BaseResponse${"<PageResponse<"}${className}VO${">>"} page${className}VO(@RequestBody ${className}QueryRequest ${variableName}QueryRequest, HttpServletRequest request) {
ThrowUtils.throwIf(${variableName}QueryRequest == null, ErrorCode.PARAMS_ERROR);
Long current = ${variableName}QueryRequest.getCurrent();
Long size = ${variableName}QueryRequest.getSize();
ThrowUtils.throwIf(current == null || current <= 0, ErrorCode.PARAMS_ERROR);
ThrowUtils.throwIf(size == null || size <= 0, ErrorCode.PARAMS_ERROR);
// 限制爬虫
ThrowUtils.throwIf(size > CommonConstant.USER_PAGE_SIZE_LIMIT, ErrorCode.PARAMS_ERROR);
Page<${className}> ${variableName}Page = ${variableName}Service.page(new Page<>(current, size), ${variableName}Service.buildQueryWrapper(${variableName}QueryRequest));
List
<${className}VO> ${variableName}VOList = ${variableName}Service.to${className}VOList(${variableName}Page.getRecords(),
    request);
    PageResponse
    <${className}VO> ${variableName}VOPageResponses = PageResponse.of(current, size, ${variableName}
        Page.getTotal(), ${variableName}VOList);
        return ResultUtils.success(${variableName}VOPageResponses);
        }

        // endregion

        }
