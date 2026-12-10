// Copyright 2000-2022 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.inspections.quickfixes;

import consulo.annotation.access.RequiredWriteAction;
import consulo.astro.localize.AstroLocalize;
import consulo.document.Document;
import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.editor.inspection.ProblemDescriptor;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.util.io.FileUtil;
import consulo.virtualFileSystem.VirtualFile;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jetbrains.astro.lang.psi.AstroFrontmatterScript;

/**
 * Imports a component into the frontmatter: {@code import Card from "./Card.astro";} (the frontmatter is created when
 * the component has none).
 */
public class AstroImportComponentQuickFix implements LocalQuickFix {
    private final String myImportName;
    private final String myComponentPath;

    public AstroImportComponentQuickFix(String importName, VirtualFile componentFile) {
        myImportName = importName;
        myComponentPath = componentFile.getPath();
    }

    @Override
    public LocalizeValue getName() {
        return AstroLocalize.astroQuickfixImportComponentName(myImportName);
    }

    @Override
    @RequiredWriteAction
    public void applyFix(Project project, ProblemDescriptor descriptor) {
        PsiElement element = descriptor.getPsiElement();
        if (element == null || !(element.getContainingFile() instanceof AstroFileImpl astroFile)) {
            return;
        }
        Document document = PsiDocumentManager.getInstance(project).getDocument(astroFile);
        VirtualFile virtualFile = astroFile.getVirtualFile();
        if (document == null || virtualFile == null || virtualFile.getParent() == null) {
            return;
        }
        String relative = FileUtil.getRelativePath(virtualFile.getParent().getPath(), myComponentPath, '/');
        if (relative == null) {
            return;
        }
        String importStatement = "import " + myImportName + " from \"" + (relative.startsWith(".") ? relative : "./" + relative) + "\";";
        AstroFrontmatterScript frontmatter = astroFile.getFrontmatterScript();
        if (frontmatter != null) {
            int offset = frontmatter.getTextRange().getStartOffset();
            CharSequence text = document.getCharsSequence();
            // after the line of the opening separator
            int lineEnd = offset;
            while (lineEnd < text.length() && text.charAt(lineEnd) != '\n') {
                lineEnd++;
            }
            if (lineEnd < text.length()) {
                document.insertString(lineEnd + 1, importStatement + "\n");
            }
            else {
                document.insertString(lineEnd, "\n" + importStatement + "\n");
            }
        }
        else {
            document.insertString(0, "---\n" + importStatement + "\n---\n");
        }
        PsiDocumentManager.getInstance(project).commitDocument(document);
    }
}
