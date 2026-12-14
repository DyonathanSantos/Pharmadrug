package com.pharmacy.view.components;

import com.pharmacy.security.SessaoUsuario;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;

/**
 * Cabeçalho compartilhado por todas as telas internas:
 * marca à esquerda e navegação (carrinho, perfil e sair) à direita.
 */
public class AppHeader extends Div {

    public AppHeader() {
        addClassName("ph-header");

        Div inner = new Div(criarMarca(), criarNavegacao());
        inner.addClassName("ph-header-inner");

        add(inner);
    }

    private Component criarMarca() {
        Div logo = new Div(VaadinIcon.PILLS.create());
        logo.addClassName("ph-logo-icon");

        Span nome = new Span("pharmacy.");
        nome.addClassName("ph-logo-text");

        Div marca = new Div(logo, nome);
        marca.addClassName("ph-brand");
        marca.addClickListener(e -> navegar("catalogo"));

        return marca;
    }

    private Component criarNavegacao() {
        Button carrinho = criarLink("Carrinho", VaadinIcon.CART, "carrinho");
        Button perfil = criarLink("Meu perfil", VaadinIcon.USER, "perfil");

        Button sair = new Button("Sair", VaadinIcon.SIGN_OUT.create());
        sair.addClassName("ph-ghost-button");
        sair.addClickListener(e -> SessaoUsuario.logout());

        Div navegacao = new Div(carrinho, perfil, sair);
        navegacao.addClassName("ph-header-nav");

        return navegacao;
    }

    private Button criarLink(String texto, VaadinIcon icone, String rota) {
        Button botao = new Button(texto, icone.create());
        botao.addClassName("ph-ghost-button");
        botao.addClickListener(e -> navegar(rota));

        return botao;
    }

    private void navegar(String rota) {
        getUI().ifPresent(ui -> ui.navigate(rota));
    }
}
