package org.jetbrains.astro.module.extension;

import consulo.annotation.component.ExtensionImpl;
import consulo.nodejs.packages.detect.NpmModuleExtensionDetector;
import consulo.nodejs.packages.detect.NpmModuleExtensions;
import consulo.virtualFileSystem.VirtualFile;
import org.jetbrains.astro.codeInsight.AstroUtil;

import java.util.Set;

/**
 * Astro is used by a module when its {@code package.json} depends on {@code astro}.
 */
@ExtensionImpl
public class AstroNpmModuleExtensionDetector implements NpmModuleExtensionDetector {
    @Override
    public String getExtensionId() {
        return AstroModuleExtension.ID;
    }

    @Override
    public Set<String> getPackageNames() {
        return Set.of(AstroUtil.ASTRO_PKG);
    }

    /**
     * The {@code package.json} and {@code astro.config.*}.
     */
    @Override
    public boolean isRelevantFile(VirtualFile file) {
        return NpmModuleExtensions.PACKAGE_JSON.equals(file.getName()) || AstroUtil.ASTRO_CONFIG_FILES.contains(file.getName());
    }
}
