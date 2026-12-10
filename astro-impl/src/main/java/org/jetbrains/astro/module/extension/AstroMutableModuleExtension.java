package org.jetbrains.astro.module.extension;

import consulo.disposer.Disposable;
import consulo.module.content.layer.ModuleRootLayer;
import consulo.module.extension.MutableModuleExtension;
import consulo.ui.Component;
import consulo.ui.annotation.RequiredUIAccess;
import org.jspecify.annotations.Nullable;

public class AstroMutableModuleExtension extends AstroModuleExtension implements MutableModuleExtension<AstroModuleExtension> {
    public AstroMutableModuleExtension(String id, ModuleRootLayer moduleRootLayer) {
        super(id, moduleRootLayer);
    }

    @Nullable
    @Override
    @RequiredUIAccess
    public Component createConfigurationComponent(Disposable disposable, Runnable runnable) {
        return null;
    }

    @Override
    public void setEnabled(boolean val) {
        myIsEnabled = val;
    }

    @Override
    public boolean isModified(AstroModuleExtension originalExtension) {
        return myIsEnabled != originalExtension.isEnabled();
    }
}
