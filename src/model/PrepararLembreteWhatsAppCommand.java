package model;

import service.LembreteWhatsAppService;

import java.io.IOException;
import java.net.URISyntaxException;

public class PrepararLembreteWhatsAppCommand implements Command {
    private final Compromisso compromisso;

    public PrepararLembreteWhatsAppCommand(Compromisso compromisso) {
        this.compromisso = compromisso;
    }

    @Override
    public Object execute() {
        try {
            LembreteWhatsAppService.abrirConversa(compromisso);

            // Não retorna resultado para a tela.
            return null;
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("Não foi possível abrir o WhatsApp no navegador.", e);
        }
    }
}
