package org.jetbrains.astro.module.extension;

import consulo.module.content.layer.ModuleRootLayer;
import consulo.module.content.layer.extension.ModuleExtensionBase;

/**
 * The Astro support of a module (a sub-extension of Web, which brings the browser libraries): enabled on import and
 * from the editor notification when the {@code package.json} depends on Astro ({@link AstroNpmModuleExtensionDetector}).
 */
public class AstroModuleExtension extends ModuleExtensionBase<AstroModuleExtension> {
    public static final String ID = "astro";

    public AstroModuleExtension(String id, ModuleRootLayer moduleRootLayer) {
        super(id, moduleRootLayer);
    }
}
