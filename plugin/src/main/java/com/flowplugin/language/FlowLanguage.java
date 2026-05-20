package com.flowplugin.language;

import com.intellij.lang.Language;
import com.intellij.psi.LanguageVersion;

/**
 * Language definition for .flw flow diagram files.
 */
public class FlowLanguage extends Language {
    public static final String FLOW_FILE_EXTENSION = "flw";
    public static final String FLOW_LANGUAGE_NAME = "FlowDiagram";

    public FlowLanguage() {
        super(FLOW_LANGUAGE_NAME);
    }

    @Override
    public Language getIndexedLanguage() {
        return this;
    }

    @Override
    public LanguageVersion[] getVersions() {
        return new LanguageVersion[]{
            new FlowLanguageVersion(this, "1.0")
        };
    }

    private static class FlowLanguageVersion extends LanguageVersion {
        public FlowLanguageVersion(Language language, String version) {
            super(language, version);
        }
    }
}