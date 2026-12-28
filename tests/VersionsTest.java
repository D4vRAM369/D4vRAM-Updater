package io.github.d4vram369.updateit;

public class VersionsTest {
    public static void main(String[] args) {
        assert Notes.plain("### Español\n- **Cambio**\n### English\nOther").equals("• Cambio");
        assert Notes.plain("[Notas](https://example.com)").equals("Notas");
        String id="5d8cfba5-8faa-4176-a689-c47b982c41ee";
        assert Notes.html("<img src=\"https://private-user-images.githubusercontent.com/77/48-"+id+".png?jwt=a.b_c-d\" width=\"4\">")
            .equals("<img src=\"https://github.com/user-attachments/assets/"+id+"\" width=\"4\">");
        String es="<h2>🇪🇸 Español</h2>", en="<h2>🇬🇧 English</h2>";
        assert Notes.html("<p>v1</p>"+es+"<p>Hola</p>"+en+"<p>Hi</p>").equals("<p>v1</p><p>Hola</p>");
        assert Notes.html("<p>v1</p>"+en+"<p>Hi</p>"+es+"<p>Hola</p>").equals("<p>v1</p><p>Hola</p>");
        assert Notes.html(en+"<p>Hi</p>").equals(en+"<p>Hi</p>");
        assert Notes.html("<h2>English learning</h2><p>a</p>").equals("<h2>English learning</h2><p>a</p>");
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
