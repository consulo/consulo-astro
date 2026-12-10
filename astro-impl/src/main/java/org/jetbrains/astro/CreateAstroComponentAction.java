// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro;

import consulo.astro.icon.AstroIconGroup;
import consulo.astro.localize.AstroLocalize;
import consulo.dataContext.DataContext;
import consulo.ide.action.CreateFileFromTemplateAction;
import consulo.ide.action.CreateFileFromTemplateDialog;
import consulo.language.psi.PsiDirectory;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.search.FileTypeIndex;
import consulo.localize.LocalizeValue;
import consulo.module.Module;
import consulo.language.util.ModuleUtilCore;
import consulo.project.Project;
import org.jetbrains.astro.lang.AstroFileType;
import org.jetbrains.astro.module.extension.AstroModuleExtension;

/**
 * New › Astro Component: in projects with Astro components or modules with the Astro extension.
 */
public class CreateAstroComponentAction extends CreateFileFromTemplateAction {
    public static final String ASTRO_TEMPLATE_NAME = "Astro Component";

    public CreateAstroComponentAction() {
        super(AstroLocalize.actionCreateAstroComponentText(), AstroLocalize.actionCreateAstroComponentDescription(), AstroIconGroup.astro());
    }

    @Override
    protected boolean isAvailable(DataContext dataContext) {
        if (!super.isAvailable(dataContext)) {
            return false;
        }
        Project project = dataContext.getData(Project.KEY);
        if (project == null) {
            return false;
        }
        Module module = dataContext.getData(Module.KEY);
        return module != null && ModuleUtilCore.getExtension(module, AstroModuleExtension.class) != null
            || FileTypeIndex.containsFileOfType(AstroFileType.INSTANCE, GlobalSearchScope.projectScope(project));
    }

    @Override
    protected void buildDialog(Project project, PsiDirectory directory, CreateFileFromTemplateDialog.Builder builder) {
        builder.setTitle(AstroLocalize.astroCreateComponentActionDialogTitle(AstroLocalize.actionCreateAstroComponentText()))
            .addKind(AstroLocalize.actionCreateAstroComponentText(), AstroIconGroup.astro(), ASTRO_TEMPLATE_NAME);
    }

    @Override
    protected LocalizeValue getActionName(PsiDirectory directory, String newName, String templateName) {
        return AstroLocalize.astroCreateComponentActionName(AstroLocalize.actionCreateAstroComponentText(), newName);
    }
}
