package com.github.andrew0030.pandora_core.modules.fastlib;

import com.github.andrew0030.pandora_core.utils.MixinPluginBase;

public class MixinPluginFastlib extends MixinPluginBase {
    public MixinPluginFastlib() {
        // NeoForge port: upstream pointed this at the templater package, so the checks below never matched.
        base = "com.github.andrew0030.pandora_core.modules.fastlib.mixin";
	    
	    {
		    String dep = "net.irisshaders.iris.pipeline.programs.ExtendedShader";
		    addPackageDependency("render.iris.", dep);
	    }
	    {
		    String dep = "net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer";
		    addPackageDependency("render.sodium.", dep);
	    }
    }
}
