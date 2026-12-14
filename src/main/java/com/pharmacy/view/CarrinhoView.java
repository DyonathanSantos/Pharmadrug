package com.pharmacy.view;

import com.pharmacy.model.CartItem;
import com.pharmacy.security.SessaoUsuario;
import com.pharmacy.service.CarrinhoService;
import com.pharmacy.util.Moeda;
import com.pharmacy.view.components.AppHeader;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.util.Map;

@Route("carrinho")
@PageTitle("Carrinho | Pharmacy")
public class CarrinhoView extends Div implements BeforeEnterObserver {

    private final Div items = new Div();
    private final H3 total = new H3();

    public CarrinhoView() {
        addClassName("ph-page");
        items.addClassName("cart-list");

        Div container = new Div(
                criarTitulo(),
                items,
                criarResumo()
        );
        container.addClassName("ph-container");

        add(new AppHeader(), container);

        refresh();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SessaoUsuario.estaLogado()) {
            event.forwardTo(LoginView.class);
        }
    }

    // ------------------------------------------------------------------
    // Construção da tela
    // ------------------------------------------------------------------

    private Component criarTitulo() {
        Button voltar = new Button(
                "Continuar comprando",
                e -> getUI().ifPresent(ui -> ui.navigate("catalogo"))
        );
        voltar.addClassName("ph-secondary-button");

        Div titulo = new Div(new H1("Meu carrinho"), voltar);
        titulo.addClassName("page-heading");

        return titulo;
    }

    private Component criarResumo() {
        Button limpar = new Button("Limpar carrinho", e -> {
            CarrinhoService.clear();
            refresh();
        });
        limpar.addClassName("ph-secondary-button");

        Div resumo = new Div(total, limpar);
        resumo.addClassName("cart-summary");

        return resumo;
    }

    // ------------------------------------------------------------------
    // Lista de itens
    // ------------------------------------------------------------------

    private void refresh() {
        items.removeAll();

        BigDecimal soma = BigDecimal.ZERO;

        for (Map.Entry<Integer, CartItem> entry : CarrinhoService.getItems().entrySet()) {
            CartItem item = entry.getValue();

            BigDecimal subtotal = item.getProduct().getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            soma = soma.add(subtotal);
            items.add(criarLinha(entry.getKey(), item, subtotal));
        }

        total.setText("Total: " + Moeda.formatar(soma));

        if (CarrinhoService.getItems().isEmpty()) {
            items.add(new Paragraph("Seu carrinho está vazio."));
        }
    }

    private Component criarLinha(Integer productId, CartItem item, BigDecimal subtotal) {
        Span quantidade = new Span("Quantidade: " + item.getQuantity());
        Span preco = new Span("Subtotal: " + Moeda.formatar(subtotal));

        Div linha = new Div(
                new H3(item.getProduct().getName()),
                quantidade,
                preco,
                criarAcoes(productId, item)
        );
        linha.addClassName("cart-row");

        return linha;
    }

    private Component criarAcoes(Integer productId, CartItem item) {
        Button diminuir = new Button("−", e -> {
            if (item.getQuantity() <= 1) {
                CarrinhoService.remove(productId);
            } else {
                item.setQuantity(item.getQuantity() - 1);
            }
            refresh();
        });

        Button aumentar = new Button("+", e -> {
            if (item.getQuantity() < item.getProduct().getStock()) {
                item.setQuantity(item.getQuantity() + 1);
            } else {
                Notification.show("Quantidade máxima disponível em estoque.");
            }
            refresh();
        });

        Button remover = new Button("Remover", e -> {
            CarrinhoService.remove(productId);
            refresh();
        });

        diminuir.addClassName("ph-secondary-button");
        aumentar.addClassName("ph-secondary-button");
        remover.addClassName("ph-secondary-button");

        Div acoes = new Div(diminuir, aumentar, remover);
        acoes.addClassName("cart-row-actions");

        return acoes;
    }
}
