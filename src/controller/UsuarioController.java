package controller;

import model.Usuario;
import model.UsuarioDAO;

/**
 * Controller responsável pelas ações relacionadas a Usuários.
 * Faz a ponte entre a View e o Model.
 */
public class UsuarioController {

    private UsuarioDAO usuarioDAO;

    public UsuarioController() {
        this.usuarioDAO = new UsuarioDAO();
    }

    /**
     * Realiza o login: busca usuário por nome e CPF.
     * @return Usuario encontrado, ou null se não existir.
     */
    public Usuario login(String nome, String cpf) {
        Usuario usuario = null;
        try {
            if (nome == null || nome.trim().isEmpty()) {
                throw new IllegalArgumentException("Nome não informado.");
            }
            if (cpf == null || cpf.trim().isEmpty()) {
                throw new IllegalArgumentException("CPF não informado.");
            }
            usuario = usuarioDAO.buscarPorNomeECpf(nome.trim(), cpf.trim());
        } catch (IllegalArgumentException e) {
            System.err.println("Erro no login: " + e.getMessage());
        } finally {
            // Tentativa de login concluída
        }
        return usuario;
    }

    /**
     * Cadastra um novo usuário no sistema.
     * @return "OK" se sucesso, ou mensagem de erro.
     */
    public String cadastrar(String nome, String cpf, boolean administrador) {
        String resultado = "Erro ao cadastrar o usuário. Tente novamente.";
        try {
            if (nome == null || nome.trim().isEmpty()) {
                throw new IllegalArgumentException("O nome não pode estar vazio.");
            }
            if (cpf == null || cpf.trim().isEmpty()) {
                throw new IllegalArgumentException("O CPF não pode estar vazio.");
            }
            if (!validarCpf(cpf.trim())) {
                throw new IllegalArgumentException("CPF inválido. Use o formato: 000.000.000-00");
            }
            if (usuarioDAO.cpfExiste(cpf.trim())) {
                throw new IllegalArgumentException("Já existe um usuário cadastrado com este CPF.");
            }

            Usuario usuario = new Usuario(nome.trim(), cpf.trim(), administrador);
            if (usuarioDAO.inserir(usuario)) {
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
     * Valida o formato do CPF (000.000.000-00).
     */
    public boolean validarCpf(String cpf) {
        return cpf.matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}");
    }
}
