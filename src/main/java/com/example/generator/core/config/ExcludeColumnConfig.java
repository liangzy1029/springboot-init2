package com.example.generator.core.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ExcludeColumnConfig {

    @Builder.Default
    private String[] dtoVoVOCommon = {};

    @Builder.Default
    private String[] addDTO = {};

    @Builder.Default
    private String[] updateDTO = {};

    @Builder.Default
    private String[] queryDTO = {};

    @Builder.Default
    private String[] voDTO = {};
}
