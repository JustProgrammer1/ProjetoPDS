package model;

import database.Conexao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO (Data Access Object) para Usuário.
 * Responsável por todas as operações de banco de dados relacionadas a usuários.
 */
public class UsuarioDAO {

    /**
     * Insere um novo usuário no banco de dados.
     */
    public boolean inserir(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nome, cpf, administrador) VALUES (?, ?, ?)";
        Connection conexao = Conexao.getConexao();
        if (conexao == null) return false;

        PreparedStatement stmt = null;
        boolean sucesso = false;
        try {
            stmt = conexao.prepareStatement(sql);
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getCpf());
            stmt.setBoolean(3, usuario.isAdministrador());
            stmt.executeUpdate();
            sucesso = true;
        } catch (SQLIntegrityConstraintViolationException e) {
            // CPF duplicado — operação não realizada
        } catch (SQLException e) {
            System.err.println("Erro ao inserir usuário: " + e.getMessage());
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
     * Busca um usuário pelo nome e CPF (login).
     */
    public Usuario buscarPorNomeECpf(String nome, String cpf) {
        String sql = "SELECT * FROM usuarios WHERE nome = ? AND cpf = ?";
        Connection conexao = Conexao.getConexao();
        if (conexao == null) return null;

        PreparedStatement stmt = null;
        ResultSet rs = null;
        Usuario usuario = null;
        try {
            stmt = conexao.prepareStatement(sql);
            stmt.setString(1, nome);
            stmt.setString(2, cpf);
            rs = stmt.executeQuery();
            if (rs.next()) {
                usuario = mapear(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuário: " + e.getMessage());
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
        return usuario;
    }

    /**
     * Verifica se um CPF já está cadastrado.
     */
    public boolean cpfExiste(String cpf) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE cpf = ?";
        Connection conexao = Conexao.getConexao();
        if (conexao == null) return false;

        PreparedStatement stmt = null;
        ResultSet rs = null;
        boolean existe = false;
        try {
            stmt = conexao.prepareStatement(sql);
            stmt.setString(1, cpf);
            rs = stmt.executeQuery();
            if (rs.next()) {
                existe = rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar CPF: " + e.getMessage());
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
        return existe;
    }

    /**
     * Lista todos os usuários cadastrados.
     */
    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY nome";
        Connection conexao = Conexao.getConexao();
        if (conexao == null) return lista;

        Statement stmt = null;
        ResultSet rs = null;
        try {
            stmt = conexao.createStatement();
            rs = stmt.executeQuery(sql);
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar usuários: " + e.getMessage());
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
     * Mapeia um ResultSet para um objeto Usuario.
     */
    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getInt("id"),
            rs.getString("nome"),
            rs.getString("cpf"),
            rs.getBoolean("administrador")
        );
    }
}
