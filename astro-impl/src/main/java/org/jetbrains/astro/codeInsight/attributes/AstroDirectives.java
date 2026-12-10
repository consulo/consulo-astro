package org.jetbrains.astro.codeInsight.attributes;

import consulo.xml.language.psi.XmlTag;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The template directives of Astro (the {@code astro.web-types.json} contributions): {@code class:list},
 * {@code set:html}, {@code set:text}, {@code is:raw} on any element, the client directives {@code client:load} /
 * {@code idle} / {@code visible} / {@code media} / {@code only}, {@code is:global} of {@code <style>},
 * {@code is:inline} / {@code define:vars} of {@code <script>} / {@code <style>}.
 */
public final class AstroDirectives {
    public static final String CLIENT_PREFIX = "client:";

    public enum Target {
        ANY,
        STYLE,
        SCRIPT_OR_STYLE
    }

    public record Directive(String name, Target target, String docUrl) {
        public boolean isApplicable(XmlTag tag) {
            String tagName = tag.getName().toLowerCase(Locale.ROOT);
            return switch (target) {
                case ANY -> true;
                case STYLE -> tagName.equals("style");
                case SCRIPT_OR_STYLE -> tagName.equals("style") || tagName.equals("script");
            };
        }
    }

    private static final String DOCS = "https://docs.astro.build/en/reference/directives-reference/";

    public static final List<Directive> DIRECTIVES = List.of(
        new Directive("class:list", Target.ANY, DOCS + "#classlist"),
        new Directive("set:html", Target.ANY, DOCS + "#sethtml"),
        new Directive("set:text", Target.ANY, DOCS + "#settext"),
        new Directive("is:raw", Target.ANY, DOCS + "#israw"),
        new Directive(CLIENT_PREFIX + "load", Target.ANY, DOCS + "#clientload"),
        new Directive(CLIENT_PREFIX + "idle", Target.ANY, DOCS + "#clientidle"),
        new Directive(CLIENT_PREFIX + "visible", Target.ANY, DOCS + "#clientvisible"),
        new Directive(CLIENT_PREFIX + "media", Target.ANY, DOCS + "#clientmedia"),
        new Directive(CLIENT_PREFIX + "only", Target.ANY, DOCS + "#clientonly"),
        new Directive("is:global", Target.STYLE, DOCS + "#isglobal"),
        new Directive("is:inline", Target.SCRIPT_OR_STYLE, DOCS + "#isinline"),
        new Directive("define:vars", Target.SCRIPT_OR_STYLE, DOCS + "#definevars")
    );

    private AstroDirectives() {
    }

    public static @org.jspecify.annotations.Nullable Directive find(String attributeName, XmlTag tag) {
        for (Directive directive : DIRECTIVES) {
            if (directive.name().equals(attributeName) && directive.isApplicable(tag)) {
                return directive;
            }
        }
        return null;
    }

    public static List<Directive> getApplicable(XmlTag tag) {
        List<Directive> result = new ArrayList<>();
        for (Directive directive : DIRECTIVES) {
            if (directive.isApplicable(tag)) {
                result.add(directive);
            }
        }
        return result;
    }
}
