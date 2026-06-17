package model;

import database.Conexao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO (Data Access Object) para Produto.
 * Responsável por todas as operações de banco de dados relacionadas a produtos.
 */
public class ProdutoDAO {

    /**
     * Insere um novo produto no banco de dados.
     */
    public boolean inserir(Produto produto) {
        String sql = "INSERT INTO produtos (nome, descricao, preco, quantidade_estoque, categoria) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement stmt = null;
        boolean sucesso = false;
        try {
            stmt = Conexao.getConexao().prepareStatement(sql);
            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setDouble(3, produto.getPreco());
            stmt.setInt(4, produto.getQuantidadeEstoque());
            stmt.setString(5, produto.getCategoria());
            stmt.executeUpdate();
            sucesso = true;
        } catch (SQLException e) {
            System.err.println("Erro ao inserir produto: " + e.getMessage());
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return sucesso;
    }

    /**
     * Atualiza os dados de um produto existente.
     */
    public boolean atualizar(Produto produto) {
        String sql = "UPDATE produtos SET nome=?, descricao=?, preco=?, quantidade_estoque=?, categoria=? WHERE id=?";
        PreparedStatement stmt = null;
        boolean sucesso = false;
        try {
            stmt = Conexao.getConexao().prepareStatement(sql);
            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setDouble(3, produto.getPreco());
            stmt.setInt(4, produto.getQuantidadeEstoque());
            stmt.setString(5, produto.getCategoria());
            stmt.setInt(6, produto.getId());
            sucesso = stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar produto: " + e.getMessage());
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return sucesso;
    }

    /**
     * Remove um produto pelo ID.
     */
    public boolean remover(int id) {
        String sql = "DELETE FROM produtos WHERE id = ?";
        PreparedStatement stmt = null;
        boolean sucesso = false;
        try {
            stmt = Conexao.getConexao().prepareStatement(sql);
            stmt.setInt(1, id);
            sucesso = stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao remover produto: " + e.getMessage());
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return sucesso;
    }

    /**
     * Busca um produto pelo ID.
     */
    public Produto buscarPorId(int id) {
        String sql = "SELECT * FROM produtos WHERE id = ?";
        PreparedStatement stmt = null;
        ResultSet rs = null;
        Produto produto = null;
        try {
            stmt = Conexao.getConexao().prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();
            if (rs.next()) {
                produto = mapear(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar produto: " + e.getMessage());
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return produto;
    }

    /**
     * Lista todos os produtos cadastrados.
     */
    public List<Produto> listarTodos() {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produtos ORDER BY nome";
        Statement stmt = null;
        ResultSet rs = null;
        try {
            stmt = Conexao.getConexao().createStatement();
            rs = stmt.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar produtos: " + e.getMessage());
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return lista;
    }

    /**
     * Lista produtos com estoque disponível (quantidade > 0).
     */
    public List<Produto> listarDisponiveis() {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produtos WHERE quantidade_estoque > 0 ORDER BY nome";
        Statement stmt = null;
        ResultSet rs = null;
        try {
            stmt = Conexao.getConexao().createStatement();
            rs = stmt.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar produtos disponíveis: " + e.getMessage());
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return lista;
    }

    /**
     * Atualiza apenas o estoque de um produto.
     */
    public boolean atualizarEstoque(int produtoId, int novaQuantidade) {
        String sql = "UPDATE produtos SET quantidade_estoque = ? WHERE id = ?";
        PreparedStatement stmt = null;
        boolean sucesso = false;
        try {
            stmt = Conexao.getConexao().prepareStatement(sql);
            stmt.setInt(1, novaQuantidade);
            stmt.setInt(2, produtoId);
            sucesso = stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar estoque: " + e.getMessage());
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return sucesso;
    }

    /**
     * Salva uma compra completa e atualiza estoques (transação).
     */
    public boolean finalizarCompra(int usuarioId, List<ItemCarrinho> itens, double total) {
        Connection conn = Conexao.getConexao();
        if (conn == null) return false;

        PreparedStatement stmtCompra = null;
        PreparedStatement stmtItem = null;
        PreparedStatement stmtEst = null;
        ResultSet keys = null;
        boolean sucesso = false;

        try {
            conn.setAutoCommit(false);

            String sqlCompra = "INSERT INTO compras (usuario_id, total) VALUES (?, ?)";
            stmtCompra = conn.prepareStatement(sqlCompra, Statement.RETURN_GENERATED_KEYS);
            stmtCompra.setInt(1, usuarioId);
            stmtCompra.setDouble(2, total);
            stmtCompra.executeUpdate();

            keys = stmtCompra.getGeneratedKeys();
            int compraId = 0;
            if (keys.next()) {
                compraId = keys.getInt(1);
            }

            if (compraId <= 0) {
                throw new SQLException("Falha ao obter o ID da compra.");
            }

            String sqlItem = "INSERT INTO itens_compra (compra_id, produto_id, quantidade, preco_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
            String sqlEstoque = "UPDATE produtos SET quantidade_estoque = quantidade_estoque - ? WHERE id = ? AND quantidade_estoque >= ?";

            stmtItem = conn.prepareStatement(sqlItem);
            stmtEst = conn.prepareStatement(sqlEstoque);

            for (ItemCarrinho item : itens) {
                stmtItem.setInt(1, compraId);
                stmtItem.setInt(2, item.getProduto().getId());
                stmtItem.setInt(3, item.getQuantidade());
                stmtItem.setDouble(4, item.getProduto().getPreco());
                stmtItem.setDouble(5, item.getSubtotal());
                stmtItem.executeUpdate();

                stmtEst.setInt(1, item.getQuantidade());
                stmtEst.setInt(2, item.getProduto().getId());
                stmtEst.setInt(3, item.getQuantidade());
                int linhasAfetadas = stmtEst.executeUpdate();

                if (linhasAfetadas == 0) {
                    throw new SQLException("Estoque insuficiente para o produto: " + item.getProduto().getNome());
                }
            }

            conn.commit();
            sucesso = true;

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Erro ao finalizar compra: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
            if (keys != null) {
                try {
                    keys.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (stmtItem != null) {
                try {
                    stmtItem.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (stmtEst != null) {
                try {
                    stmtEst.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (stmtCompra != null) {
                try {
                    stmtCompra.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return sucesso;
    }

    /**
     * Mapeia um ResultSet para um objeto Produto.
     */
    private Produto mapear(ResultSet rs) throws SQLException {
        return new Produto(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("descricao"),
            rs.getDouble("preco"),
            rs.getInt("quantidade_estoque"),
            rs.getString("categoria")
        );
    }
}
