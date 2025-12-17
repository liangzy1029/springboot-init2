package com.example.generator.core.config;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class PackageConfig {

    /**
     * 父级包名
     */
    @Builder.Default
    private final String parent = "";

    @Builder.Default
    private final String controller = "controller";

    @Builder.Default
    private final String service = "service";

    @Builder.Default
    private final String serviceImpl = "service.impl";

    @Builder.Default
    private final String mapper = "mapper";

    @Builder.Default
    private final String xml = "mapper.xml";

    @Builder.Default
    private final String entity = "model.entity";

    @Builder.Default
    private final String dto = "model.dto";

    @Builder.Default
    private final String vo = "model.vo";

}
