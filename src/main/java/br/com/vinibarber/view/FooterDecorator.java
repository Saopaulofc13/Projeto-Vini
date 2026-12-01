package br.com.vinibarber.view;
public class FooterDecorator extends HtmlDecorator {
    public FooterDecorator(Pagina pagina) { super(pagina); }
    @Override public String render() { return pagina.render().replace("</body>", "<footer>ViniBarber · Seu estilo, no seu horário.</footer></body>"); }
}
