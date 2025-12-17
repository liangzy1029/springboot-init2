package ${mapperPackage};

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import ${entityPackage}.${className};
import org.apache.ibatis.annotations.Mapper;

/**
* ${classComment}数据库操作
*/
@Mapper
public interface ${className}Mapper extends BaseMapper<${className}> {

}
