package view;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class PainelLogs extends JPanel {

    // Deve corresponder ao caminho configurado em ConfiguracaoLogger.
    private static final Path ARQUIVO_LOG =
            Path.of("logs", "compromissos.log");

    private final JTextArea areaLogs;

    public PainelLogs() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Registros da aplicação");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 16f));

        JButton atualizarButton = new JButton("Atualizar");
        atualizarButton.addActionListener(e -> atualizarLogs());

        JPanel painelSuperior = new JPanel(new BorderLayout(10, 0));
        painelSuperior.add(titulo, BorderLayout.WEST);
        painelSuperior.add(atualizarButton, BorderLayout.EAST);
        add(painelSuperior, BorderLayout.NORTH);

        areaLogs = new JTextArea();
        areaLogs.setEditable(false);
        areaLogs.setLineWrap(false);
        areaLogs.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        add(new JScrollPane(areaLogs), BorderLayout.CENTER);

        // Exibe os registros existentes quando o painel é criado.
        atualizarLogs();
    }

    public void atualizarLogs() {
        if (!Files.exists(ARQUIVO_LOG)) {
            areaLogs.setText("Ainda não há registros de log.");
            return;
        }

        try {
            String conteudo =
                    Files.readString(ARQUIVO_LOG, StandardCharsets.UTF_8);

            areaLogs.setText(conteudo);

            // Leva a visualização ao registro mais recente.
            areaLogs.setCaretPosition(areaLogs.getDocument().getLength());

        } catch (IOException e) {
            areaLogs.setText(
                    "Não foi possível ler o arquivo de log.\n"
                            + e.getMessage()
            );
        }
    }
}