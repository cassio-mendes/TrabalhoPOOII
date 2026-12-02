package view;

import model.Compromisso;
import model.ListarCommand;
import model.PrepararLembreteWhatsAppCommand;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PainelWhatsapp extends JPanel {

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
            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível carregar os compromissos do banco.",
                    "Erro ao carregar",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        for (Compromisso compromisso : compromissos) {
            modeloLista.addElement(compromisso);
        }
    }

    private void prepararEnvio() {
        Compromisso compromisso = listaCompromissos.getSelectedValue();

        if (compromisso == null) {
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
            return;
        }

        InvokerButton botaoComando = new InvokerButton("Preparar lembrete");
        botaoComando.setCommand(new PrepararLembreteWhatsAppCommand(compromisso));

        try {
            botaoComando.invokeCommand();

        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Não foi possível abrir o WhatsApp",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}