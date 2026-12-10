// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro;

import consulo.annotation.component.ExtensionImpl;
import consulo.fileTemplate.CreateFromTemplateHandler;
import consulo.fileTemplate.FileTemplate;
import org.jetbrains.astro.lang.AstroFileType;

import java.util.Map;

@ExtensionImpl
public class AstroCreateFromTemplateHandler implements CreateFromTemplateHandler {
    @Override
    public boolean handlesTemplate(FileTemplate template) {
        return AstroFileType.DEFAULT_EXTENSION.equals(template.getExtension())
            && CreateAstroComponentAction.ASTRO_TEMPLATE_NAME.equals(template.getName());
    }

    @Override
    public boolean isNameRequired() {
        return true;
    }

    @Override
    public void prepareProperties(Map<String, Object> props) {
    }
}
