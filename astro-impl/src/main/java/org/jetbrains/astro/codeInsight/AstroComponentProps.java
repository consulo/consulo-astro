package org.jetbrains.astro.codeInsight;

import com.intellij.lang.javascript.JSTokenTypes;
import consulo.annotation.access.RequiredReadAction;
import consulo.project.DumbService;
import consulo.language.ast.ASTNode;
import consulo.language.ast.IElementType;
import consulo.language.psi.PsiElement;
import consulo.language.psi.stub.FileBasedIndex;
import consulo.project.Project;
import consulo.typescript.language.psi.TypeScriptTypes;
import consulo.virtualFileSystem.VirtualFile;
import org.jetbrains.astro.index.AstroComponentPropsIndex;
import org.jetbrains.astro.lang.psi.AstroFrontmatterScript;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The props of an Astro component: the members of {@code interface Props} / {@code type Props = {...}} of its
 * frontmatter, else the names destructured from {@code Astro.props} ({@code const { title } = Astro.props}).
 */
public final class AstroComponentProps {
    private static final String ASTRO_PROPS_EXPRESSION = AstroUtil.ASTRO_IMPLICIT_OBJECT + ".props";

    private AstroComponentProps() {
    }

    /**
     * The props of a component file by their names, with the offsets of their names in the file (from
     * {@link AstroComponentPropsIndex}, the component file isn't parsed); empty in dumb mode.
     */
    @RequiredReadAction
    public static Map<String, Integer> getProps(Project project, VirtualFile componentFile) {
        if (DumbService.isDumb(project)) {
            return Map.of();
        }
        Map<String, Integer> result = new LinkedHashMap<>();
        result.putAll(FileBasedIndex.getInstance().getFileData(AstroComponentPropsIndex.INDEX_ID, componentFile, project));
        return result;
    }

    /**
     * Computes the props of a frontmatter (the indexer).
     */
    @RequiredReadAction
    public static Map<String, Integer> computeProps(AstroFrontmatterScript frontmatter) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (ASTNode child : frontmatter.getNode().getChildren(null)) {
            ASTNode statement = unwrap(child);
            ASTNode declaration = statement;
            if (statement.getElementType() == TypeScriptTypes.EXPORT_DECLARATION) {
                ASTNode exported = statement.findChildByType(TypeScriptTypes.INTERFACE_DECLARATION);
                if (exported == null) {
                    exported = statement.findChildByType(TypeScriptTypes.TYPE_ALIAS_DECLARATION);
                }
                if (exported == null) {
                    continue;
                }
                declaration = exported;
            }
            IElementType type = declaration.getElementType();
            if ((type == TypeScriptTypes.INTERFACE_DECLARATION || type == TypeScriptTypes.TYPE_ALIAS_DECLARATION)
                && AstroUtil.ASTRO_PROPS.equals(getName(declaration))) {
                ASTNode members = type == TypeScriptTypes.INTERFACE_DECLARATION ? declaration : declaration.findChildByType(TypeScriptTypes.OBJECT_TYPE);
                if (members != null) {
                    result.clear();
                    collectPropertySignatures(members, result);
                    return result;
                }
            }
        }
        for (ASTNode child : frontmatter.getNode().getChildren(null)) {
            ASTNode statement = unwrap(child);
            if (statement.getElementType() != TypeScriptTypes.VAR_STATEMENT) {
                continue;
            }
            for (ASTNode variable : statement.getChildren(null)) {
                if (variable.getElementType() == TypeScriptTypes.VARIABLE_DECLARATION && isAstroPropsInitializer(variable)) {
                    ASTNode pattern = variable.findChildByType(TypeScriptTypes.BINDING_PATTERN);
                    ASTNode objectPattern = pattern != null ? pattern.findChildByType(TypeScriptTypes.OBJECT_BINDING_PATTERN) : null;
                    if (objectPattern != null) {
                        collectBindingProperties(objectPattern, result);
                    }
                }
            }
        }
        return result;
    }

    /**
     * The statement in a {@code STATEMENT} wrapper ({@code export interface Props}).
     */
    private static ASTNode unwrap(ASTNode node) {
        if (node.getElementType() == TypeScriptTypes.STATEMENT) {
            for (ASTNode child : node.getChildren(null)) {
                if (!isWhiteSpaceOrComment(child)) {
                    return child;
                }
            }
        }
        return node;
    }

    private static String getName(ASTNode declaration) {
        ASTNode identifier = declaration.findChildByType(JSTokenTypes.IDENTIFIER);
        return identifier != null ? identifier.getText() : "";
    }

    private static void collectPropertySignatures(ASTNode owner, Map<String, Integer> result) {
        for (ASTNode member : owner.getChildren(null)) {
            if (member.getElementType() == TypeScriptTypes.PROPERTY_SIGNATURE_MEMBER) {
                ASTNode name = member.findChildByType(JSTokenTypes.IDENTIFIER);
                if (name == null) {
                    name = member.findChildByType(JSTokenTypes.STRING_LITERAL);
                }
                if (name == null) {
                    name = member.findChildByType(JSTokenTypes.SINGLE_QUOTE_STRING_LITERAL);
                }
                if (name != null) {
                    String text = name.getText();
                    if (name.getElementType() != JSTokenTypes.IDENTIFIER && text.length() >= 2) {
                        text = text.substring(1, text.length() - 1);
                    }
                    result.putIfAbsent(text, name.getStartOffset());
                }
            }
        }
    }

    private static boolean isAstroPropsInitializer(ASTNode variable) {
        boolean afterEq = false;
        for (ASTNode child : variable.getChildren(null)) {
            if (child.getElementType() == JSTokenTypes.EQ) {
                afterEq = true;
            }
            else if (afterEq && !isWhiteSpaceOrComment(child)) {
                return ASTRO_PROPS_EXPRESSION.equals(child.getText().replaceAll("\\s+", ""));
            }
        }
        return false;
    }

    private static boolean isWhiteSpaceOrComment(ASTNode node) {
        PsiElement psi = node.getPsi();
        return psi instanceof consulo.language.psi.PsiWhiteSpace || psi instanceof consulo.language.psi.PsiComment;
    }

    /**
     * {@code { title, items = [], label: text }}: {@code title}, {@code items}, {@code label}.
     */
    private static void collectBindingProperties(ASTNode objectPattern, Map<String, Integer> result) {
        ASTNode key = null;
        boolean value = false;
        for (ASTNode child : objectPattern.getChildren(null)) {
            IElementType type = child.getElementType();
            if (type == JSTokenTypes.IDENTIFIER || type == JSTokenTypes.STRING_LITERAL || type == JSTokenTypes.SINGLE_QUOTE_STRING_LITERAL) {
                key = child;
            }
            else if (type == JSTokenTypes.COLON && key != null) {
                String text = key.getText();
                if (key.getElementType() != JSTokenTypes.IDENTIFIER && text.length() >= 2) {
                    text = text.substring(1, text.length() - 1);
                }
                result.putIfAbsent(text, key.getStartOffset());
                key = null;
                // the binding of the value follows: label: text
                value = true;
            }
            else if (type == TypeScriptTypes.BINDING_PATTERN) {
                if (key == null && !value) {
                    ASTNode identifier = child.findChildByType(JSTokenTypes.IDENTIFIER);
                    if (identifier != null && child.getChildren(null).length == 1) {
                        result.putIfAbsent(identifier.getText(), identifier.getStartOffset());
                    }
                }
                key = null;
                value = false;
            }
            else if (type == JSTokenTypes.COMMA) {
                key = null;
                value = false;
            }
        }
    }
}
