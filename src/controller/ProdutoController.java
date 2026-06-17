package controller;

import model.Produto;
import model.ProdutoDAO;
import java.util.List;

/**
 * Controller responsável pelas ações relacionadas a Produtos.
 * Faz a ponte entre a View e o Model.
 */
public class ProdutoController {

    private ProdutoDAO produtoDAO;

    public ProdutoController() {
        this.produtoDAO = new ProdutoDAO();
    }

    /**
     * Cadastra um novo produto.
     * @return "OK" ou mensagem de erro.
     */
    public String cadastrar(String nome, String descricao, String precoStr, String qtdStr, String categoria) {
        String resultado = "Erro ao cadastrar o produto.";
        try {
            validarCampos(nome, precoStr, qtdStr);

            double preco = Double.parseDouble(precoStr.replace(",", "."));
            int qtd = Integer.parseInt(qtdStr);

            Produto produto = new Produto(nome.trim(), descricao.trim(), preco, qtd, categoria.trim());
            if (produtoDAO.inserir(produto)) {
                resultado = "OK";
            }
        } catch (IllegalArgumentException e) {
            resultado = e.getMessage();
        } finally {
            // Operação de cadastro concluída
        }
        return resultado;
    }

    /**
     * Atualiza um produto existente.
     * @return "OK" ou mensagem de erro.
     */
    public String atualizar(int id, String nome, String descricao, String precoStr, String qtdStr, String categoria) {
        String resultado = "Erro ao atualizar o produto.";
        try {
            validarCampos(nome, precoStr, qtdStr);

            double preco = Double.parseDouble(precoStr.replace(",", "."));
            int qtd = Integer.parseInt(qtdStr);

            Produto produto = new Produto(id, nome.trim(), descricao.trim(), preco, qtd, categoria.trim());
            if (produtoDAO.atualizar(produto)) {
                resultado = "OK";
            }
        } catch (IllegalArgumentException e) {
            resultado = e.getMessage();
        } finally {
            // Operação de atualização concluída
        }
        return resultado;
    }

    /**
     * Remove um produto pelo ID.
     * @return "OK" ou mensagem de erro.
     */
    public String remover(int id) {
        String resultado = "Erro ao remover o produto.";
        try {
            if (id <= 0) {
                throw new IllegalArgumentException("ID de produto inválido.");
            }
            if (produtoDAO.remover(id)) {
                resultado = "OK";
            }
        } catch (IllegalArgumentException e) {
            resultado = e.getMessage();
        } finally {
            // Operação de remoção concluída
        }
        return resultado;
    }

    /**
     * Lista todos os produtos.
     */
    public List<Produto> listarTodos() {
        return produtoDAO.listarTodos();
    }

    /**
     * Lista apenas produtos com estoque disponível.
     */
    public List<Produto> listarDisponiveis() {
        return produtoDAO.listarDisponiveis();
    }

    /**
     * Busca produto por ID.
     */
    public Produto buscarPorId(int id) {
        return produtoDAO.buscarPorId(id);
    }

    /**
     * Valida campos comuns do produto.
     * @throws IllegalArgumentException quando os dados são inválidos.
     */
    private void validarCampos(String nome, String precoStr, String qtdStr) throws IllegalArgumentException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto não pode estar vazio.");
        }
        try {
            double preco = Double.parseDouble(precoStr.replace(",", "."));
            if (preco <= 0) {
                throw new IllegalArgumentException("O preço deve ser maior que zero.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Preço inválido. Use formato numérico (ex: 9.99)");
        }
        try {
            int qtd = Integer.parseInt(qtdStr);
            if (qtd < 0) {
                throw new IllegalArgumentException("Quantidade não pode ser negativa.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantidade inválida. Digite um número inteiro.");
        }
    }
}
