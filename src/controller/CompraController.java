package controller;

import model.*;
import java.util.List;

/**
 * Controller responsável pelas operações de compra e carrinho.
 */
public class CompraController {

    private Supermercado supermercado;
    private ProdutoDAO produtoDAO;

    public CompraController(Supermercado supermercado) {
        this.supermercado = supermercado;
        this.produtoDAO = new ProdutoDAO();
    }

    /**
     * Adiciona um produto ao carrinho.
     * @return "OK" ou mensagem de erro.
     */
    public String adicionarAoCarrinho(Produto produto, int quantidade) {
        String resultado = "Não foi possível adicionar ao carrinho.";
        try {
            if (produto == null) {
                throw new IllegalArgumentException("Produto inválido.");
            }
            if (quantidade <= 0) {
                throw new IllegalArgumentException("Quantidade deve ser maior que zero.");
            }

            int jaNoCarrinho = 0;
            for (ItemCarrinho item : supermercado.getCarrinho()) {
                if (item.getProduto().getId() == produto.getId()) {
                    jaNoCarrinho = item.getQuantidade();
                    break;
                }
            }

            if ((jaNoCarrinho + quantidade) > produto.getQuantidadeEstoque()) {
                throw new IllegalArgumentException(
                    "Quantidade indisponível em estoque. Disponível: "
                    + (produto.getQuantidadeEstoque() - jaNoCarrinho));
            }

            if (supermercado.adicionarAoCarrinho(produto, quantidade)) {
                resultado = "OK";
            }
        } catch (IllegalArgumentException e) {
            resultado = e.getMessage();
        } finally {
            // Operação no carrinho concluída
        }
        return resultado;
    }

    /**
     * Remove um produto do carrinho pelo ID.
     */
    public boolean removerDoCarrinho(int produtoId) {
        return supermercado.removerDoCarrinho(produtoId);
    }

    /**
     * Atualiza a quantidade de um item no carrinho.
     * @return "OK" ou mensagem de erro.
     */
    public String atualizarQuantidade(int produtoId, int novaQtd) {
        String resultado = "Não foi possível atualizar a quantidade.";
        try {
            if (novaQtd < 0) {
                throw new IllegalArgumentException("Quantidade inválida.");
            }
            if (supermercado.atualizarQuantidade(produtoId, novaQtd)) {
                resultado = "OK";
            }
        } catch (IllegalArgumentException e) {
            resultado = e.getMessage();
        } finally {
            // Atualização de quantidade concluída
        }
        return resultado;
    }

    /**
     * Retorna o total a pagar.
     */
    public double calcularTotal() {
        return supermercado.calcularTotal();
    }

    /**
     * Retorna a lista de itens do carrinho.
     */
    public List<ItemCarrinho> getCarrinho() {
        return supermercado.getCarrinho();
    }

    /**
     * Finaliza a compra: registra no banco e atualiza estoques.
     * @return "OK" ou mensagem de erro.
     */
    public String finalizarCompra() {
        String resultado = "Erro ao finalizar a compra. Tente novamente.";
        try {
            if (supermercado.isCarrinhoVazio()) {
                throw new IllegalArgumentException("O carrinho está vazio!");
            }

            Usuario usuario = supermercado.getUsuarioLogado();
            if (usuario == null) {
                throw new IllegalArgumentException("Nenhum usuário logado.");
            }

            double total = supermercado.calcularTotal();
            boolean sucesso = produtoDAO.finalizarCompra(
                usuario.getId(), supermercado.getCarrinho(), total);

            if (sucesso) {
                supermercado.limparCarrinho();
                resultado = "OK";
            }
        } catch (IllegalArgumentException e) {
            resultado = e.getMessage();
        } finally {
            // Finalização da compra processada
        }
        return resultado;
    }

    /**
     * Gera o texto da nota fiscal.
     */
    public String gerarNotaFiscal(List<ItemCarrinho> itens, double total, Usuario usuario) {
        StringBuilder nota = new StringBuilder();
        nota.append("========================================\n");
        nota.append("         SUPERMERCADO MVC               \n");
        nota.append("   CNPJ: 00.000.000/0001-00             \n");
        nota.append("========================================\n\n");
        nota.append("CLIENTE: ").append(usuario.getNome()).append("\n");
        nota.append("CPF:     ").append(usuario.getCpf()).append("\n");
        nota.append("----------------------------------------\n");
        nota.append(String.format("%-25s %4s %10s\n", "PRODUTO", "QTD", "SUBTOTAL"));
        nota.append("----------------------------------------\n");

        for (ItemCarrinho item : itens) {
            nota.append(String.format("%-25s %4d R$%8.2f\n",
                truncar(item.getProduto().getNome(), 25),
                item.getQuantidade(),
                item.getSubtotal()));
        }

        nota.append("----------------------------------------\n");
        nota.append(String.format("TOTAL A PAGAR:        R$ %10.2f\n", total));
        nota.append("========================================\n");
        nota.append("      Obrigado pela preferência!        \n");
        nota.append("========================================\n");

        return nota.toString();
    }

    private String truncar(String texto, int max) {
        return texto.length() > max ? texto.substring(0, max - 1) + "." : texto;
    }
}
