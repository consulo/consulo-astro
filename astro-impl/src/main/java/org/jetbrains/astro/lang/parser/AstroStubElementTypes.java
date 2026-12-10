// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.parser;

import consulo.annotation.access.RequiredReadAction;
import consulo.language.Language;
import consulo.language.ast.ASTNode;
import consulo.language.ast.ILazyParseableElementType;
import consulo.language.parser.ParserDefinition;
import consulo.language.parser.PsiBuilder;
import consulo.language.parser.PsiBuilderFactory;
import consulo.language.parser.PsiParser;
import consulo.language.psi.PsiElement;
import consulo.language.version.LanguageVersion;
import consulo.language.version.LanguageVersionUtil;
import consulo.project.Project;
import consulo.typescript.language.TypeScriptLanguage;
import org.jetbrains.astro.lang.psi.AstroFrontmatterScript;
import org.jspecify.annotations.Nullable;

/**
 * The element types of the frontmatter. HTML files have no stub tree: the frontmatter is a lazily parsed TypeScript
 * element of the file (like {@code <script lang="ts">}), and what other files need of a component (its props) comes
 * from {@link org.jetbrains.astro.index.AstroComponentPropsIndex}.
 */
public interface AstroStubElementTypes {
    ILazyParseableElementType FRONTMATTER_SCRIPT = new ILazyParseableElementType("ASTRO:FRONTMATTER_SCRIPT", TypeScriptLanguage.INSTANCE) {
        @Override
        @RequiredReadAction
        protected @Nullable ASTNode doParseContents(ASTNode chameleon, PsiElement psi) {
            Language language = getLanguage();
            LanguageVersion languageVersion = LanguageVersionUtil.findDefaultVersion(language);
            Project project = psi.getProject();
            PsiBuilder builder = PsiBuilderFactory.getInstance()
                .createBuilder(project, chameleon, null, language, languageVersion, chameleon.getChars());
            PsiParser parser = java.util.Objects.requireNonNull(ParserDefinition.forLanguage(language)).createParser(languageVersion);
            return parser.parse(this, builder, languageVersion).getFirstChildNode();
        }

        @Override
        public ASTNode createNode(CharSequence text) {
            return new AstroFrontmatterScript(this, text);
        }
    };
}
