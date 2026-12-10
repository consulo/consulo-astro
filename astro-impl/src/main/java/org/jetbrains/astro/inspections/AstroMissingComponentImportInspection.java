// Copyright 2000-2019 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.inspections;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.project.DumbService;
import consulo.astro.localize.AstroLocalize;
import consulo.language.Language;
import consulo.language.ast.ASTNode;
import consulo.language.editor.inspection.LocalInspectionTool;
import consulo.language.editor.inspection.LocalInspectionToolSession;
import consulo.language.editor.inspection.ProblemHighlightType;
import consulo.language.editor.inspection.ProblemsHolder;
import consulo.language.editor.rawHighlight.HighlightDisplayLevel;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementVisitor;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.language.psi.search.FilenameIndex;
import consulo.localize.LocalizeValue;
import consulo.virtualFileSystem.VirtualFile;
import consulo.xml.language.psi.XmlTag;
import consulo.xml.language.psi.XmlTokenType;
import org.jetbrains.astro.codeInsight.AstroUtil;
import org.jetbrains.astro.inspections.quickfixes.AstroImportComponentQuickFix;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jetbrains.astro.lang.AstroFileType;
import org.jspecify.annotations.Nullable;

/**
 * A component tag ({@code <Card>}) without a declaration in the frontmatter while the project has a component of
 * that name ({@code Card.astro}): offers to import it.
 */
@ExtensionImpl
public class AstroMissingComponentImportInspection extends LocalInspectionTool {
    @Override
    public PsiElementVisitor buildVisitor(ProblemsHolder holder, boolean isOnTheFly, LocalInspectionToolSession session, Object state) {
        return new PsiElementVisitor() {
            @Override
            @RequiredReadAction
            public void visitElement(PsiElement element) {
                // the tags of the template and the tags in its expressions
                if (!(element instanceof XmlTag tag)) {
                    return;
                }
                String tagName = tag.getName();
                if (!(tag.getContainingFile() instanceof AstroFileImpl astroFile)
                    || tagName.isEmpty() || !Character.isUpperCase(tagName.charAt(0)) || tagName.indexOf('.') >= 0
                    || AstroUtil.findComponentDeclaration(tag, tagName) != null) {
                    return;
                }
                VirtualFile componentFile = findComponentFile(astroFile, tagName);
                ASTNode name = tag.getNode().findChildByType(XmlTokenType.XML_NAME);
                if (componentFile == null || name == null) {
                    return;
                }
                holder.newProblem(AstroLocalize.astroInspectionMessageMissingComponentImport(tagName))
                    .range(name.getPsi())
                    .highlightType(ProblemHighlightType.GENERIC_ERROR_OR_WARNING)
                    .withFix(new AstroImportComponentQuickFix(tagName, componentFile))
                    .create();
            }
        };
    }

    @RequiredReadAction
    private static @Nullable VirtualFile findComponentFile(AstroFileImpl astroFile, String componentName) {
        if (DumbService.isDumb(astroFile.getProject())) {
            return null;
        }
        GlobalSearchScope scope = GlobalSearchScope.projectScope(astroFile.getProject());
        String fileName = componentName + "." + AstroFileType.DEFAULT_EXTENSION;
        for (VirtualFile file : FilenameIndex.getVirtualFilesByName(astroFile.getProject(), fileName, scope)) {
            if (!file.equals(astroFile.getOriginalFile().getVirtualFile())) {
                return file;
            }
        }
        return null;
    }

    @Override
    public @Nullable Language getLanguage() {
        return null;
    }

    @Override
    public LocalizeValue getDisplayName() {
        return AstroLocalize.astroInspectionDisplayNameMissingComponentImport();
    }

    @Override
    public LocalizeValue getGroupDisplayName() {
        return AstroLocalize.astroInspectionGroupName();
    }

    @Override
    public HighlightDisplayLevel getDefaultLevel() {
        return HighlightDisplayLevel.ERROR;
    }

    @Override
    public boolean isEnabledByDefault() {
        return true;
    }
}
