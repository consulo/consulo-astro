package org.jetbrains.astro.lang.expr;

import consulo.javascript.ecmascript.lang.EcmaScript12JavaScriptVersion;
import consulo.javascript.ecmascript.psi.impl.resolve.EcmaScript6ResolveHelper;
import consulo.javascript.ide.hightlight.JavaScriptHighlighter;
import consulo.javascript.lang.BaseJavaScriptLanguageVersion;
import consulo.javascript.lang.psi.impl.resolve.JavaScriptVersionWithHelper;
import consulo.javascript.lang.psi.impl.resolve.ResolveHelper;
import consulo.javascript.language.JavaScriptFeature;
import consulo.javascript.language.JavaScriptLanguage;
import consulo.language.editor.highlight.SyntaxHighlighter;
import consulo.language.lexer.Lexer;
import consulo.language.parser.PsiParser;
import org.jetbrains.astro.lang.expr.parser.AstroExpressionParser;
import org.jetbrains.astro.lang.lexer.AstroLexer;

import java.util.Objects;
import java.util.Set;

/**
 * The expressions of the template of an Astro component: embedded into the template by its lexer as JavaScript of a
 * version per kind of value. The text is lexed by {@code _AstroLexer} from
 * the state the expression starts in (so the tokens are those of the component, HTML tags in the expressions
 * included) and parsed as ECMAScript — not TypeScript: consulo-javascript's TypeScript parser can't be extended with
 * the tags. Not a {@code StandardJavaScriptVersion}.
 */
public abstract class AstroExpressionLanguageVersion extends BaseJavaScriptLanguageVersion implements JavaScriptVersionWithHelper {
    public enum Kind {
        /**
         * {@code {...}} in the content of a tag or at the top level: may be empty
         */
        EXPRESSION,
        /**
         * {@code attr={...}}
         */
        ATTRIBUTE,
        /**
         * The spread / shorthand attributes {@code {...props}} / {@code {title}}
         */
        SHORTHAND_ATTRIBUTE,
        /**
         * {@code attr=`...`}: a template literal whose substitutions can't hold template literals
         */
        TEMPLATE_LITERAL
    }

    private final Kind myKind;

    protected AstroExpressionLanguageVersion(String id, Kind kind) {
        super(id, JavaScriptLanguage.INSTANCE);
        myKind = kind;
    }

    public static AstroExpressionLanguageVersion getInstance(Kind kind) {
        AstroExpressionLanguageVersion version = switch (kind) {
            case EXPRESSION -> JavaScriptLanguage.INSTANCE.findVersionByClass(AstroEmbeddedExpressionLanguageVersion.class);
            case ATTRIBUTE -> JavaScriptLanguage.INSTANCE.findVersionByClass(AstroAttributeExpressionLanguageVersion.class);
            case SHORTHAND_ATTRIBUTE -> JavaScriptLanguage.INSTANCE.findVersionByClass(AstroShorthandAttributeLanguageVersion.class);
            case TEMPLATE_LITERAL -> JavaScriptLanguage.INSTANCE.findVersionByClass(AstroTemplateLiteralLanguageVersion.class);
        };
        return Objects.requireNonNull(version, kind.name());
    }

    public Kind getKind() {
        return myKind;
    }

    @Override
    public Set<JavaScriptFeature> getFeatures() {
        return EcmaScript12JavaScriptVersion.getInstance().getFeatures();
    }

    @Override
    public Lexer createLexer() {
        return AstroLexer.forEmbeddedExpression(false, myKind);
    }

    @Override
    public SyntaxHighlighter getSyntaxHighlighter() {
        return new JavaScriptHighlighter(() -> AstroLexer.forEmbeddedExpression(true, myKind));
    }

    @Override
    public PsiParser createParser() {
        return new AstroExpressionParser(myKind);
    }

    @Override
    public ResolveHelper getHelper() {
        return EcmaScript6ResolveHelper.INSTANCE;
    }

    @Override
    public String getPresentableName() {
        return "Astro";
    }
}
