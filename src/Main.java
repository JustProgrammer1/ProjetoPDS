import model.Supermercado;
import view.TelaLogin;

import javax.swing.*;

/**
 * Classe principal - Ponto de entrada da aplicação.
 * Inicializa o modelo Supermercado e abre a tela de Login.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Não foi possível aplicar o tema visual do sistema.");
        } finally {
            // Configuração visual concluída — prossegue com o look padrão se necessário
        }

        Supermercado supermercado = new Supermercado();
        SwingUtilities.invokeLater(() -> new TelaLogin(supermercado));
    }
}
