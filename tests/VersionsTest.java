package io.github.d4vram369.updateit;

public class VersionsTest {
    public static void main(String[] args) {
        assert Notes.plain("### Español\n- **Cambio**\n### English\nOther").equals("• Cambio");
        assert Notes.plain("[Notas](https://example.com)").equals("Notas");
        assert Versions.isPrerelease("v1.3.1-beta");
        assert !Versions.isPrerelease("v1.3.1");
        assert Versions.compare("v1.3.0", "1.3") == 0;
        assert Versions.compare("v2.0.4", "2.0.2") > 0;
        assert Versions.compare("v2.0.4", "2.0.10") < 0;
        assert Versions.compare("1.3.1-beta", "1.3.1") < 0;
        assert Versions.compare("1.3.1-beta2", "1.3.1-beta1") > 0;
        assert Versions.compare("v2.0-rc.2", "2.0-beta.3") > 0;
        assert Versions.compare("build-preview", "1.2") == null;
        assert Versions.compare("99999999999", "2.0") == null;
    }
}
