package com.example.generator.core;

import com.example.generator.core.config.ExcludeColumnConfig;
import com.example.generator.core.config.GlobalConfig;
import com.example.generator.core.config.PackageConfig;
import com.example.generator.core.manager.FreeMarkerManager;
import com.example.generator.core.manager.JdbcManager;
import com.example.generator.core.model.*;
import com.example.generator.core.utils.ConverterUtil;
import com.example.generator.core.utils.TypeMapping;
import com.example.generator.core.utils.XmlTypeMapping;

import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class CodeGenerator {

    private final JdbcManager jdbcManager;

    private final FreeMarkerManager freeMarkerManager;

    private GlobalConfig globalConfig;

    private PackageConfig packageConfig;

    private ExcludeColumnConfig excludeColumnConfig;

    public CodeGenerator(JdbcManager jdbcManager, FreeMarkerManager freeMarkerManager, GlobalConfig globalConfig, PackageConfig packageConfig) {
        this.jdbcManager = jdbcManager;
        this.freeMarkerManager = freeMarkerManager;
        this.globalConfig = globalConfig;
        this.packageConfig = packageConfig;
        this.excludeColumnConfig = new ExcludeColumnConfig();
    }

    public static CodeGenerator create(String url, String username, String password) {
        JdbcManager jdbcManager = new JdbcManager(url, username, password);
        FreeMarkerManager freeMarkerManager = new FreeMarkerManager();
        GlobalConfig globalConfig = GlobalConfig.builder().build();
        PackageConfig packageConfig = PackageConfig.builder().build();
        return new CodeGenerator(jdbcManager, freeMarkerManager, globalConfig, packageConfig);
    }

    public CodeGenerator globalConfig(GlobalConfig globalConfig) {
        if (globalConfig != null) {
            this.globalConfig = globalConfig;
        }
        return this;
    }

    public CodeGenerator packageConfig(PackageConfig packageConfig) {
        if (packageConfig != null) {
            this.packageConfig = packageConfig;
        }
        return this;
    }

    public CodeGenerator excludeColumnConfig(ExcludeColumnConfig excludeColumnConfig) {
        if (excludeColumnConfig != null) {
            this.excludeColumnConfig = excludeColumnConfig;
        }
        return this;
    }

    private List<Table> queryTables() {
        final String SQL = "SELECT t.TABLE_NAME AS tableName, t.TABLE_COMMENT AS tableComment, c.COLUMN_NAME AS columnName, c.COLUMN_COMMENT AS columnComment, c.DATA_TYPE AS dbType, CASE WHEN c.COLUMN_KEY = 'PRI' THEN 1 ELSE 0 END AS primaryKey FROM INFORMATION_SCHEMA.TABLES t LEFT JOIN INFORMATION_SCHEMA.COLUMNS c ON t.TABLE_SCHEMA = c.TABLE_SCHEMA AND t.TABLE_NAME = c.TABLE_NAME WHERE t.TABLE_SCHEMA = DATABASE() ORDER BY t.TABLE_NAME, c.ORDINAL_POSITION";
        return jdbcManager.query(SQL, null, rs -> {
            Map<String, Table> tableCache = new HashMap<>();
            while (rs.next()) {
                // 1. 解析表信息（去重）
                String tableName = rs.getString("tableName");
                String tableComment = rs.getString("tableComment");
                Table table = tableCache.computeIfAbsent(tableName, k -> {
                    Table newTable = new Table();
                    newTable.setName(tableName);
                    newTable.setComment(Optional.ofNullable(tableComment).orElse(""));
                    newTable.setColumnList(new ArrayList<>()); // 初始化列集合
                    return newTable;
                });

                // 2. 解析列信息
                Column column = Column.builder()
                        .name(rs.getString("columnName"))
                        .comment(Optional.ofNullable(rs.getString("columnComment")).orElse(""))
                        .dbType(rs.getString("dbType"))
                        .primaryKey(rs.getInt("primaryKey"))
                        .build();

                // 3. 关联列到表
                table.getColumnList().add(column);
            }

            String[] includeTables = globalConfig.getIncludeTables();
            String[] excludeTables = globalConfig.getExcludeTables();
            Map<String, Table> tableCacheWithFilter = new HashMap<>();

            if (excludeTables != null) {
                for (String tableName : excludeTables) {
                    tableCache.remove(tableName);
                }
            }
            if (includeTables != null && includeTables.length > 0) {
                for (String tableName : includeTables) {
                    Table table = tableCache.get(tableName);
                    if (table != null) {
                        tableCacheWithFilter.put(tableName, table);
                    }
                }
            } else {
                tableCacheWithFilter = tableCache;
            }

            return new ArrayList<>(tableCacheWithFilter.values());
        });
    }

    private List<DataModel> builderModel(List<Table> tableList) {
        ArrayList<DataModel> dataModels = new ArrayList<>();

        if (tableList == null) {
            return dataModels;
        }

        Set<String> commonExcludes = Arrays.stream(this.excludeColumnConfig.getDtoVoVOCommon())
                .collect(Collectors.toSet());
        Set<String> addExcludes = Arrays.stream(this.excludeColumnConfig.getAddDTO())
                .collect(Collectors.toSet());
        Set<String> updateExcludes = Arrays.stream(this.excludeColumnConfig.getUpdateDTO())
                .collect(Collectors.toSet());
        Set<String> queryExcludes = Arrays.stream(this.excludeColumnConfig.getQueryDTO())
                .collect(Collectors.toSet());
        Set<String> voExcludes = Arrays.stream(this.excludeColumnConfig.getVoDTO())
                .collect(Collectors.toSet());

        String logicDeleteColumn = this.globalConfig.getLogicDeleteColumn();
        String parent = this.packageConfig.getParent();
        String controller = this.packageConfig.getController();
        String service = this.packageConfig.getService();
        String serviceImpl = this.packageConfig.getServiceImpl();
        String mapper = this.packageConfig.getMapper();
        String entity = this.packageConfig.getEntity();
        String dto = this.packageConfig.getDto();
        String vo = this.packageConfig.getVo();

        for (Table table : tableList) {
            String tableName = table.getName();
            String tableComment = table.getComment();
            List<Column> columnList = table.getColumnList();
            DataModel dataModel = DataModel.builder()
                    .tableName(tableName)
                    .className(ConverterUtil.toClassName(tableName))
                    .variableName(ConverterUtil.toVariableName(tableName))
                    .classComment(tableComment)
                    .fieldList(new ArrayList<>())
                    .addFieldList(new ArrayList<>())
                    .updatefieldList(new ArrayList<>())
                    .queryfieldList(new ArrayList<>())
                    .vofieldList(new ArrayList<>())
                    .importPackageList(new HashSet<>())
                    .parentPackage(parent)
                    .controllerPackage(parent + "." + controller)
                    .servicePackage(parent + "." + service)
                    .serviceImplPackage(parent + "." + serviceImpl)
                    .mapperPackage(parent + "." + mapper)
                    .entityPackage(parent + "." + entity)
                    .dtoPackage(parent + "." + dto + "." + ConverterUtil.toVariableName(tableName).toLowerCase())
                    .voPackage(parent + "." + vo)
                    .build();

            for (Column column : columnList) {
                String columnName = column.getName();
                String columnComment = column.getComment();
                String dbType = column.getDbType();
                Integer primaryKey = column.getPrimaryKey();

                Field field = Field.builder()
                        .name(ConverterUtil.toVariableName(columnName))
                        .comment(columnComment)
                        .javaType("")
                        .columnName(columnName)
                        .dbType(dbType)
                        .xmlDbType(XmlTypeMapping.getByMysqlType(dbType.toUpperCase()).getXmlDbType())
                        .primaryKey(primaryKey != null && primaryKey == 1)
                        .upperName(ConverterUtil.toClassName(columnName))
                        .lowerName(ConverterUtil.toVariableName(columnName))
                        .build();

                // 设值Java类型
                TypeMapping typeMapping = TypeMapping.getByMysqlType(dbType);
                if (typeMapping != null) {
                    field.setJavaType(typeMapping.getJavaType());
                    if (!typeMapping.getJavaTypeFull().startsWith("java.lang")) {
                        // 设置要导入的包
                        dataModel.getImportPackageList().add(typeMapping.getJavaTypeFull());
                    }
                }

                // 是否是逻辑删除字段
                field.setLogic(columnName.equals(logicDeleteColumn));

                dataModel.getFieldList().add(field);
                if (!commonExcludes.contains(columnName)) {
                    if (!addExcludes.contains(columnName)) {
                        dataModel.getAddFieldList().add(field);
                    }
                    if (!updateExcludes.contains(columnName)) {
                        dataModel.getUpdatefieldList().add(field);
                    }
                    if (!queryExcludes.contains(columnName)) {
                        dataModel.getQueryfieldList().add(field);
                    }
                    if (!voExcludes.contains(columnName)) {
                        dataModel.getVofieldList().add(field);
                    }
                }
            }

            dataModels.add(dataModel);
        }

        return dataModels;
    }

    private void generateCode(DataModel dataModel, String templatePath, String packagePath) {
        try {
            String outputParentPath = this.globalConfig.getOutputDir();
            String fileName = Paths.get(templatePath).getFileName().toString()
                    .replaceFirst(".ftl", "")
                    .replaceFirst("template", dataModel.getClassName());
            String outputPath = Paths.get(outputParentPath, ".generator", ConverterUtil.packageToFilePath(packagePath), fileName).toString();
            freeMarkerManager.doGenerate(templatePath, outputPath, dataModel);
        } catch (Exception e) {
            System.err.printf("代码生成失败，表：%s 模板路径：%s %n", dataModel.getTableName(), templatePath);
            throw new RuntimeException(e);
        }


    }

    public void execute() {
        // 调用业务方法查询表结构
        List<Table> tables = queryTables();
        // 构建模板需要的DataModel
        List<DataModel> dataModels = builderModel(tables);
        System.out.printf("================================== 需要生成 %d 张表 ==================================\n", dataModels.size());
        System.out.println();
        // 验证结果：打印表+列详细信息
        for (int i = 0; i < dataModels.size(); i++) {
            DataModel dataModel = dataModels.get(i);
            List<Field> fieldList = dataModel.getFieldList();
            dataModel.setFieldList(null);

            System.out.printf("================================= 第 %d  %s表 =================================\n", (i + 1), dataModel.getTableName());
            System.out.println();

            System.out.println(dataModel);
            System.out.println("    ===================================== 字段 =====================================");
            for (Field field : fieldList) {
                System.out.println("    " + field);
            }
            System.out.println();
            dataModel.setFieldList(fieldList);
        }

        // 生成代码
        for (DataModel dataModel : dataModels) {
            // 生成 Entity
            generateCode(dataModel, TemplatePathEnum.ENTITY.getPath(), dataModel.getEntityPackage());
            // 生成 Controller
            generateCode(dataModel, TemplatePathEnum.CONTROLLER.getPath(), dataModel.getControllerPackage());
            // 生成 Service
            generateCode(dataModel, TemplatePathEnum.SERVICE.getPath(), dataModel.getServicePackage());
            generateCode(dataModel, TemplatePathEnum.SERVICE_IMPL.getPath(), dataModel.getServiceImplPackage());
            // 生成 Mapper
            generateCode(dataModel, TemplatePathEnum.MAPPER.getPath(), dataModel.getMapperPackage());
            // 生成 Mapper XML
            generateCode(dataModel, TemplatePathEnum.MAPPER_XML.getPath(), dataModel.getMapperPackage());

            // 生成 DTO
            generateCode(dataModel, TemplatePathEnum.ADD_DTO.getPath(), dataModel.getDtoPackage());
            generateCode(dataModel, TemplatePathEnum.UPDATE_DTO.getPath(), dataModel.getDtoPackage());
            generateCode(dataModel, TemplatePathEnum.QUERY_DTO.getPath(), dataModel.getDtoPackage());
            // 生成 VO
            generateCode(dataModel, TemplatePathEnum.VO.getPath(), dataModel.getVoPackage());
        }
        String outputPath = Paths.get(this.globalConfig.getOutputDir(), ".generator").toString();
        System.out.println("代码生成位置：" + outputPath);
        System.out.println("================================= 生成代码结束  ==================================");

    }


}
