package service;

import model.Compromisso;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

public class LembreteWhatsAppService {
    private static final Logger LOGGER = Logger.getLogger("compromissos." + LembreteWhatsAppService.class.getName());

    private static final String BASE_URI = "https://wa.me/";

    public static void abrirConversa(Compromisso compromisso) throws IOException, URISyntaxException {
        LOGGER.finer("Iniciando preparação da conversa do WhatsApp.");

        // Valida os dados necessários e retorna o telefone só com dígitos.
        String telefone = validarCompromisso(compromisso);

        String mensagem = "Olá, " + compromisso.getNomeContato()
                + "! Passando para lembrar do compromisso \""
                + compromisso.getNomeCompromisso()
                + "\" no dia " + compromisso.getData()
                + ", às " + compromisso.getHorario() + ".";

        // Codifica espaços e caracteres acentuados para o endereço web.
        String mensagemCodificada = URLEncoder.encode(mensagem, StandardCharsets.UTF_8);

        URI endereco = new URI(BASE_URI + telefone + "?text=" + mensagemCodificada);

        if (!Desktop.isDesktopSupported()) {
            throw new IllegalStateException(
                    "Este computador não permite abrir o navegador automaticamente."
            );
        }

        Desktop desktop = Desktop.getDesktop();

        if (!desktop.isSupported(Desktop.Action.BROWSE)) {
            throw new IllegalStateException(
                    "Não foi possível acessar o navegador padrão deste computador."
            );
        }

        LOGGER.finer("Solicitando ao sistema a abertura do navegador.");

        // Abre a conversa no Whatsapp com o texto preenchido;
        desktop.browse(endereco);
        LOGGER.fine("Solicitação de abertura do navegador concluída.");

    }

    private static String validarCompromisso(Compromisso compromisso) {
        if (compromisso == null) {
            throw new IllegalArgumentException(
                    "Nenhum compromisso foi informado."
            );
        }

        if (compromisso.getNomeContato() == null || compromisso.getNomeContato().isBlank()) {
            throw new IllegalArgumentException("O compromisso não tem nome de contato.");
        }

        if (compromisso.getNomeCompromisso() == null || compromisso.getNomeCompromisso().isBlank()) {
            throw new IllegalArgumentException("O compromisso não tem nome.");
        }

        if (compromisso.getData() == null
                || compromisso.getData().isBlank()
                || compromisso.getHorario() == null
                || compromisso.getHorario().isBlank())
        {
            throw new IllegalArgumentException("O compromisso precisa ter data e horário.");
        }

        if (compromisso.getTelefone() == null) {
            throw new IllegalArgumentException("O compromisso não tem telefone.");
        }

        // Remove +, espaços, parênteses e hífens da máscara.
        String telefone = compromisso.getTelefone().replaceAll("\\D", "");

        // Aceita de 8 a 15 dígitos e não aceita se o número começa com zero.
        if (!telefone.matches("[1-9]\\d{7,14}")) {
            throw new IllegalArgumentException("O telefone do compromisso está vazio ou incompleto.");
        }

        return telefone;
    }
}