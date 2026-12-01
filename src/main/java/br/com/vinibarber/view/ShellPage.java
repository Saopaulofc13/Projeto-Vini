package br.com.vinibarber.view;
public record ShellPage(String title, String content) implements Pagina {
    public String render() { return "<!doctype html><html lang=\"pt-BR\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>"+title+" · ViniBarber</title><link rel=\"stylesheet\" href=\"/style.css\"></head><body><header class=\"top\"><div class=\"brand\"><span class=\"brand-icon\">💈</span><div><b>ViniBarber</b><small>BARBEARIA • ESTILO • ATITUDE</small></div></div><nav><a href=\"/\">Início</a><a href=\"/clientes\">Clientes</a><a href=\"/agendamentos\">Agenda</a><a class=\"nav-cta\" href=\"/agendamentos/novo\">+ Agendar</a></nav></header><main>"+content+"</main></body></html>"; }
}
