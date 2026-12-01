package br.com.vinibarber.view;

public class BarberPoleDecorator extends HtmlDecorator {

    public BarberPoleDecorator(Pagina pagina) {
        super(pagina);
    }

    @Override
    public String render() {
        return pagina.render().replace("<body>", "<body><div class=\"pole\" aria-hidden=\"true\"></div>");
    }
}
