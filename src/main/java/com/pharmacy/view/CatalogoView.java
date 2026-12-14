package com.pharmacy.view;

import com.pharmacy.model.Category;
import com.pharmacy.model.Product;
import com.pharmacy.security.SessaoUsuario;
import com.pharmacy.service.CarrinhoService;
import com.pharmacy.service.ProductService;
import com.pharmacy.util.Moeda;
import com.pharmacy.view.components.AppHeader;
import com.pharmacy.view.components.EditarProdutoDialog;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@PageTitle("Catálogo | Pharmacy")
@Route("catalogo")
public class CatalogoView extends Div implements BeforeEnterObserver {

    private static final String IMAGEM_BANNER = "images/banner.avif";

    private final ProductService productService;

    private final Div cards = new Div();
    private final Div categoryNavigation = new Div();
    private final TextField busca = new TextField();

    private Category categoriaSelecionada = null;

    public CatalogoView(ProductService productService) {
        this.productService = productService;

        addClassName("ph-page");

        cards.addClassName("product-grid");
        categoryNavigation.addClassName("category-navigation");

        Div container = new Div(
                criarBanner(),
                criarDestaques(),
                criarTituloCatalogo(),
                criarBarraDeFerramentas(),
                cards
        );
        container.addClassName("ph-container");

        add(new AppHeader(), container);

        montarNavegacaoCategorias();
        atualizarCatalogo();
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

    private Component criarBanner() {

        Span selo = new Span("Cuidado que chega até você");
        selo.addClassName("ph-badge");

        H1 titulo = new H1("Sua saúde, com mais leveza.");

        Paragraph descricao = new Paragraph(
                "Medicamentos, vitaminas e cuidado pessoal "
                        + "com compra simples, segura e entrega rápida."
        );

        Button verProdutos = new Button(
                "Ver produtos",
                VaadinIcon.ARROW_RIGHT.create(),
                e -> rolarAteProdutos()
        );
        verProdutos.setIconAfterText(true);
        verProdutos.addClassName("ph-primary-button");

        Div conteudo = new Div(selo, titulo, descricao, verProdutos);
        conteudo.addClassName("ph-banner-content");

        Image imagem = new Image(
                IMAGEM_BANNER,
                "Profissional de saúde utilizando o celular"
        );
        imagem.addClassName("ph-banner-image");

        Div banner = new Div(conteudo, imagem);
        banner.addClassName("ph-banner");

        return banner;
    }

    private Component criarDestaques() {
        Div destaques = new Div(
                criarDestaque(VaadinIcon.TRUCK, "Entrega rápida", "Receba no mesmo dia"),
                criarDestaque(VaadinIcon.LOCK, "Compra segura", "Seus dados protegidos"),
                criarDestaque(VaadinIcon.CHECK_CIRCLE, "Produtos confiáveis", "Procedência garantida")
        );
        destaques.addClassName("ph-highlights");

        return destaques;
    }

    private Component criarDestaque(VaadinIcon icone, String titulo, String texto) {
        Div iconeBox = new Div(icone.create());
        iconeBox.addClassName("ph-highlight-icon");

        Span tituloSpan = new Span(titulo);
        tituloSpan.addClassName("ph-highlight-title");

        Span textoSpan = new Span(texto);
        textoSpan.addClassName("ph-highlight-text");

        Div descricao = new Div(tituloSpan, textoSpan);

        Div destaque = new Div(iconeBox, descricao);
        destaque.addClassName("ph-highlight");

        return destaque;
    }

    private Component criarTituloCatalogo() {
        Span sobretitulo = new Span("Nossa seleção");
        sobretitulo.addClassName("ph-eyebrow");

        Div textos = new Div(sobretitulo, new H2("Encontre o que precisa"));

        Div titulo = new Div(textos);
        titulo.addClassName("catalog-heading");

        // O botão de cadastro só aparece para administradores
        if (SessaoUsuario.isAdmin()) {
            Button cadastrar = new Button(
                    "Cadastrar produto",
                    VaadinIcon.PLUS.create(),
                    e -> getUI().ifPresent(ui -> ui.navigate("cadastro-produto"))
            );
            cadastrar.addClassName("ph-secondary-button");
            titulo.add(cadastrar);
        }

        return titulo;
    }

    private Component criarBarraDeFerramentas() {
        busca.setPlaceholder("Buscar produtos...");
        busca.setClearButtonVisible(true);
        busca.addClassName("catalog-search");
        busca.setValueChangeMode(ValueChangeMode.EAGER);
        busca.addValueChangeListener(event -> atualizarCatalogo());

        Div barra = new Div(categoryNavigation, busca);
        barra.addClassName("catalog-toolbar");

        return barra;
    }

    // ------------------------------------------------------------------
    // Categorias
    // ------------------------------------------------------------------

    private void montarNavegacaoCategorias() {
        categoryNavigation.removeAll();

        categoryNavigation.add(criarAbaCategoria("Todas", null));

        for (Category category : Category.values()) {
            categoryNavigation.add(criarAbaCategoria(category.getLabel(), category));
        }
    }

    private Button criarAbaCategoria(String texto, Category category) {
        Button aba = new Button(texto, e -> selecionarCategoria(category));

        aba.addClassName(
                category == categoriaSelecionada
                        ? "category-tab-active"
                        : "category-tab"
        );

        return aba;
    }

    private void selecionarCategoria(Category category) {
        categoriaSelecionada = category;

        montarNavegacaoCategorias();
        atualizarCatalogo();
    }

    // ------------------------------------------------------------------
    // Lista de produtos
    // ------------------------------------------------------------------

    private void atualizarCatalogo() {
        cards.removeAll();

        String termo = busca.getValue() == null
                ? ""
                : busca.getValue().trim().toLowerCase();

        for (Product product : productService.findAll()) {
            if (passaNoFiltro(product, termo)) {
                cards.add(criarCard(product));
            }
        }

        if (cards.getChildren().findAny().isEmpty()) {
            Paragraph vazio = new Paragraph("Nenhum produto encontrado.");
            vazio.addClassName("product-empty");
            cards.add(vazio);
        }
    }

    private boolean passaNoFiltro(Product product, String termo) {
        boolean categoriaOk = categoriaSelecionada == null
                || product.getCategory() == categoriaSelecionada;

        boolean termoOk = contem(product.getName(), termo)
                || contem(product.getDescription(), termo);

        return categoriaOk && termoOk;
    }

    private boolean contem(String texto, String termo) {
        String base = texto == null ? "" : texto.toLowerCase();
        return base.contains(termo);
    }

    private Component criarCard(Product product) {
        Span categoria = new Span(product.getCategory().getLabel());
        categoria.addClassName("product-category");

        Paragraph descricao = new Paragraph(product.getDescription());
        descricao.addClassName("product-description");

        H3 preco = new H3(Moeda.formatar(product.getPrice()));
        preco.addClassName("product-price");

        Span estoque = new Span("Estoque: " + product.getStock());
        estoque.addClassName("product-stock");

        Div corpo = new Div(
                categoria,
                new H3(product.getName()),
                descricao,
                preco,
                estoque,
                criarAcoes(product)
        );
        corpo.addClassName("product-card-body");

        Div card = new Div(criarImagemProduto(product), corpo);
        card.addClassName("product-card");

        return card;
    }

    private Component criarImagemProduto(Product product) {
        boolean temImagem = product.getImage() != null
                && !product.getImage().isBlank();

        if (temImagem) {
            Image imagem = new Image(product.getImage(), product.getName());
            imagem.addClassName("product-image");
            return imagem;
        }

        Div placeholder = new Div(new Span("✚"));
        placeholder.addClassName("product-image-placeholder");
        return placeholder;
    }

    private Component criarAcoes(Product product) {
        boolean temEstoque = product.getStock() != null && product.getStock() > 0;

        Button adicionar = new Button(
                "Adicionar ao carrinho",
                VaadinIcon.CART.create(),
                e -> adicionarAoCarrinho(product)
        );
        adicionar.addClassName("ph-primary-button");
        adicionar.setEnabled(temEstoque);

        Div acoes = new Div(adicionar);
        acoes.addClassName("product-actions");

        // Edição disponível somente para administradores
        if (SessaoUsuario.isAdmin()) {
            Button editar = new Button("Editar", e -> abrirEdicao(product));
            editar.addClassName("ph-secondary-button");
            acoes.add(editar);
        }

        return acoes;
    }

    // ------------------------------------------------------------------
    // Ações
    // ------------------------------------------------------------------

    private void adicionarAoCarrinho(Product product) {
        if (product.getStock() == null || product.getStock() <= 0) {
            Notification.show("Produto sem estoque.");
            return;
        }

        CarrinhoService.add(product);
        Notification.show("Produto adicionado ao carrinho.");
    }

    private void abrirEdicao(Product product) {
        new EditarProdutoDialog(product, productService, this::atualizarCatalogo).open();
    }

    private void rolarAteProdutos() {
        cards.getElement().executeJs(
                "this.scrollIntoView({behavior: 'smooth', block: 'start'})"
        );
    }
}
