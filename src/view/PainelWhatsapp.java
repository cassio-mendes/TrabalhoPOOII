package view;

import model.Compromisso;
import model.ConsultarCommand;
import model.PrepararLembreteWhatsAppCommand;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PainelWhatsapp extends JPanel {

    private static final Logger LOGGER = Logger.getLogger("compromissos." + PainelWhatsapp.class.getName());

    private final DefaultListModel<Compromisso> modeloLista;
    private final JList<Compromisso> listaCompromissos;
    private final ConsultarCommand command = new ConsultarCommand();

    private String ordem = "ANTIGOS";
    private String filtro = "";

    public PainelWhatsapp() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel instrucao =
                new JLabel("Selecione um compromisso para preparar o lembrete:");

        JPanel painelFiltros = criarPainelFiltros();

        JPanel painelSuperior = new JPanel(new BorderLayout(0, 10));
        painelSuperior.add(instrucao, BorderLayout.NORTH);
        painelSuperior.add(painelFiltros, BorderLayout.CENTER);
        add(painelSuperior, BorderLayout.NORTH);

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

    private JPanel criarPainelFiltros() {
        JPanel painelOrdenacao = new JPanel(new GridLayout(0, 1));
        painelOrdenacao.setBorder(BorderFactory.createTitledBorder("Ordenar por"));

        JRadioButton antigosRBtn = new JRadioButton("Mais antigos", true);
        JRadioButton recentesRBtn = new JRadioButton("Mais recentes");

        ButtonGroup grupoOrdenacao = new ButtonGroup();
        grupoOrdenacao.add(antigosRBtn);
        grupoOrdenacao.add(recentesRBtn);

        antigosRBtn.addActionListener(e -> {
            ordem = "ANTIGOS";
            LOGGER.fine("Ordenação do WhatsApp alterada para mais antigos.");
            carregarCompromissos();
        });

        recentesRBtn.addActionListener(e -> {
            ordem = "RECENTES";
            LOGGER.fine("Ordenação do WhatsApp alterada para mais recentes.");
            carregarCompromissos();
        });

        painelOrdenacao.add(antigosRBtn);
        painelOrdenacao.add(recentesRBtn);

        JPanel painelSituacao = new JPanel(new GridLayout(0, 1));
        painelSituacao.setBorder(BorderFactory.createTitledBorder("Situação"));

        JRadioButton pendentesRBtn = new JRadioButton("Pendentes");
        JRadioButton concluidosRBtn = new JRadioButton("Concluídos");

        ButtonGroupDesmarcavel grupoSituacao = new ButtonGroupDesmarcavel();
        grupoSituacao.add(pendentesRBtn);
        grupoSituacao.add(concluidosRBtn);

        pendentesRBtn.addActionListener(e -> {
            filtro = pendentesRBtn.isSelected() ? "PENDENTES" : "";
            LOGGER.fine("Filtro de situação no WhatsApp: " + filtro);
            carregarCompromissos();
        });

        concluidosRBtn.addActionListener(e -> {
            filtro = concluidosRBtn.isSelected() ? "CONCLUIDOS" : "";
            LOGGER.fine("Filtro de situação no WhatsApp: " + filtro);
            carregarCompromissos();
        });

        painelSituacao.add(pendentesRBtn);
        painelSituacao.add(concluidosRBtn);

        JPanel painelFiltros = new JPanel(new GridLayout(1, 2, 10, 0));
        painelFiltros.add(painelOrdenacao);
        painelFiltros.add(painelSituacao);

        return painelFiltros;
    }

    public void carregarCompromissos() {
        LOGGER.finer("Carregando compromissos para WhatsApp. Ordem: "
                        + ordem + ", situação: "
                        + (filtro.isEmpty() ? "TODAS" : filtro) + ".");

        modeloLista.clear();

        command.setOrdem(ordem);
        command.setFiltro(filtro);
        command.setPesquisa("");

        // ConsultarCommand.execute() retorna Object na interface Command.
        // O DAO usado por esse comando retorna uma ArrayList de compromissos.
        ArrayList<Compromisso> compromissos = (ArrayList<Compromisso>) command.execute();

        if (compromissos == null) {
            LOGGER.warning("Não foi possível carregar os compromissos para WhatsApp.");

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

        LOGGER.fine("Lista do WhatsApp carregada. Registros encontrados: " + compromissos.size());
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

        if (resposta != JOptionPane.YES_OPTION) {
            LOGGER.fine("Usuário cancelou a abertura do WhatsApp.");
            return;
        }

        InvokerButton botaoComando = new InvokerButton("Preparar lembrete");
        botaoComando.setCommand(new PrepararLembreteWhatsAppCommand(compromisso));

        try {
            botaoComando.invokeCommand();
            LOGGER.fine("Solicitação de abertura do navegador concluída.");

        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Dados inválidos para preparar o lembrete do WhatsApp.", e);

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Não foi possível abrir o WhatsApp",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalStateException e) {
            LOGGER.log(Level.SEVERE, "Falha ao abrir o navegador para o WhatsApp.", e);

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Não foi possível abrir o WhatsApp",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}