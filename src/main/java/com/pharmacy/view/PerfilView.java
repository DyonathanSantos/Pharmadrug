package com.pharmacy.view;

import com.pharmacy.model.Client;
import com.pharmacy.model.Role;
import com.pharmacy.security.SessaoUsuario;
import com.pharmacy.service.ClientService;
import com.pharmacy.view.components.AppHeader;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("perfil")
@PageTitle("Meu perfil | Pharmacy")
public class PerfilView extends Div implements BeforeEnterObserver {

    private final ClientService clientService;
    private final Div content = new Div();

    public PerfilView(ClientService clientService) {
        this.clientService = clientService;

        addClassName("ph-page");
        content.addClassName("ph-container");

        add(new AppHeader(), content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Client client = SessaoUsuario.getClient();

        if (client == null) {
            event.forwardTo(LoginView.class);
            return;
        }

        montarTela(client);
    }

    // ------------------------------------------------------------------
    // Construção da tela
    // ------------------------------------------------------------------

    private void montarTela(Client client) {
        content.removeAll();

        content.add(
                criarTitulo(),
                criarLayoutPerfil(client)
        );

        if (SessaoUsuario.isAdmin()) {
            content.add(criarPainelAdmin(client));
        }
    }

    private Component criarTitulo() {
        Span sobretitulo = new Span("Minha conta");
        sobretitulo.addClassName("ph-eyebrow");

        Div titulo = new Div(sobretitulo, new H1("Seu perfil"));
        titulo.addClassName("profile-heading");

        return titulo;
    }

    private Component criarLayoutPerfil(Client client) {
        Div layout = new Div(
                criarMenuLateral(client),
                criarPainelDadosPessoais(client)
        );
        layout.addClassName("profile-layout");

        return layout;
    }

    // ------------------------------------------------------------------
    // Menu lateral
    // ------------------------------------------------------------------

    private Component criarMenuLateral(Client client) {
        Div avatar = new Div(new Span(iniciais(client.getName())));
        avatar.addClassName("profile-avatar");

        Span nome = new Span(client.getName());
        nome.addClassName("profile-user-name");

        Span tipoConta = new Span(rotuloDoCargo(client.getCargo()));
        tipoConta.addClassName("profile-user-role");

        Div identificacao = new Div(nome, tipoConta);

        Div usuario = new Div(avatar, identificacao);
        usuario.addClassName("profile-user");

        Div menu = new Div(
                criarItemMenu("Dados pessoais", VaadinIcon.USER, true, null),
                criarItemMenu("Voltar ao catálogo", VaadinIcon.ARROW_LEFT, false,
                        () -> getUI().ifPresent(ui -> ui.navigate("catalogo"))),
                criarItemMenu("Sair da conta", VaadinIcon.SIGN_OUT, false,
                        SessaoUsuario::logout)
        );
        menu.addClassName("profile-nav");

        Div lateral = new Div(usuario, menu);
        lateral.addClassName("profile-card");

        return lateral;
    }

    private Button criarItemMenu(String texto,
                                 VaadinIcon icone,
                                 boolean ativo,
                                 Runnable acao) {
        Button item = new Button(texto, icone.create());
        item.addClassName(ativo ? "profile-nav-item-active" : "profile-nav-item");

        if (acao != null) {
            item.addClickListener(e -> acao.run());
        }

        return item;
    }

    // ------------------------------------------------------------------
    // Painel de dados pessoais
    // ------------------------------------------------------------------

    private Component criarPainelDadosPessoais(Client client) {
        TextField nome = new TextField("Nome completo");
        nome.setValue(client.getName());

        TextField email = new TextField("E-mail");
        email.setValue(client.getEmail());
        email.setReadOnly(true);

        TextField tipoConta = new TextField("Tipo de conta");
        tipoConta.setValue(rotuloDoCargo(client.getCargo()));
        tipoConta.setReadOnly(true);

        PasswordField senhaAtual = new PasswordField("Senha atual");
        PasswordField novaSenha = new PasswordField("Nova senha (opcional)");

        Div dados = new Div(nome, email, tipoConta);
        dados.addClassName("profile-fields");

        Div seguranca = new Div(senhaAtual, novaSenha);
        seguranca.addClassName("profile-fields");

        Button salvar = new Button("Salvar alterações", e ->
                salvarPerfil(client, nome, senhaAtual, novaSenha)
        );
        salvar.addClassName("ph-primary-button");

        Div acoes = new Div(salvar);
        acoes.addClassName("profile-actions");

        H3 tituloSeguranca = new H3("Segurança");
        tituloSeguranca.addClassName("profile-section-title");

        Div painel = new Div(
                criarCabecalhoPainel(),
                dados,
                tituloSeguranca,
                seguranca,
                acoes
        );
        painel.addClassName("profile-card");

        return painel;
    }

    private Component criarCabecalhoPainel() {
        Paragraph subtitulo = new Paragraph("Mantenha seus dados sempre atualizados.");

        Div cabecalho = new Div(new H2("Dados pessoais"), subtitulo);
        cabecalho.addClassName("profile-panel-header");

        return cabecalho;
    }

    private void salvarPerfil(Client client,
                              TextField nome,
                              PasswordField senhaAtual,
                              PasswordField novaSenha) {
        try {
            clientService.updateProfile(
                    client,
                    nome.getValue(),
                    senhaAtual.getValue(),
                    novaSenha.getValue()
            );

            Notification.show("Perfil atualizado!");
            montarTela(client);

        } catch (Exception ex) {
            Notification.show(ex.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Painel do administrador
    // ------------------------------------------------------------------

    private Component criarPainelAdmin(Client client) {
        Paragraph info = new Paragraph(
                "Somente administradores podem alterar o nível de acesso das contas."
        );

        Div cabecalho = new Div(new H2("Gerenciar usuários"), info);
        cabecalho.addClassName("profile-panel-header");

        Grid<Client> grid = criarGradeUsuarios(client);

        Div painel = new Div(cabecalho, grid);
        painel.addClassNames("profile-card", "profile-admin");

        return painel;
    }

    private Grid<Client> criarGradeUsuarios(Client logado) {
        Grid<Client> grid = new Grid<>();
        grid.setWidthFull();

        grid.addColumn(Client::getName)
                .setHeader("Nome")
                .setAutoWidth(true);

        grid.addColumn(Client::getEmail)
                .setHeader("E-mail")
                .setAutoWidth(true);

        grid.addColumn(user -> rotuloDoCargo(user.getCargo()))
                .setHeader("Permissão")
                .setAutoWidth(true);

        grid.addComponentColumn(user -> criarBotaoPermissao(user, logado, grid))
                .setHeader("Ações");

        carregarUsuarios(grid, logado);

        return grid;
    }

    private Button criarBotaoPermissao(Client user, Client logado, Grid<Client> grid) {
        boolean ehAdmin = user.getCargo() == Role.ADMIN;

        Button alterar = new Button(ehAdmin ? "Tornar cliente" : "Tornar admin");
        alterar.addClassName("ph-secondary-button");
        alterar.setEnabled(!user.getId().equals(logado.getId()));

        alterar.addClickListener(e -> {
            try {
                Role novoCargo = ehAdmin ? Role.CLIENTE : Role.ADMIN;

                clientService.updateRole(SessaoUsuario.getClient(), user.getId(), novoCargo);

                Notification.show("Permissão atualizada.");
                carregarUsuarios(grid, logado);

            } catch (Exception ex) {
                Notification.show(ex.getMessage());
            }
        });

        return alterar;
    }

    private void carregarUsuarios(Grid<Client> grid, Client actor) {
        try {
            grid.setItems(clientService.findAllClients(actor));
        } catch (Exception e) {
            Notification.show("Não foi possível carregar os usuários.");
        }
    }

    // ------------------------------------------------------------------
    // Utilitários
    // ------------------------------------------------------------------

    private String rotuloDoCargo(Role cargo) {
        return cargo == Role.ADMIN ? "Administrador" : "Cliente";
    }

    /** Ex.: "Marina Silva" -> "MS"; "Marina" -> "M". */
    private String iniciais(String nomeCompleto) {
        if (nomeCompleto == null || nomeCompleto.isBlank()) {
            return "?";
        }

        String[] partes = nomeCompleto.trim().split("\\s+");
        String primeira = partes[0].substring(0, 1);

        if (partes.length == 1) {
            return primeira.toUpperCase();
        }

        String ultima = partes[partes.length - 1].substring(0, 1);
        return (primeira + ultima).toUpperCase();
    }
}
