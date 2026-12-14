package com.github.andrew0030.pandora_core.utils;

public class MixinPluginCommon extends MixinPluginBase {
    public MixinPluginCommon() {
        base = "com.github.andrew0030.pandora_core.mixin";
        // NeoForge port: the only compat mixin left hooks Iris's pipeline manager, so it needs Iris.
        addPackageDependency("compat.model.", "net.irisshaders.iris.pipeline.PipelineManager");
    }
}
