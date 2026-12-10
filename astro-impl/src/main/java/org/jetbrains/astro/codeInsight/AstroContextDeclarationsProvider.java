package org.jetbrains.astro.codeInsight;

import com.intellij.lang.javascript.psi.JSObjectLiteralExpression;
import com.intellij.lang.javascript.psi.JSProperty;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.javascript.psi.resolve.JSContextDeclarationsProvider;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.resolve.PsiScopeProcessor;
import consulo.language.psi.resolve.ResolveState;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.xml.language.psi.XmlAttribute;
import consulo.xml.language.psi.XmlAttributeValue;
import consulo.xml.language.psi.XmlTag;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jetbrains.astro.lang.psi.AstroFrontmatterScript;

import java.util.Locale;

/**
 * What the code of a component sees besides its own scopes and the frontmatter (whose top-level declarations precede
 * the template and are walked as its siblings):
 * <ul>
 * <li>the global {@code Astro} object,</li>
 * <li>in a {@code <script define:vars={{ a, b }}>} / {@code <style define:vars>}, the variables it defines.</li>
 * </ul>
 */
@ExtensionImpl
public class AstroContextDeclarationsProvider implements JSContextDeclarationsProvider {
    @Override
    @RequiredReadAction
    public boolean processDeclarations(PsiScopeProcessor processor, PsiFile jsFile, PsiElement context, PsiElement place) {
        if (!(jsFile instanceof AstroFileImpl astroFile)) {
            return true;
        }
        if (!processDefineVars(processor, place)) {
            return false;
        }
        AstroFrontmatterScript frontmatter = astroFile.getFrontmatterScript();
        PsiElement provider = frontmatter != null ? frontmatter : astroFile;
        return processor.execute(new AstroImplicitElement(AstroUtil.ASTRO_IMPLICIT_OBJECT, provider), ResolveState.initial());
    }

    /**
     * The properties of the object literal of {@code define:vars} of the enclosing {@code <script>} / {@code <style>}.
     */
    @RequiredReadAction
    private static boolean processDefineVars(PsiScopeProcessor processor, PsiElement place) {
        XmlTag tag = PsiTreeUtil.getParentOfType(place, XmlTag.class);
        if (tag == null) {
            return true;
        }
        String tagName = tag.getName().toLowerCase(Locale.ROOT);
        if (!tagName.equals("script") && !tagName.equals("style")) {
            return true;
        }
        XmlAttribute attribute = tag.getAttribute(AstroUtil.ASTRO_DEFINE_VARS_DIRECTIVE);
        XmlAttributeValue value = attribute != null ? attribute.getValueElement() : null;
        if (value == null || PsiTreeUtil.isAncestor(value, place, false)) {
            return true;
        }
        JSObjectLiteralExpression objectLiteral = PsiTreeUtil.findChildOfType(value, JSObjectLiteralExpression.class);
        if (objectLiteral == null) {
            return true;
        }
        for (JSProperty property : objectLiteral.getProperties()) {
            if (!processor.execute(property, ResolveState.initial())) {
                return false;
            }
        }
        return true;
    }
}
