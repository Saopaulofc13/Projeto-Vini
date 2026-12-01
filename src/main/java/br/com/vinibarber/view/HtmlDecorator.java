package br.com.vinibarber.view;
public abstract class HtmlDecorator implements Pagina {
    protected final Pagina pagina;
    protected HtmlDecorator(Pagina pagina) { this.pagina=pagina; }

    /**
     *
     * @return
     */
    @Override
    public String render() { return pagina.render(); }
}
