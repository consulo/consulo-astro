package org.jetbrains.astro;

import com.intellij.lang.javascript.psi.JSReferenceExpression;
import consulo.application.ReadAction;
import consulo.document.Document;
import consulo.it.CodeInsightTestFixture;
import consulo.language.editor.folding.FoldingBuilder;
import consulo.language.editor.folding.FoldingDescriptor;
import consulo.language.editor.folding.LanguageFolding;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.util.PsiTreeUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public final class AstroItTestUtil {
    public static final String CARET = "<caret>";

    private AstroItTestUtil() {
    }

    /**
     * The JavaScript / TypeScript reference at an offset of a component: in an embedded expression, the frontmatter, a
     * script.
     */
    public static JSReferenceExpression findReference(PsiFile file, int offset) {
        PsiElement element = file.findElementAt(offset);
        assertNotNull(element, "nothing at " + offset);
        JSReferenceExpression reference = PsiTreeUtil.getParentOfType(element, JSReferenceExpression.class, false);
        assertNotNull(reference, "no reference at the caret: " + element + " in " + element.getParent());
        return reference;
    }

    public static String getFoldingDescription(CodeInsightTestFixture fixture) {
        PsiFile file = fixture.getFile();
        Document document = fixture.getDocument();
        return ReadAction.compute(() -> {
            FoldingBuilder builder = Objects.requireNonNull(FoldingBuilder.forLanguageComposite(file.getLanguage()));
            FoldingDescriptor[] descriptors = LanguageFolding.buildFoldingDescriptors(builder, file, document, false);
            record Border(int offset, boolean open, int otherEnd, String text) {
            }
            List<Border> borders = new ArrayList<>();
            for (FoldingDescriptor descriptor : descriptors) {
                String placeholder = descriptor.getPlaceholderText();
                if (placeholder == null) {
                    placeholder = builder.getPlaceholderText(descriptor.getElement());
                }
                if (placeholder == null) {
                    placeholder = "...";
                }
                int start = descriptor.getRange().getStartOffset();
                int end = descriptor.getRange().getEndOffset();
                borders.add(new Border(start, true, end, "<fold text='" + placeholder + "'>"));
                borders.add(new Border(end, false, start, "</fold>"));
            }
            borders.sort(Comparator.comparingInt(Border::offset)
                .thenComparing(Border::open)
                .thenComparing((a, b) -> Integer.compare(b.otherEnd(), a.otherEnd())));
            String text = document.getText();
            StringBuilder result = new StringBuilder();
            int position = 0;
            for (Border border : borders) {
                result.append(text, position, border.offset());
                result.append(border.text());
                position = border.offset();
            }
            result.append(text.substring(position));
            return result.toString();
        });
    }
}
