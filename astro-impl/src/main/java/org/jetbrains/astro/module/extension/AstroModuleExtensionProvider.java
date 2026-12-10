package org.jetbrains.astro.module.extension;

import consulo.annotation.component.ExtensionImpl;
import consulo.astro.icon.AstroIconGroup;
import consulo.astro.localize.AstroLocalize;
import consulo.localize.LocalizeValue;
import consulo.module.content.layer.ModuleExtensionProvider;
import consulo.module.content.layer.ModuleRootLayer;
import consulo.module.extension.ModuleExtension;
import consulo.module.extension.MutableModuleExtension;
import consulo.nodejs.newProjectOrModule.NodeJSNewModuleContext;
import consulo.ui.image.Image;

@ExtensionImpl
public class AstroModuleExtensionProvider implements ModuleExtensionProvider<AstroModuleExtension> {
    @Override
    public String getId() {
        return AstroModuleExtension.ID;
    }

    /**
     * Web: the browser libraries ({@code document}, {@code window}) of the scripts and the expressions.
     */
    @Override
    public String getParentId() {
        return NodeJSNewModuleContext.WEB_EXTENSION_ID;
    }

    @Override
    public LocalizeValue getName() {
        return AstroLocalize.pluginName();
    }

    @Override
    public Image getIcon() {
        return AstroIconGroup.astro();
    }

    @Override
    public ModuleExtension<AstroModuleExtension> createImmutableExtension(ModuleRootLayer moduleRootLayer) {
        return new AstroModuleExtension(getId(), moduleRootLayer);
    }

    @Override
    public MutableModuleExtension<AstroModuleExtension> createMutableExtension(ModuleRootLayer moduleRootLayer) {
        return new AstroMutableModuleExtension(getId(), moduleRootLayer);
    }
}
