package br.com.vinibarber.view;

import br.com.vinibarber.model.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Renderiza templates HTML independentes, preenchendo apenas os dados dinâmicos. */
public final class Pages {
    private Pages() {}
    private static final DateTimeFormatter FMT=DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    public static String layout(String title,String body) {
        return render("erro.html", Map.of("{{CONTEUDO}}", body));
    }

    public static String home(List<Cliente> clientes,List<Agendamento> agenda) {
        var proximos=agenda.stream().filter(a -> a.dataHora().isAfter(LocalDateTime.now()))
                .sorted(Comparator.comparing(Agendamento::dataHora)).limit(5).toList();
        String rows=proximos.isEmpty()
                ? "<tr><td colspan=\"4\">Nenhum horário futuro. Que tal abrir a agenda?</td></tr>"
                : proximos.stream().map(a -> "<tr><td>"+FMT.format(a.dataHora())+"</td><td>"+esc(clienteNome(clientes,a.clienteId()))+
                    "</td><td>"+esc(a.servico())+"</td><td>"+esc(a.barbeiro())+"</td></tr>").reduce("",String::concat);
        String agendaHtml="<div class=\"table-wrap\"><table><thead><tr><th>Data e hora</th><th>Cliente</th><th>Serviço</th><th>Barbeiro</th></tr></thead><tbody>"+rows+"</tbody></table></div>";
        return render("index.html",Map.of("{{CLIENTE_TOTAL}}",String.valueOf(clientes.size()),
                "{{AGENDA_TOTAL}}",String.valueOf(proximos.size()),"{{AGENDA_CONTEUDO}}",agendaHtml));
    }

    public static String clientes(List<Cliente> clientes,String msg) {
        String rows=clientes.isEmpty()?"<tr><td colspan=\"3\">Ainda não há clientes cadastrados.</td></tr>":
                clientes.stream().map(c -> "<tr><td><b>"+esc(c.nome())+"</b></td><td>"+esc(c.telefone())+
                        "</td><td>"+esc(c.email().isBlank()?"—":c.email())+"</td></tr>").reduce("",String::concat);
        return render("clientes.html",Map.of("{{AVISO}}",notice(msg),"{{CLIENTE_LINHAS}}",rows));
    }

    public static String clienteForm(String msg) {
        return render("cliente-form.html",Map.of("{{AVISO}}",notice(msg)));
    }

    public static String agendamentos(List<Agendamento> items,List<Cliente> clientes,String msg) {
        String rows=items.isEmpty()?"<tr><td colspan=\"6\">Nenhum agendamento encontrado.</td></tr>":
                items.stream().sorted(Comparator.comparing(Agendamento::dataHora).reversed()).map(a ->
                        "<tr><td>"+FMT.format(a.dataHora())+"</td><td><b>"+esc(clienteNome(clientes,a.clienteId()))+
                        "</b></td><td>"+esc(a.servico())+"</td><td>"+esc(a.barbeiro())+
                        "</td><td><span class=\"badge\">"+esc(a.status())+
                        "</span></td><td><div class=\"row-actions\"><a href=\"/agendamentos/editar?id="+esc(a.id())+
                        "\">Editar</a><form method=\"post\" action=\"/agendamentos/cancelar\"><input type=\"hidden\" name=\"id\" value=\""+
                        esc(a.id())+"\"><button class=\"link-danger\">Cancelar</button></form></div></td></tr>").reduce("",String::concat);
        return render("agendamentos.html",Map.of("{{AVISO}}",notice(msg),"{{AGENDA_LINHAS}}",rows));
    }

    public static String agendamentoForm(List<Cliente> clientes,Agendamento atual,String msg) {
        String options=clientes.stream().map(c -> "<option value=\""+esc(c.id())+"\" "+
                (atual!=null&&atual.clienteId().equals(c.id())?"selected":"")+">"+esc(c.nome())+" · "+esc(c.telefone())+
                "</option>").reduce("",String::concat);
        String title=atual==null?"Novo agendamento":"Editar agendamento";
        String date=atual==null?"":atual.dataHora().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
        String customerNotice=clientes.isEmpty()?"<div class=\"notice\">Cadastre um cliente antes de criar um agendamento. <a href=\"/clientes/novo\">Cadastrar cliente →</a></div>":"";
        return render("agendamento-form.html",Map.of("{{TITULO}}",title,"{{AVISO}}",notice(msg),
                "{{CLIENTE_AVISO}}",customerNotice,"{{ACAO}}",atual==null?"/agendamentos":"/agendamentos/editar",
                "{{ID}}",atual==null?"":esc(atual.id()),"{{CLIENTE_OPCOES}}",options,
                "{{SERVICO}}",atual==null?"":esc(atual.servico()),"{{BARBEIRO}}",atual==null?"":esc(atual.barbeiro()),
                "{{DATA_HORA}}",date,"{{BOTAO}}",atual==null?"Confirmar agendamento":"Salvar alterações"));
    }

    private static String render(String resource,Map<String,String> values) {
        try(var in=Pages.class.getResourceAsStream("/"+resource)) {
            if(in==null) return "Template HTML não encontrado: "+esc(resource);
            String html=new String(in.readAllBytes(),StandardCharsets.UTF_8);
            for(var entry:values.entrySet()) html=html.replace(entry.getKey(),entry.getValue());
            String pageHtml=html;
            Pagina page=new BarberPoleDecorator(() -> pageHtml);
            page=new FooterDecorator(page);
            return page.render();
        } catch(IOException e) { throw new IllegalStateException("Não foi possível carregar o template "+resource,e); }
    }

    public static String notice(String msg) { return msg==null||msg.isBlank()?"":"<div class=\"notice\">"+esc(msg)+"</div>"; }
    public static String clienteNome(List<Cliente> clientes,String id) { return clientes.stream().filter(c->c.id().equals(id)).map(Cliente::nome).findFirst().orElse("Cliente removido"); }
    public static String esc(String s) { if(s==null)return ""; return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;"); }
}
