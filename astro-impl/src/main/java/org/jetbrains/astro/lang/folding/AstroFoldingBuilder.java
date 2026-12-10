package org.jetbrains.astro.lang.folding;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.application.dumb.DumbAware;
import consulo.document.Document;
import consulo.document.util.TextRange;
import consulo.language.Language;
import consulo.language.ast.ASTNode;
import consulo.language.editor.folding.FoldingBuilderEx;
import consulo.language.editor.folding.FoldingDescriptor;
import consulo.language.psi.PsiElement;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jetbrains.astro.lang.AstroLanguage;
import org.jetbrains.astro.lang.lexer.AstroTokenTypes;
import org.jetbrains.astro.lang.psi.AstroFrontmatterScript;

/**
 * Folds the frontmatter of a component: {@code ---...---}.
 */
@ExtensionImpl
public class AstroFoldingBuilder extends FoldingBuilderEx implements DumbAware {
    private static final String PLACEHOLDER = "---...---";

    @Override
    @RequiredReadAction
    public FoldingDescriptor[] buildFoldRegions(PsiElement root, Document document, boolean quick) {
        if (!(root.getContainingFile() instanceof AstroFileImpl file)) {
            return FoldingDescriptor.EMPTY;
        }
        AstroFrontmatterScript frontmatter = file.getFrontmatterScript();
        if (frontmatter == null) {
            return FoldingDescriptor.EMPTY;
        }
        PsiElement start = frontmatter.getPrevSibling();
        PsiElement end = frontmatter.getNextSibling();
        if (start == null || end == null || start.getNode().getElementType() != AstroTokenTypes.FRONTMATTER_SEPARATOR
            || end.getNode().getElementType() != AstroTokenTypes.FRONTMATTER_SEPARATOR) {
            return FoldingDescriptor.EMPTY;
        }
        TextRange range = new TextRange(start.getTextRange().getStartOffset(), end.getTextRange().getEndOffset());
        if (document.getLineNumber(range.getStartOffset()) == document.getLineNumber(range.getEndOffset())) {
            return FoldingDescriptor.EMPTY;
        }
        return new FoldingDescriptor[]{new FoldingDescriptor(frontmatter.getNode(), range)};
    }

    @Override
    public String getPlaceholderText(ASTNode node) {
        return PLACEHOLDER;
    }

    @Override
    public boolean isCollapsedByDefault(ASTNode node) {
        return false;
    }

    @Override
    public Language getLanguage() {
        return AstroLanguage.INSTANCE;
    }
}
