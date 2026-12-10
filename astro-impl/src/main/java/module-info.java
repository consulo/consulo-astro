import org.jspecify.annotations.NullMarked;

@NullMarked
module consulo.astro.impl {
    requires consulo.application.api;
    requires consulo.base.icon.library;
    requires consulo.language.api;
    requires consulo.language.impl;
    requires consulo.language.editor.api;
    requires consulo.localize.api;
    requires consulo.ui.api;
    requires consulo.virtual.file.system.api;

    requires consulo.module.api;
    requires consulo.module.content.api;
    requires consulo.module.creation.api;
    requires consulo.application.content.api;
    requires consulo.disposer.api;
    requires consulo.ui.ex.api;
    requires consulo.nodejs.api;
    requires consulo.file.template.api;
    requires consulo.ide.api;

    requires consulo.javascript.base.api;
    requires consulo.javascript.base.impl;
    requires consulo.javascript.typescript.impl;
    requires consulo.javascript.ecmascript.impl;
    requires com.intellij.xml.api;
    requires com.intellij.xml.html.api;
    requires com.intellij.xml.editor.api;
    requires com.intellij.xml;
    requires consulo.css.xstylesheet.api;

    exports consulo.astro.icon;
    exports org.jetbrains.astro;
    exports org.jetbrains.astro.codeInsight;
    exports org.jetbrains.astro.codeInsight.attributes;
    exports org.jetbrains.astro.codeInsight.refs;
    exports org.jetbrains.astro.codeInsight.tags;
    exports org.jetbrains.astro.index;
    exports org.jetbrains.astro.inspections;
    exports org.jetbrains.astro.inspections.quickfixes;
    exports org.jetbrains.astro.module.extension;
    exports org.jetbrains.astro.lang.folding;
    exports org.jetbrains.astro.editor;
    exports consulo.astro.localize;
    exports org.jetbrains.astro.lang;
    exports org.jetbrains.astro.lang.lexer;
    exports org.jetbrains.astro.lang.expr;
    exports org.jetbrains.astro.lang.expr.parser;
    exports org.jetbrains.astro.lang.parser;
    exports org.jetbrains.astro.lang.psi;
    exports org.jetbrains.astro.lang.highlighting;
}
