package br.com.vinibarber.view;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class DecoratorTest {
    @Test void decoratorsComposePoleAndFooterOnEveryPage() {
        String html=Pages.layout("Teste","<section>Olá</section>");
        assertTrue(html.contains("class=\"pole\"")); assertTrue(html.contains("ViniBarber · Seu estilo")); assertTrue(html.contains("<section>Olá</section>"));
    }
}
