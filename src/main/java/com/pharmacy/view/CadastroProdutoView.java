package com.pharmacy.view;

import com.pharmacy.model.Category;
import com.pharmacy.model.Product;
import com.pharmacy.security.SessaoUsuario;
import com.pharmacy.service.ProductService;
import com.pharmacy.view.components.AppHeader;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;

@PageTitle("Cadastrar produto | Pharmacy")
@Route("cadastro-produto")
public class CadastroProdutoView extends Div implements BeforeEnterObserver {

    private final ProductService productService;

    private final TextField nome = new TextField("Nome do produto");
    private final TextArea descricao = new TextArea("Descrição");
    private final NumberField preco = new NumberField("Preço (R$)");
    private final Select<Category> categoria = new Select<>();
    private final NumberField estoque = new NumberField("Estoque");
    private final TextField imagem = new TextField("Imagem (URL)");

    public CadastroProdutoView(ProductService productService) {
        this.productService = productService;

        addClassName("ph-page");

        configurarCampos();

        Div container = new Div(criarPainel());
        container.addClassName("ph-container");

        add(new AppHeader(), container);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SessaoUsuario.estaLogado()) {
            event.forwardTo(LoginView.class);
        } else if (!SessaoUsuario.isAdmin()) {
            event.forwardTo(CatalogoView.class);
        }
    }

    // ------------------------------------------------------------------
    // Construção da tela
    // ------------------------------------------------------------------

    private void configurarCampos() {
        nome.setPlaceholder("Ex.: Vitamina C");
        descricao.setPlaceholder("Descrição do produto");
        imagem.setPlaceholder("https://...");

        categoria.setLabel("Categoria");
        categoria.setItems(Category.values());
        categoria.setItemLabelGenerator(Category::getLabel);
        categoria.setPlaceholder("Selecione uma categoria");

        preco.setMin(0);
        preco.setStep(0.01);

        estoque.setMin(0);
        estoque.setStep(1);

        nome.setRequiredIndicatorVisible(true);
        descricao.setRequiredIndicatorVisible(true);
        preco.setRequiredIndicatorVisible(true);
        categoria.setRequiredIndicatorVisible(true);
        estoque.setRequiredIndicatorVisible(true);
    }

    private Component criarPainel() {
        Paragraph introducao = new Paragraph(
                "Preencha as informações para adicionar um produto ao catálogo."
        );

        Div campos = new Div(nome, descricao, preco, categoria, estoque, imagem);
        campos.addClassName("form-fields");

        Div painel = new Div(
                new H1("Cadastrar produto"),
                introducao,
                campos,
                criarAcoes()
        );
        painel.addClassName("form-panel");

        return painel;
    }

    private Component criarAcoes() {
        Button salvar = new Button("Salvar produto", e -> salvarProduto());
        salvar.addClassName("ph-primary-button");

        Button voltar = new Button(
                "Voltar ao catálogo",
                e -> getUI().ifPresent(ui -> ui.navigate("catalogo"))
        );
        voltar.addClassName("ph-secondary-button");

        Div acoes = new Div(salvar, voltar);
        acoes.addClassName("form-actions");

        return acoes;
    }

    // ------------------------------------------------------------------
    // Ações
    // ------------------------------------------------------------------

    private void salvarProduto() {
        if (camposObrigatoriosVazios()) {
            Notification.show("Preencha todos os campos obrigatórios.");
            return;
        }

        if (valoresInvalidos()) {
            Notification.show("Informe preço e estoque válidos.");
            return;
        }

        try {
            Product product = new Product(
                    nome.getValue().trim(),
                    descricao.getValue().trim(),
                    BigDecimal.valueOf(preco.getValue()),
                    categoria.getValue(),
                    estoque.getValue().intValue(),
                    imagem.getValue().isBlank() ? null : imagem.getValue().trim()
            );

            productService.register(product);

            Notification.show("Produto cadastrado com sucesso!");
            limparCampos();

        } catch (Exception e) {
            Notification.show("Não foi possível cadastrar o produto: " + e.getMessage());
        }
    }

    private boolean camposObrigatoriosVazios() {
        return nome.isEmpty()
                || descricao.isEmpty()
                || categoria.getValue() == null
                || preco.getValue() == null
                || estoque.getValue() == null;
    }

    private boolean valoresInvalidos() {
        return preco.getValue() < 0
                || estoque.getValue() < 0
                || estoque.getValue() % 1 != 0;
    }

    private void limparCampos() {
        nome.clear();
        descricao.clear();
        preco.clear();
        categoria.clear();
        estoque.clear();
        imagem.clear();
    }
}
