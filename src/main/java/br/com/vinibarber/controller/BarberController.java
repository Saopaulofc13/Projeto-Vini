package br.com.vinibarber.controller;

import br.com.vinibarber.dao.*;
import br.com.vinibarber.model.*;
import br.com.vinibarber.pattern.*;
import br.com.vinibarber.view.Pages;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.*;

public class BarberController {
    private final ClienteDAO clientes;
    private final AgendamentoDAO agenda;
    private final CommandFactory commands;
    public BarberController(ClienteDAO clientes, AgendamentoDAO agenda) { this.clientes=clientes; this.agenda=agenda; this.commands=new CommandFactory(agenda); }

    public void handle(HttpExchange x) throws IOException {
        try {
            String path=x.getRequestURI().getPath(), method=x.getRequestMethod();
            if (path.equals("/") && method.equals("GET")) { html(x, Pages.home(clientes.listar(),agenda.listar())); return; }
            if (path.equals("/clientes") && method.equals("GET")) { html(x,Pages.clientes(clientes.listar(),query(x,"msg"))); return; }
            if (path.equals("/clientes/novo") && method.equals("GET")) { html(x,Pages.clienteForm(query(x,"msg"))); return; }
            if (path.equals("/clientes") && method.equals("POST")) {
                Map<String,String> f=form(x); clientes.salvar(new Cliente(f.get("nome"),f.get("telefone"),f.get("email")));
                redirect(x,"/clientes?msg="+enc("Cliente cadastrado com sucesso.")); return;
            }
            if (path.equals("/agendamentos") && method.equals("GET")) { html(x,Pages.agendamentos(agenda.listar(),clientes.listar(),query(x,"msg"))); return; }
            if (path.equals("/agendamentos/novo") && method.equals("GET")) { html(x,Pages.agendamentoForm(clientes.listar(),null,query(x,"msg"))); return; }
            if (path.equals("/agendamentos") && method.equals("POST")) {
                Agendamento a=fromForm(form(x),null); ensureAvailable(a,null); commands.criar("criar",a,null).executar();
                redirect(x,"/agendamentos?msg="+enc("Agendamento criado com sucesso.")); return;
            }
            if (path.equals("/agendamentos/editar") && method.equals("GET")) {
                Agendamento a=agenda.buscar(query(x,"id")).orElseThrow(()->new IllegalArgumentException("Agendamento não encontrado.")); html(x,Pages.agendamentoForm(clientes.listar(),a,query(x,"msg"))); return;
            }
            if (path.equals("/agendamentos/editar") && method.equals("POST")) {
                Map<String,String> f=form(x); String id=req(f,"id"); agenda.buscar(id).orElseThrow(()->new IllegalArgumentException("Agendamento não encontrado."));
                Agendamento a=fromForm(f,id); ensureAvailable(a,id); commands.criar("editar",a,id).executar();
                redirect(x,"/agendamentos?msg="+enc("Agendamento atualizado com sucesso.")); return;
            }
            if (path.equals("/agendamentos/cancelar") && method.equals("POST")) {
                String id=req(form(x),"id"); commands.criar("cancelar",null,id).executar(); redirect(x,"/agendamentos?msg="+enc("Agendamento cancelado.")); return;
            }
            if (path.startsWith("/api/")) { api(x,path,method); return; }
            if (path.equals("/style.css")) { css(x); return; }
            send(x,404,"text/plain; charset=utf-8","Página não encontrada.");
        } catch (IllegalArgumentException e) {
            if (x.getRequestURI().getPath().startsWith("/api/")) json(x,400,"{\"erro\":\""+jsonEsc(e.getMessage())+"\"}");
            else html(x, Pages.layout("Atenção","<section class=\"panel error-page\"><span class=\"eyebrow blue\">OPS!</span><h1>Não foi possível concluir</h1><p>"+Pages.esc(e.getMessage())+"</p><a class=\"button primary\" href=\"/\">Voltar ao início</a></section>"));
        } catch (Exception e) { send(x,500,"text/plain; charset=utf-8","Erro interno. Consulte o console da aplicação."); e.printStackTrace(); }
    }
    private void api(HttpExchange x,String path,String method) throws IOException {
        if(path.equals("/api/clientes")) {
            if(method.equals("GET")){ json(x,200,"["+String.join(",",clientes.listar().stream().map(c->"{\"id\":\""+jsonEsc(c.id())+"\",\"nome\":\""+jsonEsc(c.nome())+"\",\"telefone\":\""+jsonEsc(c.telefone())+"\",\"email\":\""+jsonEsc(c.email())+"\"}").toList())+"]"); return; }
            if(method.equals("POST")){ Map<String,String> f=jsonFields(body(x)); Cliente c=clientes.salvar(new Cliente(f.get("nome"),f.get("telefone"),f.get("email"))); json(x,201,"{\"id\":\""+jsonEsc(c.id())+"\",\"nome\":\""+jsonEsc(c.nome())+"\"}"); return; }
        }
        if(path.equals("/api/agendamentos")) {
            if(method.equals("GET")){ json(x,200,"["+String.join(",",agenda.listar().stream().map(this::agendamentoJson).toList())+"]"); return; }
            if(method.equals("POST")){ Agendamento a=fromJson(jsonFields(body(x)),null); ensureAvailable(a,null); agenda.salvar(a); json(x,201,agendamentoJson(a)); return; }
        }
        if(path.startsWith("/api/agendamentos/")) {
            String id=path.substring("/api/agendamentos/".length());
            if(method.equals("PUT")){ agenda.buscar(id).orElseThrow(()->new IllegalArgumentException("Agendamento não encontrado.")); Agendamento a=fromJson(jsonFields(body(x)),id); ensureAvailable(a,id); agenda.salvar(a); json(x,200,agendamentoJson(a)); return; }
            if(method.equals("DELETE")){ agenda.remover(id); json(x,200,"{\"ok\":true}"); return; }
        }
        json(x,404,"{\"erro\":\"Endpoint não encontrado.\"}");
    }
    private String agendamentoJson(Agendamento a) { return "{\"id\":\""+jsonEsc(a.id())+"\",\"clienteId\":\""+jsonEsc(a.clienteId())+"\",\"servico\":\""+jsonEsc(a.servico())+"\",\"barbeiro\":\""+jsonEsc(a.barbeiro())+"\",\"dataHora\":\""+a.dataHora()+"\",\"status\":\""+jsonEsc(a.status())+"\"}"; }
    private Agendamento fromForm(Map<String,String> f,String id) { return fromValues(f,id); }
    private Agendamento fromJson(Map<String,String> f,String id) { return fromValues(f,id); }
    private Agendamento fromValues(Map<String,String> f,String id) {
        LocalDateTime dt; try { dt=LocalDateTime.parse(req(f,"dataHora")); } catch (Exception e) { throw new IllegalArgumentException("Data e hora inválidas. Use yyyy-MM-dd'T'HH:mm."); }
        if(!dt.isAfter(LocalDateTime.now())) throw new IllegalArgumentException("Escolha uma data e horário futuros.");
        if(clientes.buscar(req(f,"clienteId")).isEmpty()) throw new IllegalArgumentException("Cliente não encontrado.");
        var b=Agendamento.builder().clienteId(f.get("clienteId")).servico(f.get("servico")).barbeiro(f.get("barbeiro")).dataHora(dt);
        if(id!=null)b.id(id); return b.build();
    }
    private void ensureAvailable(Agendamento a,String ignoredId) {
        boolean conflict=agenda.listar().stream().anyMatch(old->!old.id().equals(ignoredId)&&old.status().equals("Agendado")&&old.barbeiro().equalsIgnoreCase(a.barbeiro())&&old.dataHora().equals(a.dataHora()));
        if(conflict) throw new IllegalArgumentException("Esse barbeiro já possui um agendamento nesse horário.");
    }
    private static String req(Map<String,String> f,String k) { String v=f.get(k); if(v==null||v.isBlank())throw new IllegalArgumentException("Preencha todos os campos obrigatórios."); return v.trim(); }
    private static Map<String,String> form(HttpExchange x) throws IOException { return parseForm(body(x)); }
    private static Map<String,String> parseForm(String body) { Map<String,String> m=new HashMap<>(); for(String pair:body.split("&")){String[] p=pair.split("=",2);m.put(dec(p[0]),p.length>1?dec(p[1]):"");}return m; }
    private static Map<String,String> jsonFields(String raw) { Map<String,String> m=new HashMap<>(); Matcher a=Pattern.compile("\"([^\"]+)\"\\s*:\\s*(?:\"((?:\\\\.|[^\"])*)\"|([^,}\\s]+))").matcher(raw); while(a.find()){String v=a.group(2)!=null?a.group(2):a.group(3);m.put(a.group(1),v.replace("\\\"","\"").replace("\\n","\n").replace("\\\\","\\"));}return m; }
    private static String body(HttpExchange x) throws IOException { return new String(x.getRequestBody().readAllBytes(),StandardCharsets.UTF_8); }
    private static String query(HttpExchange x,String key) { String q=x.getRequestURI().getRawQuery(); if(q==null)return ""; for(String p:q.split("&")){String[] kv=p.split("=",2);if(dec(kv[0]).equals(key))return kv.length>1?dec(kv[1]):"";}return ""; }
    private static String dec(String s) { return URLDecoder.decode(s,StandardCharsets.UTF_8); }
    private static String enc(String s) { return java.net.URLEncoder.encode(s,StandardCharsets.UTF_8); }
    private static String jsonEsc(String s) { return s==null?"":s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r"); }
    private static void html(HttpExchange x,String s)throws IOException{send(x,200,"text/html; charset=utf-8",s);}
    private static void json(HttpExchange x,int status,String s)throws IOException{send(x,status,"application/json; charset=utf-8",s);}
    private static void redirect(HttpExchange x,String to)throws IOException{x.getResponseHeaders().set("Location",to);x.sendResponseHeaders(303,-1);x.close();}
    private static void send(HttpExchange x,int status,String type,String body)throws IOException{byte[] bytes=body.getBytes(StandardCharsets.UTF_8);x.getResponseHeaders().set("Content-Type",type);x.getResponseHeaders().set("X-Content-Type-Options","nosniff");x.getResponseHeaders().set("X-Frame-Options","DENY");x.getResponseHeaders().set("Content-Security-Policy","default-src 'self'; style-src 'self'; form-action 'self'; frame-ancestors 'none'");x.sendResponseHeaders(status,bytes.length);try(var out=x.getResponseBody()){out.write(bytes);}}
    private static void css(HttpExchange x)throws IOException{String css="";try(var in=BarberController.class.getResourceAsStream("/style.css")){if(in!=null)css=new String(in.readAllBytes(),StandardCharsets.UTF_8);}if(css.isBlank())css="body{font-family:Arial;background:#f4f6f9;color:#17243b;margin:0}main{max-width:1100px;margin:40px auto;padding:20px}.top{padding:20px 6%;background:#fff;display:flex;justify-content:space-between}a{color:#d72f40}";send(x,200,"text/css; charset=utf-8",css);}
}
