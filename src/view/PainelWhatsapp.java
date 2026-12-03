package view;

import model.Compromisso;
import model.ListarCommand;
import model.PrepararLembreteWhatsAppCommand;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PainelWhatsapp extends JPanel {
    private static final Logger LOGGER = Logger.getLogger("compromissos." + PainelWhatsapp.class.getName());

    private final DefaultListModel<Compromisso> modeloLista;
    private final JList<Compromisso> listaCompromissos;

    public PainelWhatsapp() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel instrucao = new JLabel("Selecione um compromisso para preparar o lembrete:");
        add(instrucao, BorderLayout.NORTH);

        modeloLista = new DefaultListModel<>();
        listaCompromissos = new JList<>(modeloLista);
        listaCompromissos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JScrollPane(listaCompromissos), BorderLayout.CENTER);

        JButton enviarButton = new JButton("Enviar para WhatsApp");
        enviarButton.addActionListener(e -> prepararEnvio());

        JPanel painelBotao = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelBotao.add(enviarButton);
        add(painelBotao, BorderLayout.SOUTH);
    }

    public void carregarCompromissos() {
        // Limpa os dados antigos;
        modeloLista.clear();

        List<Compromisso> compromissos = new ListarCommand().execute();

        if (compromissos == null) {
            LOGGER.warning("Não foi possível carregar os compromissos pendentes.");
            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível carregar os compromissos do banco.",
                    "Erro ao carregar",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        LOGGER.fine("Compromissos pendentes carregados: " + compromissos.size());

        for (Compromisso compromisso : compromissos) {
            modeloLista.addElement(compromisso);
        }
    }

    private void prepararEnvio() {
        Compromisso compromisso = listaCompromissos.getSelectedValue();

        if (compromisso == null) {
            LOGGER.fine("Abertura cancelada: nenhum compromisso selecionado.");
            JOptionPane.showMessageDialog(
                    this,
                    "Selecione um compromisso.",
                    "Nenhum compromisso selecionado",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String confirmacao = "Abrir o WhatsApp para este compromisso?\n\n"
                + "Contato: " + compromisso.getNomeContato() + "\n"
                + "Telefone: " + compromisso.getTelefone() + "\n"
                + "Compromisso: " + compromisso.getNomeCompromisso() + "\n\n"
                + "A mensagem será aberta preenchida. Você ainda precisará "
                + "revisá-la e enviá-la pelo WhatsApp.";

        int resposta = JOptionPane.showConfirmDialog(
                this,
                confirmacao,
                "Confirmar abertura do WhatsApp",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        // Qualquer resposta diferente de SIM cancela a abertura.
        if (resposta != JOptionPane.YES_OPTION) {
            LOGGER.fine("Usuário cancelou a abertura do WhatsApp.");
            return;
        }

        InvokerButton botaoComando = new InvokerButton("Preparar lembrete");
        botaoComando.setCommand(new PrepararLembreteWhatsAppCommand(compromisso));

        try {
            botaoComando.invokeCommand();
            LOGGER.fine("Navegador aberto com o lembrete preparado.");

        } catch (IllegalArgumentException e) {
            LOGGER.log(
                    Level.WARNING,
                    "Dados inválidos para preparar o lembrete do WhatsApp.",
                    e
            );

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Não foi possível abrir o WhatsApp",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalStateException e) {
            LOGGER.log(
                    Level.SEVERE,
                    "Falha ao abrir o navegador para o WhatsApp.",
                    e
            );

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Não foi possível abrir o WhatsApp",
                    JOptionPane.ERROR_MESSAGE
            );
        }

    }
}