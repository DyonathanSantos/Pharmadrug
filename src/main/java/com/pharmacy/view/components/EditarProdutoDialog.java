package com.pharmacy.view.components;

import com.pharmacy.model.Category;
import com.pharmacy.model.Product;
import com.pharmacy.service.ProductService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;

import java.math.BigDecimal;

/** Janela de edição de um produto (disponível somente para administradores). */
public class EditarProdutoDialog extends Dialog {

    private final Product produto;
    private final ProductService productService;
    private final Runnable aoSalvar;

    private final TextField nome = new TextField("Nome");
    private final TextArea descricao = new TextArea("Descrição");
    private final NumberField preco = new NumberField("Preço");
    private final Select<Category> categoria = new Select<>();
    private final NumberField estoque = new NumberField("Estoque");
    private final TextField imagem = new TextField("URL da imagem");

    /**
     * @param aoSalvar ação executada depois que o produto é salvo
     *                 (ex.: recarregar o catálogo)
     */
    public EditarProdutoDialog(Product produto,
                               ProductService productService,
                               Runnable aoSalvar) {
        this.produto = produto;
        this.productService = productService;
        this.aoSalvar = aoSalvar;

        setHeaderTitle("Editar produto");

        configurarCampos();
        preencherCampos();

        add(criarFormulario());
    }

    private void configurarCampos() {
        preco.setMin(0);
        preco.setStep(0.01);

        estoque.setMin(0);
        estoque.setStep(1);

        categoria.setLabel("Categoria");
        categoria.setItems(Category.values());
        categoria.setItemLabelGenerator(Category::getLabel);
    }

    private void preencherCampos() {
        nome.setValue(produto.getName());
        descricao.setValue(produto.getDescription());
        preco.setValue(produto.getPrice().doubleValue());
        categoria.setValue(produto.getCategory());
        estoque.setValue(produto.getStock().doubleValue());
        imagem.setValue(produto.getImage() == null ? "" : produto.getImage());
    }

    private VerticalLayout criarFormulario() {
        Button salvar = new Button("Salvar", e -> salvar());
        salvar.addClassName("ph-primary-button");

        Button cancelar = new Button("Cancelar", e -> close());
        cancelar.addClassName("ph-secondary-button");

        VerticalLayout formulario = new VerticalLayout(
                nome,
                descricao,
                preco,
                categoria,
                estoque,
                imagem,
                new HorizontalLayout(salvar, cancelar)
        );
        formulario.setWidth("min(420px, 90vw)");

        return formulario;
    }

    private void salvar() {
        if (camposObrigatoriosVazios()) {
            Notification.show("Preencha todos os campos.");
            return;
        }

        produto.setName(nome.getValue());
        produto.setDescription(descricao.getValue());
        produto.setPrice(BigDecimal.valueOf(preco.getValue()));
        produto.setCategory(categoria.getValue());
        produto.setStock(estoque.getValue().intValue());
        produto.setImage(imagem.getValue().isBlank() ? null : imagem.getValue());

        productService.update(produto);

        close();
        aoSalvar.run();
        Notification.show("Produto atualizado.");
    }

    private boolean camposObrigatoriosVazios() {
        return nome.isEmpty()
                || descricao.isEmpty()
                || categoria.getValue() == null
                || preco.getValue() == null
                || estoque.getValue() == null;
    }
}
